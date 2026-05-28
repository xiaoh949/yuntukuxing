package cn.cloudtuku.ai.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Core data contract between LLM and application.
 * Plain class (not Record) for reliable JSON deserialization with fastjson2.
 */
public class TravelItinerary {

    private String title;
    private String summary;
    private BudgetEstimate budgetEstimate;
    private List<ItineraryDay> days;
    private List<String> travelTips;
    private List<String> packingList;

    // Getters and setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public BudgetEstimate getBudgetEstimate() { return budgetEstimate; }
    public void setBudgetEstimate(BudgetEstimate budgetEstimate) { this.budgetEstimate = budgetEstimate; }
    public List<ItineraryDay> getDays() { return days; }
    public void setDays(List<ItineraryDay> days) { this.days = days; }
    public List<String> getTravelTips() { return travelTips; }
    public void setTravelTips(List<String> travelTips) { this.travelTips = travelTips; }
    public List<String> getPackingList() { return packingList; }
    public void setPackingList(List<String> packingList) { this.packingList = packingList; }

    // Nested classes
    public static class BudgetEstimate {
        private BigDecimal totalMin;
        private BigDecimal totalMax;
        private BudgetBreakdown breakdown;

        public BigDecimal getTotalMin() { return totalMin; }
        public void setTotalMin(BigDecimal totalMin) { this.totalMin = totalMin; }
        public BigDecimal getTotalMax() { return totalMax; }
        public void setTotalMax(BigDecimal totalMax) { this.totalMax = totalMax; }
        public BudgetBreakdown getBreakdown() { return breakdown; }
        public void setBreakdown(BudgetBreakdown breakdown) { this.breakdown = breakdown; }
    }

    public static class BudgetBreakdown {
        private BigDecimal transportation;
        private BigDecimal accommodation;
        private BigDecimal tickets;
        private BigDecimal food;
        private BigDecimal other;

        public BigDecimal getTransportation() { return transportation; }
        public void setTransportation(BigDecimal transportation) { this.transportation = transportation; }
        public BigDecimal getAccommodation() { return accommodation; }
        public void setAccommodation(BigDecimal accommodation) { this.accommodation = accommodation; }
        public BigDecimal getTickets() { return tickets; }
        public void setTickets(BigDecimal tickets) { this.tickets = tickets; }
        public BigDecimal getFood() { return food; }
        public void setFood(BigDecimal food) { this.food = food; }
        public BigDecimal getOther() { return other; }
        public void setOther(BigDecimal other) { this.other = other; }
    }

    public static class ItineraryDay {
        private int dayNumber;
        private String theme;
        private List<Stop> stops;
        private List<Meal> meals;

        public int getDayNumber() { return dayNumber; }
        public void setDayNumber(int dayNumber) { this.dayNumber = dayNumber; }
        public String getTheme() { return theme; }
        public void setTheme(String theme) { this.theme = theme; }
        public List<Stop> getStops() { return stops; }
        public void setStops(List<Stop> stops) { this.stops = stops; }
        public List<Meal> getMeals() { return meals; }
        public void setMeals(List<Meal> meals) { this.meals = meals; }
    }

    public static class Stop {
        private String amapPoiId;
        private String name;
        private String description;
        private int suggestedDuration;
        private String startTime;
        private String transportFromPrevious;
        private double routeDistanceKm;
        private int routeDurationMin;
        private String ticketUrl;
        private List<String> imageUrls;
        private Double latitude;
        private Double longitude;

        public String getAmapPoiId() { return amapPoiId; }
        public void setAmapPoiId(String amapPoiId) { this.amapPoiId = amapPoiId; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public int getSuggestedDuration() { return suggestedDuration; }
        public void setSuggestedDuration(int suggestedDuration) { this.suggestedDuration = suggestedDuration; }
        public String getStartTime() { return startTime; }
        public void setStartTime(String startTime) { this.startTime = startTime; }
        public String getTransportFromPrevious() { return transportFromPrevious; }
        public void setTransportFromPrevious(String transportFromPrevious) { this.transportFromPrevious = transportFromPrevious; }
        public double getRouteDistanceKm() { return routeDistanceKm; }
        public void setRouteDistanceKm(double routeDistanceKm) { this.routeDistanceKm = routeDistanceKm; }
        public int getRouteDurationMin() { return routeDurationMin; }
        public void setRouteDurationMin(int routeDurationMin) { this.routeDurationMin = routeDurationMin; }
        public String getTicketUrl() { return ticketUrl; }
        public void setTicketUrl(String ticketUrl) { this.ticketUrl = ticketUrl; }
        public List<String> getImageUrls() { return imageUrls; }
        public void setImageUrls(List<String> imageUrls) { this.imageUrls = imageUrls; }
        public Double getLatitude() { return latitude; }
        public void setLatitude(Double latitude) { this.latitude = latitude; }
        public Double getLongitude() { return longitude; }
        public void setLongitude(Double longitude) { this.longitude = longitude; }
    }

    public static class Meal {
        private String type;
        private String restaurantName;
        private String amapPoiId;
        private List<String> suggestedDishes;
        private BigDecimal estimatedCostPerPerson;

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getRestaurantName() { return restaurantName; }
        public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }
        public String getAmapPoiId() { return amapPoiId; }
        public void setAmapPoiId(String amapPoiId) { this.amapPoiId = amapPoiId; }
        public List<String> getSuggestedDishes() { return suggestedDishes; }
        public void setSuggestedDishes(List<String> suggestedDishes) { this.suggestedDishes = suggestedDishes; }
        public BigDecimal getEstimatedCostPerPerson() { return estimatedCostPerPerson; }
        public void setEstimatedCostPerPerson(BigDecimal estimatedCostPerPerson) { this.estimatedCostPerPerson = estimatedCostPerPerson; }
    }
}
