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

# 1. Sequence Diagram Sprint 2 (Đăng ký & Duyệt phòng)
def draw_sequence_sp2():
    W, H = 1000, 580
    im = Image.new("RGB", (W, H), "#FFFFFF")
    draw = ImageDraw.Draw(im)
    cols = [
        ("Sinh viên\n(Student)", 120),
        ("Cổng đăng ký\n(UI Form / Stepper)", 350),
        ("Bộ điều khiển\n(DormitoryController)", 620),
        ("CSDL & Ban quản lý\n(DbContext / Admin)", 870)
    ]
    for title, cx in cols:
        draw.rectangle([(cx - 80, 25), (cx + 80, 75)], outline="#2B6CB0", width=2, fill="#EBF8FF")
        lines = title.split("\n")
        draw.text((cx - 70, 32), lines[0], font=get_font(13, True), fill="#1A365D")
        if len(lines) > 1:
            draw.text((cx - 70, 50), lines[1], font=get_font(12, False), fill="#4A5568")
        for y in range(85, 530, 12):
            draw.line([(cx, y), (cx, y+6)], fill="#A0AEC0", width=2)

    msgs = [
        (1, 120, 350, 115, "1: Chọn tòa, loại phòng & diện ưu tiên"),
        (1, 350, 620, 160, "2: Gửi hồ sơ đăng ký (POST /Create/registrations)"),
        (1, 620, 870, 205, "3: Lưu đơn vào tbl_RoomRegistrations (status='pending')"),
        (2, 870, 350, 250, "4: Bật trạng thái Stepper: 'Đang thẩm định hồ sơ'"),
        (1, 870, 620, 295, "5: Cán bộ BQL xét duyệt & chọn giường khả dụng"),
        (1, 620, 870, 340, "6: Cập nhật status='contracted', đổi giường sang 'occupied'"),
        (1, 620, 870, 385, "7: Tự động khởi tạo hợp đồng nháp (tbl_Contracts)"),
        (2, 870, 350, 430, "8: Bắn thông báo chúc mừng trúng tuyển kèm mã phòng & giường"),
        (2, 350, 120, 475, "9: Sinh viên xem thông tin giường được cấp & chuẩn bị nhận phòng")
    ]
    for mtype, x1, x2, y, txt in msgs:
        if mtype == 1:
            draw.line([(x1, y), (x2, y)], fill="#2B6CB0", width=2)
            dir_sign = 1 if x2 > x1 else -1
            draw.polygon([(x2, y), (x2 - 10*dir_sign, y - 5), (x2 - 10*dir_sign, y + 5)], fill="#2B6CB0")
        else:
            step = 8
            for sx in range(min(x1, x2), max(x1, x2), step*2):
                draw.line([(sx, y), (min(sx+step, max(x1,x2)), y)], fill="#319795", width=2)
            dir_sign = 1 if x2 > x1 else -1
            draw.polygon([(x2, y), (x2 - 10*dir_sign, y - 5), (x2 - 10*dir_sign, y + 5)], fill="#319795")
        draw.text((min(x1, x2) + 12, y - 18), txt, font=get_font(11, True), fill="#2D3748")

    im.save("d:/kehoacktx/extracted_images/ktx_sequence_sp2.png")
    print("Saved ktx_sequence_sp2.png")

