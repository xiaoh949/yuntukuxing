package cn.cloudtuku.model.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Assembled context fed to the LLM for itinerary generation.
 * Contains all real-world data needed: POIs, weather, images, ticket info.
 */
@Data
@Builder
public class DestinationContext {

    private String destination;
    private String cityCode;
    private List<PoiInfo> attractions;
    private List<PoiInfo> restaurants;
    private List<WeatherDay> weatherForecast;
    private Map<String, List<String>> poiImages;    // amapPoiId -> image URLs
    private Map<String, String> ticketUrls;          // amapPoiId -> ticket URL
    private String seasonalTips;

    @Data
    @Builder
    public static class PoiInfo {
        private String amapPoiId;
        private String name;
        private String category;
        private String level;
        private String address;
        private double latitude;
        private double longitude;
        private String phone;
        private String website;
        private String openingHours;
        private int suggestedDuration;
        private String description;
        private List<String> highlights;
        private double rating;
        private String tips;
    }

    @Data
    @Builder
    public static class WeatherDay {
        private String date;
        private String condition;          // Sunny, Cloudy, Rain, Snow
        private int tempHigh;
        private int tempLow;
        private int humidity;
        private String windDirection;
        private int windScale;
        private String aqi;               // Air quality
        private String suggestion;        // "适合户外活动" / "建议室内游览"
    }

    public Set<String> getAllPoiIds() {
        Set<String> ids = new java.util.HashSet<>();
        if (attractions != null) attractions.forEach(a -> ids.add(a.getAmapPoiId()));
        if (restaurants != null) restaurants.forEach(r -> ids.add(r.getAmapPoiId()));
        return ids;
    }
}
