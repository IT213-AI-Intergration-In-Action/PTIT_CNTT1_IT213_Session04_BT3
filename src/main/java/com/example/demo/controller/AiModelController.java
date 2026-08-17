package com.example.demo.controller;

import com.example.demo.model.MessageRequest;
import com.example.demo.service.AiModelService;
import jakarta.validation.Valid;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;
import java.util.Optional;

// Đánh dấu lớp này là REST Controller để xử lý các yêu cầu liên quan đến AI Chat
@RestController
@RequestMapping("/api/v1/ai")
public class AiModelController {

    private final AiModelService aiModelService;
    private final ChatModel chatModel;

    // Tiêm các dependency (service và model) vào controller thông qua constructor
    public AiModelController(AiModelService aiModelService, ChatModel chatModel) {
        this.aiModelService = aiModelService;
        this.chatModel = chatModel;
    }

    // Endpoint dùng để gửi câu hỏi và nhận câu trả lời đồng bộ (chờ kết quả hoàn chỉnh)
    @PostMapping("/chat")
    public Map<String, Object> chat(@Valid @RequestBody MessageRequest request) {
        // Gọi tới service để thực thi gửi tin nhắn
        ChatResponse res = aiModelService.callModel(request.getPrompt());
        
        // Lấy thông tin về số lượng token đã sử dụng (nếu có)
        Usage u = res.getMetadata().getUsage();
        
        // Trích xuất nội dung câu trả lời từ đối tượng ChatResponse
        String answer = res.getResult() != null && res.getResult().getOutput() != null
                ? res.getResult().getOutput().getContent()
                : "";
                
        // Trích xuất số token của prompt và số token được sinh ra
        Object promptTokens = u != null ? u.getPromptTokens() : 0;
        Object generationTokens = u != null ? u.getGenerationTokens() : 0;

        // Trả về JSON chứa câu trả lời và số liệu token
        return Map.of(
            "answer", answer,
            "prompt_tokens", promptTokens != null ? promptTokens : 0,
            "generation_tokens", generationTokens != null ? generationTokens : 0
        );
    }

    // Endpoint dùng để gửi câu hỏi và nhận câu trả lời dưới dạng luồng sự kiện (Server-Sent Events)
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamAIResponse(
            @RequestParam("prompt") String prompt,
            // Tham số độ sáng tạo, cho phép người dùng tùy chỉnh tạm thời (mặc định 0.3)
            @RequestParam(value = "temp", defaultValue = "0.3") Double temp) {
        
        ChatOptions options;
        
        // Kiểm tra xem ứng dụng đang sử dụng Model loại nào (OpenAI hay Ollama) 
        // để cấu hình options phù hợp vì mỗi bên dùng class options khác nhau
        if (chatModel instanceof org.springframework.ai.openai.OpenAiChatModel) {
            options = OpenAiChatOptions.builder()
                    .withTemperature(temp.floatValue())
                    .withMaxTokens(500)
                    .build();
        } else if (chatModel instanceof org.springframework.ai.ollama.OllamaChatModel) {
            options = OllamaOptions.create()
                    .withTemperature(temp.floatValue())
                    .withNumPredict(500); // Tương đương với max tokens của Ollama
        } else {
            options = null;
        }

        // Tạo đối tượng Prompt chứa nội dung và tùy chọn
        Prompt p = new Prompt(prompt, options);
        
        // Gọi phương thức stream và ánh xạ (map) từng mảnh kết quả trả về thành nội dung chuỗi (String)
        return chatModel.stream(p)
                .map(r -> Optional.ofNullable(r.getResult())
                        .map(x -> x.getOutput().getContent())
                        .orElse(""));
    }
}
