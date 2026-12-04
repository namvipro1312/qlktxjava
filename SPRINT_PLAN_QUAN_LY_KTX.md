# KẾ HOẠCH SPRINT & PRODUCT BACKLOG - HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ SINH VIÊN
## (Thực tế nghiệp vụ KTX Đại học/Cao đẳng tại Việt Nam)

---

## I. ĐẶC TẢ USER STORY CHUẨN NGHIỆP VỤ THỰC TẾ

> Các User Story được xây dựng dựa trên khảo sát thực tế quy trình vận hành tại các Ban Quản lý Ký túc xá (KTX) sinh viên Việt Nam: giải quyết triệt để các bài toán **bàn giao tài sản khi nhận phòng**, **chia tiền điện nước theo đầu người trong phòng**, **khai báo tạm vắng/điểm danh giờ giới nghiêm**, **quyết toán hoàn cọc khi trả phòng**, và **xuất báo cáo tạm trú cho Công an địa phương**.

---

### Nhóm Tác nhân 1: Sinh viên Nội trú (Student)

#### US-01: Đăng ký xét tuyển KTX & Nộp hồ sơ minh chứng ưu tiên
- **User Story:** Là một **sinh viên** (tân sinh viên hoặc sinh viên đang học), tôi muốn xem danh sách các loại phòng KTX còn chỗ trống (phòng 4/6/8 người, có điều hòa/tiêu chuẩn, phòng nam/nữ) và nộp đơn đăng ký kèm ảnh chụp CCCD, sổ hộ nghèo/chứng nhận ưu tiên, để được xét duyệt chỗ ở công bằng, minh bạch mà không cần chen lấn nộp hồ sơ giấy tại trường.
- **Acceptance Criteria (Tiêu chí chấp nhận):**
  - Xem được danh sách loại phòng, đơn giá/học kỳ, tiện nghi, số giường còn trống thời gian thực theo đúng giới tính của mình.
  - Form đăng ký cho phép chọn tối đa 2 nguyện vọng loại phòng, đính kèm file ảnh/PDF minh chứng (CCCD 2 mặt, giấy tờ chính sách).
  - Sau khi nộp thành công, sinh viên nhận mã hồ sơ và trạng thái chuyển sang `Chờ xét duyệt`.

---

#### US-02: Theo dõi tiến độ hồ sơ & Tra cứu kết quả phân phòng
- **User Story:** Là một **sinh viên**, tôi muốn theo dõi tiến độ xét duyệt hồ sơ trực tuyến theo từng bước (Chờ duyệt $\rightarrow$ Đạt điểm chuẩn $\rightarrow$ Đã xếp giường $\rightarrow$ Hoàn tất thủ tục), để chủ động chuẩn bị đồ đạc và tài chính nhập KTX.
- **Acceptance Criteria:**
  - Giao diện hiển thị timeline tiến trình xét duyệt rõ ràng.
  - Khi được duyệt trúng tuyển, sinh viên xem được thông tin phòng được phân bổ: Tòa nhà, Tầng, Số phòng, Vị trí giường (tầng trên/tầng dưới).
  - Nhận thông báo tự động (email + in-app) kèm thời hạn đến làm thủ tục nhận phòng.

---

#### US-03: Làm thủ tục Nhận phòng (Check-in) & Bàn giao tài sản online
- **User Story:** Là một **sinh viên đã trúng tuyển**, khi đến nhận phòng, tôi muốn kiểm tra danh mục tài sản trong phòng (giường, tủ, quạt, công tơ điện nước lúc nhận, chìa khóa) trực tiếp trên điện thoại và xác nhận ký biên bản bàn giao điện tử, để làm căn cứ bảo vệ quyền lợi và tiền cọc sau này.
- **Acceptance Criteria:**
  - Sinh viên xem danh sách kiểm kê tài sản phòng (Check-in Checklist) gồm: Giường cá nhân, Tủ đồ, Bàn ghế học, Quạt, Bóng đèn, Điều hòa (nếu có), Chỉ số điện/nước đầu kỳ.
  - Cho phép chụp ảnh hiện trạng tài sản đính kèm nếu phát hiện đồ vật có vết xước/hỏng từ trước.
  - Ký xác nhận điện tử (bằng checkbox cam kết hoặc vẽ chữ ký số) để kích hoạt trạng thái `Đang lưu trú chính thức`.

---

#### US-04: Xem danh sách Bạn cùng phòng & Thông tin phòng ở
- **User Story:** Là một **sinh viên đang ở KTX**, tôi muốn xem danh sách các thành viên cùng phòng (Họ tên, Khóa, Khoa/Ngành, Số điện thoại liên hệ khẩn cấp, Trưởng phòng đại diện), để dễ dàng liên hệ, sinh hoạt chung và phân công lịch dọn vệ sinh phòng.
- **Acceptance Criteria:**
  - Hiển thị danh sách sinh viên đang ở trong phòng kèm số giường tương ứng.
  - Chỉ hiển thị thông tin phục vụ sinh hoạt nội trú (ẩn các thông tin nhạy cảm như CCCD/hộ khẩu).
  - Hiển thị ai là Trưởng phòng (Room Leader) đại diện phòng làm việc với BQL.

---

#### US-05: Khai báo Tạm vắng (Về quê / Thực tập / Nghỉ lễ)
- **User Story:** Là một **sinh viên nội trú**, tôi muốn gửi đơn khai báo tạm vắng trực tuyến khi về quê cuối tuần hoặc đi thực tập xa, để BQL nắm quân số chính xác, đảm bảo an toàn PCCC và không bị ghi nhận vi phạm khi kiểm tra phòng ban đêm.
- **Acceptance Criteria:**
  - Form khai báo gồm: Thời gian bắt đầu vắng, ngày dự kiến quay lại, lý do (về quê/thực tập/đi việc cá nhân), số điện thoại liên lạc.
  - Gửi đơn tức thì mà không cần xin giấy xác nhận viết tay.
  - Cán bộ quản lý tòa nhà và bảo vệ tra cứu được danh sách sinh viên vắng mặt hợp lệ trong đêm.

---

#### US-06: Tra cứu Hóa đơn Điện - Nước bổ đầu người & Quét mã VietQR
- **User Story:** Là một **sinh viên**, tôi muốn xem hóa đơn điện nước hàng tháng của phòng mình (chỉ số cũ, chỉ số mới, tổng tiền cả phòng và số tiền đã được chia đều cho cá nhân tôi) và quét mã VietQR động để thanh toán ngay, gạch nợ tự động trong 5 giây mà không cần nộp tiền mặt.
- **Acceptance Criteria:**
  - Hóa đơn hiển thị minh bạch: Chỉ số điện nước cũ/mới của phòng, ảnh chụp công tơ, công thức tính tiền bậc thang, tổng tiền phòng và phần chia bình quân mỗi đầu người trong tháng.
  - Sinh mã VietQR động NAPAS247 chứa chính xác số tiền của cá nhân và mã thanh toán duy nhất.
  - Quét chuyển khoản xong, trạng thái đổi sang `ĐÃ THANH TOÁN` tức thì và nhận biên lai điện tử.
  - Xem được danh sách bạn cùng phòng ai đã nộp, ai chưa nộp tiền.

