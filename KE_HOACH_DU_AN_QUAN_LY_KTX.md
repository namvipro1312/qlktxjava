# KẾ HOẠCH DỰ ÁN CHI TIẾT: HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ SINH VIÊN (DORMITORY MANAGEMENT SYSTEM - DMS)

---

## 1. TỔNG QUAN DỰ ÁN (PROJECT OVERVIEW)

### 1.1. Bối cảnh & Lý do thực hiện
Hiện nay tại nhiều trường đại học/cao đẳng, công tác quản lý ký túc xá (KTX) vẫn còn phụ thuộc nhiều vào sổ sách thủ công, bảng tính Excel rời rạc hoặc các phần mềm cũ kỹ, dẫn đến các bất cập:
- **Sinh viên**: Khó tiếp cận thông tin phòng trống, thủ tục đăng ký - gia hạn rườm rà, tra cứu hóa đơn điện nước và thanh toán bất tiện, việc gửi yêu cầu sửa chữa cơ sở vật chất (CSVC) chậm được giải quyết.
- **Ban Quản lý (BQL) KTX**: Tốn nhiều nhân lực xét duyệt hồ sơ, xếp phòng dễ xảy ra nhầm lẫn/trùng lặp, ghi chỉ số điện nước cuối tháng mất thời gian và dễ sai sót, khó khăn trong việc đôn đốc và theo dõi công nợ, quản lý danh sách tạm trú phức tạp.
- **Nhà trường**: Thiếu hệ thống báo cáo thống kê trực quan theo thời gian thực về tỷ lệ lấp đầy phòng, doanh thu - chi phí và tình hình an ninh trật tự.

### 1.2. Mục tiêu dự án
- Xây dựng một **Website quản lý ký túc xá hiện đại, trực quan, bảo mật và dễ sử dụng**.
- Số hóa 100% quy trình: Đăng ký phòng $\rightarrow$ Xét duyệt $\rightarrow$ Xếp phòng $\rightarrow$ Ký hợp đồng $\rightarrow$ Quản lý lưu trú & cơ sở vật chất $\rightarrow$ Tính tiền điện/nước/dịch vụ $\rightarrow$ Thanh toán $\rightarrow$ Gia hạn/Trả phòng.
- Giảm thiểu 70% thời gian xử lý thủ tục hành chính cho Ban Quản lý và mang lại trải nghiệm tiện ích cho sinh viên.

---

## 2. ĐỐI TƯỢNG NGƯỜI DÙNG & MA TRẬN PHÂN QUYỀN (RBAC)

Hệ thống được thiết kế với 3 nhóm người dùng chính:

| Nhóm người dùng (Actor) | Mô tả vai trò | Phạm vi chức năng chính |
| :--- | :--- | :--- |
| **Sinh viên (Student)** | Sinh viên đang học hoặc tân sinh viên có nhu cầu lưu trú | Đăng ký ở KTX, chọn nguyện vọng loại phòng, theo dõi trạng thái hồ sơ, xem hợp đồng, tra cứu hóa đơn & thanh toán trực tuyến, báo hỏng CSVC, gửi đơn gia hạn/trả phòng/chuyển phòng, nhận thông báo. |
| **Ban Quản lý / Quản trị viên (Admin / Manager)** | Cán bộ quản lý tòa nhà, nhân viên tiếp nhận và lãnh đạo KTX | Cấu hình tòa/tầng/phòng/giường, duyệt đơn đăng ký, xếp phòng (tự động/thủ công), quản lý hồ sơ sinh viên, nhập chỉ số điện nước & phát hành hóa đơn, xử lý yêu cầu sửa chữa, quản lý vi phạm nội quy, xem Dashboard thống kê. |
| **Nhân viên Kỹ thuật / Bảo vệ (Staff / Technician)** | Đội ngũ kỹ thuật tòa nhà và bảo vệ | Tiếp nhận & cập nhật tiến độ sửa chữa CSVC, kiểm tra an ninh ra vào, ghi nhận vi phạm giờ giấc/nội quy KTX. |

---

## 3. ĐẶC TẢ YÊU CẦU CHỨC NĂNG (FUNCTIONAL REQUIREMENTS)

