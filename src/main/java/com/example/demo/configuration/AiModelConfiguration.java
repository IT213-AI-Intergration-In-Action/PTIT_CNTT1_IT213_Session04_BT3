package com.example.demo.configuration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

// Lớp cấu hình chính cho các model AI, tự động tải cấu hình dựa trên profile được kích hoạt
@Configuration
public class AiModelConfiguration {

    private static final Logger log = LoggerFactory.getLogger(AiModelConfiguration.class);

    // Cấu hình riêng khi chạy với profile 'local'
    @Configuration
    @Profile("local")
    public static class LocalChatModelConfiguration {

        // Đọc URL của Ollama từ application-local.properties
        @Value("${spring.ai.ollama.base-url:}")
        private String baseUrl;

        // Đọc tên model của Ollama
        @Value("${spring.ai.ollama.chat.options.model:}")
        private String modelName;

        // Đọc thông số nhiệt độ (độ sáng tạo), mặc định là 0.2 nếu không tìm thấy
        @Value("${spring.ai.ollama.chat.options.temperature:0.2}")
        private Double defaultTemperature;

        // Khởi tạo Bean OllamaChatModel. Ưu tiên sử dụng Bean này (@Primary) nếu profile 'local' kích hoạt
        @Bean(name = {"chatModel", "customOllamaChatModel"})
        @Primary
        public ChatModel customOllamaChatModel() {
            log.info("Initializing Local Profile using Ollama ChatModel at [{}] with model [{}]", baseUrl, modelName);
            
            OllamaApi ollamaApi = new OllamaApi(baseUrl);
            
            // Thiết lập các tùy chọn cơ bản cho Ollama
            OllamaOptions defaultOptions = OllamaOptions.create()
                    .withModel(modelName)
                    .withTemperature(defaultTemperature != null ? defaultTemperature.floatValue() : 0.2f);

            return new OllamaChatModel(ollamaApi, defaultOptions);
        }
    }

    // Cấu hình riêng khi chạy với profile 'cloud'
    @Configuration
    @Profile("cloud")
    public static class CloudChatModelConfiguration {

        // Đọc URL của OpenAi (hoặc OpenRouter) từ application-cloud.properties
        @Value("${spring.ai.openai.base-url:}")
        private String baseUrl;

        // Đọc khóa API
        @Value("${spring.ai.openai.api-key:}")
        private String apiKey;

        // Đọc tên model của OpenAI/OpenRouter
        @Value("${spring.ai.openai.chat.options.model:}")
        private String modelName;

        // Đọc thông số nhiệt độ, mặc định là 0.5
        @Value("${spring.ai.openai.chat.options.temperature:0.5}")
        private Double defaultTemperature;

        // Khởi tạo Bean OpenAiChatModel. Ưu tiên sử dụng Bean này (@Primary) nếu profile 'cloud' kích hoạt
        @Bean(name = {"chatModel", "customOpenAiChatModel"})
        @Primary
        public ChatModel customOpenAiChatModel() {
            log.info("Initializing Cloud Profile using OpenAi/OpenRouter ChatModel at [{}] with model [{}]", baseUrl, modelName);
            
            OpenAiApi openAiApi = new OpenAiApi(baseUrl, apiKey);
            
            // Thiết lập các tùy chọn cơ bản cho OpenAI
            OpenAiChatOptions defaultOptions = OpenAiChatOptions.builder()
                    .withModel(modelName)
                    .withTemperature(defaultTemperature != null ? defaultTemperature.floatValue() : 0.5f)
                    .build();

            return new OpenAiChatModel(openAiApi, defaultOptions);
        }
    }

    // Tạo builder chung cho ChatClient, sẽ tự động liên kết với ChatModel tương ứng của cấu hình đang chạy
    @Bean
    public ChatClient.Builder chatClientBuilder(ChatModel chatModel) {
        log.info("Building unified ChatClient.Builder with ChatModel implementation: {}", chatModel.getClass().getSimpleName());
        return ChatClient.builder(chatModel);
    }
}