---

#### US-07: Báo hỏng Cơ sở vật chất & Đánh giá chất lượng sửa chữa
- **User Story:** Là một **sinh viên**, tôi muốn gửi yêu cầu sửa chữa thiết bị hư hỏng trong phòng (cháy bóng đèn, rò vòi nước, điều hòa chảy nước, kẹt khóa cửa) kèm ảnh chụp hiện trạng, và đánh giá chất lượng phục vụ sau khi kỹ thuật sửa xong.
- **Acceptance Criteria:**
  - Form báo hỏng: Chọn loại thiết bị, mô tả sự cố, upload 1-3 ảnh chụp thực tế.
  - Theo dõi tiến trình xử lý: `Chờ tiếp nhận` $\rightarrow$ `Đã phân công kỹ thuật` $\rightarrow$ `Đang xử lý` $\rightarrow$ `Hoàn thành`.
  - Sinh viên bấm nút "Nghiệm thu đạt yêu cầu" và chấm sao (1 - 5 sao) kèm nhận xét.

---

#### US-08: Nộp đơn Chuyển phòng, Gia hạn kỳ mới hoặc Báo trả phòng (Check-out)
- **User Story:** Là một **sinh viên**, tôi muốn gửi đơn xin chuyển sang phòng khác, đơn đăng ký giữ chỗ gia hạn sang học kỳ sau, hoặc báo trả phòng hoàn cọc trực tiếp trên website trước thời hạn quy định.
- **Acceptance Criteria:**
  - Đơn chuyển phòng: Chọn phòng muốn chuyển đến (nếu còn giường trống), nêu lý do, hệ thống tự động kiểm tra tương thích giới tính.
  - Đơn gia hạn: Đăng ký tiếp tục lưu trú kỳ tiếp theo trước khi BQL mở đợt tuyển sinh mới.
  - Đơn trả phòng (Check-out): Chọn ngày dự kiến rời KTX, nhập số tài khoản ngân hàng để nhận lại tiền đặt cọc sau khi trừ hao mòn (nếu có).

---

### Nhóm Tác nhân 2: Ban Quản lý / Quản trị viên (Admin/Manager)

#### US-09: Cấu hình Hệ thống KTX & Sơ đồ Tòa - Tầng - Phòng - Giường (Visual Matrix)
- **User Story:** Là một **cán bộ Quản lý KTX**, tôi muốn cấu hình sơ đồ toàn bộ ký túc xá (Tòa nhà, Phân loại nam/nữ, Tầng, Loại phòng 4/6/8 người, Danh mục giường và tài sản tiêu chuẩn) dưới dạng sơ đồ trực quan (Grid/Matrix Map), để nắm bắt nhanh tình trạng lấp đầy từng phòng, từng giường.
- **Acceptance Criteria:**
  - CRUD Tòa nhà, Tầng, Loại phòng, Đơn giá/kỳ, Giường (Bed A, Bed B...).
  - Sơ đồ phòng trực quan dạng lưới (Matrix Floorplan): Mỗi phòng thể hiện màu sắc (Xanh: Còn giường, Đỏ: Đã kín, Vàng: Đang bảo trì, Xám: Đang khóa).
  - Hover hoặc click vào phòng hiển thị danh sách sinh viên đang ở, giường nào còn trống, tình trạng đóng tiền điện nước tháng hiện tại.

---

#### US-10: Quản lý Đợt xét tuyển, Chấm điểm ưu tiên tự động & Xếp giường (Allocation)
- **User Story:** Là một **cán bộ BQL**, tôi muốn tạo đợt đăng ký KTX theo kỳ học, cấu hình công thức chấm điểm ưu tiên (theo quy định Bộ GD&ĐT/Trường) và chạy thuật toán xếp giường tự động hoặc can thiệp xếp thủ công, để đảm bảo minh bạch, không thiên vị và không bao giờ bị xếp nhầm giới tính hay trùng giường.
- **Acceptance Criteria:**
  - Cấu hình đợt tuyển sinh: Thời gian nhận hồ sơ, chỉ tiêu giường từng loại phòng.
  - Hệ thống tự động tính điểm ưu tiên: Điểm chính sách xã hội (hộ nghèo, con TB-LS) + Điểm khoảng cách địa lý + Điểm rèn luyện/học tập.
  - Xếp giường tự động (Auto-allocation): Tự động gán giường theo thứ tự điểm từ cao xuống thấp, đảm bảo đúng giới tính và ghép ưu tiên cùng ngành/khóa.
  - Hỗ trợ xếp thủ công kéo-thả (Drag & Drop) khi cần linh hoạt xử lý trường hợp đặc biệt.

---

#### US-11: Quản lý Quy trình Nhận phòng, Biên bản bàn giao tài sản & Thu cọc thế chân
- **User Story:** Là một **cán bộ tiếp nhận KTX**, tôi muốn theo dõi danh sách sinh viên đến nhận phòng, kích hoạt biên bản bàn giao hiện trạng tài sản, ghi nhận tiền đặt cọc trách nhiệm và cấp thẻ ra vào KTX / đăng ký biển số xe máy.
- **Acceptance Criteria:**
  - Dashboard danh sách sinh viên chờ nhận phòng theo đợt.
  - In hoặc ký điện tử biên bản bàn giao tài sản phòng (quạt, đèn, giường, tủ, chìa khóa).
  - Tự động sinh biên lai thu tiền đặt cọc (tiền thế chân bảo vệ tài sản).
  - Đăng ký biển số xe của sinh viên để đồng bộ dữ liệu với bảo vệ nhà xe.

---

#### US-12: Nhập chỉ số Điện - Nước theo phòng, Tự động Bổ đầu người & Phát hành Hóa đơn
- **User Story:** Là một **kế toán KTX**, tôi muốn nhập chỉ số đồng hồ điện nước hàng tháng theo từng phòng (nhập nhanh trên web, chụp ảnh hoặc import từ file Excel) để hệ thống tự động tính tiền theo biểu giá lũy tiến và chia đều cho từng sinh viên trong phòng, phát hành hóa đơn hàng loạt chỉ với 1 click.
- **Acceptance Criteria:**
  - Bảng nhập chỉ số nhanh theo từng tòa/tầng. Hỗ trợ import/export file Excel.
  - Tự động validate: Chỉ số mới $\ge$ Chỉ số cũ; cảnh báo màu đỏ nếu số điện/nước tăng vọt $>150\%$ so với tháng trước (nghi ngờ rò rỉ nước).
  - Engine tự động tính: Tiền điện (bậc thang) + Tiền nước + Tiền internet/vệ sinh cố định.
  - **Cơ chế bổ đầu người**: Tổng tiền phòng chia đều cho số sinh viên thực tế đang ở tại phòng trong kỳ hóa đơn.
  - Phát hành hóa đơn hàng loạt: Tự động gửi thông báo kèm mã VietQR đến từng sinh viên.

---