### 3.1. Phân hệ Dành cho Sinh viên (Student Portal)
1. **Đăng nhập & Tài khoản cá nhân**:
   - Đăng nhập qua tài khoản trường (SSO/Google/Email sinh viên) hoặc tài khoản được cấp.
   - Cập nhật hồ sơ cá nhân (thông tin liên hệ, đối tượng ưu tiên: con thương binh, vùng sâu vùng xa, hoàn cảnh khó khăn...).
2. **Đăng ký nội trú & Chọn phòng**:
   - Xem danh sách tòa nhà, loại phòng (phòng 4 người, 6 người, 8 người, phòng VIP/tiêu chuẩn, nam/nữ, tiện ích đi kèm).
   - Xem số giường còn trống theo thời gian thực.
   - Nộp đơn đăng ký kèm minh chứng đối tượng ưu tiên (file ảnh/PDF).
   - Theo dõi tiến độ duyệt đơn qua từng bước (Chờ duyệt $\rightarrow$ Đã duyệt $\rightarrow$ Đã phân phòng $\rightarrow$ Hoàn tất nhận phòng).
3. **Quản lý Hợp đồng & Lưu trú**:
   - Xem hợp đồng điện tử theo học kỳ/năm học, quy định KTX.
   - Đăng ký chuyển phòng, gia hạn hợp đồng, báo trả phòng/rời KTX.
   - Khai báo tạm vắng khi về quê/đi thực tập.
4. **Hóa đơn & Thanh toán trực tuyến**:
   - Nhận thông báo tự động khi có hóa đơn mới (tiền phòng, điện, nước, internet, vệ sinh).
   - Xem chi tiết chỉ số điện/nước cũ - mới, công thức tính lũy tiến, ảnh chụp công tơ (nếu có).
   - Thanh toán qua mã QR động (VietQR / VNPay / MoMo) với cú pháp nhận diện tự động gạch nợ.
   - Lịch sử giao dịch và biên lai thu tiền điện tử.
5. **Báo cáo sự cố & Đánh giá dịch vụ**:
   - Gửi phiếu yêu cầu sửa chữa (bóng đèn cháy, vòi nước rò rỉ, điều hòa hỏng...) kèm hình ảnh/video mô tả.
   - Theo dõi trạng thái sửa chữa: Chờ tiếp nhận $\rightarrow$ Đang xử lý $\rightarrow$ Đã hoàn thành.
   - Đánh giá chất lượng phục vụ của kỹ thuật viên.
6. **Bảng tin & Thông báo**:
   - Xem các thông báo chung từ BQL: lịch cúp điện/nước, lịch kiểm tra phòng, sinh hoạt KTX, quy định an ninh trật tự.

---

### 3.2. Phân hệ Quản trị & Ban Quản lý (Admin Portal)
1. **Quản lý Cơ sở vật chất & Phòng ở (Room & Asset Management)**:
   - Quản lý danh mục Ký túc xá: Tòa nhà (Block A, B, C...) $\rightarrow$ Tầng (Floor) $\rightarrow$ Phòng (Room) $\rightarrow$ Giường (Bed).
   - Cấu hình loại phòng, đơn giá phòng/kỳ, tiện nghi đi kèm (điều hòa, bình nóng lạnh, bàn học).
   - Quản lý tài sản trang thiết bị theo từng phòng (mã tài sản, tình trạng sử dụng, lịch bảo trì).
2. **Quản lý Tuyển sinh & Xét duyệt hồ sơ (Application & Allocation)**:
   - Thiết lập các đợt mở đăng ký KTX theo kỳ/năm học.
   - Tiêu chí chấm điểm ưu tiên tự động (dựa trên hộ nghèo, con thương binh, sinh viên năm nhất, điểm rèn luyện).
   - Công cụ xếp phòng:
     - Xếp phòng tự động (Auto-allocation) dựa trên giới tính, ngành học, lớp hoặc nguyện vọng.
     - Xếp phòng thủ công (kéo thả hoặc chọn trực tiếp sinh viên vào giường trống).
   - In ấn biên bản bàn giao phòng và thẻ ra vào KTX.
3. **Quản lý Hợp đồng & Hồ sơ sinh viên (Student Directory & Contracts)**:
   - Hồ sơ điện tử lưu trữ đầy đủ: Thông tin liên lạc, người thân khẩn cấp, biển số xe gửi KTX.
   - Quản lý tình trạng cư trú (Đang ở, tạm vắng, chuyển phòng, đã hủy).
   - Xuất dữ liệu danh sách tạm trú gửi Công an địa phương theo mẫu chuẩn (Excel/PDF).
