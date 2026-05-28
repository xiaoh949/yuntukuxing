package cn.cloudtuku.client;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class ImageSearchClient {

    private static final Logger log = LoggerFactory.getLogger(ImageSearchClient.class);

    private final OkHttpClient httpClient;

    @Value("${api.pexels.key}")
    private String pexelsKey;

    @Value("${api.pexels.base-url}")
    private String pexelsBaseUrl;

    private final Cache<String, List<String>> cache = Caffeine.newBuilder()
            .maximumSize(5_000)
            .expireAfterWrite(24, TimeUnit.HOURS)
            .build();

    public ImageSearchClient(OkHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public List<String> search(String query, int count, String orientation) {
        String cacheKey = "img:" + query + ":" + orientation + ":" + count;
        List<String> cached = cache.getIfPresent(cacheKey);
        if (cached != null) return cached;

        List<String> images = searchPexels(query, count, orientation);
        if (images.isEmpty()) {
            images = searchPixabay(query, count, orientation);
        }
        cache.put(cacheKey, images);
        return images;
    }

    private List<String> searchPexels(String query, int count, String orientation) {
        HttpUrl url = HttpUrl.parse(pexelsBaseUrl + "/search").newBuilder()
                .addQueryParameter("query", query)
                .addQueryParameter("per_page", String.valueOf(Math.min(count, 10)))
                .addQueryParameter("orientation", orientation)
                .addQueryParameter("locale", "zh-CN")
                .build();

        Request request = new Request.Builder()
                .url(url)
                .header("Authorization", pexelsKey)
                .get()
                .build();

        try (var response = httpClient.newCall(request).execute()) {
            if (response.code() == 429) {
                log.warn("Pexels rate limited, falling back to Pixabay");
                return List.of();
            }
            String body = response.body().string();
            JSONObject result = JSON.parseObject(body);
            JSONArray photos = result.getJSONArray("photos");
            if (photos == null) return List.of();

            List<String> urls = new ArrayList<>();
            for (int i = 0; i < photos.size(); i++) {
                JSONObject photo = photos.getJSONObject(i);
                JSONObject src = photo.getJSONObject("src");
                if (src != null) {
                    urls.add(src.getString("large") != null
                            ? src.getString("large")
                            : src.getString("medium"));
                }
            }
            return urls;
        } catch (Exception e) {
            log.error("Pexels search error", e);
            return List.of();
        }
    }

    private List<String> searchPixabay(String query, int count, String orientation) {
        HttpUrl url = HttpUrl.parse("https://pixabay.com/api/").newBuilder()
                .addQueryParameter("key", "")
                .addQueryParameter("q", query)
                .addQueryParameter("per_page", String.valueOf(Math.min(count, 10)))
                .addQueryParameter("orientation",
                        "horizontal".equals(orientation) ? "horizontal" : "vertical")
                .addQueryParameter("lang", "zh")
                .build();

        Request request = new Request.Builder().url(url).get().build();
        try (var response = httpClient.newCall(request).execute()) {
            String body = response.body().string();
            JSONObject result = JSON.parseObject(body);
            JSONArray hits = result.getJSONArray("hits");
            if (hits == null) return List.of();

            List<String> urls = new ArrayList<>();
            for (int i = 0; i < hits.size(); i++) {
                JSONObject hit = hits.getJSONObject(i);
                urls.add(hit.getString("largeImageURL"));
            }
            return urls;
        } catch (Exception e) {
            log.error("Pixabay search error", e);
            return List.of();
        }
    }
}