#### US-13: Quản lý Công nợ, Đối soát thanh toán tự động & Đôn đốc nợ quá hạn
- **User Story:** Là một **kế toán KTX**, tôi muốn theo dõi dòng tiền thanh toán thời gian thực, đối soát tự động qua Webhook ngân hàng, và lọc danh sách các phòng/sinh viên nợ quá hạn để gửi thông báo nhắc nợ tự động qua email/in-app.
- **Acceptance Criteria:**
  - Bảng tổng hợp công nợ: Tổng tiền cần thu, Đã thu, Còn nợ quá hạn theo từng tòa/tầng/phòng.
  - Nhận Webhook từ cổng thanh toán (SePay/PayOS/VietQR), tự động đổi trạng thái sang `ĐÃ THANH TOÁN` trong vòng dưới 5 giây.
  - Nút "Gửi cảnh báo nợ hàng loạt" đến tất cả sinh viên nợ quá 5 ngày; tự động khóa chức năng đăng ký gia hạn nếu nợ quá 15 ngày.

---

#### US-14: Quy trình Trả phòng (Check-out), Kiểm kê trừ hao tổn & Quyết toán hoàn cọc
- **User Story:** Là một **cán bộ quản lý KTX**, khi sinh viên hết hợp đồng hoặc xin ra trước hạn, tôi muốn thực hiện quy trình Check-out chuẩn: kiểm kê tài sản phòng so với lúc nhận, lập biên bản trừ tiền cọc nếu làm hỏng hóc, quyết toán tiền điện nước cuối cùng và xác nhận hoàn cọc về số tài khoản sinh viên.
- **Acceptance Criteria:**
  - Hiển thị biên bản đối chiếu tài sản (Check-out checklist so sánh với Check-in).
  - Cho phép ghi nhận hư hỏng (ví dụ: mất chìa khóa - 50k, vỡ kính - 200k) $\rightarrow$ Tự động cấn trừ vào tiền cọc thế chân ban đầu.
  - Tự động chốt tiền điện nước lẻ ngày của phòng.
  - Xuất lệnh hoàn cọc kèm STK ngân hàng của sinh viên để chuyển khoản hoàn tất.
  - Cập nhật giường đó về trạng thái `TRỐNG` để sẵn sàng cho sinh viên mới vào ở.

---

#### US-15: Xuất Báo cáo Danh sách Tạm trú gửi Công an địa phương & Báo cáo Lãnh đạo
- **User Story:** Là một **Trưởng ban Quản lý KTX**, tôi muốn xuất báo cáo danh sách sinh viên đang cư trú theo đúng biểu mẫu khai báo tạm trú của Công an phường (Excel/PDF chuẩn ngành), cùng Dashboard thống kê tỷ lệ lấp đầy phòng và doanh thu KTX theo tháng/quý.
- **Acceptance Criteria:**
  - Chức năng "Xuất báo cáo Tạm trú Công an": Xuất file Excel chuẩn các trường: Họ và tên, Giới tính, Ngày sinh, Số CCCD, Ngày cấp, Nơi cấp, Hộ khẩu thường trú, Tòa nhà, Số phòng ở KTX.
  - Dashboard quản trị trực quan:
    - Biểu đồ tròn tỷ lệ lấp đầy (Occupancy Rate) theo từng tòa.
    - Biểu đồ cột doanh thu (Tiền phòng, Tiền điện, Tiền nước) theo tháng.
    - Danh sách các phòng có vấn đề (nợ quá hạn, nhiều lần vi phạm nội quy, nhiều lần báo hỏng thiết bị).

---

### Nhóm Tác nhân 3: Nhân viên Kỹ thuật & Bảo vệ (Staff / Security)

#### US-16: Điểm danh Giờ giới nghiêm ban đêm & Ghi nhận Vi phạm Nội quy
- **User Story:** Là một **cán bộ bảo vệ / Quản lý tòa nhà**, tôi muốn sử dụng điện thoại/máy tính bảng để kiểm tra phòng ban đêm (sau 23h00 giờ giới nghiêm), đối chiếu danh sách sinh viên vắng mặt hợp lệ (đã khai báo tạm vắng) và ghi nhận các trường hợp vắng không phép hoặc vi phạm nội quy (nấu ăn trái phép, đưa người lạ vào phòng), để đảm bảo an ninh trật tự KTX.
- **Acceptance Criteria:**
  - Màn hình điểm danh nhanh theo từng phòng: Hiển thị danh sách sinh viên của phòng; sinh viên đã có đơn tạm vắng hợp lệ hiển thị nhãn màu xanh "Có phép".
  - Đánh dấu nhanh: Có mặt / Vắng không phép / Về muộn sau giờ giới nghiêm.
  - Form lập biên bản vi phạm: Chọn sinh viên, lỗi vi phạm, chụp ảnh bằng chứng, số điểm rèn luyện bị trừ theo khung kỷ luật KTX.

---

#### US-17: Tiếp nhận Ticket Báo hỏng, Cập nhật Vật tư & Hoàn thành Sửa chữa
- **User Story:** Là một **nhân viên kỹ thuật**, tôi muốn nhận danh sách phiếu sửa chữa được phân công trên điện thoại, cập nhật tình trạng kiểm tra, ghi nhận vật tư thay thế (nếu có) và đánh dấu hoàn thành để sinh viên nghiệm thu.
- **Acceptance Criteria:**
  - Danh sách ticket được phân công sắp xếp theo mức độ khẩn cấp (Khẩn cấp: vỡ ống nước, chập điện; Bình thường: hỏng quạt, bóng đèn).
  - Cập nhật trạng thái: `Đang xử lý` $\rightarrow$ `Đã sửa xong`. Cho phép upload ảnh sau khi hoàn thành.
  - Ghi nhận chi phí vật tư (nếu do sinh viên tự làm hỏng thì tích chọn "Trừ vào tiền cọc phòng").

---

## II. BẢNG PRODUCT BACKLOG CHUẨN THỰC CHIẾN

