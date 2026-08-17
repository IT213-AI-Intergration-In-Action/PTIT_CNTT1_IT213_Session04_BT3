package com.example.demo.service;

import com.example.demo.model.IncidentExtraction;
import com.example.demo.model.IncidentReport;
import com.example.demo.repository.IncidentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class IncidentETLService {

    private static final Logger logger = LoggerFactory.getLogger(IncidentETLService.class);

    @Autowired
    private ChatModel chatModel;

    @Autowired
    private IncidentRepository repository;

    @Transactional(rollbackFor = Exception.class)
    public IncidentReport processReport(String rawMessage) {
        logger.info("Bắt đầu xử lý tin nhắn sự cố: {}", rawMessage);

        try {
            BeanOutputConverter<IncidentExtraction> converter = new BeanOutputConverter<>(IncidentExtraction.class);
            String formatInstructions = converter.getFormat();
            Prompt prompt = new Prompt("Phân tích tin nhắn sự cố sau: " + rawMessage + "\n" + formatInstructions);

            String response = chatModel.call(prompt).getResult().getOutput().getContent();
            logger.debug("Phản hồi thô từ AI: {}", response);

            // 1. Xử lý làm sạch chuỗi phản hồi từ AI (loại bỏ markdown block)
            String cleanedResponse = cleanMarkdown(response);
            logger.debug("Phản hồi sau khi làm sạch: {}", cleanedResponse);

            IncidentExtraction dto = converter.convert(cleanedResponse);
            logger.info("AI parse thành công DTO: {}", dto);

            // 2. Thực hiện kiểm chứng dữ liệu phòng thủ (Defensive Validation)
            validateExtraction(dto);

            // 3. Ánh xạ sang Entity
            IncidentReport entity = new IncidentReport();
            entity.setOrderCode(dto.orderCode());
            entity.setLicensePlate(dto.licensePlate());
            entity.setIncidentType(dto.incidentType());
            entity.setUrgency(dto.urgency());

            // 4. Lưu vào CSDL
            IncidentReport savedEntity = repository.save(entity);
            logger.info("Đã lưu thành công sự cố với mã đơn hàng: {}", savedEntity.getOrderCode());

            return savedEntity;

        } catch (Exception e) {
            // Log lỗi đầy đủ kèm context
            logger.error("Lỗi khi xử lý tin nhắn sự cố: '{}'. Nguyên nhân: {}", rawMessage, e.getMessage(), e);
            throw new RuntimeException("Lỗi xử lý ETL sự cố", e);
        }
    }

    /**
     * Loại bỏ markdown block (VD: ```json ... ```) để lấy chuỗi JSON thuần túy
     */
    private String cleanMarkdown(String response) {
        if (response == null) {
            return null;
        }
        String cleaned = response.trim();
        if (cleaned.startsWith("```")) {
            // Xóa dòng đầu tiên chứa ``` (có thể kèm theo 'json')
            cleaned = cleaned.replaceFirst("^```[a-zA-Z]*\\n*", "");
            // Xóa ``` ở cuối chuỗi
            cleaned = cleaned.replaceFirst("\\n*```$", "");
        }
        return cleaned.trim();
    }

    /**
     * Defensive Validation - Kiểm chứng dữ liệu thủ công trước khi mapping
     */
    private void validateExtraction(IncidentExtraction dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Dữ liệu trích xuất từ AI không được null");
        }

        if (dto.orderCode() == null || dto.orderCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Mã đơn hàng (orderCode) không được trống");
        }

        if (dto.licensePlate() == null || !dto.licensePlate().matches("^[0-9]{2}[A-Z]-[0-9]{4,5}$")) {
            throw new IllegalArgumentException("Biển số xe (licensePlate) không đúng định dạng. VD hợp lệ: 29A-12345");
        }

        if (dto.urgency() == null || dto.urgency().trim().isEmpty()) {
            throw new IllegalArgumentException("Mức độ khẩn cấp (urgency) không được trống");
        }

        List<String> validUrgencies = Arrays.asList("LOW", "MEDIUM", "HIGH", "CRITICAL");
        if (!validUrgencies.contains(dto.urgency().toUpperCase())) {
            throw new IllegalArgumentException("Mức độ khẩn cấp (urgency) không hợp lệ. Cần thuộc: " + validUrgencies);
        }
    }
}
