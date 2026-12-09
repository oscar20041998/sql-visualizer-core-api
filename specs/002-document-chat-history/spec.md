# Feature Specification: Chat với tài liệu và lịch sử hội thoại

**Feature Branch**: Không yêu cầu branch riêng

**Created**: 2026-11-30

**Status**: Draft

**Input**: User description: "Tôi muốn build tính năng chat với documents_chunk và có save history chat. Hãy phân tích và triển khai tính năng này"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Hỏi đáp dựa trên tài liệu (Priority: P1)

Người dùng đã đăng nhập đặt câu hỏi và nhận câu trả lời dựa trên những đoạn tài liệu liên quan, kèm thông tin nguồn để kiểm tra.

**Why this priority**: Đây là giá trị cốt lõi của tính năng.

**Independent Test**: Đặt câu hỏi có đáp án trong tài liệu và kiểm tra nội dung câu trả lời cùng nguồn được cung cấp.

**Acceptance Scenarios**:

1. **Given** tài liệu có nội dung liên quan, **When** người dùng gửi câu hỏi hợp lệ, **Then** người dùng nhận câu trả lời dựa trên nội dung tìm được và thông tin xác định nguồn.
2. **Given** không tìm thấy đủ nội dung liên quan, **When** người dùng đặt câu hỏi, **Then** hệ thống thông báo không đủ thông tin thay vì khẳng định câu trả lời không có căn cứ.
3. **Given** dịch vụ tìm kiếm hoặc tạo câu trả lời không khả dụng, **When** người dùng gửi câu hỏi, **Then** người dùng được thông báo lỗi và không nhận kết quả giả là thành công.

---

### User Story 2 - Lưu và tiếp tục hội thoại (Priority: P1)

Người dùng lưu các lượt hỏi đáp, xem lại các hội thoại của mình và tiếp tục một hội thoại với ngữ cảnh trước đó.

**Why this priority**: Lịch sử bền vững và câu hỏi tiếp nối là phần thiết yếu của yêu cầu chat.

**Independent Test**: Tạo hội thoại, gửi nhiều lượt, quay lại sau khi kết nối lại và kiểm tra thứ tự, nội dung, nguồn và câu hỏi tiếp nối.

**Acceptance Scenarios**:

1. **Given** người dùng bắt đầu cuộc trò chuyện, **When** một lượt hỏi đáp hoàn tất, **Then** câu hỏi, câu trả lời, nguồn và thứ tự lượt được lưu vào hội thoại của người đó.
2. **Given** người dùng có hội thoại đã lưu, **When** người dùng xem danh sách và mở hội thoại, **Then** các lượt đã lưu xuất hiện đúng thứ tự, kể cả sau khi kết nối lại.
3. **Given** hội thoại có ngữ cảnh trước đó, **When** người dùng gửi câu hỏi tiếp nối, **Then** câu trả lời xét đến ngữ cảnh hội thoại và nội dung tài liệu liên quan.
4. **Given** lượt hỏi đáp không hoàn tất do lỗi, **When** người dùng xem lịch sử, **Then** lượt đó không xuất hiện như một lượt hỏi đáp hoàn tất.

---

### User Story 3 - Bảo vệ và quản lý lịch sử (Priority: P2)

Người dùng chỉ truy cập được hội thoại của mình và có thể xóa hội thoại không còn cần thiết.

**Why this priority**: Lịch sử có thể chứa thông tin riêng tư và cần có khả năng quản lý.

**Independent Test**: Tạo hội thoại bằng hai tài khoản, thử truy cập chéo và xóa một hội thoại của chính mình.

**Acceptance Scenarios**:

1. **Given** một hội thoại thuộc tài khoản khác, **When** người dùng thử xem, tiếp tục hoặc xóa hội thoại đó, **Then** yêu cầu bị từ chối mà không tiết lộ nội dung.
2. **Given** hội thoại của người dùng, **When** người dùng xóa hội thoại, **Then** hội thoại và các lượt của nó không còn xuất hiện hoặc truy cập được.
3. **Given** người chưa đăng nhập, **When** họ sử dụng tính năng, **Then** hệ thống yêu cầu xác thực và không tiết lộ lịch sử.

### Edge Cases