# 2. Lifecycle Diagram Sprint 3 (Vòng đời Hợp đồng KTX)
def draw_contract_lifecycle():
    W, H = 1000, 480
    im = Image.new("RGB", (W, H), "#FFFFFF")
    draw = ImageDraw.Draw(im)

    draw.rectangle([(20, 20), (980, 460)], outline="#E2E8F0", width=2, fill="#F8FAFC")
    draw.text((40, 35), "SƠ ĐỒ VÒNG ĐỜI HỢP ĐỒNG LƯU TRÚ KÝ TÚC XÁ (CONTRACT LIFECYCLE)", font=get_font(15, True), fill="#1A365D")

    states = [
        ("1. HỢP ĐỒNG NHÁP\n(status = 'draft')", 70, 150, "#CBD5E0", "#2D3748"),
        ("2. ĐÃ KÝ KẾT\n(status = 'signed')", 320, 150, "#3182CE", "#FFFFFF"),
        ("3. ĐANG HIỆU LỰC\n(status = 'active')", 570, 150, "#38A169", "#FFFFFF"),
        ("4. ĐÃ THANH LÝ\n(status = 'ended')", 800, 150, "#718096", "#FFFFFF"),
    ]

    for title, x, y, bg, tc in states:
        draw.rectangle([(x, y), (x + 160, y + 90)], fill=bg, outline="#A0AEC0", width=2)
        lines = title.split("\n")
        draw.text((x + 12, y + 20), lines[0], font=get_font(12, True), fill=tc)
        draw.text((x + 12, y + 45), lines[1], font=get_font(11, False), fill=tc)

    # Arrows between states
    draw.line([(230, 195), (320, 195)], fill="#2B6CB0", width=3)
    draw.polygon([(320, 195), (305, 190), (305, 200)], fill="#2B6CB0")
    draw.text((235, 175), "BQL ký duyệt", font=get_font(10, True), fill="#2B6CB0")

    draw.line([(480, 195), (570, 195)], fill="#2B6CB0", width=3)
    draw.polygon([(570, 195), (555, 190), (555, 200)], fill="#2B6CB0")
    draw.text((485, 175), "Bàn giao phòng", font=get_font(10, True), fill="#2B6CB0")

    draw.line([(730, 195), (800, 195)], fill="#2B6CB0", width=3)
    draw.polygon([(800, 195), (785, 190), (785, 200)], fill="#2B6CB0")
    draw.text((735, 175), "Hết kỳ / Check-out", font=get_font(10, True), fill="#2B6CB0")

    # Extension loop (Gia hạn phụ lục)
    draw.arc([(570, 240), (730, 360)], 0, 180, fill="#ED8936", width=3)
    draw.polygon([(570, 300), (565, 315), (575, 315)], fill="#ED8936")
    draw.text((600, 370), "Phụ lục gia hạn (contract-amend)", font=get_font(11, True), fill="#DD6B20")

    # Termination arrow
    draw.rectangle([(570, 380), (730, 440)], fill="#E53E3E", outline="#C53030", width=2)
    draw.text((585, 395), "5. CHẤM DỨT KỶ LUẬT\n(status = 'terminated')", font=get_font(11, True), fill="#FFFFFF")
    draw.line([(650, 240), (650, 380)], fill="#E53E3E", width=2)
    draw.polygon([(650, 380), (645, 365), (655, 365)], fill="#E53E3E")

    im.save("d:/kehoacktx/extracted_images/ktx_contract_lifecycle.png")
    print("Saved ktx_contract_lifecycle.png")