4. **Quản lý Điện - Nước & Dịch vụ (Utility & Billing)**:
   - Giao diện nhập chỉ số điện, nước hàng tháng theo từng phòng (hỗ trợ nhập tay nhanh, import Excel, hoặc nhập qua app di động).
   - Cấu hình biểu giá linh hoạt (giá cố định, giá bậc thang theo quy định nhà nước/trường).
   - Sinh hóa đơn tự động hàng loạt chỉ với 1 cú click.
   - Quản lý trạng thái thanh toán (Chưa thanh toán, Đã thanh toán, Nợ quá hạn).
   - Tự động gửi thông báo/nhắc nợ qua Email/Hệ thống khi đến hạn.
5. **Quản lý Sự cố & Bảo trì (Maintenance Management)**:
   - Tiếp nhận danh sách ticket báo hỏng từ sinh viên.
   - Phân công kỹ thuật viên phụ trách, đặt mức độ ưu tiên (Khẩn cấp, Trung bình, Thấp).
   - Ghi nhận chi phí vật tư thay thế (nếu do lỗi sử dụng cần trừ vào tiền cọc sinh viên).
6. **Quản lý Kỷ luật & Vi phạm Nội quy (Violations & Discipline)**:
   - Ghi nhận vi phạm: về muộn sau giờ giới nghiêm, nấu ăn sai quy định, hút thuốc, gây mất trật tự.
   - Trừ điểm rèn luyện nội trú, gửi cảnh cáo, lập biên bản đình chỉ/buộc thôi KTX.
7. **Báo cáo Thống kê & Dashboard Tổng quan (Analytics & Reporting)**:
   - Biểu đồ tỷ lệ lấp đầy phòng (Occupancy Rate) theo từng tòa.
   - Biểu đồ doanh thu tiền phòng, tiền điện, nước theo tháng/quý.
   - Danh sách công nợ quá hạn cần xử lý.
   - Thống kê tần suất hư hỏng tài sản để có kế hoạch bảo trì định kỳ.

---

## 4. ĐẶC TẢ YÊU CẦU PHI CHỨC NĂNG (NON-FUNCTIONAL REQUIREMENTS)

1. **Hiệu năng & Tải cao (Performance & Concurrency)**:
   - Thời gian phản hồi trang $< 1.5$ giây cho 95% yêu cầu.
   - Chịu tải tốt trong các đợt cao điểm mở cổng đăng ký KTX (đáp ứng 500 - 2,000 người dùng đồng thời - CCU mà không sập hệ thống).
2. **Bảo mật & An toàn dữ liệu (Security & Compliance)**:
   - Xác thực bằng JWT (JSON Web Token) kết hợp Refresh Token an toàn trong HTTP-only Cookie.
   - Mã hóa mật khẩu bằng bcrypt hoặc Argon2id.
   - Phân quyền nghiêm ngặt theo RBAC (Role-Based Access Control) ở cả Frontend (Route guard) và Backend (Middleware guard).
   - Phòng chống các lỗ hổng phổ biến: SQL Injection (dùng ORM/Prepared Statements), XSS, CSRF, Rate Limiting chống spam/DDoS.
   - Ghi nhật ký hệ thống (Audit Logs) cho các thao tác tài chính và thay đổi trạng thái sinh viên.
3. **Tính khả dụng & Trải nghiệm (Usability & Responsiveness)**:
   - Giao diện thiết kế theo chuẩn UI/UX hiện đại (Clean, Glassmorphism/Flat, Dark/Light mode linh hoạt).
   - Tương thích hoàn toàn trên Desktop, Tablet và Điện thoại di động (Responsive 100%).
4. **Khả năng sao lưu & Khôi phục (Backup & Disaster Recovery)**:
   - Tự động sao lưu cơ sở dữ liệu hàng ngày (Daily snapshot).

---

## 5. THIẾT KẾ KIẾN TRÚC HỆ THỐNG & TECH STACK ĐỀ XUẤT

