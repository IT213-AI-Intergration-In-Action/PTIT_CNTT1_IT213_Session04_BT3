# Phân tích: Tại sao phải sử dụng Defensive Validation với Spring AI?

Trong bài toán ETL bóc tách dữ liệu sử dụng LLM, mặc dù Spring AI cung cấp công cụ `BeanOutputConverter` để truyền *JSON Schema* và *Format Instructions* vào prompt nhằm điều hướng AI trả về định dạng mong muốn, việc thực hiện **Defensive Validation (Kiểm chứng phòng thủ)** vẫn là một bước **bắt buộc**. Dưới đây là các lý do cốt lõi:

## 1. LLM có tính xác suất (Probabilistic), không phải tất định (Deterministic)
Khác với các API truyền thống luôn trả về chính xác cấu trúc dữ liệu đã được định nghĩa, Mô hình Ngôn ngữ Lớn (LLM) hoạt động dựa trên xác suất dự đoán token tiếp theo.
- AI **có thể hiểu** yêu cầu định dạng JSON nhưng đôi khi vẫn sinh ra chuỗi JSON sai cú pháp, thiếu dấu ngoặc hoặc chèn thêm các ký tự lạ.
- AI có thể **tự suy diễn/ảo giác (hallucination)** và sinh ra các giá trị không có thật (ví dụ: bịa ra một `orderCode` không tồn tại nếu không tìm thấy trong đoạn text).
- Do đó, dù có schema ràng buộc, kết quả trả về của LLM không bao giờ có thể được tin tưởng tuyệt đối 100%.

## 2. Format Instructions chỉ mang tính chất "gợi ý" 
Format Instructions của Spring AI chỉ đính kèm thêm một câu lệnh dạng: *"Please return the result in the following JSON format..."*.
- Nó không tạo ra sự ràng buộc cứng (hard constraint) trong quá trình suy luận của hầu hết các LLM (trừ các API hỗ trợ ép kiểu Strict JSON đặc thù).
- LLM hoàn toàn có thể bọc kết quả JSON trong thẻ Markdown code block (\`\`\`json ... \`\`\`), thêm các câu dẫn giải dư thừa như *"Dưới đây là kết quả trích xuất của bạn:"*, làm phá vỡ quá trình parse JSON tự động của Jackson.

## 3. Bảo vệ tính toàn vẹn của Cơ sở dữ liệu (Database Integrity)
Database thường có các ràng buộc nghiêm ngặt (`NOT NULL`, định dạng, Khóa ngoại).
- Nếu AI không bóc tách được `licensePlate` trong tin nhắn và tự quyết định trả về `null` hoặc chuỗi rỗng `""`, entity sẽ được ánh xạ với giá trị lỗi này.
- Khi đẩy thẳng dữ liệu bị khuyết này qua Repository để lưu xuống CSDL, Hibernate/JPA sẽ ném ra ngoại lệ `DataIntegrityViolationException`, làm crash tiến trình. 
- Validation phòng thủ giúp kiểm soát và "chặn" dữ liệu rác ngay tại tầng Service, trước khi hệ thống thực hiện thao tác I/O với Database.

## 4. Ngăn ngừa lỗi dữ liệu nghiệp vụ (Business Logic Errors)
Dữ liệu AI trích xuất có thể đúng định dạng kiểu dữ liệu (đều là String), nhưng lại **sai về quy tắc nghiệp vụ**.
- Biển số xe bị nhận diện sai định dạng (VD: OCR qua LLM nhận diện `29A-l23.45` với ký tự chữ `l` thay vì số `1`).
- Trường `urgency` AI tự do dịch ngữ nghĩa và trả về *"Rất khẩn cấp"*, *"Không rõ"* thay vì map đúng vào các giá trị Enum quy định (`LOW`, `MEDIUM`, `HIGH`, `CRITICAL`).
- Việc validate thủ công thông qua biểu thức chính quy (Regex) và Enum Matching giúp chuẩn hóa luồng dữ liệu, đảm bảo an toàn cho các tác vụ downstream phía sau.

## Tóm lại
Việc kết hợp giữa **Format Instructions** và **Defensive Validation** tạo ra một cơ chế phòng thủ 2 lớp cho ứng dụng AI:
1. **Format Instructions**: Là lớp "hướng dẫn", tối ưu hóa và tăng tỷ lệ LLM trả về đúng ý đồ.
2. **Defensive Validation**: Là "chốt chặn an ninh" cuối cùng, đảm bảo tính đúng đắn tuyệt đối của dữ liệu trước khi hệ thống ứng dụng lưu trữ hoặc sử dụng.