| STT | Mã US | Tên Chức năng / User Story | Độ ưu tiên | Story Points | Sprint phân bổ | Giá trị thực tế mang lại |
|:---:|:---:|:---|:---:|:---:|:---:|:---|
| 1 | **US-09** | Cấu hình KTX, Tòa - Tầng - Phòng - Giường & Sơ đồ trực quan (Matrix View) | **P1 (Rất cao)** | 5 | **Sprint 1** | Số hóa toàn bộ cơ sở vật chất, trực quan hóa từng chiếc giường |
| 2 | **US-01** | Đăng ký xét tuyển KTX & Nộp hồ sơ minh chứng ưu tiên online | **P1 (Rất cao)** | 5 | **Sprint 1** | Thay thế nộp hồ sơ giấy, minh bạch đối tượng ưu tiên |
| 3 | **US-10** | Quản lý Đợt xét tuyển, Chấm điểm ưu tiên tự động & Xếp giường | **P1 (Rất cao)** | 8 | **Sprint 2** | Loại bỏ gian lận xét duyệt, tự động hóa xếp giường không nhầm giới tính |
| 4 | **US-02** | Theo dõi tiến độ hồ sơ & Tra cứu kết quả phân phòng | **P2 (Cao)** | 3 | **Sprint 2** | Sinh viên chủ động nắm bắt kết quả trúng tuyển và vị trí phòng |
| 5 | **US-11** | Quy trình Nhận phòng, Biên bản bàn giao tài sản & Thu cọc thế chân | **P1 (Rất cao)** | 5 | **Sprint 3** | Căn cứ pháp lý bảo vệ tài sản trường và quyền lợi cọc của sinh viên |
| 6 | **US-03** | Thủ tục Nhận phòng (Check-in) & Ký biên bản bàn giao tài sản online | **P2 (Cao)** | 3 | **Sprint 3** | Sinh viên tự kiểm đếm tài sản phòng trên điện thoại khi dọn vào |
| 7 | **US-04** | Xem danh sách Bạn cùng phòng & Thông tin phòng ở | **P3 (Trung bình)** | 2 | **Sprint 4** | Kết nối bạn cùng phòng, tiện phân công vệ sinh và liên lạc nội bộ |
| 8 | **US-05** | Khai báo Tạm vắng (Về quê / Thực tập / Nghỉ lễ) | **P2 (Cao)** | 3 | **Sprint 4** | Nắm bắt chính xác quân số ban đêm, phục vụ PCCC và quản lý an ninh |
| 9 | **US-16** | Điểm danh Giờ giới nghiêm ban đêm & Ghi nhận Vi phạm Nội quy | **P2 (Cao)** | 5 | **Sprint 4** | Công cụ đắc lực cho bảo vệ đi kiểm tra phòng sau 23h, răn đe vi phạm |
| 10 | **US-07** | Báo hỏng Cơ sở vật chất & Đánh giá chất lượng sửa chữa | **P2 (Cao)** | 3 | **Sprint 4** | Sinh viên báo hỏng kèm ảnh, không cần tìm gặp trực tiếp BQL |
| 11 | **US-17** | Tiếp nhận Ticket Báo hỏng, Cập nhật Vật tư & Hoàn thành Sửa chữa | **P2 (Cao)** | 3 | **Sprint 4** | Số hóa công việc của đội kỹ thuật, minh bạch chi phí sửa chữa |
| 12 | **US-12** | Nhập chỉ số Điện - Nước phòng, Tự động Bổ đầu người & Phát hành Hóa đơn | **P1 (Rất cao)** | 8 | **Sprint 5** | Nghiệp vụ cốt lõi: Tính tiền bậc thang và tự chia đều cho các bạn cùng phòng |
| 13 | **US-06** | Tra cứu Hóa đơn Điện - Nước cá nhân & Quét mã VietQR gạch nợ tự động | **P1 (Rất cao)** | 5 | **Sprint 5** | Không thu tiền mặt, thanh toán tự động trong 5 giây qua VietQR động |
| 14 | **US-13** | Quản lý Công nợ, Đối soát thanh toán tự động & Đôn đốc nợ quá hạn | **P2 (Cao)** | 5 | **Sprint 5** | Tự động hóa kế toán, giảm thiểu 90% nợ đọng tiền điện nước KTX |
| 15 | **US-08** | Nộp đơn Chuyển phòng, Gia hạn kỳ mới hoặc Báo trả phòng (Check-out) | **P2 (Cao)** | 5 | **Sprint 6** | Giải quyết luân chuyển phòng và đăng ký giữ chỗ trước mỗi học kỳ |
| 16 | **US-14** | Quy trình Trả phòng (Check-out), Kiểm kê trừ hao tổn & Quyết toán hoàn cọc | **P2 (Cao)** | 5 | **Sprint 6** | Tránh thất thoát tài sản KTX khi sinh viên rời đi, hoàn cọc sòng phẳng |
| 17 | **US-15** | Báo cáo Danh sách Tạm trú Công an & Dashboard Quản trị Tổng quan | **P1 (Rất cao)** | 5 | **Sprint 6** | Bắt buộc pháp lý với Công an địa phương & số liệu trực quan cho Lãnh đạo |

---

## III. CHI TIẾT KẾ HOẠCH SPRINT THỰC CHIẾN (SPRINT 1 ĐẾN 6)

---

### Sprint 1: Nền tảng Cơ sở vật chất, Cấu trúc KTX & Danh mục Tài sản Phòng
- **Thời lượng:** 1 Tuần (Tuần 3)
- **Mục tiêu Sprint (Sprint Goal):**
  > Thiết lập kiến trúc phần mềm cốt lõi (Frontend, Backend, Database, Auth RBAC 3 vai trò) và hoàn thiện module **Quản lý Cơ sở vật chất KTX**: Quản lý Tòa nhà (phân loại nam/nữ), Tầng, Phòng, Giường và Danh mục tài sản tiêu chuẩn phòng. Triển khai giao diện Sơ đồ phòng trực quan dạng lưới (Matrix View) hiển thị màu sắc theo tình trạng phòng.

| Mã Task | Công việc chi tiết | Thuộc US | Vai trò phụ trách | Giờ ước lượng |
|:---:|:---|:---:|:---:|:---:|
| **1. Kiến trúc & Cơ sở dữ liệu nền tảng** | | | | |
| TS1-01 | Khởi tạo source code dự án: Frontend (Next.js/React + Tailwind CSS), Backend (NestJS/Node.js hoặc Spring Boot), Docker Compose cho PostgreSQL & Redis | Nền tảng | DevOps / Lead | 5h |
| TS1-02 | Thiết kế Schema CSDL bảng: `users`, `roles`, `buildings`, `floors`, `room_types`, `rooms`, `beds`, `standard_assets` | US-09 | Backend Dev | 6h |
| TS1-03 | Lập trình API Đăng nhập, xác thực JWT (Access + Refresh Token), phân quyền RBAC 3 vai trò: `STUDENT`, `ADMIN` (BQL), `STAFF` (Kỹ thuật/Bảo vệ) | Nền tảng | Backend Dev | 6h |
| TS1-04 | Xây dựng Layout Admin Portal (Sidebar, Navbar, Breadcrumb, Dark/Light Mode) & Layout Student Portal (Responsive Mobile & Desktop) | Nền tảng | Frontend Dev | 6h |
| **2. Module Cơ sở vật chất KTX (US-09)** | | | | |
| TS1-05 | Lập trình API CRUD: Tòa nhà (quy định tòa nam/nữ), Loại phòng (4/6/8 người, đơn giá/kỳ, tiện nghi), Phòng và Giường (Bed code) | US-09 | Backend Dev | 7h |
| TS1-06 | Lập trình API cấu hình Danh mục tài sản tiêu chuẩn theo loại phòng (Giường cá nhân, tủ cá nhân, quạt trần, máy lạnh, chìa khóa...) | US-09 | Backend Dev | 4h |
| TS1-07 | Xây dựng giao diện Quản lý Tòa - Tầng - Phòng cho Admin: Bộ lọc đa tiêu chí, Modal thêm/sửa nhanh | US-09 | Frontend Dev | 6h |
| TS1-08 | Xây dựng Sơ đồ phòng trực quan (Matrix View): Lưới phòng theo tầng, hiển thị màu sắc (Xanh: Trống chỗ, Đỏ: Kín chỗ, Vàng: Bảo trì, Xám: Khóa); click xem chi tiết từng giường | US-09 | Frontend Dev | 8h |
| **3. Module Xem phòng & Đăng ký ban đầu (US-01)** | | | | |
| TS1-09 | Xây dựng màn hình Sinh viên: Xem danh mục loại phòng còn chỗ trống theo giới tính của sinh viên, xem đơn giá và tiện ích phòng | US-01 | Frontend Dev | 5h |
| TS1-10 | Tích hợp upload ảnh/PDF minh chứng đối tượng ưu tiên (CCCD, sổ hộ nghèo) lên Cloudinary/S3 | US-01 | Backend Dev | 5h |
| **4. Kiểm thử & Triển khai Demo Sprint 1** | | | | |
| TS1-11 | Viết Unit Test cho CRUD phòng/giường; Test phân quyền đúng role; Test hiển thị sơ đồ phòng ma trận không bị tràn giao diện | US-09 | Tester | 5h |
| TS1-12 | Triển khai phiên bản Demo Sprint 1 lên môi trường Staging nội bộ | Nền tảng | DevOps | 3h |
| | | | **Tổng cộng Sprint 1:** | **66h** |

