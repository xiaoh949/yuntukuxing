package cn.cloudtuku.config;

import cn.cloudtuku.ai.service.ItineraryAiService;
import cn.cloudtuku.ai.service.DeepSeekItineraryAiService;
import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Value("${langchain4j.open-ai.chat-model.base-url}")
    private String baseUrl;

    @Value("${langchain4j.open-ai.chat-model.api-key}")
    private String apiKey;

    @Value("${langchain4j.open-ai.chat-model.model-name}")
    private String modelName;

    @Value("${langchain4j.open-ai.chat-model.temperature}")
    private double temperature;

    @Value("${langchain4j.open-ai.chat-model.max-tokens}")
    private int maxTokens;

    @Bean
    public ItineraryAiService itineraryAiService(OkHttpClient okHttpClient) {
        return new DeepSeekItineraryAiService(
                okHttpClient, baseUrl, apiKey, modelName, temperature, maxTokens);
    }
}