### 5.1. Mô hình Kiến trúc
Hệ thống được xây dựng theo mô hình **Client-Server RESTful API (hoặc Modular Monolith)** giúp tách bạch giao diện và nghiệp vụ, dễ dàng phát triển mở rộng ứng dụng di động (Mobile App) trong tương lai.

```mermaid
graph TD
    subgraph Client ["Frontend Layer"]
        SV["Portal Sinh viên (Web/Mobile Responsive)"]
        Admin["Portal Ban Quản lý (Admin Dashboard)"]
    end

    subgraph Gateway ["API Gateway & Security"]
        Nginx["Reverse Proxy / Nginx"]
        AuthMid["Auth & RBAC Middleware (JWT)"]
    end

    subgraph ServiceLayer ["Backend Service Modules"]
        AuthMod["Auth & User Module"]
        RoomMod["Room & Building Module"]
        RegMod["Registration & Contract Module"]
        BillMod["Utility, Billing & Payment"]
        TicketMod["Maintenance Ticket Module"]
        NotifMod["Notification & Email Queue"]
    end

    subgraph DataLayer ["Data & Storage Layer"]
        Postgres[(Relational DB: PostgreSQL / MySQL)]
        Redis[(Cache & Rate Limit: Redis)]
        S3[("File Storage: Cloudinary / S3")]
    end

    SV --> Nginx
    Admin --> Nginx
    Nginx --> AuthMid
    AuthMid --> ServiceLayer
    ServiceLayer --> Postgres
    ServiceLayer --> Redis
    ServiceLayer --> S3
```

### 5.2. Công nghệ Đề xuất (Tech Stack)

| Thành phần | Lựa chọn Đề xuất (Khuyên dùng) | Lựa chọn Thay thế | Lý do lựa chọn |
| :--- | :--- | :--- | :--- |
| **Frontend** | **React.js / Next.js + TypeScript** | Vue.js (Nuxt) / Vite | Hệ sinh thái phong phú, SSR/SSG tốt, khả năng mở rộng cao, giao diện mượt mà |
| **UI Library** | **Tailwind CSS + Shadcn UI / Ant Design** | MUI (Material-UI) | Tốc độ dựng giao diện chuyên nghiệp cực nhanh, hỗ trợ đầy đủ Data Table, Modal, Form validation |
| **Backend** | **Node.js (NestJS / Express)** HOẶC **Java (Spring Boot)** | Python (FastAPI) / .NET 8 | NestJS có kiến trúc Module bài bản (Enterprise-ready), TypeScript đồng bộ từ Front sang Back |
| **Database** | **PostgreSQL** (hoặc **MySQL**) | MongoDB | Cơ sở dữ liệu quan hệ (RDBMS) chuẩn chỉ cho các bài toán phân phòng, tính tiền, ràng buộc toàn vẹn |
| **Cache & Queue** | **Redis** | BullMQ | Quản lý token, caching phòng trống, queue gửi email hàng loạt và xử lý thanh toán |
| **Thanh toán QR**| **VietQR (SePay / PayOS API)** | VNPay / MoMo Gateway | Miễn phí, dễ tích hợp qua Webhook, quét mã QR ngân hàng tự động đối soát chính xác 100% |
| **Lưu trữ file**| **Cloudinary / AWS S3** | Local disk storage | Lưu trữ ảnh thẻ SV, ảnh hợp đồng, ảnh chụp đồng hồ điện nước và sự cố hư hỏng |

---

## 6. THIẾT KẾ CƠ SỞ DỮ LIỆU (DATABASE SCHEMA / ERD)

Dưới đây là thiết kế các bảng cốt lõi của hệ thống quản lý KTX:

