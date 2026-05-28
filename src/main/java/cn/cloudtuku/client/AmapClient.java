package cn.cloudtuku.client;

import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class AmapClient {

    private static final Logger log = LoggerFactory.getLogger(AmapClient.class);

    private final OkHttpClient httpClient;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${api.amap.key}")
    private String apiKey;

    @Value("${api.amap.base-url}")
    private String baseUrl;

    private final Cache<String, JSONObject> localCache = Caffeine.newBuilder()
            .maximumSize(20_000)
            .expireAfterWrite(30, TimeUnit.MINUTES)
            .recordStats()
            .build();

    public AmapClient(OkHttpClient httpClient, RedisTemplate<String, Object> redisTemplate) {
        this.httpClient = httpClient;
        this.redisTemplate = redisTemplate;
    }

    @Retry(name = "amap-api")
    @CircuitBreaker(name = "amap-api")
    public List<JSONObject> searchPoi(String keywords, String city, String types, int limit) {
        String cacheKey = "amap:poi:" + DigestUtil.md5Hex(keywords + city + types + limit);
        JSONObject cached = localCache.getIfPresent(cacheKey);
        if (cached != null) return parsePoiList(cached);

        Object redisCached = redisTemplate.opsForValue().get(cacheKey);
        if (redisCached != null) {
            JSONObject result = JSON.parseObject(redisCached.toString());
            localCache.put(cacheKey, result);
            return parsePoiList(result);
        }

        HttpUrl url = HttpUrl.parse(baseUrl + "/place/text").newBuilder()
                .addQueryParameter("key", apiKey)
                .addQueryParameter("keywords", keywords)
                .addQueryParameter("city", city)
                .addQueryParameter("types", types)
                .addQueryParameter("offset", String.valueOf(limit))
                .addQueryParameter("page", "1")
                .addQueryParameter("extensions", "all")
                .addQueryParameter("output", "JSON")
                .build();

        Request request = new Request.Builder().url(url).get().build();
        try (var response = httpClient.newCall(request).execute()) {
            String body = response.body().string();
            JSONObject result = JSON.parseObject(body);
            if ("1".equals(result.getString("status"))) {
                localCache.put(cacheKey, result);
                redisTemplate.opsForValue().set(cacheKey, result, Duration.ofHours(24));
                return parsePoiList(result);
            }
            log.warn("Amap POI search failed: {}", body);
            return List.of();
        } catch (Exception e) {
            log.error("Amap POI search error", e);
            return List.of();
        }
    }

    public List<JSONObject> searchAttractions(String city, String keywords, int limit) {
        return searchPoi(keywords, city, "风景名胜|博物馆|公园|寺庙|纪念馆|游乐场", limit);
    }

    public List<JSONObject> searchRestaurants(String city, String keywords, int limit) {
        return searchPoi(keywords, city, "餐饮|中餐厅|小吃|特色菜", limit);
    }

    @Retry(name = "amap-api")
    @CircuitBreaker(name = "amap-api")
    public JSONObject calculateRoute(String origin, String destination, String mode) {
        String cacheKey = "amap:route:" + DigestUtil.md5Hex(origin + destination + mode);
        JSONObject cached = localCache.getIfPresent(cacheKey);
        if (cached != null) return cached;

        HttpUrl url = HttpUrl.parse(baseUrl + "/direction/" + mode).newBuilder()
                .addQueryParameter("key", apiKey)
                .addQueryParameter("origin", origin)
                .addQueryParameter("destination", destination)
                .addQueryParameter("output", "JSON")
                .addQueryParameter("extensions", "all")
                .build();

        Request request = new Request.Builder().url(url).get().build();
        try (var response = httpClient.newCall(request).execute()) {
            String body = response.body().string();
            JSONObject result = JSON.parseObject(body);
            if ("1".equals(result.getString("status"))) {
                localCache.put(cacheKey, result);
                return result;
            }
            log.warn("Amap route calculation failed: {}", body);
            return null;
        } catch (Exception e) {
            log.error("Amap route error", e);
            return null;
        }
    }

    public JSONObject getPoiDetail(String poiId) {
        String cacheKey = "amap:detail:" + poiId;
        JSONObject cached = localCache.getIfPresent(cacheKey);
        if (cached != null) return cached;

        HttpUrl url = HttpUrl.parse(baseUrl + "/place/detail").newBuilder()
                .addQueryParameter("key", apiKey)
                .addQueryParameter("id", poiId)
                .addQueryParameter("output", "JSON")
                .build();

        Request request = new Request.Builder().url(url).get().build();
        try (var response = httpClient.newCall(request).execute()) {
            String body = response.body().string();
            JSONObject result = JSON.parseObject(body);
            if ("1".equals(result.getString("status"))) {
                localCache.put(cacheKey, result);
                return result;
            }
            return null;
        } catch (Exception e) {
            log.error("Amap POI detail error", e);
            return null;
        }
    }

    public JSONObject getWeather(String cityCode) {
        String cacheKey = "amap:weather:" + cityCode;
        JSONObject cached = localCache.getIfPresent(cacheKey);
        if (cached != null) return cached;

        HttpUrl url = HttpUrl.parse(baseUrl + "/weather/weatherInfo").newBuilder()
                .addQueryParameter("key", apiKey)
                .addQueryParameter("city", cityCode)
                .addQueryParameter("extensions", "all")
                .addQueryParameter("output", "JSON")
                .build();

        Request request = new Request.Builder().url(url).get().build();
        try (var response = httpClient.newCall(request).execute()) {
            String body = response.body().string();
            JSONObject result = JSON.parseObject(body);
            localCache.put(cacheKey, result);
            return result;
        } catch (Exception e) {
            log.error("Amap weather error", e);
            return null;
        }
    }

    private List<JSONObject> parsePoiList(JSONObject response) {
        JSONArray pois = response.getJSONArray("pois");
        if (pois == null) return List.of();
        List<JSONObject> result = new ArrayList<>(pois.size());
        for (int i = 0; i < pois.size(); i++) {
            result.add(pois.getJSONObject(i));
        }
        return result;
    }
}