---

### Sprint 2: Đợt Tuyển sinh KTX, Chấm điểm Ưu tiên Tự động & Xếp giường Thông minh
- **Thời lượng:** 1 Tuần (Tuần 4)
- **Mục tiêu Sprint (Sprint Goal):**
  > Bàn giao quy trình tuyển sinh KTX trực tuyến: Sinh viên nộp đơn đăng ký + upload minh chứng. Hệ thống tự động tính điểm ưu tiên (theo tiêu chí xã hội, khoảng cách, học tập). Cán bộ chạy công cụ Xếp giường thông minh (Auto-allocation) chuẩn giới tính, ngành học hoặc xếp thủ công kéo thả; sinh viên tra cứu kết quả phân phòng theo thời gian thực.

| Mã Task | Công việc chi tiết | Thuộc US | Vai trò phụ trách | Giờ ước lượng |
|:---:|:---|:---:|:---:|:---:|
| **1. Module Tuyển sinh & Nộp hồ sơ (US-01, US-02)** | | | | |
| TS2-01 | Thiết kế CSDL: Bảng `admission_periods` (đợt tuyển sinh), `applications` (đơn đăng ký), `priority_criteria` (bộ tiêu chí ưu tiên) | US-01, US-10 | Backend Dev | 4h |
| TS2-02 | Lập trình API tạo & quản lý Đợt đăng ký KTX (cấu hình thời gian mở/đóng cổng, chỉ tiêu giường từng loại phòng) | US-10 | Backend Dev | 5h |
| TS2-03 | Lập trình API Sinh viên nộp đơn xét tuyển: Chọn nguyện vọng 1, nguyện vọng 2, khai báo đối tượng ưu tiên và đính kèm hồ sơ | US-01 | Backend Dev | 6h |
| TS2-04 | Xây dựng giao diện Form đăng ký KTX cho sinh viên (Validate dữ liệu phía client, wizard từng bước, xem preview trước khi bấm nộp) | US-01 | Frontend Dev | 6h |
| TS2-05 | Xây dựng giao diện Sinh viên theo dõi timeline hồ sơ: `Chờ duyệt` $\rightarrow$ `Đạt điểm chuẩn` $\rightarrow$ `Đã xếp phòng` $\rightarrow$ `Chờ nhận phòng` | US-02 | Frontend Dev | 5h |
| **2. Module Chấm điểm Ưu tiên & Xếp giường (US-10)** | | | | |
| TS2-06 | Lập trình Engine Chấm điểm ưu tiên tự động: Tính điểm dựa trên bảng điểm tiêu chí (Con TB-LS: +30đ, Hộ nghèo: +25đ, Vùng sâu xa: +15đ, SV năm nhất: +10đ) | US-10 | Backend Dev | 6h |
| TS2-07 | Xây dựng giao diện Admin duyệt hồ sơ: Danh sách đơn sắp xếp tự động theo điểm ưu tiên từ cao xuống thấp, xem ảnh minh chứng inline, nút duyệt/từ chối từng đơn hoặc hàng loạt | US-10 | Frontend Dev | 7h |
| TS2-08 | Lập trình Thuật toán Xếp giường thông minh (Auto-allocation): Tự động phân bổ sinh viên trúng tuyển vào giường trống thỏa mãn: đúng giới tính tòa/phòng, đúng nguyện vọng loại phòng, ưu tiên xếp cùng khoa/ngành học | US-10 | Backend Dev | 8h |
| TS2-09 | Xây dựng công cụ Xếp giường thủ công (Manual Allocation): Kéo thả (Drag & Drop) hoặc chọn danh sách sinh viên chưa có phòng vào giường trống trên sơ đồ phòng | US-10 | Frontend Dev | 8h |
| TS2-10 | Hệ thống gửi Email thông báo kết quả trúng tuyển tự động kèm thông tin phòng được cấp và hạn đến nhận phòng | US-02, US-10 | Backend Dev | 5h |
| **3. Kiểm thử & Nghiệm thu Sprint 2** | | | | |
| TS2-11 | Kiểm thử luồng tuyển sinh: Nộp đơn $\rightarrow$ Chấm điểm $\rightarrow$ Xếp phòng tự động; Kiểm tra triệt để không có lỗi nhầm lẫn giới tính hoặc xung đột trùng giường (overbooking) | US-01, US-10 | Tester | 6h |
| TS2-12 | Fix bug, tối ưu hiệu năng thuật toán phân phòng khi có 1.000 hồ sơ đồng thời; Deploy Demo Sprint 2 | Nền tảng | Lead Dev | 4h |
| | | | **Tổng cộng Sprint 2:** | **70h** |

---

### Sprint 3: Quy trình Nhận phòng (Check-in), Biên bản Bàn giao Tài sản & Thu cọc Thế chân
- **Thời lượng:** 1 Tuần (Tuần 5)
- **Mục tiêu Sprint (Sprint Goal):**
  > Bàn giao phân hệ **Nhận phòng thực tế & Bàn giao tài sản**: Sinh viên đến KTX nhận phòng, tự kiểm tra danh mục tài sản và ký biên bản bàn giao điện tử (Check-in checklist). Hệ thống sinh phiếu thu tiền cọc bảo đảm tài sản (Deposit), đăng ký thông tin phương tiện gửi xe và kích hoạt hợp đồng lưu trú chính thức.

