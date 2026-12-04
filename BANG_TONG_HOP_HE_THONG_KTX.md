# BẢNG TỔNG HỢP TOÀN DIỆN DỰ ÁN: HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ (DMS THỰC CHIẾN)

---

## 1. BẢNG MA TRẬN CHỨC NĂNG & PHÂN QUYỀN CHUẨN NGHIỆP VỤ THỰC TẾ

| STT | Nhóm chức năng (Module) | Mô tả chức năng chi tiết | Sinh viên | Cán bộ BQL | Kỹ thuật / Bảo vệ | Mức độ ưu tiên | Sprint phân bổ |
| :---: | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| **I** | **CƠ SỞ VẬT CHẤT & SƠ ĐỒ KTX** | | | | | | |
| 1 | Cấu hình KTX / Tòa / Tầng / Giường | Khởi tạo cấu trúc Tòa (nam/nữ), tầng, loại phòng (4/6/8 chỗ) và mã giường chi tiết | 👁️ Xem | ✏️ Toàn quyền | ❌ | **Rất cao** | Sprint 1 |
| 2 | Sơ đồ phòng trực quan (Matrix Floorplan) | Lưới phòng đổi màu theo trạng thái (Xanh: Trống, Đỏ: Kín, Vàng: Bảo trì, Xám: Khóa) | 👁️ Xem chỗ trống | ✏️ Quản lý & gán giường | 👁️ Xem | **Rất cao** | Sprint 1 |
| 3 | Danh mục Tài sản tiêu chuẩn phòng | Cấu hình định mức thiết bị: giường, tủ đồ cá nhân, quạt, máy lạnh, công tơ, chìa khóa | 👁️ Xem | ✏️ Toàn quyền | 🔧 Kiểm tra | **Cao** | Sprint 1 |
| **II** | **XÉT TUYỂN & XẾP GIƯỜNG THÔNG MINH** | | | | | | |
| 4 | Mở đợt tuyển sinh & Nộp hồ sơ online | Đăng ký theo đợt, chọn 2 nguyện vọng loại phòng, upload ảnh CCCD & giấy tờ ưu tiên | 📝 Nộp hồ sơ | ✏️ Cấu hình đợt | ❌ | **Rất cao** | Sprint 2 |
| 5 | Chấm điểm ưu tiên tự động | Tự động tính điểm: Hộ nghèo, con TB-LS, vùng sâu xa, SV năm nhất, điểm rèn luyện | 👁️ Xem kết quả | ✏️ Phê duyệt hồ sơ | ❌ | **Rất cao** | Sprint 2 |
| 6 | Xếp giường tự động & thủ công | Auto-allocation đúng giới tính, ưu tiên cùng khoa/lớp; hỗ trợ kéo-thả thủ công | 👁️ Nhận số giường | ✏️ Thực hiện | ❌ | **Rất cao** | Sprint 2 |
| **III** | **CHECK-IN, BÀN GIAO TÀI SẢN & THU CỌC** | | | | | | |
| 7 | Hợp đồng lưu trú & Ký số cam kết | Hợp đồng điện tử theo học kỳ kèm cam kết thực hiện nội quy ký số trên web/app | 📝 Ký điện tử | ✏️ Quản lý hợp đồng | ❌ | **Cao** | Sprint 3 |
| 8 | Biên bản Bàn giao tài sản (Check-in Checklist) | Kiểm đếm từng món đồ (giường, tủ, quạt, công tơ đầu kỳ), chụp ảnh hiện trạng khi dọn vào | 📝 Kiểm đếm & Ký | ✏️ Xác nhận nhận phòng | ❌ | **Rất cao** | Sprint 3 |
| 9 | Quản lý Tiền cọc thế chân & Đăng ký Xe | Thu tiền cọc bảo vệ tài sản (500k-1tr), cấp thẻ xe KTX và lưu trữ biển số xe | 💳 Đóng cọc | ✏️ Quản lý cọc & xe | 👁️ Kiểm soát nhà xe | **Cao** | Sprint 3 |
| **IV** | **VẬN HÀNH THƯỜNG NHẬT, AN NINH & BÁO HỎNG** | | | | | | |
| 10 | Danh sách Bạn cùng phòng & Trưởng phòng | Xem thông tin liên lạc thành viên trong phòng để kết nối, phân công trực nhật | 👁️ Xem phòng mình | 👁️ Tra cứu toàn bộ | ❌ | Trung bình | Sprint 4 |
| 11 | Khai báo Tạm vắng (Về quê / Thực tập) | Nộp đơn online ngày đi, ngày về, lý do để BQL nắm quân số PCCC ban đêm | 📝 Khai báo online | 👁️ Duyệt & Quản lý | 👁️ Tra cứu vắng mặt | **Cao** | Sprint 4 |
| 12 | Điểm danh Đêm (23h) & Ghi nhận Vi phạm | Bảo vệ dùng tablet điểm danh phòng sau giờ giới nghiêm, lập biên bản trừ điểm rèn luyện | 👁️ Xem vi phạm | ✏️ Xử lý kỷ luật | 📝 Điểm danh & Lập biên bản | **Cao** | Sprint 4 |
| 13 | Báo hỏng CSVC & Nghiệm thu sửa chữa | SV gửi phiếu báo hỏng kèm ảnh $\rightarrow$ Kỹ thuật đến sửa $\rightarrow$ SV nghiệm thu chấm sao | 📝 Báo hỏng & Chấm sao | ✏️ Điều phối ticket | 🔧 Tiếp nhận & Sửa chữa | **Cao** | Sprint 4 |
| **V** | **ĐIỆN - NƯỚC BỔ ĐẦU NGƯỜI & VIETQR GẠCH NỢ** | | | | | | |
| 14 | Nhập chỉ số Điện - Nước theo công tơ phòng | Nhập web nhanh, upload ảnh đồng hồ hoặc import Excel; validate chống sai số | 👁️ Xem ảnh công tơ | ✏️ Nhập liệu & Chốt | ✏️ Hỗ trợ ghi số | **Rất cao** | Sprint 5 |
| 15 | Tính tiền lũy tiến & Tự động BỔ ĐẦU NGƯỜI | Tính điện bậc thang EVN, nước khối và TỰ ĐỘNG CHIA ĐỀU cho số SV đang ở trong phòng | 👁️ Xem chi tiết chia | ✏️ Phát hành hàng loạt | ❌ | **Rất cao** | Sprint 5 |
| 16 | Thanh toán VietQR động gạch nợ 5 giây | Sinh mã QR NAPAS247 kèm số tiền lẻ cá nhân, Webhook ngân hàng tự gạch nợ tức thì | 💳 Quét mã thanh toán | 👁️ Đối soát tự động | ❌ | **Rất cao** | Sprint 5 |
| 17 | Dashboard Công nợ & Nhắc nợ tự động | Tự động quét hóa đơn quá hạn gửi email/in-app nhắc nợ, khóa gia hạn nếu nợ lâu | 👁️ Nhận cảnh báo nợ | ✏️ Quản lý công nợ | ❌ | **Cao** | Sprint 5 |
| **VI** | **CHECK-OUT HOÀN CỌC, BÁO CÁO CÔNG AN & DASHBOARD** | | | | | | |
| 18 | Đơn xin Chuyển phòng & Gia hạn kỳ mới | Sinh viên nộp đơn chuyển phòng (chọn phòng trống) hoặc đăng ký giữ chỗ kỳ sau | 📝 Nộp đơn | ✏️ Phê duyệt | ❌ | **Cao** | Sprint 6 |
| 19 | Quy trình Check-out & Quyết toán Hoàn cọc | Kiểm kê tài sản phòng, cấn trừ hư hại vào tiền cọc, chốt điện nước lẻ ngày & hoàn cọc | 👁️ Xem bảng quyết toán | ✏️ Phê duyệt hoàn cọc | 🔧 Kiểm tra tài sản | **Cao** | Sprint 6 |
| 20 | Báo cáo Danh sách Tạm trú Công an phường | Xuất file Excel/PDF danh sách cư trú theo đúng form mẫu quy định của cơ quan Công an | ❌ | 📊 Xuất báo cáo Công an | ❌ | **Rất cao** | Sprint 6 |
| 21 | Dashboard Quản trị & Phân tích Lãnh đạo | Biểu đồ tỷ lệ lấp đầy theo tòa, biểu đồ doanh thu tiền phòng/điện nước theo tháng | ❌ | 📊 Xem thống kê tổng | ❌ | **Cao** | Sprint 6 |

