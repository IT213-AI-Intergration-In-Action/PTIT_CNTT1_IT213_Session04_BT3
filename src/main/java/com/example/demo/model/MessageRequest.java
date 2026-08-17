package com.example.demo.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Sử dụng Lombok để tự động sinh getter, setter, constructor
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageRequest {
    // Ràng buộc giá trị prompt không được để trống hoặc chỉ chứa khoảng trắng
    @NotBlank(message = "Prompt cannot be blank")
    private String prompt;
}
