package cn.cloudtuku.ai.service;

import cn.cloudtuku.ai.model.TravelItinerary;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Direct HTTP implementation calling DeepSeek API (OpenAI-compatible).
 * Simpler and more reliable than LangChain4j for this use case.
 */
public class DeepSeekItineraryAiService implements ItineraryAiService {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekItineraryAiService.class);

    private final OkHttpClient httpClient;
    private final String baseUrl;
    private final String apiKey;
    private final String modelName;
    private final double temperature;
    private final int maxTokens;

    private String systemPrompt;

    public DeepSeekItineraryAiService(OkHttpClient httpClient, String baseUrl,
                                       String apiKey, String modelName,
                                       double temperature, int maxTokens) {
        this.httpClient = httpClient;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.modelName = modelName;
        this.temperature = temperature;
        this.maxTokens = maxTokens;

        // Load system prompt
        try {
            var resource = getClass().getClassLoader()
                    .getResource("prompts/itinerary_system.txt");
            if (resource != null) {
                this.systemPrompt = Files.readString(
                        Paths.get(resource.toURI()), StandardCharsets.UTF_8);
            }
        } catch (Exception e) {
            log.warn("Could not load system prompt, using default");
            this.systemPrompt = "你是一位资深的中国自由行旅行规划专家。你会根据用户偏好生成个性化旅行行程。请返回JSON格式的行程数据。";
        }
    }

    @Override
    public TravelItinerary generateItinerary(String userPreferences,
                                              String destinationContext,
                                              String constraints) {
        String userMessage = buildUserMessage(userPreferences, destinationContext, constraints);

        JSONObject requestBody = new JSONObject();
        requestBody.put("model", modelName);
        requestBody.put("temperature", temperature);
        requestBody.put("max_tokens", maxTokens);

        requestBody.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userMessage)
        ));

        requestBody.put("response_format", Map.of("type", "json_object"));

        log.info("Calling DeepSeek API, model={}, promptLength={}", modelName, userMessage.length());

        Request request = new Request.Builder()
                .url(baseUrl + "/v1/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .post(RequestBody.create(requestBody.toJSONString(),
                        MediaType.parse("application/json")))
                .build();

        try (var response = httpClient.newCall(request).execute()) {
            String body = response.body().string();

            if (response.code() != 200) {
                log.error("DeepSeek API error {}: {}", response.code(), body);
                throw new RuntimeException("AI 接口调用失败: HTTP " + response.code());
            }

            JSONObject result = JSON.parseObject(body);
            var choices = result.getJSONArray("choices");
            if (choices == null || choices.isEmpty()) {
                throw new RuntimeException("AI 返回结果为空");
            }

            String content = choices.getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");

            log.info("DeepSeek response content: {}", content);

            // Parse JSON response -> TravelItinerary
            TravelItinerary itinerary = JSON.parseObject(content, TravelItinerary.class);
            log.info("Parsed itinerary: title={}, days={}, tips={}",
                    itinerary.getTitle(),
                    itinerary.getDays() != null ? itinerary.getDays().size() : 0,
                    itinerary.getTravelTips() != null ? itinerary.getTravelTips().size() : 0);
            if (itinerary == null) {
                throw new RuntimeException("AI 返回的行程数据格式不正确");
            }

            return itinerary;

        } catch (IOException e) {
            log.error("DeepSeek API call failed", e);
            throw new RuntimeException("AI 接口调用失败: " + e.getMessage(), e);
        }
    }

    private String buildUserMessage(String userPreferences,
                                     String destinationContext,
                                     String constraints) {
        return """
            请根据以下信息生成一份完整的旅行行程：

            ## 用户偏好
            %s

            ## 目的地数据（景点、天气、图片等）
            %s

            ## 约束条件
            %s

            ## 输出格式（必须严格遵守，字段名使用英文）
            返回一个 JSON 对象，包含以下字段：
            {
              "title": "行程标题（中文，吸引人）",
              "summary": "2-3句话行程概要（中文）",
              "budgetEstimate": {
                "totalMin": 3000,
                "totalMax": 5000,
                "breakdown": {
                  "transportation": 800,
                  "accommodation": 1200,
                  "tickets": 400,
                  "food": 600,
                  "other": 200
                }
              },
              "days": [
                {
                  "dayNumber": 1,
                  "theme": "当日主题（中文）",
                  "stops": [
                    {
                      "amapPoiId": "使用destinationContext中真实的POI ID",
                      "name": "景点/活动名称（中文）",
                      "description": "描述（中文，1-2句话）",
                      "suggestedDuration": 120,
                      "startTime": "09:00",
                      "transportFromPrevious": "WALK/DRIVE/BUS/SUBWAY/TAXI",
                      "routeDistanceKm": 3.5,
                      "routeDurationMin": 20,
                      "ticketUrl": "购票链接或null"
                    }
                  ],
                  "meals": [
                    {
                      "type": "breakfast/lunch/dinner",
                      "restaurantName": "餐厅名（中文）",
                      "amapPoiId": "餐厅POI ID",
                      "suggestedDishes": ["推荐菜1", "推荐菜2"],
                      "estimatedCostPerPerson": 50
                    }
                  ]
                }
              ],
              "travelTips": ["贴士1", "贴士2"],
              "packingList": ["携带物品1", "携带物品2"]
            }

            关键要求：
            - 每个POI的amapPoiId必须来自destinationContext中真实存在的数据
            - 每天3-5个停靠点
            - 时间逻辑合理
            - 根据用户偏好（budgetLevel, pace, companions）调整计划
            - 不要编造POI数据
            """.formatted(userPreferences, destinationContext, constraints);
    }
}