```mermaid
erDiagram
    USERS ||--o| STUDENTS : has
    USERS ||--o{ NOTIFICATIONS : receives
    BUILDINGS ||--o{ ROOMS : contains
    ROOM_TYPES ||--o{ ROOMS : defines
    ROOMS ||--o{ BEDS : contains
    BEDS ||--o| CONTRACTS : assigned_to
    STUDENTS ||--o{ REGISTRATIONS : submits
    STUDENTS ||--o{ CONTRACTS : signs
    CONTRACTS ||--o{ INVOICES : bills
    ROOMS ||--o{ UTILITY_METERS : tracks
    INVOICES ||--o{ INVOICE_DETAILS : includes
    INVOICES ||--o{ PAYMENTS : pays
    STUDENTS ||--o{ MAINTENANCE_TICKETS : creates
    ROOMS ||--o{ MAINTENANCE_TICKETS : has
    STUDENTS ||--o{ VIOLATIONS : recorded

    USERS {
        uuid id PK
        string email
        string password_hash
        string full_name
        string phone
        string role "ADMIN | STAFF | STUDENT"
        boolean is_active
        timestamp created_at
    }

    STUDENTS {
        uuid id PK
        uuid user_id FK
        string student_code UK "Mã sinh viên"
        string identity_card "Số CCCD"
        string gender "MALE | FEMALE"
        date date_of_birth
        string faculty "Khoa"
        string class_name "Lớp"
        string home_address "Quê quán"
        string priority_category "Đối tượng ưu tiên"
        string avatar_url
    }

    BUILDINGS {
        uuid id PK
        string name "Ký hiệu tòa: Tòa A1, Tòa B2"
        string gender_allowed "MALE | FEMALE | MIXED"
        int total_floors
        string description
    }

    ROOM_TYPES {
        uuid id PK
        string name "Phòng 4 người Standard / 6 người VIP"
        int capacity "Số lượng người tối đa"
        decimal base_price "Giá phòng mỗi tháng/kỳ"
        jsonb amenities "Tiện nghi: điều hòa, tủ lạnh..."
    }

    ROOMS {
        uuid id PK
        uuid building_id FK
        uuid room_type_id FK
        string room_number "Số phòng: 101, 204"
        int floor_number
        string status "AVAILABLE | FULL | MAINTENANCE"
    }

    BEDS {
        uuid id PK
        uuid room_id FK
        string bed_number "G1, G2, G3..."
        string status "EMPTY | OCCUPIED | RESERVED"
    }

    REGISTRATIONS {
        uuid id PK
        uuid student_id FK
        uuid semester_id FK
        uuid preferred_room_type_id FK
        string status "PENDING | APPROVED | REJECTED | CANCELLED"
        int priority_score "Điểm ưu tiên"
        text note
        timestamp created_at
    }

    CONTRACTS {
        uuid id PK
        string contract_code UK
        uuid student_id FK
        uuid bed_id FK
        date start_date
        date end_date
        decimal deposit_amount "Tiền cọc"
        decimal room_fee "Tiền phòng"
        string status "ACTIVE | EXPIRED | TERMINATED"
        timestamp signed_at
    }

    UTILITY_METERS {
        uuid id PK
        uuid room_id FK
        string billing_month "YYYY-MM"
        int electricity_old
        int electricity_new
        int water_old
        int water_new
        string meter_image_url
        uuid recorded_by FK
        timestamp recorded_at
    }

    INVOICES {
        uuid id PK
        string invoice_code UK
        uuid contract_id FK
        uuid room_id FK
        string billing_period "2026-10"
        decimal total_amount
        date due_date
        string status "UNPAID | PAID | OVERDUE"
    }

    PAYMENTS {
        uuid id PK
        uuid invoice_id FK
        decimal amount
        string payment_method "VIETQR | VNPAY | CASH"
        string transaction_code
        timestamp paid_at
        string status "SUCCESS | FAILED"
    }

    MAINTENANCE_TICKETS {
        uuid id PK
        uuid student_id FK
        uuid room_id FK
        string title
        text description
        string image_url
        string priority "LOW | MEDIUM | HIGH | URGENT"
        string status "OPEN | IN_PROGRESS | RESOLVED | CLOSED"
        uuid assigned_technician_id FK
        timestamp resolved_at
    }

    VIOLATIONS {
        uuid id PK
        uuid student_id FK
        string violation_type "LATE_ENTRY | NOISE | COOKING | OTHER"
        text description
        int penalty_points
        date penalty_date
    }
```

---

## 7. CÁC QUY TRÌNH NGHIỆP VỤ CỐT LÕI (CORE BUSINESS WORKFLOWS)

### 7.1. Quy trình Đăng ký & Xếp phòng KTX

