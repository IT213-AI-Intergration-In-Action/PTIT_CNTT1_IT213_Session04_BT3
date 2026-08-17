package com.example.demo.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

// Đánh dấu lớp này là một Service Component trong Spring, xử lý logic gọi AI Model
@Service
public class AiModelService {

    private final ChatClient chatClient;

    // Tiêm (inject) ChatClient.Builder đã được cấu hình từ AiModelConfiguration
    public AiModelService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    // Hàm gọi AI Model theo cơ chế đồng bộ (chờ kết quả trả về đầy đủ rồi mới hiển thị)
    public ChatResponse callModel(String prompt) {
        return chatClient.prompt()
                .user(prompt)
                .call()
                .chatResponse();
    }

    // Hàm gọi AI Model theo cơ chế luồng (stream), dữ liệu trả về theo từng phần (chunk) liên tục
    public Flux<String> stream(String prompt) {
        return chatClient.prompt()
                .user(prompt)
                .stream()
                .content();
    }
}