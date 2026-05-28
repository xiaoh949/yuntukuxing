package cn.cloudtuku.orchestrator;

import cn.cloudtuku.ai.model.TravelItinerary;
import cn.cloudtuku.ai.service.ItineraryAiService;
import cn.cloudtuku.client.AmapClient;
import cn.cloudtuku.client.ImageSearchClient;
import cn.cloudtuku.client.QWeatherClient;
import cn.cloudtuku.model.dto.DestinationContext;
import cn.cloudtuku.model.dto.DestinationContext.PoiInfo;
import cn.cloudtuku.model.dto.DestinationContext.WeatherDay;
import cn.cloudtuku.model.dto.GenerationRequest;
import cn.cloudtuku.model.entity.Itinerary;
import cn.cloudtuku.model.entity.Preference;
import cn.cloudtuku.render.HtmlPdfRenderer;
import cn.cloudtuku.repository.ItineraryMapper;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Central orchestrator that coordinates:
 * 1. Parse preferences
 * 2. Fetch third-party API data (Amap, QWeather, Images)
 * 3. Assemble context for LLM
 * 4. Call LLM for itinerary generation
 * 5. Render HTML/PDF
 * 6. Store and return results
 *
 * This is the #2 most critical file in the system - the "brain".
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ItineraryGenerationOrchestrator {

    private final AmapClient amapClient;
    private final QWeatherClient qWeatherClient;
    private final ImageSearchClient imageSearchClient;
    private final ItineraryAiService aiService;
    private final HtmlPdfRenderer htmlPdfRenderer;
    private final ItineraryMapper itineraryMapper;
    private final Executor generationExecutor;
    private final Executor imageExecutor;

    @Value("${generation.max-daily-stops}")
    private int maxDailyStops;

    @Value("${generation.max-consecutive-distance-km}")
    private double maxConsecutiveDistanceKm;

    // Redis-backed generation status tracker
    private final RedisTemplate<String, Object> redisTemplate;
    private static final String STATUS_KEY_PREFIX = "generation:status:";
    private static final int STATUS_TTL_HOURS = 1;

    /**
     * Trigger asynchronous itinerary generation.
     * Returns immediately with itinerary ID; caller polls for status.
     */
    @Transactional
    public Itinerary startGeneration(Preference preference) {
        Itinerary itinerary = new Itinerary();
        itinerary.setUserId(preference.getUserId());
        itinerary.setPreferenceId(preference.getId());
        itinerary.setDestination(preference.getDestination());
        itinerary.setStartDate(preference.getStartDate());
        itinerary.setEndDate(preference.getEndDate());
        itinerary.setStatus("GENERATING");
        itinerary.setPlanJson(java.util.Collections.emptyMap());  // placeholder for NOT NULL constraint
        itineraryMapper.insert(itinerary);

        GenerationStatus status = new GenerationStatus();
        status.setStatus("GENERATING");
        status.setProgressPercent(0);
        status.setCurrentStep("queued");
        redisTemplate.opsForValue().set(STATUS_KEY_PREFIX + itinerary.getId(), status,
                Duration.ofHours(STATUS_TTL_HOURS));

        // Fire and forget async generation
        CompletableFuture.runAsync(() -> generate(itinerary, preference), generationExecutor)
                .exceptionally(ex -> {
                    log.error("Generation failed for itinerary {}", itinerary.getId(), ex);
                    itinerary.setStatus("FAILED");
                    itinerary.setErrorMessage(ex.getMessage());
                    itineraryMapper.updateById(itinerary);
                    Object obj = redisTemplate.opsForValue()
                            .get(STATUS_KEY_PREFIX + itinerary.getId());
                    if (obj instanceof GenerationStatus failedStatus) {
                        failedStatus.setStatus("FAILED");
                        failedStatus.setErrorMessage(ex.getMessage());
                        redisTemplate.opsForValue().set(
                                STATUS_KEY_PREFIX + itinerary.getId(), failedStatus,
                                Duration.ofHours(STATUS_TTL_HOURS));
                    }
                    return null;
                });

        return itinerary;
    }

    private void generate(Itinerary itinerary, Preference preference) {
        long startTime = System.currentTimeMillis();
        Long itineraryId = itinerary.getId();

        try {
            // Step 1: Search attractions via Amap (10%)
            updateStatus(itineraryId, "searching_pois", 10, "正在搜索目的地景点...");
            DestinationContext context = buildDestinationContext(preference);

            // Step 2: Fetch weather (25%)
            updateStatus(itineraryId, "fetching_weather", 25, "正在获取天气预报...");
            enrichWeatherData(context, preference);

            // Step 3: Search images (35%)
            updateStatus(itineraryId, "searching_images", 35, "正在搜索景点图片...");
            enrichImageData(context);

            // Step 4: AI generation (40% -> 80%)
            updateStatus(itineraryId, "ai_generating", 40, "AI正在生成行程方案...");
            TravelItinerary plan = invokeAi(preference, context);
            updateStatus(itineraryId, "ai_generating", 80, "AI行程生成完成");

            // Inject images + coordinates into stops
            injectPoiData(plan, context);

            // Step 5: Render HTML + PDF (80% -> 95%)
            updateStatus(itineraryId, "rendering", 85, "正在生成精美行程页面...");
            String htmlUrl = htmlPdfRenderer.renderHtml(plan, context);
            String pdfUrl = htmlPdfRenderer.renderPdf(plan, context);
            String coverUrl = null;
            // Use first stop's first image as cover
            if (plan.getDays() != null) {
                for (var day : plan.getDays()) {
                    if (day.getStops() != null) {
                        for (var stop : day.getStops()) {
                            if (stop.getImageUrls() != null && !stop.getImageUrls().isEmpty()) {
                                coverUrl = stop.getImageUrls().get(0);
                                break;
                            }
                        }
                    }
                    if (coverUrl != null) break;
                }
            }

            // Step 6: Save and complete (100%)
            long elapsed = System.currentTimeMillis() - startTime;
            itinerary.setPlanJson(plan);
            itinerary.setHtmlUrl(htmlUrl);
            itinerary.setPdfUrl(pdfUrl);
            itinerary.setCoverImageUrl(coverUrl);
            itinerary.setAiModelUsed("deepseek-v3");
            itinerary.setGenerationTimeMs((int) elapsed);
            itinerary.setBudgetEstimate(
                    plan.getBudgetEstimate() != null
                            ? plan.getBudgetEstimate().getTotalMax()
                            : BigDecimal.ZERO);
            itinerary.setStatus("COMPLETED");
            itineraryMapper.updateById(itinerary);

            updateStatus(itineraryId, "completed", 100, "行程生成完成！");
            log.info("Itinerary {} generated in {}ms", itineraryId, elapsed);

        } catch (Exception e) {
            log.error("Generation error for itinerary {}", itineraryId, e);
            throw new RuntimeException("行程生成失败: " + e.getMessage(), e);
        }
    }

    private DestinationContext buildDestinationContext(Preference preference) {
        String destination = preference.getDestination();
        int days = (int) (preference.getEndDate().toEpochDay() - preference.getStartDate().toEpochDay());

        // Search attractions
        List<JSONObject> amapPois = amapClient.searchAttractions(destination, "必游景点 热门景点", Math.max(days * 5, 15));
        List<PoiInfo> attractions = new ArrayList<>();
        for (JSONObject poi : amapPois) {
            attractions.add(parsePoiInfo(poi));
        }

        // Search restaurants
        List<JSONObject> amapRestaurants = amapClient.searchRestaurants(destination, "当地美食 特色餐厅", 15);
        List<PoiInfo> restaurants = new ArrayList<>();
        for (JSONObject poi : amapRestaurants) {
            restaurants.add(parsePoiInfo(poi));
        }

        return DestinationContext.builder()
                .destination(destination)
                .cityCode(preference.getCityCode())
                .attractions(attractions)
                .restaurants(restaurants)
                .build();
    }

    private void enrichWeatherData(DestinationContext context, Preference preference) {
        if (context.getCityCode() == null) return;

        JSONObject forecast = qWeatherClient.get7DayForecast(context.getCityCode());
        if (forecast == null) {
            forecast = amapClient.getWeather(context.getCityCode());
        }
        if (forecast == null) return;

        List<WeatherDay> weatherDays = new ArrayList<>();
        JSONArray dailyArray = forecast.getJSONArray("daily");
        if (dailyArray != null) {
            LocalDate startDate = preference.getStartDate();
            for (int i = 0; i < dailyArray.size() && i < 7; i++) {
                JSONObject day = dailyArray.getJSONObject(i);
                weatherDays.add(WeatherDay.builder()
                        .date(startDate.plusDays(i).format(DateTimeFormatter.ISO_DATE))
                        .condition(day.getString("textDay"))
                        .tempHigh(day.getIntValue("tempMax"))
                        .tempLow(day.getIntValue("tempMin"))
                        .humidity(day.getIntValue("humidity"))
                        .windDirection(day.getString("windDirDay"))
                        .windScale(parseWindScale(day.getString("windScaleDay")))
                        .suggestion(generateWeatherSuggestion(day))
                        .build());
            }
        }
        context.setWeatherForecast(weatherDays);
    }

    private void enrichImageData(DestinationContext context) {
        if (context.getAttractions() == null) return;

        Map<String, List<String>> poiImages = new HashMap<>();
        List<CompletableFuture<Void>> futures = new ArrayList<>();

        for (PoiInfo poi : context.getAttractions()) {
            futures.add(CompletableFuture.runAsync(() -> {
                List<String> images = imageSearchClient.search(
                        poi.getName() + " 景点", 5, "landscape");
                synchronized (poiImages) {
                    poiImages.put(poi.getAmapPoiId(), images);
                }
            }, imageExecutor));
        }

        // Wait for image searches to complete (timeout 15s total)
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .orTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
                .exceptionally(ex -> {
                    log.warn("Image search timeout or error, proceeding with available images");
                    return null;
                })
                .join();

        context.setPoiImages(poiImages);
    }

    private TravelItinerary invokeAi(Preference preference, DestinationContext context) {
        String userPreferences = buildUserPreferencesJson(preference);
        String contextJson = JSON.toJSONString(context);
        String constraintsJson = buildConstraintsJson(preference);

        return aiService.generateItinerary(userPreferences, contextJson, constraintsJson);
    }

    private String buildUserPreferencesJson(Preference preference) {
        JSONObject prefs = new JSONObject();
        prefs.put("destination", preference.getDestination());
        prefs.put("startDate", preference.getStartDate().toString());
        prefs.put("endDate", preference.getEndDate().toString());
        prefs.put("tripDays", (int) (preference.getEndDate().toEpochDay() - preference.getStartDate().toEpochDay()));
        prefs.put("budgetLevel", preference.getBudgetLevel());
        prefs.put("pace", preference.getPace());
        prefs.put("companions", preference.getCompanions());
        prefs.put("transport", preference.getTransport());
        prefs.put("specialReqs", preference.getSpecialReqs());

        if (preference.getTravelStyle() != null) {
            @SuppressWarnings("unchecked")
            Map<String, Object> style = JSON.parseObject(
                    preference.getTravelStyle(),
                    new com.alibaba.fastjson2.TypeReference<Map<String, Object>>() {});
            prefs.put("interests", style.getOrDefault("interests", List.of()));
            prefs.put("avoid", style.getOrDefault("avoid", List.of()));
            prefs.put("mustSee", style.getOrDefault("mustSee", List.of()));
        }
        return prefs.toJSONString();
    }

    private String buildConstraintsJson(Preference preference) {
        JSONObject constraints = new JSONObject();
        constraints.put("maxDailyStops", maxDailyStops);
        constraints.put("maxConsecutiveDistanceKm", maxConsecutiveDistanceKm);
        constraints.put("defaultStartTime", "09:00");
        constraints.put("defaultEndTime", "20:00");
        constraints.put("language", "zh-CN");
        return constraints.toJSONString();
    }

    // --- Status management ---

    public GenerationStatus getStatus(Long itineraryId) {
        Object obj = redisTemplate.opsForValue().get(STATUS_KEY_PREFIX + itineraryId);
        if (obj instanceof GenerationStatus) return (GenerationStatus) obj;
        return null;
    }

    private void updateStatus(Long itineraryId, String step, int percent, String message) {
        GenerationStatus status = getStatus(itineraryId);
        if (status == null) {
            status = new GenerationStatus();
        }
        status.setCurrentStep(step);
        status.setProgressPercent(percent);
        status.setMessage(message);
        redisTemplate.opsForValue().set(STATUS_KEY_PREFIX + itineraryId, status,
                Duration.ofHours(STATUS_TTL_HOURS));
    }

    // --- Helpers ---

    private void injectPoiData(TravelItinerary plan, DestinationContext context) {
        if (plan.getDays() == null) return;
        var poiImages = context.getPoiImages();
        // Build coordinate map from attractions
        Map<String, double[]> coords = new java.util.HashMap<>();
        if (context.getAttractions() != null) {
            for (var poi : context.getAttractions()) {
                coords.put(poi.getAmapPoiId(), new double[]{poi.getLatitude(), poi.getLongitude()});
            }
        }
        for (var day : plan.getDays()) {
            if (day.getStops() == null) continue;
            for (var stop : day.getStops()) {
                // Inject images - try POI ID first, then search by name
                List<String> images = null;
                if (poiImages != null && !poiImages.isEmpty()) {
                    images = poiImages.get(stop.getAmapPoiId());
                }
                if (images == null || images.isEmpty()) {
                    images = imageSearchClient.search(stop.getName() + " 景点", 3, "landscape");
                }
                if (images != null && !images.isEmpty()) stop.setImageUrls(images);

                // Inject coordinates
                var c = coords.get(stop.getAmapPoiId());
                if (c != null) {
                    stop.setLongitude(c[0]);
                    stop.setLatitude(c[1]);
                }
            }
        }
    }

    private PoiInfo parsePoiInfo(JSONObject poi) {
        String location = poi.getString("location");
        double lat = 0, lng = 0;
        if (location != null && location.contains(",")) {
            String[] parts = location.split(",");
            lng = Double.parseDouble(parts[0]);
            lat = Double.parseDouble(parts[1]);
        }

        JSONObject bizExt = poi.getJSONObject("biz_ext");
        String rating = bizExt != null ? bizExt.getString("rating") : null;

        return PoiInfo.builder()
                .amapPoiId(poi.getString("id"))
                .name(poi.getString("name"))
                .category(poi.getString("type"))
                .address(poi.getString("address"))
                .latitude(lat)
                .longitude(lng)
                .rating(rating != null ? Double.parseDouble(rating) : 4.0)
                .description(poi.getString("business_area"))
                .suggestedDuration(estimateDuration(poi))
                .build();
    }

    private int estimateDuration(JSONObject poi) {
        String type = poi.getString("type");
        if (type == null) return 120;
        if (type.contains("博物馆") || type.contains("展览")) return 150;
        if (type.contains("公园") || type.contains("风景")) return 180;
        if (type.contains("寺庙") || type.contains("纪念馆")) return 90;
        if (type.contains("游乐场") || type.contains("主题")) return 300;
        return 120;
    }

    private int parseWindScale(String scale) {
        try { return Integer.parseInt(scale); } catch (Exception e) { return 1; }
    }

    private String generateWeatherSuggestion(JSONObject day) {
        String condition = day.getString("textDay");
        int tempMax = day.getIntValue("tempMax");
        if (condition.contains("雨") || condition.contains("雪")) return "建议室内游览";
        if (tempMax > 35) return "炎热天气，注意防晒补水，避开正午户外活动";
        if (tempMax < 5) return "气温较低，注意保暖";
        return "适合户外活动";
    }

    // --- Inner class ---

    @lombok.Getter
    @lombok.Setter
    public static class GenerationStatus implements java.io.Serializable {
        private String status;
        private int progressPercent;
        private String currentStep;
        private String message;
        private String errorMessage;
    }
}