---

## 2. BẢNG TỔNG HỢP TECH STACK ĐỀ XUẤT

| Thành phần hệ thống | Công nghệ đề xuất | Vai trò / Lý do sử dụng |
| :--- | :--- | :--- |
| **Giao diện Web & Mobile Responsive** | **Next.js (React 18/19) + Tailwind CSS** | Server-Side Rendering tốc độ cao, responsive chuẩn điện thoại cho sinh viên và bảo vệ |
| **Thư viện UI Component** | **Shadcn UI + Lucide Icons** | Giao diện hiện đại, sạch sẽ, chuẩn Accessibility và có sẵn Data Table phân trang, lọc đa cột |
| **Backend RESTful API** | **NestJS (Node.js/TypeScript) HOẶC Spring Boot** | Kiến trúc module hóa sạch (Controller - Service - Repository), bảo mật JWT & RBAC Middleware |
| **Cơ sở dữ liệu Quan hệ** | **PostgreSQL (hoặc MySQL)** | Đảm bảo tính toàn vẹn ACID cao cho nghiệp vụ tài chính, hóa đơn bổ đầu người và xếp giường |
| **Bộ nhớ đệm & Xử lý hàng đợi** | **Redis + BullMQ** | Cache sơ đồ phòng thời gian thực, quản lý hàng đợi gửi email thông báo và nhắc nợ tự động |
| **Cổng thanh toán tự động** | **VietQR (SePay / PayOS API)** | Sinh mã QR NAPAS247 động, xác thực chữ ký Webhook và tự động gạch nợ trong vòng 5 giây |
| **Lưu trữ tệp & hình ảnh** | **Cloudinary / AWS S3** | Lưu ảnh minh chứng CCCD, ảnh công tơ điện nước, ảnh biên bản bàn giao và ảnh báo hỏng |