```mermaid
sequenceDiagram
    autonumber
    actor SV as Sinh viên
    participant Web as Cổng Web KTX
    participant API as Backend Server
    participant DB as Database
    actor BQL as Cán bộ BQL

    SV->>Web: Đăng nhập & xem danh sách phòng còn chỗ
    SV->>Web: Điền đơn đăng ký KTX + Upload minh chứng ưu tiên
    Web->>API: Gửi form đăng ký
    API->>DB: Lưu đơn đăng ký (Trạng thái: PENDING)
    API-->>SV: Thông báo nộp đơn thành công

    Note over BQL,API: Đợt xét duyệt hồ sơ
    BQL->>Web: Xem danh sách đơn đăng ký & điểm ưu tiên
    BQL->>Web: Bấm duyệt hồ sơ (hoặc Chạy thuật toán xếp tự động)
    Web->>API: Cập nhật APPROVED & phân bổ Giường (BED)
    API->>DB: Khóa giường (RESERVED) & tạo Hợp đồng tạm
    API-->>SV: Gửi Email / Thông báo trúng tuyển KTX kèm thời hạn nộp cọc

    SV->>Web: Xác nhận nhận phòng & Nộp cọc qua QR Code
    API->>DB: Chuyển Bed sang OCCUPIED, kích hoạt CONTRACT (ACTIVE)
    BQL->>SV: Bàn giao chìa khóa & cơ sở vật chất tại phòng
```

### 7.2. Quy trình Ghi chỉ số Điện Nước & Thu tiền Tự động

```mermaid
sequenceDiagram
    autonumber
    actor CB as Cán bộ Kỹ thuật
    participant App as Hệ thống Web/App
    participant API as Backend Server
    participant Bank as Cổng Ngân hàng (VietQR/Webhook)
    actor SV as Sinh viên

    CB->>App: Nhập chỉ số điện, nước đầu - cuối tháng của từng phòng
    App->>API: Gửi số liệu đo đạc
    API->>API: Tính lượng tiêu thụ & Áp dụng biểu giá lũy tiến
    API->>API: Tự động tạo Hóa đơn (INVOICE) cho từng phòng/sinh viên
    API-->>SV: Gửi thông báo kèm Link thanh toán mã VietQR động

    SV->>App: Mở hóa đơn, quét mã QR thanh toán trên App Ngân hàng
    Bank->>API: Webhook gửi tín hiệu thanh toán thành công
    API->>API: Kiểm tra mã hóa đơn, số tiền $\rightarrow$ Đối soát tự động
    API->>API: Đánh dấu hóa đơn: PAID
    API-->>SV: Cập nhật hóa đơn Đã thanh toán & gửi biên lai điện tử
```

---

## 8. LỘ TRÌNH TRIỂN KHAI DỰ ÁN CHI TIẾT (WBS & ROADMAP - 12 TUẦN)

Kế hoạch được chia làm **6 giai đoạn** chuẩn theo mô hình Scrum/Agile trong 12 tuần:

```
[Tuần 1-2] Khảo sát & Thiết kế UI/DB
   ├── [Tuần 3-4] Nền tảng Core, Auth & RBAC
   │      ├── [Tuần 5-6] Quản lý Phòng ở, Sinh viên & Đăng ký
   │      │      ├── [Tuần 7-8] Quản lý Điện nước, Hóa đơn & QR Pay
   │      │      │      ├── [Tuần 9-10] Sự cố, Vi phạm, Báo cáo & Dashboard
   │      │      │      │      └── [Tuần 11-12] Testing, Deploy & Nghiệm thu
```

### Chi tiết từng giai đoạn:

