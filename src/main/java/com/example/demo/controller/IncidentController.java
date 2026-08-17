package com.example.demo.controller;

import com.example.demo.model.MessageRequest;
import com.example.demo.service.IncidentETLService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/incident")
public class IncidentController {

    @Autowired
    private IncidentETLService incidentETLService;

    @PostMapping("/etl")
    public ResponseEntity<?> processIncident(@RequestBody MessageRequest request) {
        try {
            // Sử dụng trường prompt của MessageRequest làm nội dung tin nhắn sự cố
            var report = incidentETLService.processReport(request.getPrompt());
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi xử lý: " + e.getMessage());
        }
    }
}
