package cn.cloudtuku.controller;

import cn.cloudtuku.client.AmapClient;
import cn.cloudtuku.client.ImageSearchClient;
import cn.cloudtuku.client.QWeatherClient;
import cn.cloudtuku.common.result.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * Proxy controller for third-party APIs.
 * Hides API keys from the frontend.
 */
@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class ProxyController {

    private final AmapClient amapClient;
    private final QWeatherClient qWeatherClient;
    private final ImageSearchClient imageSearchClient;

    @GetMapping("/maps/poi/search")
    public R<?> searchPoi(@RequestParam String keywords,
                           @RequestParam(defaultValue = "全国") String city,
                           @RequestParam(defaultValue = "10") int limit) {
        return R.ok(amapClient.searchPoi(keywords, city, "风景名胜|博物馆|公园", limit));
    }

    @GetMapping("/maps/route")
    public R<?> calculateRoute(@RequestParam String origin,
                                @RequestParam String destination,
                                @RequestParam(defaultValue = "driving") String mode) {
        return R.ok(amapClient.calculateRoute(origin, destination, mode));
    }

    @GetMapping("/weather/forecast")
    public R<?> getWeatherForecast(@RequestParam String cityCode,
                                    @RequestParam(defaultValue = "7") int days) {
        return R.ok(qWeatherClient.get7DayForecast(cityCode));
    }

    @GetMapping("/images/search")
    public R<?> searchImages(@RequestParam String query,
                              @RequestParam(defaultValue = "5") int count,
                              @RequestParam(defaultValue = "landscape") String orientation) {
        return R.ok(imageSearchClient.search(query, count, orientation));
    }
}