| Mã Task | Công việc chi tiết | Thuộc US | Vai trò phụ trách | Giờ ước lượng |
|:---:|:---|:---:|:---:|:---:|
| **1. CSDL Hợp đồng & Tài sản Bàn giao (US-03, US-11)** | | | | |
| TS3-01 | Thiết kế CSDL: Bảng `contracts` (hợp đồng lưu trú), `room_assets` (tài sản cụ thể từng phòng), `asset_handover_records` (biên bản bàn giao kèm ảnh), `deposits` (tiền đặt cọc) | US-03, US-11 | Backend Dev | 5h |
| TS3-02 | Lập trình API tạo Hợp đồng lưu trú điện tử theo kỳ/năm học: Tự động điền thông tin phòng, giá tiền, điều khoản cam kết | US-11 | Backend Dev | 5h |
| TS3-03 | Lập trình API Quy trình Check-in: Khởi tạo danh mục kiểm kê tài sản lúc nhận phòng (giường, đệm, chìa khóa, quạt, công tơ điện nước đầu kỳ) | US-03, US-11 | Backend Dev | 6h |
| **2. Giao diện Bàn giao Tài sản Sinh viên (US-03)** | | | | |
| TS3-04 | Xây dựng giao diện Sinh viên Check-in trên điện thoại: Danh mục kiểm đếm từng món đồ trong phòng (Tốt / Hỏng / Thiếu), cho phép chụp ảnh đính kèm nếu có hỏng hóc từ trước | US-03 | Frontend Dev | 7h |
| TS3-05 | Xây dựng chức năng Ký xác nhận điện tử biên bản bàn giao: Checkbox cam kết nội quy KTX và chữ ký điện tử trực tiếp trên màn hình cảm ứng | US-03 | Frontend Dev | 5h |
| **3. Giao diện Tiếp nhận & Đăng ký Xe - Admin (US-11)** | | | | |
| TS3-06 | Xây dựng giao diện Admin tiếp nhận sinh viên: Tra cứu mã hồ sơ nhanh, kiểm tra trạng thái ký bàn giao tài sản, xác nhận chuyển trạng thái sang `Đang ở chính thức` | US-11 | Frontend Dev | 6h |
| TS3-07 | Lập trình API & Giao diện Đăng ký xe: Nhập loại xe, biển số xe, ảnh chụp cà vẹt xe, sinh mã thẻ gửi xe KTX liên kết với hồ sơ sinh viên | US-11 | Backend & Frontend | 6h |
| TS3-08 | Lập trình module Thu tiền đặt cọc trách nhiệm tài sản (Deposit): Quản lý số tiền cọc (500k-1tr/sinh viên), sinh phiếu thu cọc điện tử và lưu trữ phục vụ hoàn trả khi trả phòng | US-11 | Backend Dev | 5h |
| **4. Kiểm thử & Triển khai Demo Sprint 3** | | | | |
| TS3-09 | Kiểm thử luồng nhận phòng: Sinh viên mở điện thoại kiểm kê $\rightarrow$ Chụp ảnh tài sản $\rightarrow$ Ký điện tử $\rightarrow$ Admin xác nhận hoàn tất nhận phòng & thu cọc | US-03, US-11 | Tester | 6h |
| TS3-10 | Fix bug giao diện di động cho màn hình ký điện tử; Deploy Demo Sprint 3 | Nền tảng | DevOps | 3h |
| | | | **Tổng cộng Sprint 3:** | **54h** |

---

### Sprint 4: Vận hành Thường nhật - Bạn cùng phòng, Tạm vắng, Điểm danh Giới nghiêm & Sửa chữa CSVC
- **Thời lượng:** 1 Tuần (Tuần 6)
- **Mục tiêu Sprint (Sprint Goal):**
  > Bàn giao toàn bộ công cụ vận hành thực tế hàng ngày tại KTX: Sinh viên xem thông tin bạn cùng phòng; nộp đơn xin tạm vắng online. Bảo vệ sử dụng máy tính bảng điểm danh phòng ban đêm (sau 23h00), lập biên bản vi phạm nội quy & trừ điểm rèn luyện. Phân hệ Báo hỏng CSVC: Sinh viên chụp ảnh gửi yêu cầu, Kỹ thuật viên tiếp nhận sửa chữa và sinh viên nghiệm thu đánh giá chất lượng.

| Mã Task | Công việc chi tiết | Thuộc US | Vai trò phụ trách | Giờ ước lượng |
|:---:|:---|:---:|:---:|:---:|
| **1. Bạn cùng phòng & Khai báo Tạm vắng (US-04, US-05)** | | | | |
| TS4-01 | Lập trình API & Giao diện: Sinh viên xem danh sách bạn cùng phòng (họ tên, quê quán, khoa, sđt liên hệ khẩn cấp, trưởng phòng) | US-04 | Backend & Frontend | 4h |
| TS4-02 | Thiết kế CSDL & Lập trình API Khai báo tạm vắng (`absence_requests`): Nhập ngày đi, ngày về, lý do (về quê, thực tập), người liên hệ | US-05 | Backend Dev | 5h |
| TS4-03 | Xây dựng giao diện Sinh viên nộp đơn tạm vắng; Xem lịch sử các lần xin tạm vắng trong học kỳ | US-05 | Frontend Dev | 4h |
| **2. Điểm danh Giờ giới nghiêm & Quản lý Vi phạm (US-16)** | | | | |
| TS4-04 | Lập trình API Điểm danh ban đêm: Tự động tổng hợp danh sách phòng kèm trạng thái (ai có mặt, ai đã khai báo tạm vắng hợp lệ hiển thị nhãn xanh, ai chưa điểm danh) | US-16 | Backend Dev | 6h |
| TS4-05 | Xây dựng Giao diện Mobile/Tablet cho Bảo vệ/Cán bộ đi kiểm tra phòng ban đêm: Đánh dấu 1-chạm (Có mặt / Vắng không phép / Về muộn quá giờ giới nghiêm 23h) | US-16 | Frontend Dev | 7h |
| TS4-06 | Lập trình API & Giao diện Ghi nhận vi phạm nội quy: Lập biên bản vi phạm (nấu ăn trái phép, đưa người ngoài vào phòng, gây mất trật tự), đính kèm ảnh chụp, trừ điểm rèn luyện nội trú | US-16 | Backend & Frontend | 6h |
| TS4-07 | Xây dựng giao diện Sinh viên: Xem lịch sử điểm danh và tab "Hồ sơ kỷ luật" (xem số điểm rèn luyện bị trừ, lý do, cảnh báo khi chạm ngưỡng đình chỉ) | US-16 | Frontend Dev | 4h |
| **3. Phân hệ Báo hỏng & Sửa chữa CSVC (US-07, US-17)** | | | | |
| TS4-08 | Thiết kế CSDL & API Ticket báo hỏng (`maintenance_tickets`, `ticket_logs`): Tạo phiếu kèm upload ảnh hỏng hóc, phân công kỹ thuật viên, cập nhật vật tư thay thế | US-07, US-17 | Backend Dev | 6h |
| TS4-09 | Xây dựng giao diện Sinh viên Báo hỏng: Form gửi sự cố kèm ảnh chụp, timeline theo dõi tiến độ xử lý, nút "Nghiệm thu đạt" và chấm điểm sao (1-5 sao) | US-07 | Frontend Dev | 6h |
| TS4-10 | Xây dựng giao diện Kỹ thuật viên (Staff Portal): Danh sách việc cần làm (việc khẩn cấp nổi bật lên đầu), form cập nhật kết quả sửa chữa kèm ảnh chụp nghiệm thu | US-17 | Frontend Dev | 6h |
| **4. Kiểm thử & Triển khai Demo Sprint 4** | | | | |
| TS4-11 | Kiểm thử luồng điểm danh đêm (kiểm tra sinh viên có phép hiển thị đúng nhãn xanh); Test luồng báo hỏng: Sinh viên báo $\rightarrow$ Kỹ thuật sửa $\rightarrow$ Sinh viên nghiệm thu | US-05, US-07, US-16, US-17 | Tester | 6h |
| TS4-12 | Tối ưu UI điểm danh chạy mượt trên thiết bị di động của bảo vệ; Deploy Demo Sprint 4 | Nền tảng | Lead Dev | 3h |
| | | | **Tổng cộng Sprint 4:** | **63h** |

