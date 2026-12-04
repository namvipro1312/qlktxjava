# PowerShell script to generate comprehensive Word (.docx) and PDF (.pdf) documents
$ErrorActionPreference = "Stop"

$htmlPath = "d:\kehoacktx\tai_lieu_ke_hoach_chuan.html"
$docxPath = "d:\kehoacktx\KE_HOACH_CHI_TIET_DU_AN_KTX.docx"
$pdfPath = "d:\kehoacktx\KE_HOACH_CHI_TIET_DU_AN_KTX.pdf"

$html = @"
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="utf-8">
<title>Kế Hoạch Chi Tiết Dự Án & Sprint - Quản Lý Ký Túc Xá Sinh Viên</title>
<style>
  @page 
    size: A4 portrait;
    margin: 20mm 15mm 20mm 20mm;
    mso-header-margin: 10mm;
    mso-footer-margin: 10mm;
  }
  
  body {
    font-family: "Segoe UI", Arial, Helvetica, sans-serif;
    font-size: 11pt;
    line-height: 1.5;
    color: #1e293b;
    background: #ffffff;
    margin: 0;
    padding: 0;
  }

  /* Cover Page */
  .cover-page {
    page-break-after: always;
    height: 100%;
    min-height: 800px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    text-align: center;
    padding-top: 40px;
    padding-bottom: 40px;
    border-bottom: 2px solid #e2e8f0;
  }
  
  .org-header {
    font-size: 13pt;
    font-weight: 700;
    text-transform: uppercase;
    color: #334155;
    letter-spacing: 0.5px;
    line-height: 1.4;
  }
  
  .org-sub {
    font-size: 11pt;
    font-weight: 600;
    color: #64748b;
    margin-top: 4px;
    border-bottom: 2px solid #cbd5e1;
    display: inline-block;
    padding-bottom: 8px;
    margin-bottom: 60px;
  }
  
  .doc-title-box {
    margin: 40px 0;
    padding: 30px 20px;
    background: #f8fafc;
    border-left: 6px solid #1e3a8a;
    border-right: 1px solid #e2e8f0;
    border-top: 1px solid #e2e8f0;
    border-bottom: 1px solid #e2e8f0;
    text-align: left;
  }

  .doc-badge {
    display: inline-block;
    background: #1e3a8a;
    color: #ffffff;
    font-size: 10pt;
    font-weight: 700;
    padding: 4px 12px;
    border-radius: 4px;
    text-transform: uppercase;
    margin-bottom: 12px;
  }

  .doc-title {
    font-size: 24pt;
    font-weight: 800;
    color: #1e3a8a;
    line-height: 1.25;
    margin: 0 0 10px 0;
  }

  .doc-subtitle {
    font-size: 14pt;
    font-weight: 600;
    color: #475569;
    margin: 0;
  }

  .meta-table {
    margin-top: 60px;
    width: 100%;
    border-collapse: collapse;
    font-size: 11pt;
    text-align: left;
  }

  .meta-table td {
    padding: 8px 12px;
    border: none;
  }

  .meta-label {
    width: 35%;
    font-weight: 700;
    color: #475569;
  }

  .meta-val {
    width: 65%;
    color: #0f172a;
    font-weight: 600;
  }

  /* Headings */
  h1 {
    color: #1e3a8a;
    font-size: 16pt;
    font-weight: 800;
    text-transform: uppercase;
    border-bottom: 2px solid #2563eb;
    padding-bottom: 6px;
    margin-top: 32px;
    margin-bottom: 16px;
    page-break-after: avoid;
  }

  h2 {
    color: #1d4ed8;
    font-size: 13pt;
    font-weight: 700;
    margin-top: 24px;
    margin-bottom: 12px;
    page-break-after: avoid;
  }

  h3 {
    color: #0f172a;
    font-size: 11.5pt;
    font-weight: 700;
    margin-top: 18px;
    margin-bottom: 8px;
    page-break-after: avoid;
  }

  h4 {
    color: #334155;
    font-size: 11pt;
    font-weight: 700;
    margin-top: 14px;
    margin-bottom: 6px;
    page-break-after: avoid;
  }

  p {
    margin: 0 0 10px 0;
    text-align: justify;
  }

  /* Callout boxes */
  .callout {
    background-color: #eff6ff;
    border-left: 4px solid #2563eb;
    padding: 12px 16px;
    margin: 14px 0;
    border-radius: 0 6px 6px 0;
    font-size: 10.5pt;
  }

  .callout-success {
    background-color: #ecfdf5;
    border-left: 4px solid #10b981;
    padding: 12px 16px;
    margin: 14px 0;
    border-radius: 0 6px 6px 0;
    font-size: 10.5pt;
  }

  .callout-warning {
    background-color: #fffbeb;
    border-left: 4px solid #f59e0b;
    padding: 12px 16px;
    margin: 14px 0;
    border-radius: 0 6px 6px 0;
    font-size: 10.5pt;
  }

  /* Tables */
  table {
    width: 100%;
    border-collapse: collapse;
    margin: 16px 0;
    font-size: 10pt;
    page-break-inside: auto;
  }

  tr {
    page-break-inside: avoid;
    page-break-after: auto;
  }

  th {
    background-color: #1e3a8a;
    color: #ffffff;
    font-weight: 700;
    text-align: left;
    padding: 8px 10px;
    border: 1px solid #1e3a8a;
  }

  td {
    padding: 7px 10px;
    border: 1px solid #cbd5e1;
    vertical-align: top;
  }

  tr:nth-child(even) td {
    background-color: #f8fafc;
  }

  .text-center {
    text-align: center;
  }

  .text-right {
    text-align: right;
  }

  .badge-p1 {
    display: inline-block;
    padding: 2px 8px;
    background-color: #fee2e2;
    color: #b91c1c;
    border-radius: 4px;
    font-weight: 700;
    font-size: 9pt;
  }

  .badge-p2 {
    display: inline-block;
    padding: 2px 8px;
    background-color: #fef3c7;
    color: #b45309;
    border-radius: 4px;
    font-weight: 700;
    font-size: 9pt;
  }

  .badge-p3 {
    display: inline-block;
    padding: 2px 8px;
    background-color: #e0f2fe;
    color: #0369a1;
    border-radius: 4px;
    font-weight: 700;
    font-size: 9pt;
  }

  .page-break {
    page-break-before: always;
  }

  ul, ol {
    margin: 0 0 12px 20px;
    padding: 0;
  }

  li {
    margin-bottom: 4px;
  }

  .card-us {
    background: #ffffff;
    border: 1px solid #cbd5e1;
    border-left: 5px solid #2563eb;
    border-radius: 4px;
    padding: 12px 14px;
    margin-bottom: 14px;
    page-break-inside: avoid;
  }

  .card-us-title {
    font-size: 11pt;
    font-weight: 700;
    color: #1e3a8a;
    margin-bottom: 6px;
  }

  .card-us-story {
    font-style: italic;
    color: #334155;
    margin-bottom: 8px;
    background: #f1f5f9;
    padding: 6px 10px;
    border-radius: 4px;
  }

  .sprint-header-box {
    background: linear-gradient(to right, #1e3a8a, #2563eb);
    color: #ffffff;
    padding: 12px 16px;
    border-radius: 4px;
    margin-top: 24px;
    margin-bottom: 12px;
    page-break-after: avoid;
  }

  .sprint-header-box h3 {
    color: #ffffff;
    margin: 0 0 4px 0;
  }

  .sprint-header-box p {
    color: #e2e8f0;
    margin: 0;
    font-size: 10pt;
  }
</style>
</head>
<body>

<!-- TRANG BÌA -->
<div class="cover-page">
  <div>
    <div class="org-header">BỘ GIÁO DỤC VÀ ĐÀO TẠO — TRƯỜNG ĐẠI HỌC</div>
    <div class="org-sub">BAN QUẢN LÝ KÝ TÚC XÁ & TRUNG TÂM CÔNG NGHỆ THÔNG TIN</div>
  </div>

  <div class="doc-title-box">
    <div class="doc-badge">Tài Liệu Đặc Tả & Kế Hoạch Bàn Giao Kỹ Thuật</div>
    <div class="doc-title">HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ SINH VIÊN</div>
    <div class="doc-subtitle">KẾ HOẠCH DỰ ÁN CHI TIẾT & SPRINT BACKLOG CHUẨN THỰC CHIẾN (DMS 2026)</div>
  </div>

  <div>
    <table class="meta-table">
      <tr>
        <td class="meta-label">Mã Dự án:</td>
        <td class="meta-val">DMS-PRO-2026</td>
      </tr>
      <tr>
        <td class="meta-label">Phương pháp phát triển:</td>
        <td class="meta-val">Agile Scrum (6 Sprint thực chiến — 381 Giờ công)</td>
      </tr>
      <tr>
        <td class="meta-label">Công nghệ nền tảng:</td>
        <td class="meta-val">Next.js / React, NestJS / Spring Boot, PostgreSQL, Redis, VietQR API</td>
      </tr>
      <tr>
        <td class="meta-label">Đối tượng thụ hưởng:</td>
        <td class="meta-val">Sinh viên nội trú, Ban Quản lý KTX, Đội ngũ Kỹ thuật & Bảo vệ tòa nhà</td>
      </tr>
      <tr>
        <td class="meta-label">Trạng thái phê duyệt:</td>
        <td class="meta-val">Phiên bản Chính thức (Ready for Implementation)</td>
      </tr>
      <tr>
        <td class="meta-label">Ngày phát hành:</td>
        <td class="meta-val">Tháng 10 / 2026</td>
      </tr>
    </table>
  </div>
</div>

<!-- MỤC LỤC & TỔNG QUAN -->
<div class="page-break"></div>

<h1>MỤC LỤC TÀI LIỆU</h1>
<ul>
  <li><strong>PHẦN I: TỔNG QUAN DỰ ÁN & MỤC TIÊU CHIẾN LƯỢC</strong>
    <ul>
      <li>1.1. Bối cảnh & Sự cần thiết đầu tư</li>
      <li>1.2. Mục tiêu định lượng dự án</li>
      <li>1.3. Ma trận phân quyền người dùng (RBAC 3 vai trò)</li>
    </ul>
  </li>
  <li><strong>PHẦN II: MA TRẬN CHỨC NĂNG & KIẾN TRÚC CÔNG NGHỆ</strong>
    <ul>
      <li>2.1. Bảng ma trận 21 chức năng chuẩn nghiệp vụ KTX Việt Nam</li>
      <li>2.2. Kiến trúc giải pháp kỹ thuật (Tech Stack)</li>
    </ul>
  </li>
  <li><strong>PHẦN III: ĐẶC TẢ CHI TIẾT 17 USER STORIES THỰC TẾ</strong>
    <ul>
      <li>3.1. Phân hệ Sinh viên Nội trú (US-01 đến US-08)</li>
      <li>3.2. Phân hệ Ban Quản lý / Điều hành KTX (US-09 đến US-15)</li>
      <li>3.3. Phân hệ Kỹ thuật viên & Bảo vệ an ninh (US-16, US-17)</li>
    </ul>
  </li>
  <li><strong>PHẦN IV: BẢNG PRODUCT BACKLOG CHUẨN THỰC CHIẾN</strong></li>
  <li><strong>PHẦN V: KẾ HOẠCH CHI TIẾT 6 SPRINT (SPRINT 1 ĐẾN SPRINT 6)</strong>
    <ul>
      <li>Sprint 1: Cơ sở vật chất, Cấu trúc KTX & Sơ đồ phòng trực quan (66h)</li>
      <li>Sprint 2: Đợt tuyển sinh, Chấm điểm ưu tiên tự động & Xếp giường thông minh (70h)</li>
      <li>Sprint 3: Quy trình Check-in, Biên bản bàn giao tài sản điện tử & Thu cọc (54h)</li>
      <li>Sprint 4: Vận hành thường nhật, Bạn cùng phòng, Tạm vắng & Điểm danh đêm (63h)</li>
      <li>Sprint 5: Nghiệp vụ Điện Nước bổ đầu người, VietQR gạch nợ tự động (68h)</li>
      <li>Sprint 6: Check-out hoàn cọc, Báo cáo Công an địa phương & UAT (60h)</li>
    </ul>
  </li>
  <li><strong>PHẦN VI: BẢNG TỔNG HỢP NGUỒN LỰC, ĐÁNH GIÁ TÍNH KHẢ THI & NGHIỆM THU</strong></li>
</ul>

<hr style="border: none; border-top: 1px solid #cbd5e1; margin: 24px 0;">

<h1>PHẦN I: TỔNG QUAN DỰ ÁN & MỤC TIÊU CHIẾN LƯỢC</h1>

<h2>1.1. Bối cảnh & Sự cần thiết đầu tư</h2>
<p>
  Hiện nay tại các trường đại học, học viện và cao đẳng tại Việt Nam, quy mô ký túc xá phục vụ từ vài ngàn đến hàng chục ngàn sinh viên nội trú. Tuy nhiên, công tác quản trị vẫn bộc lộ nhiều điểm nghẽn nghiêm trọng:
</p>
<ul>
  <li><strong>Tắc nghẽn trong xét duyệt và xếp phòng:</strong> Sinh viên phải xếp hàng nộp hồ sơ giấy; việc xét đối tượng chính sách ưu tiên và ghép phòng dễ nhầm lẫn giới tính, trùng lặp phòng hoặc thiếu minh bạch.</li>
  <li><strong>Tranh chấp khi bàn giao tài sản:</strong> Khi nhận phòng và khi sinh viên rời đi (Check-out), thiếu biên bản kiểm kê hiện trạng rõ ràng kèm hình ảnh dẫn đến tranh chấp đền bù tài sản và trừ tiền cọc.</li>
  <li><strong>Bài toán chia tiền điện nước:</strong> Kế toán KTX phải ghi chỉ số công tơ thủ công và chia tiền cho từng sinh viên trong phòng bằng Excel, rất tốn thời gian và dễ phát sinh khiếu nại. Thu tiền mặt gây ùn tắc tại văn phòng KTX.</li>
  <li><strong>An ninh trật tự & Nghĩa vụ pháp lý:</strong> Khó kiểm soát quân số ban đêm sau giờ giới nghiêm (23h00), không nắm bắt kịp thời ai về quê, ai vắng mặt; xuất danh sách khai báo tạm trú gửi Công an địa phương mất nhiều ngày soạn thảo thủ công.</li>
</ul>

<h2>1.2. Mục tiêu định lượng dự án</h2>
<div class="callout-success">
  <strong>Mục tiêu cốt lõi:</strong> Số hóa 100% vòng đời lưu trú của sinh viên: Đăng ký xét tuyển &rarr; Chấm điểm ưu tiên &rarr; Xếp giường thông minh &rarr; Nhận phòng bàn giao tài sản &rarr; Lưu trú thường nhật &rarr; Thu tiền điện nước bổ đầu người qua VietQR tự động &rarr; Check-out quyết toán hoàn cọc &rarr; Báo cáo Công an phường.
</div>
<ul>
  <li>Giảm <strong>80%</strong> thời gian xét duyệt hồ sơ và xếp giường cho Ban Quản lý.</li>
  <li>Cắt giảm <strong>100%</strong> việc thu tiền mặt tại quầy thông qua quét mã VietQR động gạch nợ tự động trong 5 giây.</li>
  <li>Giải quyết <strong>100%</strong> bài toán chia tiền điện nước theo đầu người trong phòng minh bạch, chống thất thoát.</li>
  <li>Xuất báo cáo danh sách tạm trú chuẩn biểu mẫu Công an phường chỉ với <strong>1 cú nhấp chuột</strong>.</li>
</ul>

<h2>1.3. Ma trận phân quyền người dùng (RBAC)</h2>
<table>
  <thead>
    <tr>
      <th style="width: 25%;">Nhóm vai trò (Role)</th>
      <th style="width: 35%;">Đối tượng người dùng</th>
      <th style="width: 40%;">Phạm vi quyền hạn chính</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>STUDENT<br>(Sinh viên nội trú)</strong></td>
      <td>Sinh viên đang học hoặc tân sinh viên có nhu cầu lưu trú</td>
      <td>Đăng ký xét tuyển, nộp minh chứng ưu tiên, ký biên bản nhận phòng, xem bạn cùng phòng, xin tạm vắng, quét VietQR trả tiền điện nước, báo hỏng CSVC, xin gia hạn/chuyển/trả phòng.</td>
    </tr>
    <tr>
      <td><strong>ADMIN<br>(Ban Quản lý KTX)</strong></td>
      <td>Cán bộ quản lý tòa nhà, Kế toán, Trưởng ban QL KTX</td>
      <td>Cấu hình tòa/tầng/phòng/giường, duyệt hồ sơ, chạy thuật toán xếp phòng, ghi chỉ số điện nước, phát hành hóa đơn bổ đầu người, đối soát công nợ, duyệt hoàn cọc, xuất báo cáo Công an.</td>
    </tr>
    <tr>
      <td><strong>STAFF<br>(Kỹ thuật & Bảo vệ)</strong></td>
      <td>Đội ngũ kỹ thuật bảo trì tòa nhà và nhân viên bảo vệ KTX</td>
      <td>Tiếp nhận ticket báo hỏng, cập nhật vật tư sửa chữa, điểm danh phòng ban đêm bằng tablet, lập biên bản vi phạm nội quy, kiểm soát vé gửi xe máy.</td>
    </tr>
  </tbody>
</table>

<!-- PHẦN II -->
<div class="page-break"></div>

<h1>PHẦN II: MA TRẬN CHỨC NĂNG & KIẾN TRÚC CÔNG NGHỆ</h1>

<h2>2.1. Bảng ma trận 21 chức năng chuẩn thực tế KTX Việt Nam</h2>
<table>
  <thead>
    <tr>
      <th class="text-center" style="width: 5%;">STT</th>
      <th style="width: 22%;">Nhóm chức năng (Module)</th>
      <th style="width: 38%;">Mô tả nghiệp vụ thực tế</th>
      <th class="text-center" style="width: 12%;">Ưu tiên</th>
      <th class="text-center" style="width: 12%;">Sprint</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td class="text-center">1</td>
      <td><strong>Cơ sở vật chất KTX</strong></td>
      <td>Cấu hình Tòa nhà, Tầng, Loại phòng (4/6/8 người), Đơn giá, Chi tiết từng Giường</td>
      <td class="text-center"><span class="badge-p1">Rất cao</span></td>
      <td class="text-center">Sprint 1</td>
    </tr>
    <tr>
      <td class="text-center">2</td>
      <td><strong>Sơ đồ Matrix View</strong></td>
      <td>Sơ đồ lưới phòng theo tầng đổi màu theo thời gian thực (Trống, Kín, Bảo trì, Khóa)</td>
      <td class="text-center"><span class="badge-p1">Rất cao</span></td>
      <td class="text-center">Sprint 1</td>
    </tr>
    <tr>
      <td class="text-center">3</td>
      <td><strong>Định mức tài sản</strong></td>
      <td>Cấu hình danh mục tài sản chuẩn từng phòng: giường, tủ cá nhân, quạt, máy lạnh</td>
      <td class="text-center"><span class="badge-p2">Cao</span></td>
      <td class="text-center">Sprint 1</td>
    </tr>
    <tr>
      <td class="text-center">4</td>
      <td><strong>Nộp hồ sơ online</strong></td>
      <td>Mở đợt đăng ký KTX, sinh viên nộp nguyện vọng kèm ảnh CCCD & giấy tờ ưu tiên</td>
      <td class="text-center"><span class="badge-p1">Rất cao</span></td>
      <td class="text-center">Sprint 2</td>
    </tr>
    <tr>
      <td class="text-center">5</td>
      <td><strong>Chấm điểm ưu tiên</strong></td>
      <td>Tự động tính điểm chính sách: Hộ nghèo, con TB-LS, vùng sâu xa, điểm rèn luyện</td>
      <td class="text-center"><span class="badge-p1">Rất cao</span></td>
      <td class="text-center">Sprint 2</td>
    </tr>
    <tr>
      <td class="text-center">6</td>
      <td><strong>Xếp giường thông minh</strong></td>
      <td>Auto-allocation chuẩn giới tính tòa, ưu tiên cùng khoa/lớp; hỗ trợ kéo-thả thủ công</td>
      <td class="text-center"><span class="badge-p1">Rất cao</span></td>
      <td class="text-center">Sprint 2</td>
    </tr>
    <tr>
      <td class="text-center">7</td>
      <td><strong>Hợp đồng & Ký số</strong></td>
      <td>Hợp đồng lưu trú điện tử theo học kỳ, ký xác nhận cam kết nội quy trên web</td>
      <td class="text-center"><span class="badge-p2">Cao</span></td>
      <td class="text-center">Sprint 3</td>
    </tr>
    <tr>
      <td class="text-center">8</td>
      <td><strong>Check-in & Bàn giao</strong></td>
      <td>Kiểm kê tài sản phòng lúc dọn vào, chụp ảnh hiện trạng hỏng hóc từ trước & ký biên bản</td>
      <td class="text-center"><span class="badge-p1">Rất cao</span></td>
      <td class="text-center">Sprint 3</td>
    </tr>
    <tr>
      <td class="text-center">9</td>
      <td><strong>Tiền cọc & Đăng ký xe</strong></td>
      <td>Thu tiền cọc thế chân bảo đảm tài sản, cấp thẻ xe KTX và lưu biển số xe máy</td>
      <td class="text-center"><span class="badge-p2">Cao</span></td>
      <td class="text-center">Sprint 3</td>
    </tr>
    <tr>
      <td class="text-center">10</td>
      <td><strong>Bạn cùng phòng</strong></td>
      <td>Xem danh sách thành viên trong phòng, số giường, sđt khẩn cấp, bầu trưởng phòng</td>
      <td class="text-center"><span class="badge-p3">Trung bình</span></td>
      <td class="text-center">Sprint 4</td>
    </tr>
    <tr>
      <td class="text-center">11</td>
      <td><strong>Khai báo tạm vắng</strong></td>
      <td>Sinh viên nộp đơn online xin về quê / thực tập; bảo vệ tra cứu quân số ban đêm</td>
      <td class="text-center"><span class="badge-p2">Cao</span></td>
      <td class="text-center">Sprint 4</td>
    </tr>
    <tr>
      <td class="text-center">12</td>
      <td><strong>Điểm danh đêm (23h)</strong></td>
      <td>Bảo vệ dùng tablet điểm danh phòng sau giới nghiêm, lập biên bản vi phạm trừ ĐRL</td>
      <td class="text-center"><span class="badge-p2">Cao</span></td>
      <td class="text-center">Sprint 4</td>
    </tr>
    <tr>
      <td class="text-center">13</td>
      <td><strong>Báo hỏng & Nghiệm thu</strong></td>
      <td>Sinh viên chụp ảnh gửi ticket báo hỏng; Kỹ thuật sửa xong, sinh viên nghiệm thu chấm sao</td>
      <td class="text-center"><span class="badge-p2">Cao</span></td>
      <td class="text-center">Sprint 4</td>
    </tr>
    <tr>
      <td class="text-center">14</td>
      <td><strong>Ghi chỉ số Điện Nước</strong></td>
      <td>Nhập nhanh chỉ số phòng trên web hoặc Excel; validate cảnh báo tăng đột biến >150%</td>
      <td class="text-center"><span class="badge-p1">Rất cao</span></td>
      <td class="text-center">Sprint 5</td>
    </tr>
    <tr>
      <td class="text-center">15</td>
      <td><strong>Engine Bổ đầu người</strong></td>
      <td>Tính tiền lũy tiến bậc thang và TỰ ĐỘNG CHIA ĐỀU cho từng sinh viên thực tế trong phòng</td>
      <td class="text-center"><span class="badge-p1">Rất cao</span></td>
      <td class="text-center">Sprint 5</td>
    </tr>
    <tr>
      <td class="text-center">16</td>
      <td><strong>VietQR gạch nợ 5s</strong></td>
      <td>Sinh mã QR NAPAS247 động đúng số tiền lẻ, Webhook ngân hàng tự gạch nợ trong 5 giây</td>
      <td class="text-center"><span class="badge-p1">Rất cao</span></td>
      <td class="text-center">Sprint 5</td>
    </tr>
    <tr>
      <td class="text-center">17</td>
      <td><strong>Công nợ & Nhắc nợ</strong></td>
      <td>Quản lý tổng nợ theo tòa/phòng; cron job tự động gửi email/in-app nhắc nợ quá hạn</td>
      <td class="text-center"><span class="badge-p2">Cao</span></td>
      <td class="text-center">Sprint 5</td>
    </tr>
    <tr>
      <td class="text-center">18</td>
      <td><strong>Chuyển phòng & Gia hạn</strong></td>
      <td>Nộp đơn xin chuyển phòng còn giường trống hoặc đăng ký giữ chỗ học kỳ sau</td>
      <td class="text-center"><span class="badge-p2">Cao</span></td>
      <td class="text-center">Sprint 6</td>
    </tr>
    <tr>
      <td class="text-center">19</td>
      <td><strong>Check-out & Hoàn cọc</strong></td>
      <td>Đối chiếu tài sản lúc trả, cấn trừ tiền hỏng hóc & tiền điện nước lẻ ngày, hoàn cọc</td>
      <td class="text-center"><span class="badge-p2">Cao</span></td>
      <td class="text-center">Sprint 6</td>
    </tr>
    <tr>
      <td class="text-center">20</td>
      <td><strong>Báo cáo Tạm trú Công an</strong></td>
      <td>Xuất file Excel/PDF danh sách sinh viên tạm trú theo đúng mẫu chuẩn Công an phường</td>
      <td class="text-center"><span class="badge-p1">Rất cao</span></td>
      <td class="text-center">Sprint 6</td>
    </tr>
    <tr>
      <td class="text-center">21</td>
      <td><strong>Dashboard Quản trị</strong></td>
      <td>Biểu đồ tỷ lệ lấp đầy tòa nhà, doanh thu tiền phòng/điện nước, cảnh báo vi phạm</td>
      <td class="text-center"><span class="badge-p2">Cao</span></td>
      <td class="text-center">Sprint 6</td>
    </tr>
  </tbody>
</table>

<h2>2.2. Bảng kiến trúc công nghệ (Tech Stack)</h2>
<table>
  <thead>
    <tr>
      <th style="width: 25%;">Thành phần kiến trúc</th>
      <th style="width: 35%;">Công nghệ đề xuất</th>
      <th style="width: 40%;">Lợi ích thực tế & Tiêu chuẩn</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>Frontend Application</strong></td>
      <td>Next.js 14 / React 18 + Tailwind CSS</td>
      <td>Tốc độ cao (SSR/SSG), Responsive hoàn hảo cho Mobile (sinh viên và bảo vệ)</td>
    </tr>
    <tr>
      <td><strong>Backend API</strong></td>
      <td>NestJS (TypeScript) / Spring Boot</td>
      <td>Kiến trúc module chuẩn doanh nghiệp, Type-safety, bảo mật RBAC Guard</td>
    </tr>
    <tr>
      <td><strong>Cơ sở dữ liệu</strong></td>
      <td>PostgreSQL 16 + Redis Cache</td>
      <td>Đảm bảo ACID chặt chẽ cho tài chính và cọc; Redis cache sơ đồ phòng real-time</td>
    </tr>
    <tr>
      <td><strong>Thanh toán trực tuyến</strong></td>
      <td>VietQR NAPAS247 (SePay / PayOS API)</td>
      <td>Không phí trung gian, gạch nợ tức thì 5 giây qua Webhook, hỗ trợ mọi ngân hàng VN</td>
    </tr>
    <tr>
      <td><strong>Xử lý hàng đợi & Lịch trình</strong></td>
      <td>BullMQ + Redis</td>
      <td>Xử lý background job: quét nhắc nợ hàng loạt, gửi email hóa đơn, đối soát</td>
    </tr>
    <tr>
      <td><strong>Lưu trữ tệp hình ảnh</strong></td>
      <td>Cloudinary / AWS S3</td>
      <td>Lưu ảnh CCCD, ảnh công tơ điện nước, ảnh biên bản nhận phòng và ảnh sửa chữa</td>
    </tr>
  </tbody>
</table>

<!-- PHẦN III -->
<div class="page-break"></div>

<h1>PHẦN III: ĐẶC TẢ CHI TIẾT 17 USER STORIES THỰC TẾ</h1>

<div class="card-us">
  <div class="card-us-title">US-01: Đăng ký xét tuyển KTX & Nộp hồ sơ minh chứng ưu tiên online</div>
  <div class="card-us-story">Là một sinh viên, tôi muốn xem các loại phòng KTX còn chỗ và nộp đơn kèm ảnh CCCD, giấy chứng nhận ưu tiên online, để được xét tuyển minh bạch mà không cần nộp giấy tờ trực tiếp.</div>
  <strong>Acceptance Criteria:</strong>
  <ul>
    <li>Xem danh sách loại phòng còn chỗ thời gian thực theo giới tính (nam/nữ).</li>
    <li>Cho phép chọn nguyện vọng 1, nguyện vọng 2; upload file ảnh/PDF minh chứng (CCCD 2 mặt, sổ hộ nghèo, giấy con TB-LS).</li>
    <li>Sinh mã hồ sơ duy nhất, trạng thái tự động chuyển sang <code>Chờ xét duyệt</code>.</li>
  </ul>
</div>

<div class="card-us">
  <div class="card-us-title">US-02: Theo dõi tiến độ hồ sơ & Tra cứu kết quả phân phòng</div>
  <div class="card-us-story">Là một sinh viên, tôi muốn theo dõi tiến độ xét duyệt trực tuyến từng bước, để chủ động chuẩn bị đồ đạc và tài chính nhập KTX.</div>
  <strong>Acceptance Criteria:</strong>
  <ul>
    <li>Timeline hiển thị rõ ràng: Chờ duyệt &rarr; Đạt điểm chuẩn &rarr; Đã xếp phòng &rarr; Chờ nhận phòng.</li>
    <li>Khi trúng tuyển, hiển thị thông tin phòng: Tòa, Tầng, Số phòng, Vị trí Giường (tầng trên/dưới).</li>
    <li>Gửi email tự động kèm thông báo hạn chót đến làm thủ tục nhận phòng.</li>
  </ul>
</div>

<div class="card-us">
  <div class="card-us-title">US-03: Làm thủ tục Nhận phòng (Check-in) & Ký biên bản bàn giao tài sản online</div>
  <div class="card-us-story">Là một sinh viên đã trúng tuyển, khi đến nhận phòng, tôi muốn kiểm đếm danh mục tài sản trong phòng trên điện thoại và ký biên bản điện tử, để bảo vệ quyền lợi và tiền cọc sau này.</div>
  <strong>Acceptance Criteria:</strong>
  <ul>
    <li>Danh mục kiểm kê: Giường, tủ, bàn học, quạt, bóng đèn, chỉ số công tơ điện nước đầu kỳ.</li>
    <li>Cho phép chụp ảnh hiện trạng nếu đồ vật có vết xước hoặc hỏng từ trước để làm bằng chứng.</li>
    <li>Ký xác nhận điện tử trực tiếp trên màn hình, kích hoạt trạng thái <code>Đang lưu trú chính thức</code>.</li>
  </ul>
</div>

<div class="card-us">
  <div class="card-us-title">US-04: Xem danh sách Bạn cùng phòng & Thông tin phòng ở</div>
  <div class="card-us-story">Là một sinh viên đang ở KTX, tôi muốn xem thông tin các bạn cùng phòng (Họ tên, Khóa, Khoa, SĐT khẩn cấp, Trưởng phòng), để liên lạc, sinh hoạt và phân công vệ sinh phòng.</div>
  <strong>Acceptance Criteria:</strong>
  <ul>
    <li>Hiển thị danh sách thành viên cùng vị trí giường tương ứng trong phòng.</li>
    <li>Chỉ hiển thị thông tin sinh hoạt nội bộ (ẩn CCCD và các dữ liệu nhạy cảm).</li>
    <li>Hiển thị người đại diện Trưởng phòng (Room Leader).</li>
  </ul>
</div>

<div class="card-us">
  <div class="card-us-title">US-05: Khai báo Tạm vắng (Về quê / Thực tập / Nghỉ lễ)</div>
  <div class="card-us-story">Là một sinh viên nội trú, tôi muốn gửi đơn khai báo tạm vắng trực tuyến khi về quê, để BQL nắm quân số PCCC ban đêm và không bị phạt khi kiểm tra phòng.</div>
  <strong>Acceptance Criteria:</strong>
  <ul>
    <li>Form khai báo gồm: Ngày bắt đầu vắng, ngày dự kiến quay lại, lý do và SĐT liên lạc.</li>
    <li>Nộp đơn tức thì không cần giấy viết tay; Cán bộ bảo vệ tra cứu được danh sách vắng hợp lệ khi đi điểm danh đêm.</li>
  </ul>
</div>

<div class="card-us">
  <div class="card-us-title">US-06: Tra cứu Hóa đơn Điện - Nước bổ đầu người & Quét mã VietQR</div>
  <div class="card-us-story">Là một sinh viên, tôi muốn xem hóa đơn điện nước minh bạch của phòng mình và quét mã VietQR động để thanh toán gạch nợ tự động trong 5 giây mà không cần nộp tiền mặt.</div>
  <strong>Acceptance Criteria:</strong>
  <ul>
    <li>Hiển thị chỉ số công tơ cũ/mới, ảnh chụp đồng hồ, công thức bậc thang và số tiền đã được chia đều cho cá nhân.</li>
    <li>Sinh mã VietQR NAPAS247 động chứa chính xác số tiền lẻ và mã thanh toán.</li>
    <li>Quét chuyển khoản xong, trạng thái đổi ngay sang <code>ĐÃ THANH TOÁN</code> trong 5 giây kèm biên lai điện tử.</li>
  </ul>
</div>

<div class="card-us">
  <div class="card-us-title">US-07: Báo hỏng Cơ sở vật chất & Đánh giá chất lượng sửa chữa</div>
  <div class="card-us-story">Là một sinh viên, tôi muốn gửi yêu cầu sửa chữa thiết bị hỏng trong phòng kèm ảnh chụp hiện trạng, và đánh giá chất lượng phục vụ sau khi kỹ thuật sửa xong.</div>
  <strong>Acceptance Criteria:</strong>
  <ul>
    <li>Chọn loại thiết bị, mô tả sự cố, upload 1-3 ảnh chụp thực tế.</li>
    <li>Theo dõi trạng thái: Chờ tiếp nhận &rarr; Đã phân công kỹ thuật &rarr; Đang xử lý &rarr; Hoàn thành.</li>
    <li>Sinh viên bấm "Nghiệm thu đạt yêu cầu" và chấm sao (1 - 5 sao).</li>
  </ul>
</div>

<div class="card-us">
  <div class="card-us-title">US-08: Nộp đơn Chuyển phòng, Gia hạn kỳ mới hoặc Báo trả phòng (Check-out)</div>
  <div class="card-us-story">Là một sinh viên, tôi muốn gửi đơn xin chuyển phòng, gia hạn ở kỳ tiếp theo hoặc báo trả phòng hoàn cọc trực tiếp trên website trước thời hạn quy định.</div>
  <strong>Acceptance Criteria:</strong>
  <ul>
    <li>Đơn chuyển phòng: Chọn phòng còn giường trống thỏa mãn giới tính.</li>
    <li>Đơn gia hạn: Ưu tiên sinh viên đang ở đăng ký trước khi mở tuyển sinh mới.</li>
    <li>Đơn Check-out: Nhập ngày rời KTX và số tài khoản ngân hàng nhận lại tiền đặt cọc.</li>
  </ul>
</div>

<!-- US CHO ADMIN & STAFF -->
<div class="page-break"></div>

<div class="card-us">
  <div class="card-us-title">US-09: Cấu hình Hệ thống KTX & Sơ đồ Tòa - Tầng - Phòng - Giường (Matrix View)</div>
  <div class="card-us-story">Là một cán bộ Quản lý KTX, tôi muốn cấu hình toàn bộ ký túc xá (Tòa nam/nữ, tầng, phòng 4/6/8 người, giường và tài sản) dưới dạng sơ đồ lưới trực quan, để nắm bắt tức thì tình trạng lấp đầy.</div>
  <strong>Acceptance Criteria:</strong>
  <ul>
    <li>CRUD Tòa nhà, Tầng, Loại phòng, Đơn giá/kỳ, Giường cụ thể (Bed A, Bed B...).</li>
    <li>Sơ đồ Matrix Floorplan: Màu xanh (còn giường), Đỏ (kín), Vàng (bảo trì), Xám (khóa).</li>
    <li>Click xem chi tiết: ai đang ở giường nào, tình trạng đóng tiền điện nước tháng này.</li>
  </ul>
</div>

<div class="card-us">
  <div class="card-us-title">US-10: Quản lý Đợt xét tuyển, Chấm điểm ưu tiên tự động & Xếp giường</div>
  <div class="card-us-story">Là một cán bộ BQL, tôi muốn tạo đợt tuyển sinh, cấu hình chấm điểm ưu tiên và chạy thuật toán xếp giường tự động, để đảm bảo minh bạch và không bao giờ bị xếp nhầm giới tính hay trùng giường.</div>
  <strong>Acceptance Criteria:</strong>
  <ul>
    <li>Engine chấm điểm tự động: Con TB-LS (+30đ), Hộ nghèo (+25đ), Vùng sâu xa (+15đ), Năm nhất (+10đ).</li>
    <li>Thuật toán Auto-allocation tự động xếp từ điểm cao xuống thấp, chuẩn giới tính và ghép ưu tiên cùng khoa.</li>
    <li>Hỗ trợ công cụ xếp phòng thủ công kéo-thả (Drag & Drop) khi cần xử lý linh hoạt.</li>
  </ul>
</div>

<div class="card-us">
  <div class="card-us-title">US-11: Quản lý Quy trình Nhận phòng, Biên bản bàn giao tài sản & Thu cọc</div>
  <div class="card-us-story">Là một cán bộ tiếp nhận KTX, tôi muốn theo dõi danh sách sinh viên đến nhận phòng, kích hoạt biên bản bàn giao tài sản, ghi nhận tiền đặt cọc và cấp thẻ ra vào / đăng ký xe máy.</div>
  <strong>Acceptance Criteria:</strong>
  <ul>
    <li>Dashboard danh sách sinh viên chờ nhận phòng theo đợt.</li>
    <li>Ký điện tử biên bản bàn giao tài sản phòng; tự động sinh phiếu thu tiền cọc trách nhiệm (500k-1tr).</li>
    <li>Đăng ký biển số xe để liên kết dữ liệu với bảo vệ nhà xe.</li>
  </ul>
</div>

<div class="card-us">
  <div class="card-us-title">US-12: Nhập chỉ số Điện Nước theo phòng, Tự động Bổ đầu người & Phát hành Hóa đơn</div>
  <div class="card-us-story">Là một kế toán KTX, tôi muốn nhập chỉ số điện nước theo từng phòng (trên web hoặc Excel) để hệ thống tự động tính lũy tiến bậc thang và chia đều cho từng sinh viên trong phòng, phát hành hàng loạt trong 1 click.</div>
  <strong>Acceptance Criteria:</strong>
  <ul>
    <li>Nhập nhanh trên web hoặc import file Excel; validate cảnh báo đỏ nếu chỉ số tăng vọt >150%.</li>
    <li>Engine tự động tính: Tổng tiền phòng chia đều cho số sinh viên thực tế đang ở tại phòng.</li>
    <li>Phát hành hóa đơn hàng loạt: Tự động gửi email/in-app kèm mã VietQR đến từng sinh viên.</li>
  </ul>
</div>

<div class="card-us">
  <div class="card-us-title">US-13: Quản lý Công nợ, Đối soát thanh toán tự động & Đôn đốc nợ quá hạn</div>
  <div class="card-us-story">Là một kế toán KTX, tôi muốn theo dõi dòng tiền thanh toán thời gian thực, đối soát tự động qua Webhook ngân hàng, và lọc danh sách nợ quá hạn để gửi nhắc nợ tự động.</div>
  <strong>Acceptance Criteria:</strong>
  <ul>
    <li>Dashboard công nợ: Tổng phải thu, Đã thu, Còn nợ theo từng tòa/tầng/phòng.</li>
    <li>Webhook ngân hàng (SePay/PayOS) gạch nợ tự động trong 5 giây.</li>
    <li>Tự động quét gửi thông báo nhắc nợ sinh viên nợ quá 5 ngày; khóa gia hạn nếu nợ quá 15 ngày.</li>
  </ul>
</div>

<div class="card-us">
  <div class="card-us-title">US-14: Quy trình Trả phòng (Check-out), Kiểm kê trừ hao tổn & Quyết toán hoàn cọc</div>
  <div class="card-us-story">Là một cán bộ KTX, khi sinh viên rời đi, tôi muốn kiểm kê tài sản phòng đối chiếu lúc nhận, cấn trừ hư hại vào tiền cọc, chốt điện nước cuối cùng và xác nhận hoàn cọc về STK sinh viên.</div>
  <strong>Acceptance Criteria:</strong>
  <ul>
    <li>Check-out checklist so sánh trực tiếp với biên bản nhận phòng ban đầu.</li>
    <li>Ghi nhận chi phí hư hại (nếu có) &rarr; Tự động cấn trừ vào tiền cọc thế chân ban đầu.</li>
    <li>Xuất lệnh hoàn cọc chuyển khoản về ngân hàng của sinh viên; tự động cập nhật giường về trạng thái <code>TRỐNG</code>.</li>
  </ul>
</div>

<div class="card-us">
  <div class="card-us-title">US-15: Xuất Báo cáo Danh sách Tạm trú gửi Công an & Dashboard Quản trị</div>
  <div class="card-us-story">Là một Trưởng ban Quản lý KTX, tôi muốn xuất danh sách sinh viên đang cư trú theo đúng biểu mẫu khai báo tạm trú của Công an phường, cùng Dashboard thống kê lấp đầy phòng và doanh thu.</div>
  <strong>Acceptance Criteria:</strong>
  <ul>
    <li>Xuất file Excel/PDF chuẩn mẫu Công an: Họ tên, Giới tính, Ngày sinh, CCCD, Ngày cấp, Nơi cấp, Hộ khẩu thường trú, Phòng ở.</li>
    <li>Dashboard tỷ lệ lấp đầy theo từng tòa nhà và biểu đồ doanh thu theo tháng.</li>
  </ul>
</div>

<div class="card-us">
  <div class="card-us-title">US-16: Điểm danh Giờ giới nghiêm ban đêm (23h) & Ghi nhận Vi phạm Nội quy</div>
  <div class="card-us-story">Là một cán bộ bảo vệ / Quản lý tòa nhà, tôi muốn dùng máy tính bảng kiểm tra phòng sau 23h00, đối chiếu sinh viên đã xin tạm vắng và ghi nhận vắng không phép hoặc vi phạm nội quy.</div>
  <strong>Acceptance Criteria:</strong>
  <ul>
    <li>Màn hình điểm danh hiển thị danh sách phòng; sinh viên có đơn tạm vắng hiển thị nhãn xanh "Có phép".</li>
    <li>Đánh dấu nhanh 1-chạm: Có mặt / Vắng không phép / Về muộn sau giờ giới nghiêm.</li>
    <li>Lập biên bản vi phạm: Chọn lỗi, đính kèm ảnh chụp, tự động trừ điểm rèn luyện theo khung kỷ luật KTX.</li>
  </ul>
</div>

<div class="card-us">
  <div class="card-us-title">US-17: Tiếp nhận Ticket Báo hỏng, Cập nhật Vật tư & Hoàn thành Sửa chữa</div>
  <div class="card-us-story">Là một nhân viên kỹ thuật, tôi muốn nhận danh sách phiếu sửa chữa được phân công trên điện thoại, cập nhật tình trạng kiểm tra, ghi nhận vật tư thay thế và đánh dấu hoàn thành.</div>
  <strong>Acceptance Criteria:</strong>
  <ul>
    <li>Ticket phân công sắp xếp theo mức độ khẩn cấp (vỡ ống nước, chập điện ưu tiên hàng đầu).</li>
    <li>Cập nhật trạng thái: Đang xử lý &rarr; Đã sửa xong kèm ảnh chụp kết quả.</li>
    <li>Ghi nhận chi phí vật tư (nếu do sinh viên tự làm hỏng thì tích chọn "Trừ vào tiền cọc phòng").</li>
  </ul>
</div>

<!-- PHẦN IV -->
<div class="page-break"></div>

<h1>PHẦN IV: BẢNG PRODUCT BACKLOG CHUẨN THỰC CHIẾN</h1>

<table>
  <thead>
    <tr>
      <th class="text-center" style="width: 5%;">STT</th>
      <th class="text-center" style="width: 10%;">Mã US</th>
      <th style="width: 33%;">Tên Chức năng / User Story</th>
      <th class="text-center" style="width: 12%;">Độ ưu tiên</th>
      <th class="text-center" style="width: 8%;">Điểm (SP)</th>
      <th class="text-center" style="width: 12%;">Sprint</th>
      <th style="width: 20%;">Giá trị thực tế</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td class="text-center">1</td>
      <td class="text-center"><strong>US-09</strong></td>
      <td>Cấu hình KTX, Tòa - Tầng - Phòng - Giường & Sơ đồ Matrix View</td>
      <td class="text-center"><span class="badge-p1">P1 - Rất cao</span></td>
      <td class="text-center">5</td>
      <td class="text-center">Sprint 1</td>
      <td>Số hóa toàn bộ CSVC, quản lý tới từng chiếc giường</td>
    </tr>
    <tr>
      <td class="text-center">2</td>
      <td class="text-center"><strong>US-01</strong></td>
      <td>Đăng ký xét tuyển KTX & Nộp hồ sơ minh chứng ưu tiên online</td>
      <td class="text-center"><span class="badge-p1">P1 - Rất cao</span></td>
      <td class="text-center">5</td>
      <td class="text-center">Sprint 1</td>
      <td>Xóa bỏ hồ sơ giấy, minh bạch đối tượng ưu tiên</td>
    </tr>
    <tr>
      <td class="text-center">3</td>
      <td class="text-center"><strong>US-10</strong></td>
      <td>Quản lý Đợt xét tuyển, Chấm điểm ưu tiên tự động & Xếp giường</td>
      <td class="text-center"><span class="badge-p1">P1 - Rất cao</span></td>
      <td class="text-center">8</td>
      <td class="text-center">Sprint 2</td>
      <td>Loại bỏ gian lận xét duyệt, tự động hóa xếp giường</td>
    </tr>
    <tr>
      <td class="text-center">4</td>
      <td class="text-center"><strong>US-02</strong></td>
      <td>Theo dõi tiến độ hồ sơ & Tra cứu kết quả phân phòng</td>
      <td class="text-center"><span class="badge-p2">P2 - Cao</span></td>
      <td class="text-center">3</td>
      <td class="text-center">Sprint 2</td>
      <td>Sinh viên chủ động nắm bắt kết quả phòng ở</td>
    </tr>
    <tr>
      <td class="text-center">5</td>
      <td class="text-center"><strong>US-11</strong></td>
      <td>Quy trình Nhận phòng, Biên bản bàn giao tài sản & Thu cọc thế chân</td>
      <td class="text-center"><span class="badge-p1">P1 - Rất cao</span></td>
      <td class="text-center">5</td>
      <td class="text-center">Sprint 3</td>
      <td>Bảo vệ tài sản trường và quyền lợi cọc của SV</td>
    </tr>
    <tr>
      <td class="text-center">6</td>
      <td class="text-center"><strong>US-03</strong></td>
      <td>Thủ tục Nhận phòng (Check-in) & Ký bàn giao tài sản online</td>
      <td class="text-center"><span class="badge-p2">P2 - Cao</span></td>
      <td class="text-center">3</td>
      <td class="text-center">Sprint 3</td>
      <td>Sinh viên tự kiểm đếm đồ đạc khi dọn vào phòng</td>
    </tr>
    <tr>
      <td class="text-center">7</td>
      <td class="text-center"><strong>US-04</strong></td>
      <td>Xem danh sách Bạn cùng phòng & Thông tin phòng ở</td>
      <td class="text-center"><span class="badge-p3">P3 - Vừa</span></td>
      <td class="text-center">2</td>
      <td class="text-center">Sprint 4</td>
      <td>Kết nối bạn cùng phòng, tiện phân công vệ sinh</td>
    </tr>
    <tr>
      <td class="text-center">8</td>
      <td class="text-center"><strong>US-05</strong></td>
      <td>Khai báo Tạm vắng (Về quê / Thực tập / Nghỉ lễ)</td>
      <td class="text-center"><span class="badge-p2">P2 - Cao</span></td>
      <td class="text-center">3</td>
      <td class="text-center">Sprint 4</td>
      <td>Nắm bắt quân số ban đêm, phục vụ an toàn PCCC</td>
    </tr>
    <tr>
      <td class="text-center">9</td>
      <td class="text-center"><strong>US-16</strong></td>
      <td>Điểm danh Giờ giới nghiêm ban đêm & Ghi nhận Vi phạm Nội quy</td>
      <td class="text-center"><span class="badge-p2">P2 - Cao</span></td>
      <td class="text-center">5</td>
      <td class="text-center">Sprint 4</td>
      <td>Công cụ cho bảo vệ đi kiểm tra sau 23h</td>
    </tr>
    <tr>
      <td class="text-center">10</td>
      <td class="text-center"><strong>US-07</strong></td>
      <td>Báo hỏng Cơ sở vật chất & Đánh giá chất lượng sửa chữa</td>
      <td class="text-center"><span class="badge-p2">P2 - Cao</span></td>
      <td class="text-center">3</td>
      <td class="text-center">Sprint 4</td>
      <td>Sinh viên báo hỏng kèm ảnh trực tiếp trên app</td>
    </tr>
    <tr>
      <td class="text-center">11</td>
      <td class="text-center"><strong>US-17</strong></td>
      <td>Tiếp nhận Ticket Báo hỏng, Cập nhật Vật tư & Sửa chữa</td>
      <td class="text-center"><span class="badge-p2">P2 - Cao</span></td>
      <td class="text-center">3</td>
      <td class="text-center">Sprint 4</td>
      <td>Số hóa công việc của đội ngũ kỹ thuật KTX</td>
    </tr>
    <tr>
      <td class="text-center">12</td>
      <td class="text-center"><strong>US-12</strong></td>
      <td>Nhập chỉ số Điện Nước, Tự động Bổ đầu người & Ra hóa đơn</td>
      <td class="text-center"><span class="badge-p1">P1 - Rất cao</span></td>
      <td class="text-center">8</td>
      <td class="text-center">Sprint 5</td>
      <td>Tự động chia đều tiền điện nước cho sinh viên</td>
    </tr>
    <tr>
      <td class="text-center">13</td>
      <td class="text-center"><strong>US-06</strong></td>
      <td>Tra cứu Hóa đơn Điện Nước & Quét mã VietQR gạch nợ 5s</td>
      <td class="text-center"><span class="badge-p1">P1 - Rất cao</span></td>
      <td class="text-center">5</td>
      <td class="text-center">Sprint 5</td>
      <td>100% không tiền mặt, gạch nợ tự động 5 giây</td>
    </tr>
    <tr>
      <td class="text-center">14</td>
      <td class="text-center"><strong>US-13</strong></td>
      <td>Quản lý Công nợ, Đối soát thanh toán & Đôn đốc nợ quá hạn</td>
      <td class="text-center"><span class="badge-p2">P2 - Cao</span></td>
      <td class="text-center">5</td>
      <td class="text-center">Sprint 5</td>
      <td>Tự động hóa kế toán, giảm 90% nợ đọng KTX</td>
    </tr>
    <tr>
      <td class="text-center">15</td>
      <td class="text-center"><strong>US-08</strong></td>
      <td>Nộp đơn Chuyển phòng, Gia hạn kỳ mới hoặc Báo trả phòng</td>
      <td class="text-center"><span class="badge-p2">P2 - Cao</span></td>
      <td class="text-center">5</td>
      <td class="text-center">Sprint 6</td>
      <td>Giải quyết luân chuyển phòng và giữ chỗ học kỳ mới</td>
    </tr>
    <tr>
      <td class="text-center">16</td>
      <td class="text-center"><strong>US-14</strong></td>
      <td>Quy trình Check-out, Kiểm kê trừ hao tổn & Quyết toán hoàn cọc</td>
      <td class="text-center"><span class="badge-p2">P2 - Cao</span></td>
      <td class="text-center">5</td>
      <td class="text-center">Sprint 6</td>
      <td>Tránh thất thoát tài sản, hoàn cọc sòng phẳng</td>
    </tr>
    <tr>
      <td class="text-center">17</td>
      <td class="text-center"><strong>US-15</strong></td>
      <td>Báo cáo Danh sách Tạm trú Công an & Dashboard Quản trị</td>
      <td class="text-center"><span class="badge-p1">P1 - Rất cao</span></td>
      <td class="text-center">5</td>
      <td class="text-center">Sprint 6</td>
      <td>Bắt buộc pháp lý với Công an phường & Lãnh đạo</td>
    </tr>
    <tr style="font-weight: 700; background: #eff6ff;">
      <td colspan="4" class="text-right">TỔNG CỘNG STORY POINTS:</td>
      <td class="text-center">78 SP</td>
      <td colspan="2">6 Sprint (Tuần 3 &rarr; Tuần 8)</td>
    </tr>
  </tbody>
</table>

<!-- PHẦN V: CHI TIẾT CÁC SPRINT -->
<div class="page-break"></div>

<h1>PHẦN V: KẾ HOẠCH CHI TIẾT 6 SPRINT THỰC CHIẾN</h1>

<!-- SPRINT 1 -->
<div class="sprint-header-box">
  <h3>SPRINT 1: Cơ sở vật chất KTX, Cấu trúc Tòa/Phòng/Giường & Sơ đồ Matrix View</h3>
  <p>Thời lượng: 1 Tuần (Tuần 3) | Mục tiêu: Thiết lập hạ tầng Auth RBAC và số hóa toàn bộ danh mục CSVC ký túc xá.</p>
</div>
<table>
  <thead>
    <tr>
      <th class="text-center" style="width: 12%;">Mã Task</th>
      <th style="width: 48%;">Nội dung công việc chi tiết</th>
      <th class="text-center" style="width: 12%;">Thuộc US</th>
      <th style="width: 18%;">Vai trò</th>
      <th class="text-center" style="width: 10%;">Giờ</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td class="text-center">TS1-01</td>
      <td>Khởi tạo kiến trúc dự án: Frontend (Next.js), Backend (NestJS/Spring Boot), Docker Compose cho DB</td>
      <td class="text-center">Nền tảng</td>
      <td>DevOps / Lead</td>
      <td class="text-center">5h</td>
    </tr>
    <tr>
      <td class="text-center">TS1-02</td>
      <td>Thiết kế CSDL: `users`, `roles`, `buildings`, `floors`, `room_types`, `rooms`, `beds`, `standard_assets`</td>
      <td class="text-center">US-09</td>
      <td>Backend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS1-03</td>
      <td>API Đăng nhập, xác thực JWT (Access/Refresh Token), phân quyền 3 vai trò: STUDENT, ADMIN, STAFF</td>
      <td class="text-center">Nền tảng</td>
      <td>Backend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS1-04</td>
      <td>Xây dựng Layout Admin Portal & Layout Student Portal Responsive chuẩn di động</td>
      <td class="text-center">Nền tảng</td>
      <td>Frontend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS1-05</td>
      <td>API CRUD: Tòa nhà (quy định tòa nam/nữ), Loại phòng (4/6/8 người, giá tiền), Phòng và Giường chi tiết</td>
      <td class="text-center">US-09</td>
      <td>Backend Dev</td>
      <td class="text-center">7h</td>
    </tr>
    <tr>
      <td class="text-center">TS1-06</td>
      <td>API cấu hình Danh mục tài sản tiêu chuẩn phòng (giường, đệm, tủ đồ, quạt trần, máy lạnh, chìa khóa)</td>
      <td class="text-center">US-09</td>
      <td>Backend Dev</td>
      <td class="text-center">4h</td>
    </tr>
    <tr>
      <td class="text-center">TS1-07</td>
      <td>Giao diện Admin quản lý Tòa - Tầng - Phòng: Bộ lọc đa tiêu chí, Modal thêm/sửa nhanh</td>
      <td class="text-center">US-09</td>
      <td>Frontend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS1-08</td>
      <td>Sơ đồ phòng Matrix View: Lưới phòng đổi màu theo trạng thái (Xanh, Đỏ, Vàng, Xám); click xem từng giường</td>
      <td class="text-center">US-09</td>
      <td>Frontend Dev</td>
      <td class="text-center">8h</td>
    </tr>
    <tr>
      <td class="text-center">TS1-09</td>
      <td>Giao diện Sinh viên xem danh mục phòng còn giường trống theo giới tính, xem đơn giá & tiện ích</td>
      <td class="text-center">US-01</td>
      <td>Frontend Dev</td>
      <td class="text-center">5h</td>
    </tr>
    <tr>
      <td class="text-center">TS1-10</td>
      <td>Tích hợp upload ảnh/PDF minh chứng đối tượng ưu tiên (CCCD, sổ hộ nghèo) lên Cloudinary/S3</td>
      <td class="text-center">US-01</td>
      <td>Backend Dev</td>
      <td class="text-center">5h</td>
    </tr>
    <tr>
      <td class="text-center">TS1-11</td>
      <td>Unit test CRUD phòng/giường; Test phân quyền đúng role; Test sơ đồ ma trận</td>
      <td class="text-center">US-09</td>
      <td>Tester</td>
      <td class="text-center">5h</td>
    </tr>
    <tr>
      <td class="text-center">TS1-12</td>
      <td>Triển khai bản Demo Sprint 1 lên môi trường Staging nội bộ</td>
      <td class="text-center">Nền tảng</td>
      <td>DevOps</td>
      <td class="text-center">3h</td>
    </tr>
    <tr style="font-weight: 700; background: #eff6ff;">
      <td colspan="4" class="text-right">TỔNG CỘNG GIỜ CÔNG SPRINT 1:</td>
      <td class="text-center">66h</td>
    </tr>
  </tbody>
</table>

<!-- SPRINT 2 -->
<div class="sprint-header-box">
  <h3>SPRINT 2: Đợt Tuyển sinh, Chấm điểm Ưu tiên Tự động & Xếp giường Thông minh</h3>
  <p>Thời lượng: 1 Tuần (Tuần 4) | Mục tiêu: Tự động hóa xét duyệt hồ sơ, xếp giường chuẩn giới tính không nhầm lẫn.</p>
</div>
<table>
  <thead>
    <tr>
      <th class="text-center" style="width: 12%;">Mã Task</th>
      <th style="width: 48%;">Nội dung công việc chi tiết</th>
      <th class="text-center" style="width: 12%;">Thuộc US</th>
      <th style="width: 18%;">Vai trò</th>
      <th class="text-center" style="width: 10%;">Giờ</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td class="text-center">TS2-01</td>
      <td>Thiết kế CSDL: `admission_periods`, `applications`, `priority_criteria`</td>
      <td class="text-center">US-01, US-10</td>
      <td>Backend Dev</td>
      <td class="text-center">4h</td>
    </tr>
    <tr>
      <td class="text-center">TS2-02</td>
      <td>API Quản lý Đợt đăng ký KTX (cấu hình thời gian mở/đóng cổng, chỉ tiêu từng loại phòng)</td>
      <td class="text-center">US-10</td>
      <td>Backend Dev</td>
      <td class="text-center">5h</td>
    </tr>
    <tr>
      <td class="text-center">TS2-03</td>
      <td>API Sinh viên nộp đơn xét tuyển: Chọn 2 nguyện vọng, khai báo đối tượng ưu tiên & đính kèm hồ sơ</td>
      <td class="text-center">US-01</td>
      <td>Backend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS2-04</td>
      <td>Giao diện Form đăng ký KTX cho sinh viên (Validate client, wizard các bước, preview trước khi nộp)</td>
      <td class="text-center">US-01</td>
      <td>Frontend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS2-05</td>
      <td>Giao diện Sinh viên theo dõi timeline hồ sơ: Chờ duyệt &rarr; Đạt chuẩn &rarr; Đã xếp &rarr; Chờ nhận phòng</td>
      <td class="text-center">US-02</td>
      <td>Frontend Dev</td>
      <td class="text-center">5h</td>
    </tr>
    <tr>
      <td class="text-center">TS2-06</td>
      <td>Engine Chấm điểm ưu tiên tự động: TB-LS (+30đ), Hộ nghèo (+25đ), Vùng sâu (+15đ), Năm nhất (+10đ)</td>
      <td class="text-center">US-10</td>
      <td>Backend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS2-07</td>
      <td>Giao diện Admin duyệt hồ sơ: Danh sách tự sắp theo điểm từ cao xuống thấp, xem ảnh inline, duyệt hàng loạt</td>
      <td class="text-center">US-10</td>
      <td>Frontend Dev</td>
      <td class="text-center">7h</td>
    </tr>
    <tr>
      <td class="text-center">TS2-08</td>
      <td>Thuật toán Auto-allocation: Phân bổ sinh viên trúng tuyển vào giường trống đúng giới tính, ghép cùng khoa</td>
      <td class="text-center">US-10</td>
      <td>Backend Dev</td>
      <td class="text-center">8h</td>
    </tr>
    <tr>
      <td class="text-center">TS2-09</td>
      <td>Công cụ Xếp giường thủ công (Manual Allocation): Kéo thả (Drag & Drop) sinh viên vào giường trên sơ đồ</td>
      <td class="text-center">US-10</td>
      <td>Frontend Dev</td>
      <td class="text-center">8h</td>
    </tr>
    <tr>
      <td class="text-center">TS2-10</td>
      <td>Gửi Email tự động thông báo trúng tuyển kèm thông tin phòng cấp và thời hạn làm thủ tục nhận phòng</td>
      <td class="text-center">US-02, US-10</td>
      <td>Backend Dev</td>
      <td class="text-center">5h</td>
    </tr>
    <tr>
      <td class="text-center">TS2-11</td>
      <td>Kiểm thử luồng tuyển sinh; đảm bảo tuyệt đối không nhầm giới tính tòa/phòng và không trùng giường</td>
      <td class="text-center">US-01, US-10</td>
      <td>Tester</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS2-12</td>
      <td>Tối ưu hiệu năng phân bổ phòng khi có 1.000 hồ sơ đồng thời; Deploy Demo Sprint 2</td>
      <td class="text-center">Nền tảng</td>
      <td>Lead Dev</td>
      <td class="text-center">4h</td>
    </tr>
    <tr style="font-weight: 700; background: #eff6ff;">
      <td colspan="4" class="text-right">TỔNG CỘNG GIỜ CÔNG SPRINT 2:</td>
      <td class="text-center">70h</td>
    </tr>
  </tbody>
</table>

<!-- SPRINT 3 -->
<div class="page-break"></div>

<div class="sprint-header-box">
  <h3>SPRINT 3: Quy trình Check-in, Biên bản Bàn giao Tài sản & Thu cọc Thế chân</h3>
  <p>Thời lượng: 1 Tuần (Tuần 5) | Mục tiêu: Số hóa thủ tục nhận phòng thực tế, bảo vệ tài sản và quản lý tiền cọc.</p>
</div>
<table>
  <thead>
    <tr>
      <th class="text-center" style="width: 12%;">Mã Task</th>
      <th style="width: 48%;">Nội dung công việc chi tiết</th>
      <th class="text-center" style="width: 12%;">Thuộc US</th>
      <th style="width: 18%;">Vai trò</th>
      <th class="text-center" style="width: 10%;">Giờ</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td class="text-center">TS3-01</td>
      <td>Thiết kế CSDL: `contracts`, `room_assets`, `asset_handover_records`, `deposits`</td>
      <td class="text-center">US-03, US-11</td>
      <td>Backend Dev</td>
      <td class="text-center">5h</td>
    </tr>
    <tr>
      <td class="text-center">TS3-02</td>
      <td>API tạo Hợp đồng lưu trú điện tử theo kỳ: Tự động điền thông tin phòng, giá tiền và điều khoản</td>
      <td class="text-center">US-11</td>
      <td>Backend Dev</td>
      <td class="text-center">5h</td>
    </tr>
    <tr>
      <td class="text-center">TS3-03</td>
      <td>API Quy trình Check-in: Khởi tạo danh mục kiểm kê tài sản (giường, tủ, quạt, công tơ đầu kỳ)</td>
      <td class="text-center">US-03, US-11</td>
      <td>Backend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS3-04</td>
      <td>Giao diện Sinh viên Check-in trên mobile: Kiểm đếm từng món đồ, chụp ảnh đính kèm nếu có hỏng từ trước</td>
      <td class="text-center">US-03</td>
      <td>Frontend Dev</td>
      <td class="text-center">7h</td>
    </tr>
    <tr>
      <td class="text-center">TS3-05</td>
      <td>Chức năng Ký xác nhận điện tử biên bản bàn giao: Cam kết nội quy và chữ ký số cảm ứng trên màn hình</td>
      <td class="text-center">US-03</td>
      <td>Frontend Dev</td>
      <td class="text-center">5h</td>
    </tr>
    <tr>
      <td class="text-center">TS3-06</td>
      <td>Giao diện Admin tiếp nhận sinh viên: Tra cứu nhanh, xác nhận nhận phòng chuyển sang `Đang ở chính thức`</td>
      <td class="text-center">US-11</td>
      <td>Frontend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS3-07</td>
      <td>API & Giao diện Đăng ký xe: Nhập loại xe, biển số, ảnh cà vẹt xe, sinh mã thẻ gửi xe KTX</td>
      <td class="text-center">US-11</td>
      <td>Backend & Frontend</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS3-08</td>
      <td>Module Thu tiền đặt cọc trách nhiệm tài sản (500k-1tr), sinh phiếu thu cọc điện tử lưu trữ</td>
      <td class="text-center">US-11</td>
      <td>Backend Dev</td>
      <td class="text-center">5h</td>
    </tr>
    <tr>
      <td class="text-center">TS3-09</td>
      <td>Kiểm thử luồng Check-in: SV kiểm kê &rarr; Chụp ảnh &rarr; Ký điện tử &rarr; Admin kích hoạt & thu cọc</td>
      <td class="text-center">US-03, US-11</td>
      <td>Tester</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS3-10</td>
      <td>Fix bug giao diện ký tay trên mobile; Triển khai Demo Sprint 3</td>
      <td class="text-center">Nền tảng</td>
      <td>DevOps</td>
      <td class="text-center">3h</td>
    </tr>
    <tr style="font-weight: 700; background: #eff6ff;">
      <td colspan="4" class="text-right">TỔNG CỘNG GIỜ CÔNG SPRINT 3:</td>
      <td class="text-center">54h</td>
    </tr>
  </tbody>
</table>

<!-- SPRINT 4 -->
<div class="sprint-header-box">
  <h3>SPRINT 4: Vận hành Thường nhật - Bạn cùng phòng, Tạm vắng, Điểm danh Đêm & Sửa chữa</h3>
  <p>Thời lượng: 1 Tuần (Tuần 6) | Mục tiêu: Công cụ vận hành thường nhật cho sinh viên, bảo vệ và kỹ thuật viên.</p>
</div>
<table>
  <thead>
    <tr>
      <th class="text-center" style="width: 12%;">Mã Task</th>
      <th style="width: 48%;">Nội dung công việc chi tiết</th>
      <th class="text-center" style="width: 12%;">Thuộc US</th>
      <th style="width: 18%;">Vai trò</th>
      <th class="text-center" style="width: 10%;">Giờ</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td class="text-center">TS4-01</td>
      <td>API & Giao diện: Sinh viên xem thông tin bạn cùng phòng (họ tên, quê quán, khoa, SĐT khẩn cấp, trưởng phòng)</td>
      <td class="text-center">US-04</td>
      <td>Backend & Frontend</td>
      <td class="text-center">4h</td>
    </tr>
    <tr>
      <td class="text-center">TS4-02</td>
      <td>Thiết kế CSDL & API Khai báo tạm vắng (`absence_requests`): Nhập ngày đi, ngày về, lý do</td>
      <td class="text-center">US-05</td>
      <td>Backend Dev</td>
      <td class="text-center">5h</td>
    </tr>
    <tr>
      <td class="text-center">TS4-03</td>
      <td>Giao diện Sinh viên nộp đơn tạm vắng & xem lịch sử các lần xin tạm vắng trong học kỳ</td>
      <td class="text-center">US-05</td>
      <td>Frontend Dev</td>
      <td class="text-center">4h</td>
    </tr>
    <tr>
      <td class="text-center">TS4-04</td>
      <td>API Điểm danh đêm: Tự tổng hợp danh sách phòng kèm trạng thái (ai đã có đơn tạm vắng hiển thị nhãn xanh)</td>
      <td class="text-center">US-16</td>
      <td>Backend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS4-05</td>
      <td>Giao diện Mobile/Tablet cho Bảo vệ đi kiểm tra phòng sau 23h: Đánh dấu 1-chạm (Có mặt / Vắng / Muộn)</td>
      <td class="text-center">US-16</td>
      <td>Frontend Dev</td>
      <td class="text-center">7h</td>
    </tr>
    <tr>
      <td class="text-center">TS4-06</td>
      <td>API & Giao diện Ghi nhận vi phạm: Lập biên bản vi phạm, đính kèm ảnh chụp, trừ điểm rèn luyện</td>
      <td class="text-center">US-16</td>
      <td>Backend & Frontend</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS4-07</td>
      <td>Giao diện Sinh viên xem tab "Hồ sơ kỷ luật" (số điểm rèn luyện bị trừ, lý do, cảnh báo đình chỉ)</td>
      <td class="text-center">US-16</td>
      <td>Frontend Dev</td>
      <td class="text-center">4h</td>
    </tr>
    <tr>
      <td class="text-center">TS4-08</td>
      <td>CSDL & API Ticket báo hỏng (`maintenance_tickets`): Upload ảnh sự cố, phân công kỹ thuật, vật tư thay thế</td>
      <td class="text-center">US-07, US-17</td>
      <td>Backend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS4-09</td>
      <td>Giao diện Sinh viên Báo hỏng kèm ảnh, theo dõi tiến độ, nút "Nghiệm thu đạt" và chấm 1-5 sao</td>
      <td class="text-center">US-07</td>
      <td>Frontend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS4-10</td>
      <td>Giao diện Kỹ thuật viên (Staff Portal): Việc khẩn cấp lên đầu, form cập nhật kết quả kèm ảnh nghiệm thu</td>
      <td class="text-center">US-17</td>
      <td>Frontend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS4-11</td>
      <td>Kiểm thử luồng điểm danh đêm và luồng báo hỏng sửa chữa cơ sở vật chất</td>
      <td class="text-center">US-05, 07, 16, 17</td>
      <td>Tester</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS4-12</td>
      <td>Tối ưu UI điểm danh chạy mượt trên máy tính bảng bảo vệ; Deploy Demo Sprint 4</td>
      <td class="text-center">Nền tảng</td>
      <td>Lead Dev</td>
      <td class="text-center">3h</td>
    </tr>
    <tr style="font-weight: 700; background: #eff6ff;">
      <td colspan="4" class="text-right">TỔNG CỘNG GIỜ CÔNG SPRINT 4:</td>
      <td class="text-center">63h</td>
    </tr>
  </tbody>
</table>

<!-- SPRINT 5 -->
<div class="page-break"></div>

<div class="sprint-header-box">
  <h3>SPRINT 5: Điện Nước Bổ đầu người, VietQR Gạch nợ Tự động & Quản lý Công nợ</h3>
  <p>Thời lượng: 1 Tuần (Tuần 7) | Mục tiêu: Tự động hóa nghiệp vụ tài chính cốt lõi, xóa bỏ hoàn toàn thu tiền mặt.</p>
</div>
<table>
  <thead>
    <tr>
      <th class="text-center" style="width: 12%;">Mã Task</th>
      <th style="width: 48%;">Nội dung công việc chi tiết</th>
      <th class="text-center" style="width: 12%;">Thuộc US</th>
      <th style="width: 18%;">Vai trò</th>
      <th class="text-center" style="width: 10%;">Giờ</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td class="text-center">TS5-01</td>
      <td>CSDL: `utility_meters`, `tariff_tiers` (biểu giá EVN bậc thang), `room_invoices`, `personal_invoices`</td>
      <td class="text-center">US-12</td>
      <td>Backend Dev</td>
      <td class="text-center">5h</td>
    </tr>
    <tr>
      <td class="text-center">TS5-02</td>
      <td>API Nhập chỉ số: Nhập tay web, import Excel; Tự kiểm tra chỉ số mới >= cũ, cảnh báo đỏ tăng >150%</td>
      <td class="text-center">US-12</td>
      <td>Backend Dev</td>
      <td class="text-center">7h</td>
    </tr>
    <tr>
      <td class="text-center">TS5-03</td>
      <td>Engine Tính tiền Bổ đầu người: Tính tiền điện lũy tiến + nước và TỰ ĐỘNG CHIA ĐỀU cho SV trong phòng</td>
      <td class="text-center">US-12</td>
      <td>Backend Dev</td>
      <td class="text-center">8h</td>
    </tr>
    <tr>
      <td class="text-center">TS5-04</td>
      <td>Giao diện Admin Nhập chỉ số: Lưới nhập nhanh toàn tòa, import/export Excel, xem preview trước khi phát hành</td>
      <td class="text-center">US-12</td>
      <td>Frontend Dev</td>
      <td class="text-center">7h</td>
    </tr>
    <tr>
      <td class="text-center">TS5-05</td>
      <td>Tích hợp VietQR (SePay / PayOS API): Sinh mã QR NAPAS247 động chứa đúng số tiền lẻ và mã hóa đơn</td>
      <td class="text-center">US-06</td>
      <td>Backend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS5-06</td>
      <td>Webhook Listener an toàn: Xác thực HMAC chữ ký số, tự động chuyển `PAID` tức thì dưới 5 giây</td>
      <td class="text-center">US-06</td>
      <td>Backend Dev</td>
      <td class="text-center">7h</td>
    </tr>
    <tr>
      <td class="text-center">TS5-07</td>
      <td>Giao diện Sinh viên Tra cứu Hóa đơn: Xem ảnh công tơ + phần chia cá nhân, quét mã QR, thông báo thành công</td>
      <td class="text-center">US-06</td>
      <td>Frontend Dev</td>
      <td class="text-center">7h</td>
    </tr>
    <tr>
      <td class="text-center">TS5-08</td>
      <td>Dashboard Quản lý Công nợ cho Kế toán: Thống kê thu chi, lọc hóa đơn, xem ai trong phòng đã nộp và ai nợ</td>
      <td class="text-center">US-13</td>
      <td>Frontend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS5-09</td>
      <td>Cron Job Nhắc nợ tự động (BullMQ): Quét hóa đơn quá hạn 5 ngày &rarr; gửi email/in-app nhắc nợ tự động</td>
      <td class="text-center">US-13</td>
      <td>Backend Dev</td>
      <td class="text-center">5h</td>
    </tr>
    <tr>
      <td class="text-center">TS5-10</td>
      <td>Unit Test thuật toán chia tiền điện nước bổ đầu người (đảm bảo khớp 100% không lệch 1 đồng); Test Webhook</td>
      <td class="text-center">US-06, US-12</td>
      <td>Tester</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS5-11</td>
      <td>Kiểm thử tải sinh mã VietQR và kiểm thử đối soát ngân hàng; Deploy Demo Sprint 5</td>
      <td class="text-center">Nền tảng</td>
      <td>Lead Dev</td>
      <td class="text-center">4h</td>
    </tr>
    <tr style="font-weight: 700; background: #eff6ff;">
      <td colspan="4" class="text-right">TỔNG CỘNG GIỜ CÔNG SPRINT 5:</td>
      <td class="text-center">68h</td>
    </tr>
  </tbody>
</table>

<!-- SPRINT 6 -->
<div class="sprint-header-box">
  <h3>SPRINT 6: Luân chuyển Phòng, Check-out Hoàn cọc & Báo cáo Tạm trú Công an</h3>
  <p>Thời lượng: 1 Tuần (Tuần 8) | Mục tiêu: Hoàn thiện vòng đời lưu trú, hoàn tất nghĩa vụ pháp lý và triển khai UAT.</p>
</div>
<table>
  <thead>
    <tr>
      <th class="text-center" style="width: 12%;">Mã Task</th>
      <th style="width: 48%;">Nội dung công việc chi tiết</th>
      <th class="text-center" style="width: 12%;">Thuộc US</th>
      <th style="width: 18%;">Vai trò</th>
      <th class="text-center" style="width: 10%;">Giờ</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td class="text-center">TS6-01</td>
      <td>API & Giao diện Chuyển phòng: Chọn phòng còn giường trống; BQL duyệt chuyển giường bảo toàn tiền cọc</td>
      <td class="text-center">US-08</td>
      <td>Backend & Frontend</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS6-02</td>
      <td>API & Giao diện Đăng ký gia hạn kỳ mới: Tự động ưu tiên sinh viên đang ở gia hạn trước khi mở tuyển sinh mới</td>
      <td class="text-center">US-08</td>
      <td>Backend & Frontend</td>
      <td class="text-center">5h</td>
    </tr>
    <tr>
      <td class="text-center">TS6-03</td>
      <td>API Quy trình Check-out: Đối chiếu kiểm kê tài sản lúc trả so với lúc nhận phòng; ghi nhận hỏng hóc</td>
      <td class="text-center">US-14</td>
      <td>Backend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS6-04</td>
      <td>Thuật toán Quyết toán Hoàn cọc = Tiền cọc - Bồi thường hư hại - Tiền điện nước còn thiếu; xuất lệnh hoàn cọc</td>
      <td class="text-center">US-14</td>
      <td>Backend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS6-05</td>
      <td>Giao diện Check-out cho Cán bộ: Kiểm kê trực quan, nhập khấu trừ, duyệt trả phòng, chuyển giường về `TRỐNG`</td>
      <td class="text-center">US-14</td>
      <td>Frontend Dev</td>
      <td class="text-center">7h</td>
    </tr>
    <tr>
      <td class="text-center">TS6-06</td>
      <td>API Xuất Báo cáo Tạm trú gửi Công an: Trích xuất file Excel/PDF đúng biểu mẫu Công an phường quy định</td>
      <td class="text-center">US-15</td>
      <td>Backend Dev</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS6-07</td>
      <td>Dashboard Quản trị Lãnh đạo: Biểu đồ lấp đầy tòa nhà, biểu đồ doanh thu theo tháng, cảnh báo nợ quá hạn</td>
      <td class="text-center">US-15</td>
      <td>Frontend Dev</td>
      <td class="text-center">7h</td>
    </tr>
    <tr>
      <td class="text-center">TS6-08</td>
      <td>Kiểm thử bảo mật (Penetration Test): Quét lỗi SQL Injection, XSS, CSRF, kiểm tra Middleware RBAC</td>
      <td class="text-center">Nền tảng</td>
      <td>Tester & Lead</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS6-09</td>
      <td>UAT Nghiệm thu toàn diện cùng đại diện cán bộ Ban Quản lý KTX và nhóm sinh viên thử nghiệm</td>
      <td class="text-center">Tất cả</td>
      <td>Cả nhóm</td>
      <td class="text-center">6h</td>
    </tr>
    <tr>
      <td class="text-center">TS6-10</td>
      <td>Đóng gói CI/CD Pipeline (GitHub Actions), cấu hình VPS/Cloud Server, đưa hệ thống lên Production</td>
      <td class="text-center">Nền tảng</td>
      <td>DevOps</td>
      <td class="text-center">5h</td>
    </tr>
    <tr style="font-weight: 700; background: #eff6ff;">
      <td colspan="4" class="text-right">TỔNG CỘNG GIỜ CÔNG SPRINT 6:</td>
      <td class="text-center">60h</td>
    </tr>
  </tbody>
</table>

<!-- PHẦN VI: TỔNG KẾT & NGHIỆM THU -->
<div class="page-break"></div>

<h1>PHẦN VI: TỔNG KẾT NGUỒN LỰC & ĐÁNH GIÁ TÍNH KHẢ THI</h1>

<h2>6.1. Bảng tổng hợp tiến độ & nguồn lực toàn dự án</h2>
<table>
  <thead>
    <tr>
      <th class="text-center" style="width: 12%;">Sprint</th>
      <th class="text-center" style="width: 15%;">Thời gian</th>
      <th style="width: 55%;">Trọng tâm nghiệp vụ thực chiến bàn giao</th>
      <th class="text-center" style="width: 18%;">Giờ công (h)</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td class="text-center"><strong>Sprint 1</strong></td>
      <td class="text-center">Tuần 3</td>
      <td>Hạ tầng Auth RBAC, Quản lý Tòa - Tầng - Phòng - Giường & Sơ đồ Matrix View</td>
      <td class="text-center"><strong>66h</strong></td>
    </tr>
    <tr>
      <td class="text-center"><strong>Sprint 2</strong></td>
      <td class="text-center">Tuần 4</td>
      <td>Đợt tuyển sinh, Chấm điểm ưu tiên tự động & Xếp giường thông minh</td>
      <td class="text-center"><strong>70h</strong></td>
    </tr>
    <tr>
      <td class="text-center"><strong>Sprint 3</strong></td>
      <td class="text-center">Tuần 5</td>
      <td>Quy trình Check-in, Biên bản bàn giao tài sản điện tử & Quản lý thu cọc</td>
      <td class="text-center"><strong>54h</strong></td>
    </tr>
    <tr>
      <td class="text-center"><strong>Sprint 4</strong></td>
      <td class="text-center">Tuần 6</td>
      <td>Vận hành thường nhật: Bạn cùng phòng, Tạm vắng, Điểm danh đêm 23h & Báo hỏng</td>
      <td class="text-center"><strong>63h</strong></td>
    </tr>
    <tr>
      <td class="text-center"><strong>Sprint 5</strong></td>
      <td class="text-center">Tuần 7</td>
      <td>Nghiệp vụ Điện - Nước: Bổ đầu người phòng, VietQR gạch nợ 5s & Công nợ</td>
      <td class="text-center"><strong>68h</strong></td>
    </tr>
    <tr>
      <td class="text-center"><strong>Sprint 6</strong></td>
      <td class="text-center">Tuần 8</td>
      <td>Chuyển phòng, Check-out hoàn cọc, Báo cáo Tạm trú Công an, UAT & Production</td>
      <td class="text-center"><strong>60h</strong></td>
    </tr>
    <tr style="font-weight: 800; background: #dbeafe; font-size: 11pt;">
      <td colspan="3" class="text-right">TỔNG CỘNG THỜI GIAN THỰC HIỆN TOÀN DỰ ÁN:</td>
      <td class="text-center" style="color: #1e3a8a;">381h</td>
    </tr>
  </tbody>
</table>

<h2>6.2. So sánh tính thực dụng: Kế hoạch kinh viện vs Kế hoạch thực chiến KTX</h2>
<table>
  <thead>
    <tr>
      <th style="width: 25%;">Hạng mục nghiệp vụ</th>
      <th style="width: 35%;">Mô hình kinh viện lý thuyết</th>
      <th style="width: 40%;">Mô hình Thực chiến KTX (Đề án mới)</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>Đơn vị lưu trú</strong></td>
      <td>Chỉ quản lý theo mã Phòng chung chung</td>
      <td><strong>Quản lý tới từng chiếc GIƯỜNG CỤ THỂ</strong> (tầng trên/dưới), tránh trùng lặp</td>
    </tr>
    <tr>
      <td><strong>Bàn giao tài sản</strong></td>
      <td>Chỉ ký hợp đồng bằng văn bản giấy</td>
      <td><strong>Biên bản kiểm kê điện tử lúc Check-in</strong> kèm chụp ảnh tài sản và ký số</td>
    </tr>
    <tr>
      <td><strong>Hóa đơn Điện - Nước</strong></td>
      <td>Nhập hóa đơn tổng của cả phòng</td>
      <td><strong>Engine tự động BỔ ĐẦU NGƯỜI</strong> cho từng sinh viên đang ở trong phòng</td>
    </tr>
    <tr>
      <td><strong>Kênh thanh toán</strong></td>
      <td>Thu tiền mặt hoặc chuyển khoản thủ công</td>
      <td><strong>VietQR NAPAS247 động</strong>, Webhook ngân hàng tự động gạch nợ trong 5 giây</td>
    </tr>
    <tr>
      <td><strong>An ninh ban đêm</strong></td>
      <td>Không có giải pháp số</td>
      <td><strong>Bảo vệ dùng Tablet điểm danh lúc 23h</strong>, tự nhận diện đơn tạm vắng hợp lệ</td>
    </tr>
    <tr>
      <td><strong>Kết thúc lưu trú</strong></td>
      <td>Chỉ bấm nút trả phòng trên hệ thống</td>
      <td><strong>Quy trình Check-out chuẩn</strong>: Kiểm kê tài sản &rarr; Cấn trừ hỏng &rarr; Hoàn cọc</td>
    </tr>
    <tr>
      <td><strong>Nghĩa vụ pháp lý</strong></td>
      <td>Báo cáo nội bộ thông thường</td>
      <td><strong>Xuất danh sách Tạm trú chuẩn mẫu Công an phường</strong> chỉ với 1 click</td>
    </tr>
  </tbody>
</table>

<div class="callout-success" style="margin-top: 24px;">
  <strong>KẾT LUẬN & CAM KẾT KHẢ THI:</strong> Toàn bộ tài liệu đặc tả User Story, Product Backlog và Kế hoạch 6 Sprint trên đã được chuẩn hóa theo quy trình vận hành thực tế tại các Ký túc xá Đại học tại Việt Nam. Kế hoạch này đạt độ chi tiết cao, phân rã công việc đến từng mã Task kỹ thuật, sẵn sàng đưa vào triển khai và nghiệm thu theo chuẩn Agile Scrum.
</div>

<div style="margin-top: 40px; text-align: right; font-style: italic; color: #64748b;">
  Hà Nội, ngày 21 tháng 10 năm 2026<br>
  <strong>ĐẠI DIỆN ĐỘI NGŨ PHÁT TRIỂN & QUẢN LÝ DỰ ÁN</strong>
</div>

</body>
</html>
"@

# 1. Ghi file HTML với Encoding UTF8
Set-Content -Path $htmlPath -Value $html -Encoding UTF8
Write-Output "HTML generated: $htmlPath"

# 2. Sử dụng Word COM để xuất ra DOCX và PDF chuẩn Microsoft Word
$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = [Microsoft.Office.Interop.Word.WdAlertLevel]::wdAlertsNone

try {
    Write-Output "Opening HTML in Word..."
    $doc = $word.Documents.Open($htmlPath)
    
    # Thiết lập lề trang và kích thước A4
    $doc.PageSetup.PaperSize = [Microsoft.Office.Interop.Word.WdPaperSize]::wdPaperA4
    $doc.PageSetup.TopMargin = 56.7    # ~2cm (1cm = 28.35 points)
    $doc.PageSetup.BottomMargin = 56.7 # ~2cm
    $doc.PageSetup.LeftMargin = 56.7   # ~2cm
    $doc.PageSetup.RightMargin = 56.7  # ~2cm
    
    # 16 = wdFormatXMLDocument (.docx)
    Write-Output "Saving as DOCX: $docxPath"
    $doc.SaveAs2([ref]$docxPath, [ref]16)
    
    # 17 = wdFormatPDF (.pdf)
    Write-Output "Saving as PDF: $pdfPath"
    $doc.SaveAs2([ref]$pdfPath, [ref]17)
    
    $doc.Close([ref]0) # wdDoNotSaveChanges
    Write-Output "Documents exported successfully!"
}
catch {
    Write-Error "Error during Word automation: $_"
}
finally {
    $word.Quit()
}

Write-Output "DOCX Exists: $(Test-Path $docxPath)"
Write-Output "PDF Exists: $(Test-Path $pdfPath)"
