package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

// Đánh dấu lớp này là một REST Controller, phục vụ các HTTP Request liên quan đến cấu hình hệ thống
@RestController
@RequestMapping("/api/v1/incident")
public class SystemConfigController {

    // Tiêm đối tượng Environment để truy cập các biến môi trường và properties của ứng dụng
    @Autowired
    private Environment env;

    // Endpoint hiển thị thông tin cấu hình hiện tại đang hoạt động
    @GetMapping("/config")
    public Map<String, String> getConfig() {
        Map<String, String> response = new HashMap<>();
        
        // Lấy danh sách các profile đang được kích hoạt
        String[] activeProfiles = env.getActiveProfiles();
        // Nếu có profile active thì lấy profile đầu tiên, nếu không thì lấy profile mặc định
        String profile = activeProfiles.length > 0 ? activeProfiles[0] : env.getDefaultProfiles()[0];
        response.put("active_profile", profile);
        
        // Dựa vào profile đang chạy để đọc tên model LLM tương ứng từ file cấu hình
        if ("cloud".equals(profile)) {
            response.put("llm_model", env.getProperty("spring.ai.openai.chat.options.model", "unknown"));
        } else {
            response.put("llm_model", env.getProperty("spring.ai.ollama.chat.options.model", "unknown"));
        }
        
        return response;
    }
}