---

### Sprint 5: Nghiệp vụ Điện - Nước Bổ đầu người, VietQR Gạch nợ Tự động & Quản lý Công nợ
- **Thời lượng:** 1 Tuần (Tuần 7)
- **Mục tiêu Sprint (Sprint Goal):**
  > Hoàn thiện nghiệp vụ tài chính cốt lõi và phức tạp nhất của KTX: Cán bộ nhập chỉ số điện nước theo công tơ phòng (nhập web/Excel/ảnh). Hệ thống tự động tính lũy tiến bậc thang và **tự động chia đều cho số sinh viên thực tế đang ở trong phòng**. Sinh hóa đơn cá nhân kèm mã VietQR động NAPAS247; tích hợp Webhook ngân hàng tự động gạch nợ trong 5 giây và gửi nhắc nợ tự động đến sinh viên quá hạn.

| Mã Task | Công việc chi tiết | Thuộc US | Vai trò phụ trách | Giờ ước lượng |
|:---:|:---|:---:|:---:|:---:|
| **1. CSDL & Engine Tính tiền Điện Nước Bổ đầu người (US-12)** | | | | |
| TS5-01 | Thiết kế CSDL: `utility_meters` (chỉ số công tơ phòng), `tariff_tiers` (biểu giá điện bậc thang EVN, giá nước khối), `room_invoices` (hóa đơn phòng), `personal_invoices` (hóa đơn cá nhân từng sinh viên) | US-12 | Backend Dev | 5h |
| TS5-02 | Lập trình API Nhập chỉ số điện nước: Nhập tay theo danh sách phòng, import file Excel hàng loạt. Tự động kiểm tra: Chỉ số mới $\ge$ cũ; cảnh báo đỏ nếu tăng đột biến $>150\%$ | US-12 | Backend Dev | 7h |
| TS5-03 | Lập trình **Engine Tính tiền & Bổ đầu người (Room Utility Splitting)**:
  - Tính tổng tiền điện theo biểu giá lũy tiến + Tiền nước + Phí internet/dịch vụ phòng
  - Đếm số lượng sinh viên đang ở thực tế trong phòng tại kỳ thanh toán (hỗ trợ prorate nếu có người vào ở giữa tháng)
  - Sinh tự động hóa đơn cá nhân tương ứng cho từng sinh viên trong phòng | US-12 | Backend Dev | 8h |
| TS5-04 | Xây dựng giao diện Admin Nhập chỉ số: Bảng lưới nhập nhanh toàn bộ phòng trong tòa, nút import/export Excel, xem preview trước khi bấm nút "Phát hành hóa đơn hàng loạt" | US-12 | Frontend Dev | 7h |
| **2. Tích hợp VietQR Động & Webhook Gạch nợ Tự động (US-06)** | | | | |
| TS5-05 | Tích hợp Cổng thanh toán VietQR (qua SePay hoặc PayOS): Sinh chuỗi QR Code chuẩn VietQR NAPAS247 chứa chính xác số tiền lẻ và mã hóa đơn duy nhất trong nội dung chuyển khoản | US-06 | Backend Dev | 6h |
| TS5-06 | Lập trình Webhook Listener an toàn: Xác thực chữ ký số (Checksum/HMAC), đối soát số tiền và mã hóa đơn, cập nhật trạng thái hóa đơn sang `PAID` tức thì, sinh bản ghi `payment_transactions` | US-06 | Backend Dev | 7h |
| TS5-07 | Xây dựng giao diện Sinh viên Tra cứu Hóa đơn: Xem minh bạch chỉ số điện nước cả phòng (ảnh công tơ) + phần cá nhân phải nộp; hiển thị mã VietQR động đếm ngược; lắng nghe WebSocket/polling để hiển thị màn hình chúc mừng thanh toán thành công ngay khi tiền vào tài khoản | US-06 | Frontend Dev | 7h |
| **3. Quản lý Công nợ & Đôn đốc Nợ quá hạn (US-13)** | | | | |
| TS5-08 | Xây dựng Dashboard Quản lý Công nợ cho Kế toán: Thẻ thống kê (Tổng doanh thu / Đã thu / Còn nợ quá hạn); Lọc hóa đơn theo tòa, tầng, phòng, trạng thái; Xem ai trong phòng đã nộp và ai đang nợ | US-13 | Frontend Dev | 6h |
| TS5-09 | Lập trình Chức năng Nhắc nợ tự động (Background Job - BullMQ/Cron): Tự động quét các hóa đơn quá hạn 5 ngày $\rightarrow$ gửi email và thông báo app nhắc nợ; tự động giới hạn gia hạn nếu quá 15 ngày | US-13 | Backend Dev | 5h |
| **4. Kiểm thử & Triển khai Demo Sprint 5** | | | | |
| TS5-10 | Viết Unit Test cho công thức chia tiền điện nước theo đầu người (đảm bảo tổng tiền cá nhân khớp 100% tổng tiền phòng, không lệch 1 đồng); Test Webhook gạch nợ tự động giả lập | US-06, US-12 | Tester | 6h |
| TS5-11 | Kiểm thử tải API sinh mã VietQR và kiểm thử đối soát ngân hàng; Deploy Demo Sprint 5 | Nền tảng | Lead Dev | 4h |
| | | | **Tổng cộng Sprint 5:** | **68h** |

---

### Sprint 6: Luân chuyển Phòng, Trả phòng (Check-out) Hoàn cọc & Báo cáo Tạm trú Công an
- **Thời lượng:** 1 Tuần (Tuần 8)
- **Mục tiêu Sprint (Sprint Goal):**
  > Hoàn thiện vòng đời lưu trú: Xử lý quy trình Sinh viên xin chuyển phòng hoặc gia hạn kỳ mới; Xây dựng quy trình Trả phòng (Check-out): đối chiếu kiểm kê tài sản phòng, cấn trừ hư hại vào tiền cọc, chốt điện nước và xuất lệnh hoàn cọc. Hoàn thiện tính năng pháp lý bắt buộc: **Xuất danh sách khai báo Tạm trú gửi Công an địa phương theo mẫu chuẩn** và Dashboard quản trị toàn diện.

| Mã Task | Công việc chi tiết | Thuộc US | Vai trò phụ trách | Giờ ước lượng |
|:---:|:---|:---:|:---:|:---:|
| **1. Chuyển phòng & Gia hạn Lưu trú (US-08)** | | | | |
| TS6-01 | Lập trình API & Giao diện Đơn xin chuyển phòng: Sinh viên chọn phòng muốn chuyển, nêu lý do; BQL xem xét và duyệt chuyển giường trên hệ thống mà vẫn bảo toàn tiền cọc và lịch sử | US-08 | Backend & Frontend | 6h |
| TS6-02 | Lập trình API & Giao diện Đăng ký gia hạn kỳ mới: Tự động ưu tiên sinh viên đang ở KTX gia hạn hợp đồng trước khi mở đợt tuyển sinh mới | US-08 | Backend & Frontend | 5h |
| **2. Quy trình Trả phòng (Check-out) & Quyết toán Hoàn cọc (US-14)** | | | | |
| TS6-03 | Lập trình API Quy trình Check-out: Đối chiếu danh mục tài sản lúc trả phòng so với biên bản nhận phòng ban đầu (Check-in checklist); ghi nhận mục tài sản hỏng/mất do lỗi sinh viên | US-14 | Backend Dev | 6h |
| TS6-04 | Lập trình Thuật toán Quyết toán Hoàn cọc:
  - Số tiền cọc hoàn lại = `Tiền cọc ban đầu` - `Chi phí bồi thường hư hại tài sản` - `Tiền điện nước chưa thanh toán`
  - Sinh lệnh chuyển khoản hoàn cọc kèm STK ngân hàng của sinh viên | US-14 | Backend Dev | 6h |
