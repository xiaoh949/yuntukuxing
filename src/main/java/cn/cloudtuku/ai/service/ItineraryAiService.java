package cn.cloudtuku.ai.service;

import cn.cloudtuku.ai.model.TravelItinerary;

/**
 * Core AI service interface.
 * Implementations call LLM APIs to generate structured travel itineraries.
 */
public interface ItineraryAiService {

    /**
     * Generate a structured travel itinerary.
     *
     * @param userPreferences   JSON string of user's travel preferences
     * @param destinationContext JSON string of destination data (POIs, weather, images)
     * @param constraints       JSON string of generation constraints
     * @return structured TravelItinerary
     */
    TravelItinerary generateItinerary(String userPreferences,
                                       String destinationContext,
                                       String constraints);
}