# 3. Repair Workflow Sprint 4
def draw_repair_workflow():
    W, H = 1000, 450
    im = Image.new("RGB", (W, H), "#FFFFFF")
    draw = ImageDraw.Draw(im)

    draw.rectangle([(20, 20), (980, 430)], outline="#E2E8F0", width=2, fill="#F8FAFC")
    draw.text((40, 35), "QUY TRÌNH TIẾP NHẬN & XỬ LÝ BẢO TRÌ SỰ CỐ THIẾT BỊ (REPAIR WORKFLOW)", font=get_font(15, True), fill="#1A365D")

    steps = [
        ("1. BÁO HỎNG\n(Sinh viên nộp đơn)", 60, 160, "#3182CE"),
        ("2. TIẾP NHẬN\n(BQL phân công KTV)", 290, 160, "#DD6B20"),
        ("3. ĐANG XỬ LÝ\n(KTV đến sửa chữa)", 520, 160, "#D69E2E"),
        ("4. HOÀN TẤT\n(Nghiệm thu đạt)", 750, 160, "#38A169")
    ]

    for title, x, y, col in steps:
        draw.rectangle([(x, y), (x + 180, y + 85)], fill=col, outline="#A0AEC0", width=2)
        lines = title.split("\n")
        draw.text((x + 15, y + 18), lines[0], font=get_font(13, True), fill="#FFFFFF")
        draw.text((x + 15, y + 45), lines[1], font=get_font(11, False), fill="#FFFFFF")

    for i in range(3):
        x1 = 240 + i * 230
        x2 = 290 + i * 230
        draw.line([(x1, 202), (x2, 202)], fill="#2B6CB0", width=3)
        draw.polygon([(x2, 202), (x2 - 12, 196), (x2 - 12, 208)], fill="#2B6CB0")

    # Reject branch
    draw.rectangle([(405, 310), (585, 380)], fill="#E53E3E", outline="#C53030", width=2)
    draw.text((420, 325), "TỪ CHỐI BẢO TRÌ\n(Hư hỏng do cố ý)", font=get_font(12, True), fill="#FFFFFF")
    draw.line([(380, 245), (380, 345), (405, 345)], fill="#E53E3E", width=2)
    draw.polygon([(405, 345), (395, 340), (395, 350)], fill="#E53E3E")

    im.save("d:/kehoacktx/extracted_images/ktx_repair_workflow.png")
    print("Saved ktx_repair_workflow.png")

# 4. Payment & VietQR Workflow Sprint 5
def draw_payment_vietqr():
    W, H = 1000, 500
    im = Image.new("RGB", (W, H), "#FFFFFF")
    draw = ImageDraw.Draw(im)

    draw.rectangle([(20, 20), (980, 480)], outline="#E2E8F0", width=2, fill="#F8FAFC")
    draw.text((40, 35), "QUY TRÌNH THANH TOÁN VIETQR & GẠCH NỢ TỰ ĐỘNG (NAPAS247 PAYMENT)", font=get_font(15, True), fill="#1A365D")

    steps = [
        ("1. LẬP HÓA ĐƠN\n(Tiền phòng & DV)", 60, 140, "#2B6CB0"),
        ("2. QUÉT VIETQR\n(Sinh mã QR động)", 290, 140, "#319795"),
        ("3. CHUYỂN KHOẢN\n(App Ngân hàng/247)", 520, 140, "#4C51BF"),
        ("4. GẠCH NỢ TỨC THÌ\n(Kế toán xác nhận)", 750, 140, "#38A169")
    ]

    for title, x, y, col in steps:
        draw.rectangle([(x, y), (x + 180, y + 85)], fill=col, outline="#A0AEC0", width=2)
        lines = title.split("\n")
        draw.text((x + 15, y + 18), lines[0], font=get_font(13, True), fill="#FFFFFF")
        draw.text((x + 15, y + 45), lines[1], font=get_font(11, False), fill="#FFFFFF")

    for i in range(3):
        x1 = 240 + i * 230
        x2 = 290 + i * 230
        draw.line([(x1, 182), (x2, 182)], fill="#2B6CB0", width=3)
        draw.polygon([(x2, 182), (x2 - 12, 176), (x2 - 12, 188)], fill="#2B6CB0")

    # Bottom receipt box
    draw.rectangle([(290, 290), (700, 440)], fill="#FFFFFF", outline="#3182CE", width=2)
    draw.text((310, 305), "BIÊN LAI ĐIỆN TỬ (E-RECEIPT)", font=get_font(13, True), fill="#2B6CB0")
    draw.text((310, 335), "• Mã giao dịch: TT-202610-001\n• Số tiền: 780.000 đ (Đã thanh toán đủ)\n• Phương thức: VietQR NAPAS247 (Gạch nợ tự động)\n• Trạng thái: Hợp lệ - Lưu vào sổ cái tài chính", font=get_font(11, False), fill="#4A5568")

    im.save("d:/kehoacktx/extracted_images/ktx_payment_vietqr.png")
    print("Saved ktx_payment_vietqr.png")

draw_sequence_sp2()
draw_contract_lifecycle()
draw_repair_workflow()
draw_payment_vietqr()
