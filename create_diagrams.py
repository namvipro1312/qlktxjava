# -*- coding: utf-8 -*-
from PIL import Image, ImageDraw, ImageFont
import os

font_path = "C:/Windows/Fonts/arial.ttf"
font_bold_path = "C:/Windows/Fonts/arialbd.ttf"

def get_font(size, bold=False):
    try:
        p = font_bold_path if bold else font_path
        return ImageFont.truetype(p, size)
    except:
        return ImageFont.load_default()

os.makedirs("d:/kehoacktx/extracted_images", exist_ok=True)

# 1. Use Case Diagram for Sprint 1
def draw_usecase():
    W, H = 1000, 580
    im = Image.new("RGB", (W, H), "#FFFFFF")
    draw = ImageDraw.Draw(im)
    
    # Boundary box
    draw.rectangle([(220, 40), (780, 540)], outline="#2B6CB0", width=3, fill="#F7FAFC")
    draw.text((240, 50), "Hệ thống Quản lý Ký túc xá — Sprint 1", font=get_font(18, True), fill="#2B6CB0")
    
    # Left Actor: Quản trị viên
    draw.ellipse([(70, 160), (130, 220)], outline="#1A365D", width=2, fill="#E2E8F0") # head
    draw.line([(100, 220), (100, 290)], fill="#1A365D", width=3) # body
    draw.line([(60, 245), (140, 245)], fill="#1A365D", width=3) # arms
    draw.line([(100, 290), (70, 360)], fill="#1A365D", width=3) # left leg
    draw.line([(100, 290), (130, 360)], fill="#1A365D", width=3) # right leg
    draw.text((65, 375), "Quản trị viên", font=get_font(15, True), fill="#1A365D")
    
    # Right Actor: Sinh viên
    draw.ellipse([(870, 160), (930, 220)], outline="#2C7A7B", width=2, fill="#E6FFFA")
    draw.line([(900, 220), (900, 290)], fill="#2C7A7B", width=3)
    draw.line([(860, 245), (940, 245)], fill="#2C7A7B", width=3)
    draw.line([(900, 290), (870, 360)], fill="#2C7A7B", width=3)
    draw.line([(900, 290), (930, 360)], fill="#2C7A7B", width=3)
    draw.text((875, 375), "Sinh viên", font=get_font(15, True), fill="#2C7A7B")
    
    # Use cases (ellipses)
    ucs = [
        ("Đăng nhập & Xác thực", (340, 90), (660, 145)),
        ("Quản lý tài khoản & Phân quyền", (340, 165), (660, 220)),
        ("Quản lý danh mục Tòa nhà", (340, 240), (660, 295)),
        ("Quản lý Phòng ở & Loại phòng", (340, 315), (660, 370)),
        ("Quản lý Giường & Tình trạng", (340, 390), (660, 445)),
        ("Tra cứu Sơ đồ Tòa - Phòng (Visual)", (340, 465), (660, 520))
    ]
    
    for text, (x1, y1), (x2, y2) in ucs:
        draw.ellipse([(x1, y1), (x2, y2)], outline="#3182CE", width=2, fill="#EBF8FF")
        # Center text
        bbox = draw.textbbox((0, 0), text, font=get_font(14, True))
        tw = bbox[2] - bbox[0]
        th = bbox[3] - bbox[1]
        draw.text(((x1 + x2 - tw)//2, (y1 + y2 - th)//2 - 2), text, font=get_font(14, True), fill="#2B6CB0")
        
        # Admin lines to all
        draw.line([(140, 245), (x1, (y1+y2)//2)], fill="#718096", width=2)
        
    # Student lines to: Đăng nhập (0) and Tra cứu sơ đồ (5)
    draw.line([(860, 245), (660, 117)], fill="#319795", width=2)
    draw.line([(860, 245), (660, 492)], fill="#319795", width=2)
    
    im.save("d:/kehoacktx/extracted_images/ktx_usecase_sp1.png")
    print("Saved ktx_usecase_sp1.png")

# 2. Sequence Diagram for Sprint 1
def draw_sequence():
    W, H = 1000, 620
    im = Image.new("RGB", (W, H), "#FFFFFF")
    draw = ImageDraw.Draw(im)
    
    cols = [
        ("Người dùng\n(Admin/Sinh viên)", 120),
        ("Giao diện Web\n(Views / UI)", 340),
        ("Bộ điều khiển\n(Controllers)", 560),
        ("Dịch vụ xác thực / CSDL\n(DbContext / Identity)", 820)
    ]
    
    for title, cx in cols:
        draw.rectangle([(cx - 85, 30), (cx + 85, 80)], outline="#2B6CB0", width=2, fill="#EBF8FF")
        lines = title.split("\n")
        draw.text((cx - 75, 38), lines[0], font=get_font(13, True), fill="#1A365D")
        if len(lines) > 1:
            draw.text((cx - 75, 56), lines[1], font=get_font(12, False), fill="#4A5568")
        # Lifeline
        for y in range(90, 560, 12):
            draw.line([(cx, y), (cx, y+6)], fill="#A0AEC0", width=2)
            
    # Messages
    msgs = [
        (1, 120, 340, 130, "1: Nhập thông tin đăng nhập (username, pass)"),
        (1, 340, 560, 180, "2: Gửi yêu cầu đăng nhập (POST /Account/Login)"),
        (1, 560, 820, 230, "3: Kiểm tra tài khoản & mật khẩu hash"),
        (2, 820, 560, 280, "4: Trả về kết quả xác thực & Danh sách Vai trò (Roles)"),
        (1, 560, 560, 330, "5: Tạo ClaimsCookie (Admin / Student / Staff)"),
        (2, 560, 340, 380, "6: Chuyển hướng Dashboard theo quyền"),
        (1, 340, 560, 430, "7: Quản trị viên thao tác thêm Tòa/Phòng/Giường"),
        (1, 560, 820, 470, "8: Lưu thông tin vào CSDL (EF Core SaveChanges)"),
        (2, 820, 340, 520, "9: Phản hồi thông báo thành công & cập nhật sơ đồ")
    ]
    
    for mtype, x1, x2, y, txt in msgs:
        # Arrow line
        if mtype == 1:
            draw.line([(x1, y), (x2, y)], fill="#2B6CB0", width=2)
            # Arrow head
            dir_sign = 1 if x2 > x1 else -1
            draw.polygon([(x2, y), (x2 - 10*dir_sign, y - 5), (x2 - 10*dir_sign, y + 5)], fill="#2B6CB0")
        else:
            # Dashed line
            step = 8
            for sx in range(min(x1, x2), max(x1, x2), step*2):
                draw.line([(sx, y), (min(sx+step, max(x1,x2)), y)], fill="#319795", width=2)
            dir_sign = 1 if x2 > x1 else -1
            draw.polygon([(x2, y), (x2 - 10*dir_sign, y - 5), (x2 - 10*dir_sign, y + 5)], fill="#319795")
            
        draw.text((min(x1, x2) + 15, y - 20), txt, font=get_font(12, True), fill="#2D3748")
        
    im.save("d:/kehoacktx/extracted_images/ktx_sequence_sp1.png")
    print("Saved ktx_sequence_sp1.png")

# 3. Wireframe Matrix for KTX (Tòa - Tầng - Phòng - Giường)
def draw_matrix_wireframe():
    W, H = 1050, 600
    im = Image.new("RGB", (W, H), "#F7FAFC")
    draw = ImageDraw.Draw(im)
    
    # Top navbar
    draw.rectangle([(0, 0), (W, 60)], fill="#1A365D")
    draw.text((25, 18), "HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ — BẢNG ĐIỀU KHIỂN & SƠ ĐỒ MATRIX", font=get_font(16, True), fill="#FFFFFF")
    draw.text((820, 20), "Xin chào: Admin (Quản trị viên)", font=get_font(13, False), fill="#E2E8F0")
    
    # Left sidebar
    draw.rectangle([(0, 60), (220, H)], fill="#2D3748")
    menus = [
        ("📊 Tổng quan hệ thống", False),
        ("🏢 Quản lý Tòa nhà", True),
        ("🚪 Quản lý Phòng ở", False),
        ("🛏️ Quản lý Giường", False),
        ("👥 Quản lý Người dùng", False),
        ("📝 Đăng ký phòng (SP2)", False),
        ("⚙️ Cấu hình hệ thống", False)
    ]
    my = 85
    for m, active in menus:
        bg = "#4A5568" if active else "#2D3748"
        draw.rectangle([(10, my-5), (210, my+25)], fill=bg)
        draw.text((20, my), m, font=get_font(13, active), fill="#FFFFFF")
        my += 45
        
    # Main content area
    draw.rectangle([(240, 80), (1020, 580)], fill="#FFFFFF", outline="#E2E8F0", width=2)
    draw.text((260, 95), "SƠ ĐỒ TRỰC QUAN TÒA NHÀ A1 (DÀNH CHO NAM) — TỔNG 3 TẦNG, 18 PHÒNG", font=get_font(15, True), fill="#2B6CB0")
    
    # Legend
    draw.rectangle([(260, 130), (280, 145)], fill="#48BB78")
    draw.text((290, 130), "Còn giường trống", font=get_font(12, False), fill="#2D3748")
    draw.rectangle([(420, 130), (440, 145)], fill="#E53E3E")
    draw.text((450, 130), "Đã đủ (Hết chỗ)", font=get_font(12, False), fill="#2D3748")
    draw.rectangle([(570, 130), (590, 145)], fill="#ED8936")
    draw.text((600, 130), "Đang bảo trì", font=get_font(12, False), fill="#2D3748")
    
    # Rooms grid
    rooms = [
        ("P.101 (4/4)", "#E53E3E", "Đã kín"),
        ("P.102 (3/4)", "#48BB78", "Trống 1"),
        ("P.103 (2/4)", "#48BB78", "Trống 2"),
        ("P.104 (0/4)", "#ED8936", "Sửa chữa"),
        ("P.201 (4/4)", "#E53E3E", "Đã kín"),
        ("P.202 (1/4)", "#48BB78", "Trống 3"),
        ("P.203 (4/4)", "#E53E3E", "Đã kín"),
        ("P.204 (2/4)", "#48BB78", "Trống 2"),
        ("P.301 (3/4)", "#48BB78", "Trống 1"),
        ("P.302 (0/4)", "#48BB78", "Trống 4"),
        ("P.303 (4/4)", "#E53E3E", "Đã kín"),
        ("P.304 (3/4)", "#48BB78", "Trống 1"),
    ]
    
    rx, ry = 260, 170
    for idx, (rname, color, status) in enumerate(rooms):
        draw.rectangle([(rx, ry), (rx + 165, ry + 115)], outline="#CBD5E0", width=2, fill="#F7FAFC")
        draw.rectangle([(rx, ry), (rx + 165, ry + 30)], fill=color)
        draw.text((rx + 15, ry + 7), rname, font=get_font(13, True), fill="#FFFFFF")
        
        draw.text((rx + 15, ry + 42), f"Trạng thái: {status}", font=get_font(12, True), fill=color)
        draw.text((rx + 15, ry + 65), "Đơn giá: 450.000 đ", font=get_font(11, False), fill="#4A5568")
        draw.text((rx + 15, ry + 88), "Chi tiết giường >", font=get_font(11, True), fill="#3182CE")
        
        rx += 190
        if (idx + 1) % 4 == 0:
            rx = 260
            ry += 135
            
    im.save("d:/kehoacktx/extracted_images/ktx_wireframe_matrix.png")
    print("Saved ktx_wireframe_matrix.png")

# 4. Trello Sprint 1 Board
def draw_trello():
    W, H = 1000, 520
    im = Image.new("RGB", (W, H), "#0079BF")
    draw = ImageDraw.Draw(im)
    
    # Header
    draw.rectangle([(0, 0), (W, 50)], fill="#0067A3")
    draw.text((25, 14), "Trello — Quản lý Dự án KTX (Nhóm 07 - Sprint 1)", font=get_font(16, True), fill="#FFFFFF")
    
    cols = [
        ("CẦN LÀM (TO DO)", 30, [
            ("TS1-01: Khảo sát quy trình KTX", "Cao Thanh Sơn", "#61BD4F"),
            ("TS1-02: Thiết kế DB sơ bộ", "Nguyễn Thị Ngọc Linh", "#61BD4F")
        ]),
        ("ĐANG LÀM (DOING)", 270, [
            ("TS1-03: Viết API Đăng nhập RBAC", "Nguyễn Thị Lê Na", "#F2D600"),
            ("TS1-04: Xây dựng CRUD Tòa nhà", "Nguyễn Thị Ngọc Linh", "#F2D600")
        ]),
        ("KIỂM THỬ (TESTING)", 510, [
            ("TS1-05: Test khóa tài khoản 8 lần", "Nguyễn Thị Lê Na", "#FF9F1A"),
            ("TS1-06: Test sinh giường theo phòng", "Nguyễn Thị Ngọc Linh", "#FF9F1A")
        ]),
        ("HOÀN THÀNH (DONE)", 750, [
            ("TS1-07: Setup C# ASP.NET Core", "Nhóm 07", "#00C2E0"),
            ("TS1-08: Seed dữ liệu ban đầu", "Nhóm 07", "#00C2E0"),
            ("TS1-09: Hoàn thiện UI Matrix KTX", "Nhóm 07", "#00C2E0")
        ])
    ]
    
    for title, cx, cards in cols:
        draw.rectangle([(cx, 70), (cx + 220, 490)], fill="#EBECF0")
        draw.text((cx + 15, 82), title, font=get_font(13, True), fill="#172B4D")
        
        cy = 115
        for card_title, assignee, tag_col in cards:
            draw.rectangle([(cx + 10, cy), (cx + 210, cy + 85)], fill="#FFFFFF", outline="#DFE1E6", width=1)
            draw.rectangle([(cx + 20, cy + 8), (cx + 70, cy + 14)], fill=tag_col)
            draw.text((cx + 20, cy + 22), card_title, font=get_font(11, True), fill="#172B4D")
            draw.text((cx + 20, cy + 55), f"👤 {assignee}", font=get_font(10, False), fill="#5E6C84")
            cy += 98
            
    im.save("d:/kehoacktx/extracted_images/ktx_trello_sp1.png")
    print("Saved ktx_trello_sp1.png")

draw_usecase()
draw_sequence()
draw_matrix_wireframe()
draw_trello()