---

## 3. TIẾN ĐỘ 6 SPRINT BÀN GIAO THỰC CHIẾN

```mermaid
gantt
    title TIẾN ĐỘ THỰC HIỆN DỰ ÁN QUẢN LÝ KÝ TÚC XÁ (6 SPRINT)
    dateFormat  YYYY-MM-DD
    section Chuẩn bị
    Khảo sát & Thiết kế CSDL (Tuần 1-2)    :done, prep, 2026-03-01, 14d
    section Phát triển Sprint
    Sprint 1: Cơ sở vật chất & Sơ đồ KTX  :active, sp1, after prep, 7d
    Sprint 2: Tuyển sinh & Xếp giường     :sp2, after sp1, 7d
    Sprint 3: Check-in, Bàn giao & Thu cọc:sp3, after sp2, 7d
    Sprint 4: Vận hành, Điểm danh & Báo hỏng:sp4, after sp3, 7d
    Sprint 5: Điện nước Bổ đầu người & VietQR:sp5, after sp4, 7d
    Sprint 6: Check-out, Báo cáo Công an & UAT:sp6, after sp5, 7d
```

| Sprint | Thời lượng | Trọng tâm bàn giao (Deliverables) | Giờ công |
|:---:|:---:|:---|:---:|
| **Sprint 1** | Tuần 3 | Nền tảng Auth RBAC, Quản lý Tòa/Phòng/Giường & Sơ đồ phòng trực quan (Matrix View) | **66h** |
| **Sprint 2** | Tuần 4 | Đợt tuyển sinh KTX, Chấm điểm ưu tiên tự động & Xếp giường thông minh không nhầm giới tính | **70h** |
| **Sprint 3** | Tuần 5 | Quy trình Nhận phòng (Check-in), Biên bản bàn giao tài sản điện tử & Quản lý tiền cọc thế chân | **54h** |
| **Sprint 4** | Tuần 6 | Vận hành hàng ngày: Bạn cùng phòng, Tạm vắng, Điểm danh giờ giới nghiêm 23h & Báo hỏng CSVC | **63h** |
| **Sprint 5** | Tuần 7 | Nghiệp vụ Điện - Nước: Bổ đầu người trong phòng, VietQR động gạch nợ 5s & Quản lý Công nợ | **68h** |
| **Sprint 6** | Tuần 8 | Chuyển phòng, Gia hạn, Trả phòng (Check-out) hoàn cọc, Báo cáo Tạm trú Công an & Dashboard | **60h** |
| | | **TỔNG CỘNG:** | **381h** |