| Giai đoạn | Thời gian | Nhiệm vụ chi tiết | Kết quả đầu ra (Deliverables) |
| :--- | :---: | :--- | :--- |
| **Giai đoạn 1: Khảo sát & Thiết kế** | Tuần 1 - 2 | - Khảo sát quy trình thực tế của KTX.<br>- Hoàn thiện tài liệu đặc tả yêu cầu (SRS).<br>- Thiết kế Database Schema (ERD chuẩn).<br>- Thiết kế Wireframe & UI Prototype trên Figma. | Tài liệu SRS, File thiết kế Figma, Script khởi tạo Database Schema. |
| **Giai đoạn 2: Khởi tạo & Core Auth** | Tuần 3 - 4 | - Setup Repo Frontend (React/Next.js) & Backend (NestJS/Express/Java).<br>- Cấu hình Docker, Database Postgres, Redis.<br>- Xây dựng module User, Role, Authentication (JWT, Refresh Token), RBAC Middleware.<br>- Dựng Layout chuẩn: Sidebar, Navbar, Breadcrumbs cho Admin & Portal Sinh viên. | Khung dự án chạy mượt mà, Đăng ký/Đăng nhập, phân quyền 3 roles hoàn tất. |
| **Giai đoạn 3: Phân hệ KTX & Đăng ký** | Tuần 5 - 6 | - CRUD Tòa nhà, Tầng, Loại phòng, Phòng, Giường.<br>- API danh mục phòng trống theo thời gian thực.<br>- Form đăng ký KTX cho sinh viên (kèm upload ảnh giấy tờ ưu tiên).<br>- Giao diện duyệt đơn & thuật toán gợi ý/xếp phòng.<br>- Sinh hợp đồng điện tử & biên bản nhận phòng. | Luồng đăng ký - duyệt - xếp phòng hoạt động trơn tru. |
| **Giai đoạn 4: Điện nước & Thanh toán** | Tuần 7 - 8 | - Form ghi chỉ số điện nước (hỗ trợ nhập theo bảng nhanh).<br>- Công thức tính tiền điện nước theo lũy tiến/định mức.<br>- Batch Job tự động xuất hóa đơn định kỳ ngày đầu tháng.<br>- Tích hợp cổng thanh toán VietQR / PayOS tự động nhận diện và gạch nợ qua Webhook. | Sinh hóa đơn tự động, quét mã QR trên điện thoại nhận tiền ngay lập tức. |
| **Giai đoạn 5: Tiện ích mở rộng & Thống kê** | Tuần 9 - 10 | - Phân hệ báo cáo hỏng hóc CSVC & phân công kỹ thuật.<br>- Quản lý vi phạm nội quy & điểm rèn luyện.<br>- Module gửi Thông báo chung (In-app + Email thông báo).<br>- Xây dựng Dashboard thống kê (Biểu đồ doanh thu, tỷ lệ lấp đầy, danh sách nợ).<br>- Tính năng xuất file Excel báo cáo tạm trú. | Đầy đủ toàn bộ chức năng theo yêu cầu đề bài. |
| **Giai đoạn 6: Kiểm thử, Tối ưu & Triển khai** | Tuần 11 - 12 | - Viết Unit test & Integration test cho các luồng thanh toán, xếp phòng.<br>- Test bảo mật (Pen-test cơ bản, XSS, SQLi, Rate limiting).<br>- UAT (User Acceptance Testing) - mời sinh viên và cán bộ dùng thử.<br>- Tối ưu tốc độ tải trang, caching Redis.<br>- Triển khai lên Production (VPS / Cloud / Docker / CI-CD).<br>- Viết Báo cáo tổng kết đồ án & Slide thuyết trình. | Hệ thống hoạt động online 100%, Báo cáo đồ án hoàn chỉnh. |

---

## 9. ĐỀ XUẤT PHÂN CÔNG NHIỆM VỤ THEO NHÓM (TEAM STRUCTURE)

Nếu triển khai theo nhóm đồ án (khoảng 3 - 4 thành viên):

- **Thành viên 1 (Team Leader & Fullstack/Backend Lead)**:
  - Phụ trách kiến trúc hệ thống, thiết kế Database.
  - Xây dựng Module Auth, RBAC, Cấu hình Tòa/Phòng/Giường.
  - Tích hợp cổng thanh toán VietQR và Webhook đối soát tự động.
  - Triển khai Docker, CI/CD lên server.
- **Thành viên 2 (Backend & Database Developer)**:
  - Xây dựng module Tuyển sinh & Thuật toán xét duyệt xếp phòng.
  - Xây dựng module Điện - Nước, Tính tiền lũy tiến, Xuất hóa đơn định kỳ.
  - Xây dựng module Thống kê, Báo cáo & Xuất dữ liệu Excel/PDF.
  - Viết Unit Test cho các API nghiệp vụ quan trọng.
- **Thành viên 3 (Frontend Lead & UI/UX)**:
  - Thiết kế Design System, Component Library (Tailwind + Shadcn/Antd).
  - Xây dựng toàn bộ giao diện Ban Quản trị (Admin Portal): Quản lý phòng, sơ đồ tầng trực quan, duyệt đơn, nhập số điện nước, Dashboard đồ thị.