- Câu hỏi rỗng hoặc chỉ gồm khoảng trắng bị từ chối; không tạo lượt hội thoại.
- Hội thoại không tồn tại hoặc không thuộc người dùng không được tiết lộ.
- Tài liệu rỗng, không có đoạn phù hợp hoặc thông tin nguồn không đầy đủ được xử lý rõ ràng, không tự tạo nguồn.
- Lỗi lưu trữ, tìm tài liệu hoặc tạo câu trả lời được báo rõ; không báo thành công nếu không lưu được lượt hoàn tất.
- Hội thoại dài vẫn cho phép tiếp tục trong giới hạn ngữ cảnh thực tế; lịch sử đã lưu không bị mất do giới hạn đó.
- Các lượt đồng thời trong cùng hội thoại phải có thứ tự xác định và không làm sai lệch ngữ cảnh đã dùng.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Hệ thống MUST yêu cầu xác thực để tạo, tiếp tục, xem hoặc xóa hội thoại.
- **FR-002**: Hệ thống MUST chấp nhận câu hỏi không rỗng và từ chối đầu vào không hợp lệ trước khi tạo lượt.
- **FR-003**: Hệ thống MUST tìm các đoạn liên quan trong tập tài liệu hiện có để làm căn cứ cho từng câu trả lời.
- **FR-004**: Câu trả lời MUST dựa trên các đoạn được tìm thấy; nếu không đủ căn cứ, hệ thống MUST nói rõ không đủ thông tin.
- **FR-005**: Mỗi câu trả lời dựa trên tài liệu MUST cung cấp thông tin nhận diện các nguồn được sử dụng; không được tạo nguồn giả.
- **FR-006**: Người dùng MUST có thể bắt đầu hội thoại mới hoặc gửi câu hỏi tiếp theo trong hội thoại của mình; ngữ cảnh của các lượt trước MUST được xét đến khi trả lời.
- **FR-007**: Hệ thống MUST lưu bền vững câu hỏi, câu trả lời, nguồn, vai trò và thứ tự của từng lượt hỏi đáp hoàn tất, gắn với chủ sở hữu hội thoại.
- **FR-008**: Người dùng MUST có thể xem danh sách hội thoại của mình và đọc các lượt của một hội thoại theo thứ tự.
- **FR-009**: Người dùng MUST có thể xóa hội thoại của mình cùng các lượt liên quan.
- **FR-010**: Hệ thống MUST từ chối xem, tiếp tục hoặc xóa hội thoại không thuộc người dùng hiện tại, không tiết lộ nội dung.
- **FR-011**: Nếu tìm kiếm, tạo câu trả lời hoặc lưu trữ thất bại, hệ thống MUST thông báo lỗi và không trình bày lượt đó như đã hoàn tất thành công.
- **FR-012**: Khi giới hạn ngữ cảnh yêu cầu chỉ sử dụng một phần lịch sử, hệ thống MUST giữ lại toàn bộ lịch sử đã lưu để người dùng xem lại.
- **FR-013**: Hệ thống MUST đảm bảo các yêu cầu đồng thời đối với cùng hội thoại có thứ tự xác định và ngữ cảnh phù hợp với thứ tự đó.

### Key Entities *(include if feature involves data)*

- **Hội thoại**: Thuộc một người dùng, bao gồm định danh, thời điểm tạo/cập nhật và các lượt trao đổi theo thứ tự.
- **Tin nhắn**: Nội dung, vai trò người dùng hoặc trợ lý, thời điểm và vị trí trong hội thoại; câu trả lời gắn với nguồn đã sử dụng.
- **Đoạn tài liệu và nguồn**: Nội dung tham khảo cùng thông tin nhận diện tài liệu gốc; là nguồn dùng chung có sẵn cho tính năng.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Trong bộ kiểm thử tối thiểu 20 câu hỏi có đáp án rõ trong tài liệu, ít nhất 90% câu trả lời được người đánh giá xác nhận phù hợp với tài liệu và có nguồn kiểm chứng.
- **SC-002**: Trong 100% trường hợp kiểm thử không có đủ nội dung liên quan, hệ thống thông báo thiếu thông tin thay vì đưa ra câu trả lời khẳng định không có căn cứ.
- **SC-003**: 100% lượt hoàn tất trong kiểm thử lưu và mở lại được khôi phục đúng nội dung, nguồn và thứ tự sau khi kết nối lại.
- **SC-004**: 100% trường hợp kiểm thử truy cập, tiếp tục hoặc xóa chéo giữa hai tài khoản đều bị từ chối.
- **SC-005**: Ít nhất 90% người tham gia thử nghiệm hoàn thành việc đặt câu hỏi và mở lại hội thoại mà không cần hỗ trợ.

## Assumptions

- Phạm vi là dịch vụ backend; giao diện người dùng, tải lên hoặc chỉnh sửa tài liệu không thuộc tính năng này.
- Dùng tài khoản hiện có; mỗi hội thoại là riêng tư và được giữ cho đến khi chủ sở hữu xóa.
- Tập `document_chunks` hiện có là nguồn tài liệu dùng chung; thông tin nguồn khả dụng được trả lại, không yêu cầu dữ liệu bị thiếu.
- Việc tìm kiếm cần dịch vụ tạo biểu diễn câu hỏi tương thích với biểu diễn đã lưu trong tài liệu, cùng dịch vụ tạo câu trả lời được cấu hình và hoạt động.
- Dùng dịch vụ embedding BAAI/bge-small-en-v1.5 tương thích giao diện OpenAI để sử dụng lại vector tài liệu hiện có (quyết định của người dùng).
- Các lượt thất bại không được xem là lượt hoàn tất; người dùng có thể gửi lại câu hỏi.
- Không bao gồm phát trực tiếp câu trả lời, chia sẻ hội thoại, sửa tin nhắn hoặc tìm kiếm lịch sử trong phiên bản đầu.