| TS6-05 | Xây dựng giao diện Check-out cho Cán bộ KTX: Màn hình kiểm kê tài sản trực quan, nhập số tiền khấu trừ, bấm nút "Phê duyệt trả phòng", tự động cập nhật giường đó về trạng thái `TRỐNG` | US-14 | Frontend Dev | 7h |
| **3. Báo cáo Tạm trú Công an & Dashboard Quản trị (US-15)** | | | | |
| TS6-06 | Lập trình API Xuất Báo cáo Danh sách Tạm trú gửi Công an: Tự động trích xuất danh sách sinh viên đang cư trú theo đúng form mẫu quy định của cơ quan Công an (Xuất file Excel/PDF định dạng chuẩn gồm Họ tên, CCCD, ngày cấp, HKTT, phòng ở) | US-15 | Backend Dev | 6h |
| TS6-07 | Xây dựng Dashboard Quản trị Tổng quan cho Ban Lãnh đạo:
  - Biểu đồ Donut: Tỷ lệ lấp đầy phòng theo từng tòa (Occupancy Rate)
  - Biểu đồ Bar: Doanh thu theo tháng (phân rã tiền phòng, tiền điện, tiền nước)
  - Thẻ cảnh báo: Số lượng phòng có công nợ quá hạn, số ticket sự cố chưa xử lý | US-15 | Frontend Dev | 7h |
| **4. Kiểm thử Toàn diện (UAT), An toàn Bảo mật & Triển khai Production** | | | | |
| TS6-08 | Kiểm thử bảo mật (Penetration Test): Quét lỗi SQL Injection, XSS, CSRF, kiểm tra chặt chẽ Middleware RBAC không để sinh viên xem được dữ liệu của phòng khác | Nền tảng | Tester & Lead | 6h |
| TS6-09 | UAT (User Acceptance Testing): Mời thử nghiệm đại diện cán bộ BQL và nhóm sinh viên thao tác toàn bộ luồng từ Đăng ký $\rightarrow$ Nhận phòng $\rightarrow$ Đóng điện nước $\rightarrow$ Trả phòng | Tất cả | Cả nhóm | 6h |
| TS6-10 | Đóng gói CI/CD Pipeline (GitHub Actions), cấu hình VPS/Cloud Server, sao lưu tự động CSDL hàng ngày và đưa hệ thống chính thức lên môi trường Production | Nền tảng | DevOps | 5h |
| | | | **Tổng cộng Sprint 6:** | **60h** |

---

## IV. BẢNG TỔNG KẾT & ĐÁNH GIÁ TÍNH KHẢ THI DỰ ÁN

### 1. Tổng hợp Thời gian & Nguồn lực

| Sprint | Thời gian | Trọng tâm Nghiệp vụ Thực chiến | Tổng giờ ước lượng |
|:---:|:---:|:---|:---:|
| **Sprint 1** | Tuần 3 | Nền tảng Auth RBAC, Quản lý Tòa - Tầng - Phòng - Giường & Sơ đồ trực quan (Matrix View) | **66h** |
| **Sprint 2** | Tuần 4 | Đợt tuyển sinh, Chấm điểm ưu tiên tự động & Xếp giường thông minh không nhầm giới tính | **70h** |
| **Sprint 3** | Tuần 5 | Quy trình Nhận phòng (Check-in), Biên bản bàn giao tài sản điện tử & Quản lý tiền cọc thế chân | **54h** |
| **Sprint 4** | Tuần 6 | Vận hành hàng ngày: Bạn cùng phòng, Tạm vắng, Điểm danh giờ giới nghiêm 23h & Báo hỏng CSVC | **63h** |
| **Sprint 5** | Tuần 7 | Nghiệp vụ Điện - Nước: Bổ đầu người trong phòng, VietQR động gạch nợ 5s & Quản lý Công nợ | **68h** |
| **Sprint 6** | Tuần 8 | Chuyển phòng, Gia hạn, Trả phòng (Check-out) hoàn cọc, Báo cáo Tạm trú Công an & Dashboard | **60h** |
| | | **TỔNG CỘNG TOÀN DỰ ÁN:** | **381h** |

### 2. So sánh Tính Thực dụng: Kế hoạch Cũ vs Kế hoạch Mới Thực chiến

| Nghiệp vụ KTX | Bản kế hoạch trước đây | Bản kế hoạch Mới (Thực chiến KTX) | Giá trị thực tế |
|:---|:---|:---|:---|
| **Đơn vị quản lý** | Chỉ quản lý Phòng chung chung | Quản lý tới từng **GIƯỜNG CỤ THỂ** (Giường tầng trên/dưới) trong phòng | Tránh trùng lặp chỗ ở, xếp đúng đối tượng |
| **Bàn giao tài sản** | Chỉ có tạo hợp đồng lý thuyết | **Biên bản bàn giao kiểm kê tài sản lúc Check-in** kèm chụp ảnh và ký số | Bảo vệ tài sản trường, sinh viên không sợ bị đền oan |
| **Điện - Nước** | Phát hành hóa đơn chung chung | **Engine tính lũy tiến + Tự động BỔ ĐẦU NGƯỜI** cho sinh viên trong phòng | Giải quyết bài toán đau đầu nhất của kế toán KTX |
| **Thanh toán** | Nêu chung thanh toán online | **VietQR NAPAS247 động**, số tiền chính xác, Webhook gạch nợ 5s tự động | 100% không tiền mặt, sinh viên không phải xếp hàng |
| **An ninh ban đêm** | Không có | **Điểm danh giờ giới nghiêm 23h** tích hợp kiểm tra đơn tạm vắng hợp lệ | Giúp bảo vệ quản lý quân số, an toàn PCCC |
| **Kết thúc lưu trú** | Chỉ có nút trả phòng đơn giản | **Quy trình Check-out**: Kiểm kê tài sản $\rightarrow$ Cấn trừ hư hại $\rightarrow$ Quyết toán hoàn cọc | Tránh thất thoát tài sản, hoàn cọc minh bạch |
| **Nghĩa vụ pháp lý** | Báo cáo doanh thu chung chung | **Xuất báo cáo Tạm trú theo đúng mẫu chuẩn Công an phường** | Đáp ứng 100% yêu cầu thanh kiểm tra pháp lý của Nhà nước |

> 📌 **Kết luận:** Kế hoạch Sprint và Product Backlog mới này đã bám sát 100% thực tế vận hành của các Ký túc xá Đại học tại Việt Nam, mang tính khả thi cao, có giá trị nghiệm thu thực tiễn và sẵn sàng cho đội ngũ phát triển thực thi ngay lập tức.