- **Thành viên 4 (Frontend Developer & Tester)**:
  - Xây dựng toàn bộ giao diện Cổng Sinh viên (Student Portal): Đăng ký phòng, xem hợp đồng, tra cứu hóa đơn, quét mã thanh toán, gửi ticket sự cố.
  - Phụ trách viết kịch bản kiểm thử (Test Cases), tìm lỗi (Bug hunting) và hoàn thiện tài liệu hướng dẫn sử dụng.

---

## 10. QUẢN TRỊ RỦI RO & PHƯƠNG ÁN XỬ LÝ (RISK MANAGEMENT)

| STT | Rủi ro tiềm ẩn | Mức độ ảnh hưởng | Giải pháp phòng ngừa & khắc phục |
| :---: | :--- | :---: | :--- |
| **1** | **Nghẽn mạng khi mở đợt đăng ký phòng**: Hàng ngàn sinh viên truy cập cùng lúc gây quá tải DB hoặc trùng giường. | Cao | Sử dụng **Database Transaction** với khóa bi quan (`SELECT ... FOR UPDATE`) khi giữ giường; lưu cache danh sách phòng trống trên Redis; áp dụng hàng đợi (Queue) khi nộp đơn. |
| **2** | **Sai lệch chỉ số điện nước**: Cán bộ nhập nhầm số hoặc công thức tính tiền bị lỗi. | Trung bình | Kiểm tra validate phía client & server (chỉ số mới luôn $\ge$ chỉ số cũ); cảnh báo nếu lượng tiêu thụ vượt 200% so với tháng trước; cho phép đính kèm ảnh chụp công tơ để đối chiếu. |
| **3** | **Lỗi gạch nợ thanh toán**: Sinh viên chuyển khoản sai cú pháp hoặc ngân hàng trễ Webhook. | Trung bình | Tạo mã thanh toán động riêng biệt gắn trực tiếp vào QR Code; có chức năng kiểm tra thủ công bằng mã giao dịch và đối soát lịch sử giao dịch ngân hàng. |
| **4** | **Rò rỉ thông tin cá nhân sinh viên**: Lộ số điện thoại, CCCD, địa chỉ quê quán. | Nghiêm trọng | Phân quyền dữ liệu theo cấp bậc; che các ký tự nhạy cảm (masking số CCCD); chặn truy cập API ngoài phạm vi quyền hạn (IDOR prevention). |

---

## 11. BẢNG TIÊU CHÍ NGHIỆM THU DỰ ÁN (ACCEPTANCE CHECKLIST)

- [ ] **Giao diện**:
  - [ ] Hiển thị sơ đồ phòng ở trực quan dạng lưới (Grid/Matrix) theo từng tầng, màu sắc phân biệt rõ: Đang trống / Đầy / Đang bảo trì.
  - [ ] Thao tác mượt mà trên cả điện thoại di động và máy tính bàn.
- [ ] **Nghiệp vụ Đăng ký & Xếp phòng**:
  - [ ] Sinh viên nộp đơn đăng ký kèm giấy tờ thành công.
  - [ ] Admin duyệt và phân bổ giường chính xác, không xảy ra xung đột (conflict/overbooking).
- [ ] **Nghiệp vụ Tài chính - Dịch vụ**:
  - [ ] Nhập số điện nước nhanh, tính tiền chuẩn theo bậc thang.
  - [ ] Sinh viên quét mã QR hiển thị đúng số tiền và thông tin hóa đơn.
  - [ ] Nhận tiền thành công hệ thống tự động đổi trạng thái hóa đơn sang "Đã thanh toán" trong vòng dưới 10 giây.
- [ ] **Báo cáo sự cố**:
  - [ ] Sinh viên gửi ảnh hỏng hóc, kỹ thuật nhận được thông báo và cập nhật tiến độ xử lý.
- [ ] **Thống kê**:
  - [ ] Dashboard hiển thị trực quan tỷ lệ lấp đầy, doanh thu thu được và số tiền nợ chưa thu.

---

> 📄 *Tài liệu này được lập làm kim chỉ nam thực hiện dự án Xây dựng Website Quản lý Ký túc xá Sinh viên. Trong quá trình triển khai, nhóm có thể linh hoạt bổ sung hoặc tinh chỉnh các tính năng theo góp ý của giảng viên hướng dẫn hoặc đại diện Ban Quản lý KTX.*
