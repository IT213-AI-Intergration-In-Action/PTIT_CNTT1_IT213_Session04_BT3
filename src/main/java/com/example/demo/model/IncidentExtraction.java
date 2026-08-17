package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record IncidentExtraction(
    @JsonProperty(required = true) 
    @JsonPropertyDescription("Mã đơn hàng liên quan đến chuyến đi")
    String orderCode,

    @JsonProperty(required = true)
    @JsonPropertyDescription("Biển số xe của tài xế đang gặp sự cố")
    String licensePlate,

    @JsonPropertyDescription("Loại sự cố đang gặp phải (ví dụ: Hỏng lốp, Ngập nước, Tai nạn)")
    String incidentType,

    @JsonProperty(required = true)
    @JsonPropertyDescription("Mức độ ưu tiên/khẩn cấp. Cần thuộc 1 trong các giá trị: LOW, MEDIUM, HIGH, CRITICAL")
    String urgency
) {}
