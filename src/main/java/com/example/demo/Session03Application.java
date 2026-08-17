package com.example.demo;

import org.springframework.ai.autoconfigure.ollama.OllamaAutoConfiguration;
import org.springframework.ai.autoconfigure.openai.OpenAiAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Loại bỏ các cấu hình tự động (AutoConfiguration) mặc định của Spring AI cho Ollama và OpenAI.
// Điều này giúp chúng ta tự định nghĩa cấu hình linh hoạt thông qua AiModelConfiguration.
@SpringBootApplication(exclude = {OllamaAutoConfiguration.class, OpenAiAutoConfiguration.class})

public class Session03Application {
	public static void main(String[] args) {
		SpringApplication.run(Session03Application.class, args);
	}
}

