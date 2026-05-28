package cn.cloudtuku.client;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class QWeatherClient {

    private static final Logger log = LoggerFactory.getLogger(QWeatherClient.class);

    private final OkHttpClient httpClient;

    @Value("${api.qweather.key}")
    private String apiKey;

    @Value("${api.qweather.base-url}")
    private String baseUrl;

    private final Cache<String, JSONObject> cache = Caffeine.newBuilder()
            .maximumSize(5_000)
            .expireAfterWrite(1, TimeUnit.HOURS)
            .build();

    public QWeatherClient(OkHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public JSONObject get7DayForecast(String locationId) {
        String cacheKey = "qweather:7d:" + locationId;
        JSONObject cached = cache.getIfPresent(cacheKey);
        if (cached != null) return cached;

        HttpUrl url = HttpUrl.parse(baseUrl + "/weather/7d").newBuilder()
                .addQueryParameter("location", locationId)
                .addQueryParameter("key", apiKey)
                .build();

        Request request = new Request.Builder().url(url).get().build();
        try (var response = httpClient.newCall(request).execute()) {
            String body = response.body().string();
            JSONObject result = JSON.parseObject(body);
            if ("200".equals(result.getString("code"))) {
                cache.put(cacheKey, result);
                return result;
            }
            log.warn("QWeather forecast failed: {}", body);
            return null;
        } catch (Exception e) {
            log.error("QWeather forecast error", e);
            return null;
        }
    }

    public JSONObject getCurrentWeather(String locationId) {
        String cacheKey = "qweather:now:" + locationId;
        JSONObject cached = cache.getIfPresent(cacheKey);
        if (cached != null) return cached;

        HttpUrl url = HttpUrl.parse(baseUrl + "/weather/now").newBuilder()
                .addQueryParameter("location", locationId)
                .addQueryParameter("key", apiKey)
                .build();

        Request request = new Request.Builder().url(url).get().build();
        try (var response = httpClient.newCall(request).execute()) {
            String body = response.body().string();
            JSONObject result = JSON.parseObject(body);
            if ("200".equals(result.getString("code"))) {
                cache.put(cacheKey, result);
                return result;
            }
            return null;
        } catch (Exception e) {
            log.error("QWeather current weather error", e);
            return null;
        }
    }

    public JSONObject getAirQuality(String locationId) {
        HttpUrl url = HttpUrl.parse(baseUrl + "/air/now").newBuilder()
                .addQueryParameter("location", locationId)
                .addQueryParameter("key", apiKey)
                .build();

        Request request = new Request.Builder().url(url).get().build();
        try (var response = httpClient.newCall(request).execute()) {
            String body = response.body().string();
            return JSON.parseObject(body);
        } catch (Exception e) {
            log.error("QWeather AQI error", e);
            return null;
        }
    }
}
