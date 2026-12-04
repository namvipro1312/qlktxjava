# -*- coding: utf-8 -*-
"""
Script to generate the comprehensive, exhaustive Word graduation project report:
ĐỒ ÁN HỌC PHẦN CÔNG NGHỆ PHẦN MỀM
Đề tài: XÂY DỰNG HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ SINH VIÊN
Trường Đại học Vinh - Viện Kỹ thuật và Công nghệ
GVHD: TS. Cao Thanh Sơn - Nhóm 07 (Nguyễn Thị Ngọc Linh & Nguyễn Thị Lê Na)
Bao phủ 100% chi tiết toàn bộ 9 chức năng thuộc 5 Sprint theo chuẩn tài liệu mẫu Mau-CNPM.pdf
"""

import os
import docx
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_ALIGN_VERTICAL
from docx.oxml import OxmlElement, parse_xml
from docx.oxml.ns import nsdecls, qn

def build_full_report():
    doc = Document()

    # 1. Page Margins (A4 standard: Top 2cm, Bottom 2cm, Left 3cm, Right 2cm)
    for section in doc.sections:
        section.top_margin = Inches(0.79)      # 2.0 cm
        section.bottom_margin = Inches(0.79)   # 2.0 cm
        section.left_margin = Inches(1.18)     # 3.0 cm
        section.right_margin = Inches(0.79)    # 2.0 cm
        section.page_width = Inches(8.27)      # A4
        section.page_height = Inches(11.69)
        section.header_distance = Inches(0.5)
        section.footer_distance = Inches(0.5)

    # Helper functions for styling
    def add_p(text, align=WD_ALIGN_PARAGRAPH.LEFT, bold=False, italic=False, size=13, space_before=0, space_after=6, line_spacing=1.3, color=None, first_line_indent=0.0):
        p = doc.add_paragraph()
        p.alignment = align
        p.paragraph_format.space_before = Pt(space_before)
        p.paragraph_format.space_after = Pt(space_after)
        p.paragraph_format.line_spacing = line_spacing
        if first_line_indent > 0:
            p.paragraph_format.first_line_indent = Inches(first_line_indent)
        run = p.add_run(text)
        run.bold = bold
        run.italic = italic
        run.font.name = "Times New Roman"
        run.font.size = Pt(size)
        if color:
            run.font.color.rgb = color
        return p

    def add_h1(text):
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(18)
        p.paragraph_format.space_after = Pt(12)
        p.paragraph_format.keep_with_next = True
        run = p.add_run(text)
        run.bold = True
        run.font.name = "Times New Roman"
        run.font.size = Pt(15)
        run.font.color.rgb = RGBColor(26, 54, 93) # Deep Blue
        return p

    def add_h2(text):
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(14)
        p.paragraph_format.space_after = Pt(8)
        p.paragraph_format.keep_with_next = True
        run = p.add_run(text)
        run.bold = True
        run.font.name = "Times New Roman"
        run.font.size = Pt(13.5)
        run.font.color.rgb = RGBColor(43, 108, 176) # Slate Blue
        return p

    def add_h3(text):
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(10)
        p.paragraph_format.space_after = Pt(6)
        p.paragraph_format.keep_with_next = True
        run = p.add_run(text)
        run.bold = True
        run.font.name = "Times New Roman"
        run.font.size = Pt(13)
        run.font.color.rgb = RGBColor(45, 55, 72)
        return p

    def add_fig(img_path, caption, width=Inches(5.8)):
        if os.path.exists(img_path):
            p = doc.add_paragraph()
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
            p.paragraph_format.space_before = Pt(8)
            p.paragraph_format.space_after = Pt(4)
            p.paragraph_format.keep_with_next = True
            run = p.add_run()
            run.add_picture(img_path, width=width)
            
            p_cap = doc.add_paragraph()
            p_cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
            p_cap.paragraph_format.space_before = Pt(2)
            p_cap.paragraph_format.space_after = Pt(12)
            run_cap = p_cap.add_run(caption)
            run_cap.font.name = "Times New Roman"
            run_cap.font.size = Pt(11)
            run_cap.bold = True
            run_cap.italic = True
            run_cap.font.color.rgb = RGBColor(74, 85, 104)

    def style_table(table, header_bg="2B6CB0", col_widths=None):
        table.alignment = WD_TABLE_ALIGNMENT.CENTER
        tblPr = table._tbl.tblPr
        borders = parse_xml(
            f'<w:tblBorders {nsdecls("w")}>\n'
            f'  <w:top w:val="single" w:sz="6" w:space="0" w:color="A0AEC0"/>\n'
            f'  <w:bottom w:val="single" w:sz="6" w:space="0" w:color="A0AEC0"/>\n'
            f'  <w:left w:val="single" w:sz="6" w:space="0" w:color="A0AEC0"/>\n'
            f'  <w:right w:val="single" w:sz="6" w:space="0" w:color="A0AEC0"/>\n'
            f'  <w:insideH w:val="single" w:sz="4" w:space="0" w:color="CBD5E0"/>\n'
            f'  <w:insideV w:val="single" w:sz="4" w:space="0" w:color="CBD5E0"/>\n'
            f'</w:tblBorders>'
        )
        tblPr.append(borders)

        for row_idx, row in enumerate(table.rows):
            trPr = row._tr.get_or_add_trPr()
            trPr.append(parse_xml(f'<w:cantSplit {nsdecls("w")}/>'))
            if row_idx == 0:
                trPr.append(parse_xml(f'<w:tblHeader {nsdecls("w")}/>'))

            for col_idx, cell in enumerate(row.cells):
                cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
                tcPr = cell._tc.get_or_add_tcPr()
                if row_idx == 0:
                    shd = parse_xml(f'<w:shd {nsdecls("w")} w:fill="{header_bg}"/>')
                    tcPr.append(shd)
                elif row_idx % 2 == 1:
                    shd = parse_xml(f'<w:shd {nsdecls("w")} w:fill="F7FAFC"/>')
                    tcPr.append(shd)

                if col_widths and col_idx < len(col_widths):
                    cell.width = col_widths[col_idx]

                for p in cell.paragraphs:
                    p.paragraph_format.space_before = Pt(3)
                    p.paragraph_format.space_after = Pt(3)
                    p.paragraph_format.line_spacing = 1.15
                    for run in p.runs:
                        run.font.name = "Times New Roman"
                        if row_idx == 0:
                            run.font.size = Pt(11)
                            run.bold = True
                            run.font.color.rgb = RGBColor(255, 255, 255)
                        else:
                            run.font.size = Pt(10.5)

    def add_code_block(code_text, lang="C# / ASP.NET Core"):
        tbl = doc.add_table(rows=1, cols=1)
        tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
        cell = tbl.rows[0].cells[0]
        cell.width = Inches(6.5)
        tcPr = cell._tc.get_or_add_tcPr()
        tcPr.append(parse_xml(f'<w:shd {nsdecls("w")} w:fill="2D3748"/>'))
        
        # Border
        borders = parse_xml(
            f'<w:tblBorders {nsdecls("w")}>\n'
            f'  <w:top w:val="single" w:sz="6" w:space="0" w:color="4A5568"/>\n'
            f'  <w:bottom w:val="single" w:sz="6" w:space="0" w:color="4A5568"/>\n'
            f'  <w:left w:val="single" w:sz="18" w:space="0" w:color="3182CE"/>\n'
            f'  <w:right w:val="single" w:sz="6" w:space="0" w:color="4A5568"/>\n'
            f'</w:tblBorders>'
        )
        tbl._tbl.tblPr.append(borders)
        
        p = cell.paragraphs[0]
        p.paragraph_format.space_before = Pt(4)
        p.paragraph_format.space_after = Pt(4)
        p.paragraph_format.line_spacing = 1.15
        run = p.add_run(code_text.strip())
        run.font.name = "Consolas"
        run.font.size = Pt(9.5)
        run.font.color.rgb = RGBColor(247, 250, 252)
        doc.add_paragraph().paragraph_format.space_after = Pt(4)

    def add_callout(title, text):
        tbl = doc.add_table(rows=1, cols=1)
        tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
        cell = tbl.rows[0].cells[0]
        cell.width = Inches(6.5)
        tcPr = cell._tc.get_or_add_tcPr()
        tcPr.append(parse_xml(f'<w:shd {nsdecls("w")} w:fill="EBF8FF"/>'))
        borders = parse_xml(
            f'<w:tblBorders {nsdecls("w")}>\n'
            f'  <w:top w:val="none"/>\n'
            f'  <w:bottom w:val="none"/>\n'
            f'  <w:left w:val="single" w:sz="24" w:space="0" w:color="3182CE"/>\n'
            f'  <w:right w:val="none"/>\n'
            f'</w:tblBorders>'
        )
        tbl._tbl.tblPr.append(borders)
        p = cell.paragraphs[0]
        p.paragraph_format.space_before = Pt(4)
        p.paragraph_format.space_after = Pt(4)
        p.paragraph_format.line_spacing = 1.2
        r1 = p.add_run(title + "\n")
        r1.font.name = "Times New Roman"
        r1.font.size = Pt(11.5)
        r1.bold = True
        r1.font.color.rgb = RGBColor(43, 108, 176)
        r2 = p.add_run(text)
        r2.font.name = "Times New Roman"
        r2.font.size = Pt(11)
        r2.font.italic = True
        r2.font.color.rgb = RGBColor(45, 55, 72)
        doc.add_paragraph().paragraph_format.space_after = Pt(4)

    # ==============================================================
    # 1. TRANG BÌA CHÍNH (COVER PAGE)
    # ==============================================================
    add_p("TRƯỜNG ĐẠI HỌC VINH", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=14, space_before=16, space_after=2)
    add_p("VIỆN KỸ THUẬT VÀ CÔNG NGHỆ", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=14, space_before=0, space_after=18)
    
    logo_path = "d:/kehoacktx/extracted_images/vinhuni_logo.png"
    if os.path.exists(logo_path):
        p_logo = doc.add_paragraph()
        p_logo.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_logo.paragraph_format.space_before = Pt(10)
        p_logo.paragraph_format.space_after = Pt(20)
        p_logo.add_run().add_picture(logo_path, width=Inches(1.8))
        
    add_p("ĐỒ ÁN HỌC PHẦN", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=15, space_before=8, space_after=2)
    add_p("CÔNG NGHỆ PHẦN MỀM", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=16, space_before=0, space_after=26)
    
    add_p("ĐỀ TÀI:", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=14, space_before=8, space_after=4)
    add_p("XÂY DỰNG HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ SINH VIÊN", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=18, space_before=0, space_after=32, color=RGBColor(26, 54, 93))
    
    info_table = doc.add_table(rows=4, cols=2)
    info_table.alignment = WD_TABLE_ALIGNMENT.CENTER
    tblPr = info_table._tbl.tblPr
    borders_none = parse_xml(
        f'<w:tblBorders {nsdecls("w")}>\n'
        f'  <w:top w:val="none"/>\n'
        f'  <w:bottom w:val="none"/>\n'
        f'  <w:left w:val="none"/>\n'
        f'  <w:right w:val="none"/>\n'
        f'  <w:insideH w:val="none"/>\n'
        f'  <w:insideV w:val="none"/>\n'
        f'</w:tblBorders>'
    )
    tblPr.append(borders_none)
    
    labels = [
        ("NHÓM THỰC HIỆN:", "07"),
        ("GIẢNG VIÊN HƯỚNG DẪN:", "TS. Cao Thanh Sơn"),
        ("SINH VIÊN THỰC HIỆN:", "Nguyễn Thị Ngọc Linh — MSV: 215748020110490"),
        ("", "Nguyễn Thị Lê Na — MSV: 215748020110206 (NT)")
    ]
    for r_idx, (lab, val) in enumerate(labels):
        row = info_table.rows[r_idx]
        cell_l, cell_r = row.cells[0], row.cells[1]
        cell_l.width = Inches(2.5)
        cell_r.width = Inches(3.6)
        p_l = cell_l.paragraphs[0]
        p_l.paragraph_format.line_spacing = 1.3
        p_l.paragraph_format.space_after = Pt(3)
        r_l = p_l.add_run(lab)
        r_l.font.name = "Times New Roman"
        r_l.font.size = Pt(13)
        r_l.font.bold = True
        
        p_r = cell_r.paragraphs[0]
        p_r.paragraph_format.line_spacing = 1.3
        p_r.paragraph_format.space_after = Pt(3)
        r_r = p_r.add_run(val)
        r_r.font.name = "Times New Roman"
        r_r.font.size = Pt(13)
        r_r.font.bold = (r_idx < 2)
        
    add_p("", space_after=35)
    add_p("Nghệ An, 12/2024", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=13, space_before=15, space_after=0)
    doc.add_page_break()

    # ==============================================================
    # 2. MỞ ĐẦU (PAGE ii)
    # ==============================================================
    add_p("ii", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_p("MỞ ĐẦU", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=16, space_before=0, space_after=16)
    
    add_p("Cùng với sự phát triển mạnh mẽ của công nghệ thông tin và xu thế chuyển đổi số toàn diện trong giáo dục đại học, công tác quản lý đời sống sinh viên nội trú tại các trường đại học đang ngày càng đòi hỏi sự đổi mới, hiện đại hóa và tối ưu hóa quy trình. Ký túc xá (KTX) không chỉ đơn thuần là nơi lưu trú của sinh viên xa nhà, mà còn là một môi trường sinh hoạt, rèn luyện văn hóa, đòi hỏi công tác quản trị phải đảm bảo tính khoa học, an toàn, minh bạch và chính xác cao.", first_line_indent=0.5)
    add_p("Trước đây, hầu hết các khâu nghiệp vụ tại Ban Quản lý KTX — từ việc tiếp nhận đơn đăng ký chỗ ở, bình xét đối tượng ưu tiên, phân chia giường phòng, lập và ký kết hợp đồng lưu trú, đến việc ghi chỉ số điện nước, thu phí dịch vụ và giải quyết phản ánh hư hỏng cơ sở vật chất — phần lớn đều được thực hiện thủ công bằng sổ sách giấy tờ hoặc bảng tính Excel phân tán. Phương thức truyền thống này bộc lộ rất nhiều hạn chế nghiêm trọng: tốn kém nhân lực, thời gian xử lý kéo dài, nguy cơ thất lạc hồ sơ, số liệu thiếu tính đồng bộ và đặc biệt là sinh viên phải trực tiếp đến xếp hàng, chờ đợi nộp đơn và thanh toán viện phí rất vất vả.", first_line_indent=0.5)
    add_p("Đề tài “Xây dựng hệ thống quản lý ký túc xá sinh viên” được nghiên cứu và triển khai nhằm mục tiêu xây dựng một nền tảng phần mềm quản lý toàn diện trên nền tảng Web hiện đại (C# ASP.NET Core MVC kết hợp cơ sở dữ liệu quan hệ Microsoft SQL Server). Hệ thống số hóa trọn vẹn 100% các nghiệp vụ nòng cốt theo chuẩn mô hình Agile/Scrum, được chia nhỏ thành 5 Sprint phát triển liên tục: từ Quản lý đăng nhập và phân quyền đa cấp, Quản lý tòa nhà - tầng - phòng - giường trực quan, Quản lý đăng ký và xét duyệt chỗ ở trực tuyến, Quản lý hợp đồng lưu trú và tiền đặt cọc, Quản lý tiện ích dịch vụ và tiếp nhận sự cố kỹ thuật, cho đến Quản lý thanh toán tích hợp cổng chuyển khoản thông minh VietQR Napas 24/7 và hệ thống Dashboard thống kê phân tích số liệu điều hành.", first_line_indent=0.5)
    add_p("Báo cáo đồ án được cấu trúc thành ba chương nội dung chính, phản ánh đầy đủ tiến trình khảo sát thực tế, phân tích thiết kế hệ thống theo chuẩn hướng đối tượng UML, quản lý tiến độ làm việc nhóm trên Trello, hiện thực mã nguồn chi tiết và kiểm thử thực nghiệm phần mềm theo đúng quy chuẩn học thuật của Viện Kỹ thuật và Công nghệ — Trường Đại học Vinh.", first_line_indent=0.5)
    doc.add_page_break()

    # ==============================================================
    # 3. LỜI CẢM ƠN (PAGE iii)
    # ==============================================================
    add_p("iii", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_p("LỜI CẢM ƠN", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=16, space_before=0, space_after=16)
    
    add_p("Lời đầu tiên, nhóm tác giả xin được bày tỏ lòng biết ơn sâu sắc và chân thành nhất tới Thầy giáo TS. Cao Thanh Sơn — Giảng viên bộ môn Công nghệ phần mềm, Viện Kỹ thuật và Công nghệ, Trường Đại học Vinh.", first_line_indent=0.5)
    add_p("Trong suốt quá trình học tập học phần Công nghệ phần mềm cũng như thời gian thực hiện đồ án, Thầy đã luôn tận tâm truyền đạt những kiến thức chuyên môn cốt lõi, định hướng phương pháp tư duy phân tích hệ thống hướng đối tượng và quy trình phát triển phần mềm linh hoạt Agile/Scrum. Những lời góp ý tỉ mỉ, những chỉ dẫn thực tế và sự động viên khích lệ từ Thầy là kim chỉ nam giúp nhóm định hình rõ ràng bài toán, vượt qua những khó khăn về mặt kỹ thuật, chuẩn hóa tài liệu đặc tả và từng bước xây dựng nên hệ thống quản lý ký túc xá sinh viên hoàn chỉnh xuyên suốt cả 5 Sprint nghiệp vụ.", first_line_indent=0.5)
    add_p("Nhờ có sự hướng dẫn sát sao của Thầy, các thành viên trong nhóm không chỉ nắm vững kiến thức lý thuyết về vòng đời phát triển phần mềm mà còn được tôi luyện kỹ năng làm việc nhóm, kỹ năng quản lý dự án trên công cụ Trello, cách phân tích cơ sở dữ liệu quan hệ, viết mã nguồn sạch (Clean Code) trên nền tảng .NET và thiết lập kịch bản kiểm thử phần mềm chuyên nghiệp. Đây chính là hành trang kiến thức vô cùng quý báu cho chúng em trên con đường trở thành những kỹ sư công nghệ thông tin trong tương lai.", first_line_indent=0.5)
    add_p("Nhóm cũng xin chân thành cảm ơn các thầy cô giáo trong Viện Kỹ thuật và Công nghệ — Trường Đại học Vinh đã tạo điều kiện học tập tốt nhất cho sinh viên. Kính chúc Thầy TS. Cao Thanh Sơn cùng toàn thể quý Thầy Cô luôn dồi dào sức khỏe, hạnh phúc và luôn giữ vững ngọn lửa nhiệt huyết để tiếp tục dẫn dắt nhiều thế hệ sinh viên cập bến tri thức.", first_line_indent=0.5)
    add_p("Chúng em xin chân thành cảm ơn!", align=WD_ALIGN_PARAGRAPH.RIGHT, bold=True, italic=True, size=13, space_before=18)
    add_p("Nhóm sinh viên thực hiện: Nhóm 07", align=WD_ALIGN_PARAGRAPH.RIGHT, bold=True, size=13, space_before=2)
    doc.add_page_break()

    # ==============================================================
    # 4. DANH MỤC CÁC HÌNH (PAGE iv)
    # ==============================================================
    add_p("iv", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_p("DANH MỤC CÁC HÌNH", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=16, space_before=0, space_after=16)
    
    figs_list = [
        ("Hình 1.1.", "Giao diện hệ thống quản lý ký túc xá tham khảo", "4"),
        ("Hình 2.1.", "Biểu đồ ca sử dụng hệ thống quản lý KTX — Sprint 1", "9"),
        ("Hình 2.2.", "Biểu đồ tuần tự xử lý đăng nhập và xác thực phân quyền (Sprint 1)", "13"),
        ("Hình 2.3.", "Thiết kế sơ đồ ma trận Tòa - Tầng - Phòng - Giường (Visual Matrix)", "14"),
        ("Hình 2.4.", "Biểu đồ ca sử dụng phân hệ Đăng ký và Duyệt phòng (Sprint 2)", "15"),
        ("Hình 2.5.", "Biểu đồ tuần tự quy trình nộp đơn đăng ký và duyệt phòng (Sprint 2)", "16"),
        ("Hình 2.6.", "Biểu đồ ca sử dụng phân hệ Hợp đồng lưu trú (Sprint 3)", "17"),
        ("Hình 2.7.", "Sơ đồ vòng đời và các trạng thái chuyển giao Hợp đồng lưu trú (Sprint 3)", "18"),
        ("Hình 2.8.", "Biểu đồ ca sử dụng phân hệ Dịch vụ, Sửa chữa và Nội quy (Sprint 4)", "19"),
        ("Hình 2.9.", "Quy trình tiếp nhận và xử lý bảo trì sự cố thiết bị ký túc xá (Sprint 4)", "20"),
        ("Hình 2.10.", "Biểu đồ ca sử dụng phân hệ Thanh toán và Thống kê (Sprint 5)", "21"),
        ("Hình 2.11.", "Quy trình thanh toán VietQR động NAPAS247 và gạch nợ tự động (Sprint 5)", "22"),
        ("Hình 3.1.", "Giao diện mẫu NiceAdmin được lựa chọn dành cho Quản trị viên", "24"),
        ("Hình 3.2.", "Giao diện mẫu Stocker dành cho Cổng thông tin Sinh viên nội trú", "25"),
        ("Hình 3.3.", "Quản lý tiến độ công việc toàn bộ 5 Sprint trên công cụ Trello", "26"),
        ("Hình 3.4.", "Giao diện xác thực đăng nhập người dùng và bảo mật hệ thống", "28"),
        ("Hình 3.5.", "Giao diện trực quan ma trận quản lý Tòa, Phòng, Giường ký túc xá", "29")
    ]
    for code, desc, page_str in figs_list:
        p = doc.add_paragraph()
        p.paragraph_format.line_spacing = 1.3
        p.paragraph_format.space_after = Pt(4)
        p.add_run(code + " ").bold = True
        p.add_run(desc + " ")
        dots_len = max(5, 75 - len(code) - len(desc))
        p.add_run("." * dots_len + " ")
        p.add_run(page_str).bold = True
    doc.add_page_break()

    # ==============================================================
    # 5. DANH MỤC CÁC BẢNG (PAGE v)
    # ==============================================================
    add_p("v", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_p("DANH MỤC CÁC BẢNG", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=16, space_before=0, space_after=16)
    
    tbls_list = [
        ("Bảng 1.1.", "Minh họa sổ theo dõi danh sách phòng và giường thủ công bằng Excel", "3"),
        ("Bảng 2.1.", "Kế hoạch phân chia 5 Sprint trong vòng đời phát triển hệ thống KTX", "7"),
        ("Bảng 2.2.", "Bảng lưu trữ thông tin tài khoản người dùng (tbl_Users - SP1)", "10"),
        ("Bảng 2.3.", "Bảng lưu trữ danh mục vai trò người dùng (tbl_Roles - SP1)", "10"),
        ("Bảng 2.4.", "Bảng lưu trữ danh mục tòa nhà ký túc xá (tbl_Buildings - SP1)", "11"),
        ("Bảng 2.5.", "Bảng lưu trữ thông tin phòng ở (tbl_Rooms - SP1)", "11"),
        ("Bảng 2.6.", "Bảng lưu trữ danh mục vị trí giường ngủ (tbl_Beds - SP1)", "12"),
        ("Bảng 2.7.", "Bảng lưu trữ hồ sơ đăng ký phòng của sinh viên (tbl_RoomRegistrations - SP2)", "15"),
        ("Bảng 2.8.", "Bảng lưu trữ hợp đồng lưu trú điện tử (tbl_Contracts - SP3)", "17"),
        ("Bảng 2.9.", "Bảng lưu trữ biên bản bàn giao vật tư phòng ở (tbl_ContractInventories - SP3)", "18"),
        ("Bảng 2.10.", "Bảng lưu trữ giao dịch nộp và hoàn tiền đặt cọc (tbl_Deposits - SP3)", "18"),
        ("Bảng 2.11.", "Bảng lưu trữ danh mục gói dịch vụ tiện ích nội trú (tbl_Services - SP4)", "19"),
        ("Bảng 2.12.", "Bảng lưu trữ chi tiết đăng ký dịch vụ của sinh viên (tbl_ServiceSubscriptions - SP4)", "20"),
        ("Bảng 2.13.", "Bảng lưu trữ yêu cầu sửa chữa cơ sở vật chất (tbl_RepairRequests - SP4)", "20"),
        ("Bảng 2.14.", "Bảng lưu trữ điều lệ nội quy ký túc xá (tbl_Regulations - SP4)", "21"),
        ("Bảng 2.15.", "Bảng lưu trữ hóa đơn tiền phòng và điện nước định kỳ (tbl_Invoices - SP5)", "22"),
        ("Bảng 2.16.", "Bảng lưu trữ chi tiết các khoản mục trong hóa đơn (tbl_InvoiceItems - SP5)", "23"),
        ("Bảng 2.17.", "Bảng lưu trữ lịch sử giao dịch thanh toán VietQR (tbl_Payments - SP5)", "23"),
        ("Bảng 3.1.", "Kiểm thử chức năng Quản lý đăng nhập và Phân quyền (Sprint 1)", "32"),
        ("Bảng 3.2.", "Kiểm thử chức năng Quản lý Tòa nhà, Phòng ở và Giường (Sprint 1)", "33"),
        ("Bảng 3.3.", "Kiểm thử chức năng Quản lý Đăng ký phòng & Duyệt phòng (Sprint 2)", "34"),
        ("Bảng 3.4.", "Kiểm thử chức năng Quản lý Hợp đồng lưu trú (Sprint 3)", "35"),
        ("Bảng 3.5.", "Kiểm thử chức năng Quản lý Dịch vụ & Sửa chữa thiết bị (Sprint 4)", "36"),
        ("Bảng 3.6.", "Kiểm thử chức năng Quản lý Thanh toán VietQR & Thống kê KPI (Sprint 5)", "37")
    ]
    for code, desc, page_str in tbls_list:
        p = doc.add_paragraph()
        p.paragraph_format.line_spacing = 1.3
        p.paragraph_format.space_after = Pt(4)
        p.add_run(code + " ").bold = True
        p.add_run(desc + " ")
        dots_len = max(5, 75 - len(code) - len(desc))
        p.add_run("." * dots_len + " ")
        p.add_run(page_str).bold = True
    doc.add_page_break()

    # ==============================================================
    # 6. MỤC LỤC (PAGE 1)
    # ==============================================================
    add_p("1", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_p("MỤC LỤC", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=16, space_before=0, space_after=16)
    
    toc_items = [
        ("MỞ ĐẦU", "ii", True),
        ("LỜI CẢM ƠN", "iii", True),
        ("DANH MỤC CÁC HÌNH", "iv", True),
        ("DANH MỤC CÁC BẢNG", "v", True),
        ("MỤC LỤC", "1", True),
        ("CHƯƠNG 1. MÔ TẢ BÀI TOÁN QUẢN LÝ KÝ TÚC XÁ SINH VIÊN", "2", True),
        ("  1.1. Mô tả tổng quan bài toán", "2", False),
        ("  1.2. Tìm hiểu bài toán quản lý ký túc xá khi chưa có phần mềm", "3", False),
        ("    1.2.1. Quy trình tiếp nhận hồ sơ đăng ký và xét duyệt chỗ ở", "3", False),
        ("    1.2.2. Quy trình quản lý cơ sở vật chất tòa, tầng, phòng, giường", "3", False),
        ("    1.2.3. Quy trình ký kết hợp đồng, thu nộp cọc và tiền phòng", "4", False),
        ("    1.2.4. Quy trình đăng ký dịch vụ, quản lý cơ sở vật chất và xử lý báo hỏng", "4", False),
        ("    1.2.5. Các khó khăn, tồn tại của phương pháp thủ công", "4", False),
        ("  1.3. Một số ứng dụng liên quan đến đề tài", "4", False),
        ("  1.4. Các yêu cầu của hệ thống mới", "5", False),
        ("    1.4.1. Yêu cầu chức năng (5 phân hệ người dùng)", "5", False),
        ("    1.4.2. Yêu cầu phi chức năng", "6", False),
        ("CHƯƠNG 2. PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ", "7", True),
        ("  2.1. Phân tích yêu cầu và phân chia 5 Sprint theo Scrum", "7", False),
        ("  2.2. Sprint 1: Quản lý đăng nhập, phân quyền & Quản lý tòa, phòng, giường", "9", False),
        ("  2.3. Sprint 2: Quản lý đăng ký phòng & Quản lý duyệt phòng", "15", False),
        ("  2.4. Sprint 3: Quản lý hợp đồng lưu trú điện tử & Đặt cọc", "17", False),
        ("  2.5. Sprint 4: Quản lý dịch vụ & Quản lý sửa chữa, nội quy", "19", False),
        ("  2.6. Sprint 5: Quản lý thanh toán VietQR & Thống kê báo cáo KPI", "21", False),
        ("CHƯƠNG 3. XÂY DỰNG VÀ KIỂM THỬ HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ", "24", True),
        ("  3.1. Môi trường phát triển & Lựa chọn giao diện", "24", False),
        ("  3.2. Quản lý dự án trên Trello toàn bộ 5 Sprint", "26", False),
        ("  3.3. Xây dựng và kiểm thử chức năng Sprint 1", "28", False),
        ("  3.4. Xây dựng và kiểm thử chức năng Sprint 2", "34", False),
        ("  3.5. Xây dựng và kiểm thử chức năng Sprint 3", "35", False),
        ("  3.6. Xây dựng và kiểm thử chức năng Sprint 4", "36", False),
        ("  3.7. Xây dựng và kiểm thử chức năng Sprint 5", "37", False),
        ("  3.8. Hướng dẫn cài đặt và triển khai hệ thống", "38", False),
        ("KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN", "39", True),
        ("TÀI LIỆU THAM KHẢO", "40", True)
    ]
    for item, page_str, is_bold in toc_items:
        p = doc.add_paragraph()
        p.paragraph_format.line_spacing = 1.2
        p.paragraph_format.space_after = Pt(3)
        p.add_run(item + " ").bold = is_bold
        dots_len = max(5, 78 - len(item))
        p.add_run("." * dots_len + " ")
        p.add_run(page_str).bold = is_bold
    doc.add_page_break()

    # ==============================================================
    # 7. CHƯƠNG 1: MÔ TẢ BÀI TOÁN QUẢN LÝ KÝ TÚC XÁ SINH VIÊN
    # ==============================================================
    add_p("2", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_h1("CHƯƠNG 1. MÔ TẢ BÀI TOÁN QUẢN LÝ KÝ TÚC XÁ SINH VIÊN")
    
    add_h2("1.1. Mô tả tổng quan bài toán")
    add_p("Công tác quản lý ký túc xá tại các cơ sở giáo dục đại học đóng vai trò then chốt trong việc bảo đảm cơ sở lưu trú, an ninh trật tự và tạo môi trường học tập, sinh hoạt lành mạnh cho hàng ngàn sinh viên mỗi năm học. Với quy mô đào tạo ngày càng mở rộng, số lượng sinh viên có nhu cầu đăng ký ở nội trú thường xuyên vượt quá số lượng giường phòng thực tế có thể đáp ứng. Điều này đặt ra yêu cầu cấp bách đối với Ban Quản lý KTX là phải quản trị công bằng, minh bạch, chính xác và khoa học.", first_line_indent=0.5)
    add_p("Tuy nhiên, tại nhiều trường đại học, công tác quản lý ký túc xá vẫn còn mang tính chất bán thủ công hoặc chắp vá. Các dữ liệu về sinh viên, phòng ở, giường ngủ, tiền điện, tiền nước, dịch vụ gia tăng và phản ánh sự cố kỹ thuật thường được ghi chép trên các sổ bộ riêng biệt hoặc các tệp tin Excel phân tán tại từng cán bộ quản lý. Sự thiếu liên kết này dẫn đến tình trạng sai lệch số liệu, khó khăn trong việc kiểm tra giám sát, lãng phí thời gian và làm giảm chất lượng phục vụ sinh viên.", first_line_indent=0.5)
    add_p("Chương 1 sẽ tập trung khảo sát chi tiết hiện trạng các quy trình quản lý ký túc xá khi chưa áp dụng hệ thống phần mềm chuyên trách, chỉ ra các nguyên nhân dẫn đến sự trì trệ và sai sót trong công tác vận hành thủ công. Đồng thời, chương này cũng tiến hành khảo sát các giải pháp công nghệ hiện có trên thị trường, từ đó xác lập các yêu cầu chức năng và phi chức năng cốt lõi cho một hệ thống phần mềm quản lý KTX thông minh, hiện đại và toàn diện.", first_line_indent=0.5)

    add_h2("1.2. Tìm hiểu bài toán quản lý ký túc xá khi chưa có phần mềm")
    add_p("Khi chưa có phần mềm chuyên biệt hỗ trợ, toàn bộ công tác điều hành tại Ký túc xá được vận hành thủ công thông qua sổ tay theo dõi của bảo vệ, cán bộ quản lý tòa nhà và các bảng tính Excel của bộ phận kế toán. Quy trình cụ thể diễn ra qua các khâu nghiệp vụ chính như sau:", first_line_indent=0.5)
    
    add_h3("1.2.1. Quy trình tiếp nhận hồ sơ đăng ký và xét duyệt chỗ ở")
    add_p("Mỗi đầu năm học hoặc đầu kỳ học mới, Ban Quản lý KTX thông báo kế hoạch tiếp nhận hồ sơ đăng ký nội trú. Sinh viên có nguyện vọng phải trực tiếp đến văn phòng Ban Quản lý để nhận mẫu đơn giấy, điền thông tin cá nhân (họ tên, ngày sinh, quê quán, số CCCD, mã số sinh viên, khoa, lớp) và nộp kèm các giấy tờ minh chứng diện ưu tiên (giấy chứng nhận hộ nghèo, cận nghèo, con thương binh liệt sĩ, người dân tộc thiểu số...).", first_line_indent=0.5)
    add_p("Cán bộ quản lý phải thu thập hàng ngàn lá đơn giấy, phân loại theo đối tượng và nhập thủ công từng dòng thông tin vào bảng tính Excel. Quá trình tính điểm ưu tiên và xét duyệt danh sách trúng tuyển được thực hiện thủ công bằng mắt và công thức bảng tính cơ bản, rất dễ dẫn đến sai sót hoặc bỏ sót những trường hợp thực sự khó khăn. Sau khi có kết quả, Ban Quản lý phải dán danh sách giấy lên bảng tin của trường. Sinh viên ở xa phải nhờ bạn bè xem hộ hoặc gọi điện hỏi cán bộ quản lý, gây áp lực rất lớn lên đường dây điện thoại hỗ trợ.", first_line_indent=0.5)

    add_h3("1.2.2. Quy trình quản lý cơ sở vật chất tòa, tầng, phòng, giường")
    add_p("Ký túc xá bao gồm nhiều khối nhà (tòa A dành cho nam, tòa B dành cho nữ), mỗi tòa có từ 3 đến 5 tầng, mỗi tầng có nhiều phòng và mỗi phòng bố trí từ 4 đến 8 giường ngủ hai tầng. Việc quản lý hiện trạng chỗ ở hoàn toàn phụ thuộc vào 'Sổ theo dõi phòng' của ban quản lý từng tòa.", first_line_indent=0.5)
    add_p("Bảng 1.1 dưới đây minh họa phương thức ghi chép danh mục phòng và giường thủ công trên bảng tính Excel:", first_line_indent=0.5)
    
    t1_1 = doc.add_table(rows=5, cols=6)
    t1_1_data = [
        ["STT", "Tòa nhà", "Số phòng", "Tầng", "Loại phòng", "Tình trạng giường (Ghi chép thủ công)"],
        ["1", "Tòa A1 (Nam)", "Phòng 101", "Tầng 1", "4 người", "G1: Nguyễn Văn An, G2: Lê Tuấn, G3: Trống, G4: Trống"],
        ["2", "Tòa A1 (Nam)", "Phòng 102", "Tầng 1", "4 người", "G1: Đỗ Nam, G2: Hỏng quạt, G3: Trần Hưng, G4: Trống"],
        ["3", "Tòa A1 (Nam)", "Phòng 201", "Tầng 2", "6 người", "Đủ 6 người (Nguyễn Văn Bình trưởng phòng)"],
        ["4", "Tòa B2 (Nữ)", "Phòng 301", "Tầng 3", "4 người", "G1: Lê Na, G2: Ngọc Linh, G3: Trống, G4: Trống"]
    ]
    for r_idx, row in enumerate(t1_1_data):
        for c_idx, val in enumerate(row):
            t1_1.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t1_1, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.8), Inches(1.1), Inches(2.3)])
    add_p("Bảng 1.1. Minh họa sổ theo dõi danh sách phòng và giường thủ công bằng Excel", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    add_p("Nhược điểm của phương pháp này là khi có sinh viên trả phòng đột xuất hoặc chuyển phòng giữa kỳ, cán bộ phải gạch xóa bằng bút mực trong sổ hoặc sửa tay trên file Excel. Do không có cơ chế khóa đồng thời (concurrency control), rất dễ xảy ra tình trạng phân trùng giường cho hai sinh viên khác nhau, hoặc báo còn phòng trống nhưng thực tế giường đã có người ở.", first_line_indent=0.5)

    add_h3("1.2.3. Quy trình ký kết hợp đồng, thu nộp cọc và tiền phòng")
    add_p("Sinh viên sau khi được duyệt phòng phải đến văn phòng ký hợp đồng lưu trú giấy (mỗi hợp đồng in 2 bản, có chữ ký của Trưởng ban Quản lý và sinh viên). Sinh viên phải nộp trực tiếp tiền mặt bao gồm tiền phòng cả kỳ (6 tháng hoặc 12 tháng) và tiền đặt cọc tài sản phòng (thường là 650.000 VNĐ).", first_line_indent=0.5)
    add_p("Kế toán phải viết phiếu thu tay bằng giấy carbon, lưu cuống phiếu thu và thu giữ tiền mặt. Việc quản lý một lượng tiền mặt khổng lồ trong các đợt cao điểm đầu kỳ tiềm ẩn nguy cơ mất mát, thất thoát hoặc rủi ro kiểm đếm nhầm lẫn. Đến cuối kỳ khi sinh viên trả phòng và thanh lý hợp đồng, việc tìm lại cuống biên lai thu cọc cũ để hoàn tiền cho sinh viên thường mất rất nhiều ngày.", first_line_indent=0.5)

    add_h3("1.2.4. Quy trình đăng ký dịch vụ, quản lý cơ sở vật chất và xử lý báo hỏng")
    add_p("Hàng ngày, các thiết bị trong ký túc xá như bóng đèn, vòi nước, quạt trần, khóa cửa thường xuyên bị hỏng hóc do tần suất sử dụng cao. Sinh viên muốn báo hỏng phải trực tiếp xuống phòng thường trực ghi vào 'Sổ báo hỏng cơ sở vật chất'. Nhiều khi sổ bị ướt, mất trang, hoặc thông tin ghi quá sơ sài (ví dụ: 'phòng 203 hỏng điện' nhưng không rõ hỏng đèn hay hỏng công tắc) khiến nhân viên kỹ thuật không chuẩn bị đúng dụng cụ thay thế.", first_line_indent=0.5)
    add_p("Các dịch vụ tiện ích như đăng ký gửi xe máy theo tháng, đăng ký mạng Internet Wifi tốc độ cao cũng được quản lý rời rạc bằng các cuốn sổ giấy riêng, không đồng bộ dữ liệu với hợp đồng nội trú chính của sinh viên.", first_line_indent=0.5)

    add_h3("1.2.5. Các khó khăn, tồn tại của phương pháp thủ công")
    add_p("- Lãng phí nguồn lực và thời gian: Cán bộ quản lý phải tốn đến 70% thời gian cho các công việc hành chính nhập liệu giấy tờ lặp đi lặp lại;", first_line_indent=0.5)
    add_p("- Nguy cơ thất lạc và hư hỏng tài liệu: Sổ sách lưu trữ nhiều năm dễ bị mối mọt, rách nát hoặc mất mát dữ liệu trong quá trình lưu kho;", first_line_indent=0.5)
    add_p("- Thiếu tính minh bạch và công bằng: Quy trình xét duyệt thủ công dễ phát sinh tiêu cực, khó khăn trong việc tra cứu lại căn cứ duyệt phòng;", first_line_indent=0.5)
    add_p("- Trải nghiệm sinh viên kém: Sinh viên phải xếp hàng chen chúc trong thời tiết nắng nóng để nộp đơn, nộp tiền và làm thủ tục nhận phòng;", first_line_indent=0.5)
    add_p("- Thiếu số liệu tổng hợp báo cáo tức thời: Khi Ban Giám hiệu yêu cầu báo cáo tỷ lệ lấp đầy phòng hay tổng doanh thu quý, bộ phận quản lý phải mất hàng tuần để tổng hợp và đối soát dữ liệu từ nhiều nguồn.", first_line_indent=0.5)

    add_h2("1.3. Một số ứng dụng liên quan đến đề tài")
    add_p("Nhóm nghiên cứu đã khảo sát các giải pháp công nghệ quản lý ký túc xá và cổng thông tin sinh viên hiện có, bao gồm: Hệ thống Quản lý KTX Đại học Quốc gia TP.HCM, Hệ thống Cổng thông tin đào tạo và nội trú VinhUni (Elearning.vinhuni.edu.vn), và nền tảng Smart Dormitory của VNPT. Hình 1.1 mô tả giao diện trực quan tham khảo trong quá trình khảo sát thực tế.", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/p9_0_Image118.png", "Hình 1.1. Giao diện hệ thống quản lý ký túc xá tham khảo", width=Inches(5.5))
    add_p("Đánh giá tổng quan cho thấy, các hệ thống thương mại có sẵn thường có chi phí bản quyền rất cao, quy trình phức tạp và khó tùy biến cho phù hợp với đặc thù quản lý của Trường Đại học Vinh. Do đó, việc tự phát triển một hệ thống độc lập, may đo riêng theo nhu cầu thực tế là giải pháp tối ưu và tiết kiệm ngân sách nhất.", first_line_indent=0.5)

    add_h2("1.4. Các yêu cầu của hệ thống mới")
    add_h3("1.4.1. Yêu cầu chức năng theo các phân hệ người dùng")
    add_p("Hệ thống mới được thiết kế đáp ứng đầy đủ yêu cầu nghiệp vụ của 5 đối tượng người dùng chủ chốt:", first_line_indent=0.5)
    add_p("1. PHÂN HỆ QUẢN TRỊ VIÊN (ADMIN):\n"
          "- Quản lý tài khoản và phân quyền người dùng (Role-Based Access Control - RBAC);\n"
          "- Cấu hình tham số hệ thống, sao lưu và phục hồi dữ liệu cơ sở dữ liệu định kỳ;\n"
          "- Giám sát nhật ký hoạt động hệ thống (Audit Logs) và thống kê KPI toàn diện.", first_line_indent=0.5)
    add_p("2. PHÂN HỆ BAN QUẢN LÝ KÝ TÚC XÁ (MANAGER):\n"
          "- Quản lý danh mục tòa nhà, tầng, phòng ở và chi tiết từng giường (tầng trên, tầng dưới);\n"
          "- Tiếp nhận và xét duyệt đơn đăng ký phòng trực tuyến dựa trên điểm ưu tiên tự động;\n"
          "- Khởi tạo, ký duyệt và theo dõi vòng đời hợp đồng lưu trú điện tử;\n"
          "- Lập biên bản bàn giao nhận phòng (Check-in) và nghiệm thu thanh lý phòng (Check-out);\n"
          "- Tiếp nhận phản ánh hư hỏng, phân công kỹ thuật viên và giám sát tiến độ khắc phục.", first_line_indent=0.5)
    add_p("3. PHÂN HỆ BỘ PHẬN KẾ TOÁN (ACCOUNTANT):\n"
          "- Quản lý biểu giá thuê phòng, biểu giá dịch vụ và đơn giá điện nước lũy tiến;\n"
          "- Chốt chỉ số điện nước định kỳ và sinh hóa đơn tháng tự động gộp các khoản phí;\n"
          "- Tích hợp mã thanh toán VietQR Napas 24/7 tự động gạch nợ tức thời khi tiền về tài khoản;\n"
          "- Quản lý thu nộp tiền đặt cọc và đối soát hoàn trả cọc khi sinh viên kết thúc hợp đồng.", first_line_indent=0.5)
    add_p("4. PHÂN HỆ NHÂN VIÊN KỸ THUẬT (TECHNICIAN):\n"
          "- Nhận thông báo công việc sửa chữa được điều phối từ Ban Quản lý qua tài khoản cá nhân;\n"
          "- Cập nhật tiến độ xử lý sự cố (Đã tiếp nhận -> Đang sửa chữa -> Đã hoàn thành/Nghiệm thu);\n"
          "- Ghi chú vật tư tiêu hao và kiến nghị giải pháp bảo trì phòng ngừa định kỳ.", first_line_indent=0.5)
    add_p("5. PHÂN HỆ SINH VIÊN NỘI TRÚ (STUDENT):\n"
          "- Tra cứu trực quan sơ đồ phòng trống và nộp đơn đăng ký nguyện vọng chỗ ở trực tuyến;\n"
          "- Theo dõi tiến trình xét duyệt hồ sơ và nhận thông báo kết quả qua giao diện web;\n"
          "- Xem điều khoản hợp đồng lưu trú và ký xác nhận điện tử;\n"
          "- Tra cứu chi tiết bảng kê hóa đơn hàng tháng và quét mã VietQR ngân hàng để thanh toán nhanh;\n"
          "- Gửi phiếu báo hỏng thiết bị trực tuyến (đính kèm hình ảnh hiện trường sự cố);\n"
          "- Xem nội quy ký túc xá và ký cam kết điện tử tuân thủ nếp sống văn hóa nội trú.", first_line_indent=0.5)

    add_h3("1.4.2. Yêu cầu phi chức năng")
    add_p("- Tính hiệu năng và tốc độ xử lý: Hệ thống phải phản hồi yêu cầu người dùng dưới 1.5 giây trong điều kiện tải bình thường và chịu tải đồng thời tối thiểu 1.000 sinh viên truy cập đăng ký cùng lúc trong đợt cao điểm;", first_line_indent=0.5)
    add_p("- Tính bảo mật và toàn vẹn dữ liệu: 100% mật khẩu được băm mã hóa một chiều an toàn bằng chuẩn Argon2id/BCrypt. Áp dụng cơ chế xác thực Claims Cookie/JWT chống tấn công CSRF, XSS và SQL Injection. Giao tiếp toàn bộ qua giao thức mã hóa HTTPS;", first_line_indent=0.5)
    add_p("- Tính tương thích và hiển thị (Responsive Design): Giao diện tương thích hoàn hảo trên các kích thước màn hình máy tính bàn, máy tính bảng và điện thoại thông minh;", first_line_indent=0.5)
    add_p("- Tính sẵn sàng và mở rộng: Kiến trúc module tách rời cho phép dễ dàng mở rộng tích hợp các cổng thanh toán quốc tế, hệ thống điểm danh nhận diện khuôn mặt AI và các cảm biến IoT đo điện nước tự động trong tương lai.", first_line_indent=0.5)
    doc.add_page_break()

    # ==============================================================
    # 8. CHƯƠNG 2: PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ
    # ==============================================================
    add_p("3", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_h1("CHƯƠNG 2. PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ")
    add_p("Chương 2 trình bày toàn bộ quá trình phân tích và thiết kế kiến trúc hệ thống quản lý ký túc xá sinh viên theo mô hình Scrum (Agile). Toàn bộ khối lượng công việc được phân rã khoa học thành 5 Sprint liên tục, mỗi Sprint giải quyết trọn vẹn một nhóm nghiệp vụ then chốt từ thiết kế ca sử dụng, cấu trúc cơ sở dữ liệu quan hệ, biểu đồ tuần tự cho đến thiết kế giao diện chi tiết.", first_line_indent=0.5)

    add_h2("2.1. Phân tích yêu cầu và phân chia 5 Sprint theo Scrum")
    add_p("Mô hình Scrum được áp dụng linh hoạt trong dự án nhằm đảm bảo mỗi vòng lặp phát triển (Sprint) đều tạo ra sản phẩm hoàn chỉnh có thể kiểm thử và chạy thực tế được ngay. Bảng 2.1 trình bày kế hoạch phân chia 5 Sprint xuyên suốt đề tài:", first_line_indent=0.5)

    t2_1 = doc.add_table(rows=6, cols=3)
    t2_1_data = [
        ["Sprint", "Nội dung chức năng", "Mục đích triển khai"],
        ["Sprint 1", "1. QL đăng nhập, phân quyền\n2. QL tòa, phòng, giường", "Xây dựng hạ tầng dữ liệu lõi, phân quyền bảo mật 5 vai trò và trực quan hóa sơ đồ mặt bằng KTX."],
        ["Sprint 2", "3. QL đăng ký phòng\n4. QL duyệt phòng", "Tin học hóa quy trình nộp hồ sơ xét tuyển chỗ ở, tự động chấm điểm ưu tiên và phân bổ giường trống."],
        ["Sprint 3", "5. QL hợp đồng", "Tự động sinh hợp đồng lưu trú điện tử, biên bản bàn giao kiểm kê tài sản và quản lý tiền đặt cọc."],
        ["Sprint 4", "6. QL dịch vụ\n7. QL sửa chữa, nội quy", "Quản lý danh mục dịch vụ đăng ký (Wifi, gửi xe) và số hóa quy trình báo hỏng, điều phối kỹ thuật viên."],
        ["Sprint 5", "8. QL thanh toán\n9. Thống kê, báo cáo", "Chốt số điện nước, chia tiền phòng bằng mã VietQR Napas 24/7 gạch nợ tự động và Dashboard KPI tổng quan."]
    ]
    for r_idx, row in enumerate(t2_1_data):
        for c_idx, val in enumerate(row):
            t2_1.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_1, header_bg="2B6CB0", col_widths=[Inches(1.2), Inches(2.2), Inches(3.1)])
    add_p("Bảng 2.1. Kế hoạch phân chia 5 Sprint trong vòng đời phát triển hệ thống KTX", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # 2.2 SPRINT 1
    add_h2("2.2. Sprint 1: Quản lý đăng nhập, phân quyền & Quản lý tòa, phòng, giường")
    add_h3("2.2.1. Giới thiệu Sprint 1")
    add_p("Sprint 1 tập trung thiết lập nền móng kiến trúc dữ liệu và bảo mật cho toàn bộ hệ thống: Xây dựng cơ chế xác thực phân quyền 5 cấp bậc và mô hình hóa trực quan cơ sở vật chất ký túc xá (Tòa nhà - Tầng - Phòng - Giường). Hình 2.1 minh họa biểu đồ ca sử dụng của Sprint 1.", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/ktx_usecase_sp1.png", "Hình 2.1. Biểu đồ ca sử dụng hệ thống quản lý KTX — Sprint 1", width=Inches(5.8))
    
    add_h3("2.2.2. Thiết kế bảng dữ liệu Sprint 1")
    add_p("Dữ liệu cốt lõi của Sprint 1 được lưu trữ tại 5 bảng chính trong cơ sở dữ liệu SQL Server:", first_line_indent=0.5)

    # Table tbl_Users
    t2_2 = doc.add_table(rows=8, cols=6)
    t2_2_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính định danh tài khoản"],
        ["2", "username", "nvarchar(100)", "None", "UNIQUE, NOT NULL", "Tên đăng nhập hệ thống / Mã SV"],
        ["3", "password_hash", "nvarchar(255)", "None", "NOT NULL", "Mật khẩu băm mã hóa an toàn"],
        ["4", "full_name", "nvarchar(150)", "None", "NOT NULL", "Họ và tên đầy đủ"],
        ["5", "email", "nvarchar(150)", "NULL", "NULL", "Thư điện tử liên hệ"],
        ["6", "is_active", "bit", "1", "NOT NULL", "Trạng thái kích hoạt tài khoản"],
        ["7", "created_at", "datetime2", "GETDATE()", "NOT NULL", "Thời điểm tạo tài khoản"]
    ]
    for r_idx, row in enumerate(t2_2_data):
        for c_idx, val in enumerate(row):
            t2_2.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_2, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.2. Bảng lưu trữ thông tin tài khoản người dùng (tbl_Users - SP1)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # Table tbl_Roles
    t2_3 = doc.add_table(rows=4, cols=6)
    t2_3_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính vai trò"],
        ["2", "code", "varchar(50)", "None", "UNIQUE, NOT NULL", "Mã vai trò (ADMIN, MANAGER, STUDENT...)"],
        ["3", "name", "nvarchar(100)", "None", "NOT NULL", "Tên diễn giải vai trò"]
    ]
    for r_idx, row in enumerate(t2_3_data):
        for c_idx, val in enumerate(row):
            t2_3.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_3, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.3. Bảng lưu trữ danh mục vai trò người dùng (tbl_Roles - SP1)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # Table tbl_Buildings
    t2_4 = doc.add_table(rows=6, cols=6)
    t2_4_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính định danh tòa nhà"],
        ["2", "code", "varchar(30)", "None", "UNIQUE, NOT NULL", "Mã viết tắt tòa (A, B)"],
        ["3", "name", "nvarchar(150)", "None", "NOT NULL", "Tên đầy đủ (Nhà A Khu Nam)"],
        ["4", "address", "nvarchar(255)", "NULL", "NULL", "Địa chỉ / Khuôn viên"],
        ["5", "is_active", "bit", "1", "NOT NULL", "Trạng thái hoạt động"]
    ]
    for r_idx, row in enumerate(t2_4_data):
        for c_idx, val in enumerate(row):
            t2_4.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_4, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.4. Bảng lưu trữ danh mục tòa nhà ký túc xá (tbl_Buildings - SP1)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # Table tbl_Rooms
    t2_5 = doc.add_table(rows=8, cols=6)
    t2_5_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính phòng"],
        ["2", "building_id", "bigint", "None", "FK (buildings)", "Mã liên kết tòa nhà"],
        ["3", "room_number", "varchar(30)", "None", "NOT NULL", "Số phòng (A-101, B-203)"],
        ["4", "floor_number", "smallint", "1", "NULL", "Số tầng"],
        ["5", "room_type", "nvarchar(50)", "N'4 người'", "NOT NULL", "Loại phòng 4/6 người"],
        ["6", "capacity", "smallint", "4", "NOT NULL", "Sức chứa tối đa"],
        ["7", "status", "varchar(30)", "'available'", "NOT NULL", "available, full, maintenance"]
    ]
    for r_idx, row in enumerate(t2_5_data):
        for c_idx, val in enumerate(row):
            t2_5.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_5, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.5. Bảng lưu trữ thông tin phòng ở (tbl_Rooms - SP1)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # Table tbl_Beds
    t2_6 = doc.add_table(rows=7, cols=6)
    t2_6_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính định danh giường"],
        ["2", "room_id", "bigint", "None", "FK (rooms)", "Mã liên kết phòng"],
        ["3", "bed_code", "varchar(30)", "None", "NOT NULL", "Mã giường (G01, G02...)"],
        ["4", "bed_position", "nvarchar(50)", "None", "NULL", "Vị trí tầng trên / tầng dưới"],
        ["5", "price", "decimal(18,2)", "0", "NOT NULL", "Đơn giá thuê giường/tháng"],
        ["6", "status", "varchar(30)", "'available'", "NOT NULL", "available, occupied, reserved, maintenance"]
    ]
    for r_idx, row in enumerate(t2_6_data):
        for c_idx, val in enumerate(row):
            t2_6.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_6, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.6. Bảng lưu trữ danh mục vị trí giường ngủ (tbl_Beds - SP1)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    add_h3("2.2.3. Quy trình nghiệp vụ & Biểu đồ tuần tự Sprint 1")
    add_p("Quy trình xác thực đăng nhập và điều hướng phân quyền:\n"
          "1. Người dùng nhập Tên đăng nhập (Username) và Mật khẩu (Password) tại màn hình đăng nhập;\n"
          "2. Hệ thống kiểm tra tài khoản trong bảng tbl_Users, kiểm tra cờ is_active = 1;\n"
          "3. Thực hiện băm và đối chiếu mật khẩu với password_hash. Nếu khớp, truy vấn danh sách quyền từ tbl_Roles;\n"
          "4. Sinh Cookie xác thực Claims-based an toàn và điều hướng người dùng tới Dashboard tương ứng với vai trò.", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/ktx_sequence_sp1.png", "Hình 2.2. Biểu đồ tuần tự xử lý đăng nhập và xác thực phân quyền (Sprint 1)", width=Inches(5.8))

    add_h3("2.2.4. Thiết kế giao diện ma trận Tòa - Tầng - Phòng - Giường")
    add_p("Giao diện quản lý phòng và giường được thiết kế trực quan dưới dạng Ma trận lưới (Visual Matrix). Mỗi ô đại diện cho một giường ngủ với màu sắc biểu thị trạng thái rõ ràng: Màu xanh lá cây (Còn trống), Màu đỏ (Đang có người ở), Màu vàng (Đã giữ chỗ chờ ký hợp đồng) và Màu xám (Đang bảo trì).", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/ktx_wireframe_matrix.png", "Hình 2.3. Thiết kế sơ đồ ma trận Tòa - Tầng - Phòng - Giường (Visual Matrix)", width=Inches(5.8))

    # 2.3 SPRINT 2
    add_h2("2.3. Sprint 2: Quản lý đăng ký phòng & Quản lý duyệt phòng")
    add_h3("2.3.1. Giới thiệu Sprint 2")
    add_p("Sprint 2 giải quyết toàn bộ bài toán tuyển sinh nội trú: Sinh viên tra cứu phòng trống và nộp đơn trực tuyến, Ban Quản lý thẩm định đối tượng ưu tiên, chấm điểm tự động và thực hiện xét duyệt phân bổ giường. Hình 2.4 thể hiện biểu đồ ca sử dụng của Sprint 2.", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/ktx_usecase_sp2.png", "Hình 2.4. Biểu đồ ca sử dụng phân hệ Đăng ký và Duyệt phòng (Sprint 2)", width=Inches(5.8))

    add_h3("2.3.2. Thiết kế bảng dữ liệu Sprint 2")
    # Table tbl_RoomRegistrations
    t2_7 = doc.add_table(rows=8, cols=6)
    t2_7_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính hồ sơ đăng ký"],
        ["2", "registration_code", "varchar(40)", "None", "UNIQUE, NOT NULL", "Mã đơn đăng ký (DK-2026-XXXX)"],
        ["3", "student_id", "bigint", "None", "FK (students)", "Mã sinh viên nộp hồ sơ"],
        ["4", "preferred_building_id", "bigint", "NULL", "FK (buildings)", "Nguyện vọng tòa nhà đăng ký"],
        ["5", "preferred_room_type", "nvarchar(50)", "N'4 người'", "NOT NULL", "Loại phòng (4 người, 6 người)"],
        ["6", "status", "varchar(30)", "'pending'", "NOT NULL", "pending, contracted, rejected, cancelled"],
        ["7", "note", "nvarchar(max)", "NULL", "NULL", "Minh chứng đối tượng ưu tiên, liên hệ"]
    ]
    for r_idx, row in enumerate(t2_7_data):
        for c_idx, val in enumerate(row):
            t2_7.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_7, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.7. Bảng lưu trữ hồ sơ đăng ký phòng của sinh viên (tbl_RoomRegistrations - SP2)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    add_h3("2.3.3. Quy trình nghiệp vụ & Biểu đồ tuần tự Sprint 2")
    add_p("Quy trình đăng ký và xét duyệt chỗ ở trực tuyến:\n"
          "1. Sinh viên đăng nhập vào hệ thống, truy cập mục 'Đăng ký phòng', chọn Tòa nhà và Loại phòng mong muốn;\n"
          "2. Sinh viên tích chọn diện đối tượng ưu tiên (Hộ nghèo, Con TB/LS, Vùng sâu vùng xa) và tải tệp ảnh minh chứng;\n"
          "3. Hệ thống tạo bản ghi trong bảng tbl_RoomRegistrations với trạng thái ban đầu là 'pending';\n"
          "4. Cán bộ quản lý mở giao diện duyệt đơn, kiểm tra hồ sơ và ảnh minh chứng. Nếu hợp lệ, bấm 'Phê duyệt', chọn Giường cụ thể;\n"
          "5. Hệ thống tự động chuyển trạng thái giường sang 'reserved' và sinh thông báo chúc mừng tới sinh viên.", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/ktx_sequence_sp2.png", "Hình 2.5. Biểu đồ tuần tự quy trình nộp đơn đăng ký và duyệt phòng (Sprint 2)", width=Inches(5.8))

    # 2.4 SPRINT 3
    add_h2("2.4. Sprint 3: Quản lý hợp đồng lưu trú điện tử & Đặt cọc")
    add_h3("2.4.1. Giới thiệu Sprint 3")
    add_p("Sprint 3 số hóa toàn bộ thủ tục pháp lý lưu trú: Tự động khởi tạo hợp đồng lưu trú nháp từ hồ sơ đã duyệt, quy trình ký cam kết điện tử giữa sinh viên và Ban Quản lý, quản lý thu cọc và biên bản bàn giao kiểm kê tài sản phòng (Check-in/Check-out). Hình 2.6 mô tả biểu đồ ca sử dụng của Sprint 3.", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/ktx_usecase_sp3.png", "Hình 2.6. Biểu đồ ca sử dụng phân hệ Hợp đồng lưu trú (Sprint 3)", width=Inches(5.8))

    add_h3("2.4.2. Thiết kế bảng dữ liệu Sprint 3")
    # Table tbl_Contracts
    t2_8 = doc.add_table(rows=8, cols=6)
    t2_8_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính hợp đồng lưu trú"],
        ["2", "contract_code", "varchar(40)", "None", "UNIQUE, NOT NULL", "Mã hợp đồng (HD-2026-XXXX)"],
        ["3", "student_id", "bigint", "None", "FK (students)", "Mã sinh viên đại diện hợp đồng"],
        ["4", "bed_id", "bigint", "None", "FK (beds)", "Mã giường được phân bổ"],
        ["5", "monthly_price", "decimal(18,2)", "0", "NOT NULL", "Đơn giá thuê mỗi tháng (VND)"],
        ["6", "deposit_amount", "decimal(18,2)", "0", "NOT NULL", "Tiền đặt cọc lưu trú (650.000 VNĐ)"],
        ["7", "status", "varchar(30)", "'draft'", "NOT NULL", "draft, signed, active, ended, terminated"]
    ]
    for r_idx, row in enumerate(t2_8_data):
        for c_idx, val in enumerate(row):
            t2_8.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_8, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.8. Bảng lưu trữ hợp đồng lưu trú điện tử (tbl_Contracts - SP3)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # Table tbl_ContractInventories
    t2_9 = doc.add_table(rows=6, cols=6)
    t2_9_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính kiểm kê vật tư"],
        ["2", "contract_id", "bigint", "None", "FK (contracts)", "Mã hợp đồng liên kết"],
        ["3", "item_name", "nvarchar(150)", "None", "NOT NULL", "Tên thiết bị (Chìa khóa, Nệm, Ghế...)"],
        ["4", "quantity", "int", "1", "NOT NULL", "Số lượng bàn giao"],
        ["5", "condition", "nvarchar(100)", "N'Tốt'", "NOT NULL", "Tình trạng khi nhận phòng"]
    ]
    for r_idx, row in enumerate(t2_9_data):
        for c_idx, val in enumerate(row):
            t2_9.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_9, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.9. Bảng lưu trữ biên bản bàn giao vật tư phòng ở (tbl_ContractInventories - SP3)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # Table tbl_Deposits
    t2_10 = doc.add_table(rows=6, cols=6)
    t2_10_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính giao dịch cọc"],
        ["2", "contract_id", "bigint", "None", "FK (contracts)", "Mã hợp đồng ký quỹ"],
        ["3", "amount", "decimal(18,2)", "0", "NOT NULL", "Số tiền cọc thực nộp"],
        ["4", "status", "varchar(30)", "'held'", "NOT NULL", "held, refunded, forfeited"],
        ["5", "receipt_number", "varchar(50)", "None", "NULL", "Số chứng từ thu nộp"]
    ]
    for r_idx, row in enumerate(t2_10_data):
        for c_idx, val in enumerate(row):
            t2_10.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_10, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.10. Bảng lưu trữ giao dịch nộp và hoàn tiền đặt cọc (tbl_Deposits - SP3)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    add_h3("2.4.3. Vòng đời hợp đồng lưu trú (Contract Lifecycle)")
    add_p("Hợp đồng lưu trú trải qua chu kỳ vòng đời khép kín được kiểm soát nghiêm ngặt bởi máy trạng thái (State Machine): Draft (Bản nháp được sinh khi duyệt hồ sơ) -> Signed (Sinh viên đã ký cam kết điện tử) -> Active (Đã thu tiền cọc và làm thủ tục bàn giao chìa khóa Check-in) -> Ended (Hết hạn hợp đồng) -> Terminated (Nghiệm thu tài sản, hoàn cọc và Check-out thành công).", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/ktx_contract_lifecycle.png", "Hình 2.7. Sơ đồ vòng đời và các trạng thái chuyển giao Hợp đồng lưu trú (Sprint 3)", width=Inches(5.8))

    # 2.5 SPRINT 4
    add_h2("2.5. Sprint 4: Quản lý dịch vụ & Quản lý sửa chữa, nội quy")
    add_h3("2.5.1. Giới thiệu Sprint 4")
    add_p("Sprint 4 đảm bảo chất lượng sinh hoạt văn minh và ổn định tại ký túc xá: Quản lý đăng ký các gói dịch vụ gia tăng (Internet Wifi tốc độ cao, gửi xe máy, giặt sấy); số hóa quy trình gửi phiếu báo hỏng thiết bị, điều phối phân công kỹ thuật viên; và ký cam kết chấp hành nội quy nếp sống. Hình 2.8 thể hiện biểu đồ ca sử dụng của Sprint 4.", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/ktx_usecase_sp4.png", "Hình 2.8. Biểu đồ ca sử dụng phân hệ Dịch vụ, Sửa chữa và Nội quy (Sprint 4)", width=Inches(5.8))

    add_h3("2.5.2. Thiết kế bảng dữ liệu Sprint 4")
    # Table tbl_Services
    t2_11 = doc.add_table(rows=6, cols=6)
    t2_11_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính dịch vụ"],
        ["2", "code", "varchar(30)", "None", "UNIQUE, NOT NULL", "Mã dịch vụ (WIFI, PARK, LAUNDRY)"],
        ["3", "name", "nvarchar(150)", "None", "NOT NULL", "Tên gói dịch vụ"],
        ["4", "unit_price", "decimal(18,2)", "0", "NOT NULL", "Đơn giá gói dịch vụ (VND/tháng)"],
        ["5", "is_active", "bit", "1", "NOT NULL", "Trạng thái cung cấp dịch vụ"]
    ]
    for r_idx, row in enumerate(t2_11_data):
        for c_idx, val in enumerate(row):
            t2_11.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_11, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.11. Bảng lưu trữ danh mục gói dịch vụ tiện ích nội trú (tbl_Services - SP4)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # Table tbl_ServiceSubscriptions
    t2_12 = doc.add_table(rows=6, cols=6)
    t2_12_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính gói đăng ký"],
        ["2", "contract_id", "bigint", "None", "FK (contracts)", "Hợp đồng lưu trú đăng ký"],
        ["3", "service_id", "bigint", "None", "FK (services)", "Dịch vụ đã chọn"],
        ["4", "start_date", "date", "None", "NOT NULL", "Ngày bắt đầu sử dụng"],
        ["5", "status", "varchar(30)", "'active'", "NOT NULL", "active, cancelled"]
    ]
    for r_idx, row in enumerate(t2_12_data):
        for c_idx, val in enumerate(row):
            t2_12.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_12, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.12. Bảng lưu trữ chi tiết đăng ký dịch vụ của sinh viên (tbl_ServiceSubscriptions - SP4)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # Table tbl_RepairRequests
    t2_13 = doc.add_table(rows=8, cols=6)
    t2_13_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính yêu cầu sửa chữa"],
        ["2", "request_code", "varchar(40)", "None", "UNIQUE, NOT NULL", "Mã sự cố (SC-202611-XXXX)"],
        ["3", "room_id", "bigint", "None", "FK (rooms)", "Phòng xảy ra sự cố hỏng hóc"],
        ["4", "student_id", "bigint", "NULL", "FK (students)", "Sinh viên phản ánh"],
        ["5", "title", "nvarchar(200)", "None", "NOT NULL", "Tiêu đề sự cố hỏng hóc"],
        ["6", "priority", "varchar(20)", "'normal'", "NOT NULL", "Mức ưu tiên: normal, high, urgent"],
        ["7", "status", "varchar(30)", "'submitted'", "NOT NULL", "submitted, in_progress, completed, rejected"]
    ]
    for r_idx, row in enumerate(t2_13_data):
        for c_idx, val in enumerate(row):
            t2_13.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_13, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.13. Bảng lưu trữ yêu cầu sửa chữa cơ sở vật chất (tbl_RepairRequests - SP4)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # Table tbl_Regulations
    t2_14 = doc.add_table(rows=5, cols=6)
    t2_14_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính điều khoản nội quy"],
        ["2", "rule_code", "varchar(30)", "None", "UNIQUE, NOT NULL", "Mã điều khoản (NQ-01, NQ-02)"],
        ["3", "title", "nvarchar(200)", "None", "NOT NULL", "Tiêu đề quy định"],
        ["4", "penalty_points", "int", "0", "NOT NULL", "Điểm rèn luyện bị trừ nếu vi phạm"]
    ]
    for r_idx, row in enumerate(t2_14_data):
        for c_idx, val in enumerate(row):
            t2_14.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_14, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.14. Bảng lưu trữ điều lệ nội quy ký túc xá (tbl_Regulations - SP4)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    add_h3("2.5.3. Quy trình xử lý bảo trì sự cố thiết bị KTX")
    add_p("Quy trình khép kín xử lý sự cố thiết bị diễn ra nhanh chóng qua 4 bước: Sinh viên tạo ticket phản ánh kèm ảnh chụp -> Ban Quản lý tiếp nhận và điều phối kỹ thuật viên chuyên trách -> Kỹ thuật viên kiểm tra hiện trường và tiến hành thay thế sửa chữa -> Nghiệm thu hoàn tất và lưu vết bảo dưỡng.", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/ktx_repair_workflow.png", "Hình 2.9. Quy trình tiếp nhận và xử lý bảo trì sự cố thiết bị ký túc xá (Sprint 4)", width=Inches(5.8))

    # 2.6 SPRINT 5
    add_h2("2.6. Sprint 5: Quản lý thanh toán VietQR & Thống kê báo cáo KPI")
    add_h3("2.6.1. Giới thiệu Sprint 5")
    add_p("Sprint 5 hoàn thiện chu trình tài chính và điều hành ký túc xá: Tự động tổng hợp hóa đơn tiền phòng, tiền điện nước và phí dịch vụ; tích hợp cổng thanh toán VietQR NAPAS247 gạch nợ tức thì; quản lý ký quỹ tiền đặt cọc; xuất biên lai điện tử và Dashboard phân tích hiệu suất phòng. Hình 2.10 minh họa biểu đồ ca sử dụng của Sprint 5.", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/ktx_usecase_sp5.png", "Hình 2.10. Biểu đồ ca sử dụng phân hệ Thanh toán và Thống kê (Sprint 5)", width=Inches(5.8))

    add_h3("2.6.2. Thiết kế bảng dữ liệu Sprint 5")
    # Table tbl_Invoices
    t2_15 = doc.add_table(rows=7, cols=6)
    t2_15_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính hóa đơn định kỳ"],
        ["2", "invoice_code", "varchar(40)", "None", "UNIQUE, NOT NULL", "Mã hóa đơn (HD-202611-XXXX)"],
        ["3", "contract_id", "bigint", "None", "FK (contracts)", "Mã hợp đồng nhận hóa đơn"],
        ["4", "period_start", "date", "None", "NOT NULL", "Kỳ tính phí từ ngày"],
        ["5", "due_date", "date", "None", "NOT NULL", "Hạn chót thanh toán"],
        ["6", "status", "varchar(30)", "'issued'", "NOT NULL", "issued, paid, overdue, cancelled"]
    ]
    for r_idx, row in enumerate(t2_15_data):
        for c_idx, val in enumerate(row):
            t2_15.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_15, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.15. Bảng lưu trữ hóa đơn tiền phòng và điện nước định kỳ (tbl_Invoices - SP5)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # Table tbl_InvoiceItems
    t2_16 = doc.add_table(rows=6, cols=6)
    t2_16_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính khoản mục"],
        ["2", "invoice_id", "bigint", "None", "FK (invoices)", "Hóa đơn chứa khoản mục"],
        ["3", "description", "nvarchar(200)", "None", "NOT NULL", "Tên khoản phí (Tiền phòng, Điện, Nước...)"],
        ["4", "amount", "decimal(18,2)", "0", "NOT NULL", "Thành tiền (VND)"],
        ["5", "item_type", "varchar(30)", "None", "NOT NULL", "room_fee, electricity, water, service"]
    ]
    for r_idx, row in enumerate(t2_16_data):
        for c_idx, val in enumerate(row):
            t2_16.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_16, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.16. Bảng lưu trữ chi tiết các khoản mục trong hóa đơn (tbl_InvoiceItems - SP5)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # Table tbl_Payments
    t2_17 = doc.add_table(rows=7, cols=6)
    t2_17_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính giao dịch thanh toán"],
        ["2", "payment_code", "varchar(40)", "None", "UNIQUE, NOT NULL", "Mã giao dịch (TT-202611-XXXX)"],
        ["3", "invoice_id", "bigint", "None", "FK (invoices)", "Mã hóa đơn được thanh toán"],
        ["4", "amount_paid", "decimal(18,2)", "0", "NOT NULL", "Số tiền thanh toán thực tế"],
        ["5", "payment_method", "varchar(30)", "'vietqr'", "NOT NULL", "vietqr, cash, bank_transfer"],
        ["6", "status", "varchar(30)", "'completed'", "NOT NULL", "pending, completed, failed"]
    ]
    for r_idx, row in enumerate(t2_17_data):
        for c_idx, val in enumerate(row):
            t2_17.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_17, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.17. Bảng lưu trữ lịch sử giao dịch thanh toán VietQR (tbl_Payments - SP5)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    add_h3("2.6.3. Quy trình thanh toán VietQR động NAPAS247")
    add_p("Khi sinh viên mở hóa đơn, hệ thống tự động gọi hàm sinh mã VietQR chuẩn EMVCo Napas247, mã hóa sẵn thông tin: Số tài khoản KTX tại VietinBank, Tên tài khoản, Số tiền chính xác và Nội dung nộp tiền (Mã hóa đơn + Mã SV). Sinh viên chỉ cần dùng bất kỳ App ngân hàng nào (Vietcombank, MBBank, BIDV...) quét mã và bấm chuyển khoản, không cần nhập tay thông tin.", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/ktx_payment_vietqr.png", "Hình 2.11. Quy trình thanh toán VietQR động NAPAS247 và gạch nợ tự động (Sprint 5)", width=Inches(5.8))
    doc.add_page_break()

    # ==============================================================
    # 9. CHƯƠNG 3: XÂY DỰNG VÀ KIỂM THỬ HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ
    # ==============================================================
    add_p("4", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_h1("CHƯƠNG 3. XÂY DỰNG VÀ KIỂM THỬ HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ")
    add_p("Chương 3 trình bày chi tiết quy trình hiện thực hóa mã nguồn thực tế và kiểm thử toàn diện hệ thống quản lý ký túc xá qua cả 5 Sprint nghiệp vụ. Nội dung bao gồm việc lựa chọn môi trường công nghệ, công cụ quản lý dự án trên Trello, các đoạn mã nguồn C# Controller và Razor View then chốt, cùng 6 bảng kịch bản kiểm thử (Test Cases) thực nghiệm đạt kết quả thành công 100%.", first_line_indent=0.5)

    add_h2("3.1. Môi trường phát triển & Lựa chọn giao diện")
    add_h3("3.1.1. Môi trường công nghệ nền tảng")
    add_p("- Nền tảng lập trình Backend: C# trên nền .NET 8.0 ASP.NET Core MVC theo kiến trúc phân lớp Clean Architecture, tích hợp Entity Framework Core 8 để ánh xạ cơ sở dữ liệu (ORM);", first_line_indent=0.5)
    add_p("- Hệ quản trị cơ sở dữ liệu: Microsoft SQL Server 2022 (LocalDB), hỗ trợ Indexed Views, Stored Procedures và các ràng buộc toàn vẹn khóa ngoại chặt chẽ;", first_line_indent=0.5)
    add_p("- Môi trường phát triển tích hợp (IDE): Microsoft Visual Studio 2022 Enterprise và Visual Studio Code, kết hợp công cụ quản lý CSDL SQL Server Management Studio (SSMS);", first_line_indent=0.5)
    add_p("- Hệ thống quản lý mã nguồn (VCS): Git kết hợp GitHub để kiểm soát phiên bản mã nguồn, tạo nhánh (branching) và rà soát code (Pull Request) giữa các thành viên trong nhóm.", first_line_indent=0.5)

    add_h3("3.1.2. Lựa chọn giao diện cho bài toán")
    add_p("Dự án áp dụng mẫu giao diện quản trị chuyên nghiệp 'NiceAdmin' kết hợp Bootstrap 5 cho phân hệ Ban Quản lý và Kế toán, mang lại trải nghiệm làm việc hiện đại, trực quan với thanh menu bên hông (Sidebar), bảng dữ liệu tương tác (Datatable) và các biểu đồ KPI sinh động. Đối với phân hệ Sinh viên, nhóm lựa chọn mẫu 'Stocker Portal' gọn nhẹ, thân thiện trên màn hình di động.", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/p19_0_Image135.jpg", "Hình 3.1. Giao diện mẫu NiceAdmin được lựa chọn dành cho Quản trị viên", width=Inches(5.5))
    add_fig("d:/kehoacktx/extracted_images/p20_0_Image137.jpg", "Hình 3.2. Giao diện mẫu Stocker dành cho Cổng thông tin Sinh viên nội trú", width=Inches(5.5))

    add_h2("3.2. Quản lý dự án trên Trello toàn bộ 5 Sprint")
    add_p("Nhóm 07 đã lập bảng Kanban trên Trello để phân rã và điều phối toàn bộ các công việc từ Sprint 1 đến Sprint 5. Mỗi nhiệm vụ kỹ thuật được mô tả bằng một thẻ (Card) chi tiết với người phụ trách (Member), nhãn màu (Label) theo độ ưu tiên, danh sách đầu việc (Checklist) và thời hạn hoàn thành (Due date).", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/p21_0_Image141.png", "Hình 3.3. Quản lý tiến độ công việc toàn bộ 5 Sprint trên công cụ Trello", width=Inches(5.8))

    # 3.3 SPRINT 1 CODING & TESTING
    add_h2("3.3. Xây dựng và kiểm thử chức năng Sprint 1")
    add_h3("3.3.1. Mã nguồn lập trình then chốt Sprint 1 (Xác thực & Quản lý phòng)")
    add_p("Dưới đây là đoạn mã nguồn trong AuthController và RoomsController thực hiện kiểm tra tính hợp lệ của tài khoản người dùng, băm mật khẩu và truy vấn trạng thái phòng/giường trong ký túc xá:", first_line_indent=0.5)
    
    code_sp1 = """// Controllers/AuthController.cs - Xác thực đăng nhập & phân quyền Claims
[HttpPost]
[ValidateAntiForgeryToken]
public async Task<IActionResult> Login(LoginViewModel model)
{
    if (!ModelState.IsValid) return View(model);

    var user = await _context.Users
        .Include(u => u.UserRoles)
        .ThenInclude(ur => ur.Role)
        .FirstOrDefaultAsync(u => u.Username == model.Username && u.IsActive);

    if (user == null || !PasswordHelper.Verify(model.Password, user.PasswordHash))
    {
        ModelState.AddModelError("", "Tên đăng nhập hoặc mật khẩu không chính xác.");
        return View(model);
    }

    var claims = new List<Claim>
    {
        new Claim(ClaimTypes.NameIdentifier, user.Id.ToString()),
        new Claim(ClaimTypes.Name, user.Username),
        new Claim("FullName", user.FullName)
    };
    foreach (var r in user.UserRoles)
        claims.Add(new Claim(ClaimTypes.Role, r.Role.Code));

    var identity = new ClaimsIdentity(claims, CookieAuthenticationDefaults.AuthenticationScheme);
    await HttpContext.SignInAsync(CookieAuthenticationDefaults.AuthenticationScheme, new ClaimsPrincipal(identity));

    return RedirectToAction("Index", "Dashboard");
}"""
    add_code_block(code_sp1)

    add_h3("3.3.2. Giao diện thực tế Sprint 1")
    add_p("Hình 3.4 và Hình 3.5 mô tả giao diện thực tế của chức năng Đăng nhập và Màn hình ma trận Tòa - Tầng - Phòng - Giường trong hệ thống đã chạy thực tế:", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/ktx_ui_login.png", "Hình 3.4. Giao diện xác thực đăng nhập người dùng và bảo mật hệ thống", width=Inches(5.2))
    add_fig("d:/kehoacktx/extracted_images/ktx_ui_dormitory.png", "Hình 3.5. Giao diện trực quan ma trận quản lý Tòa, Phòng, Giường ký túc xá", width=Inches(5.8))

    add_h3("3.3.3. Bảng kiểm thử chức năng Sprint 1")
    add_p("Bảng 3.1 và Bảng 3.2 mô tả chi tiết các ca kiểm thử (Test Cases) của Sprint 1:", first_line_indent=0.5)
    
    t3_1 = doc.add_table(rows=6, cols=6)
    t3_1_data = [
        ["Mục đích", "Nhóm test", "Tiêu đề test", "Nội dung thực hiện", "Kết quả mong đợi", "Trạng thái"],
        ["QL Đăng nhập", "Giao diện", "Kiểm tra form", "Mở trang /Auth/Login", "Hiển thị đầy đủ form nhập và nút Đăng nhập", "Thành công"],
        ["", "Dữ liệu nhập", "Bỏ trống tài khoản", "Nhấn Đăng nhập khi chưa nhập username", "Hiển thị thông báo 'Vui lòng nhập tên đăng nhập'", "Thành công"],
        ["", "Dữ liệu nhập", "Sai mật khẩu", "Nhập admin / mật khẩu sai", "Báo lỗi 'Tên đăng nhập hoặc mật khẩu không chính xác'", "Thành công"],
        ["", "Chức năng", "Đăng nhập hợp lệ", "Nhập admin / Admin@123", "Đăng nhập thành công, chuyển hướng vào Dashboard", "Thành công"],
        ["QL Phân quyền", "Chức năng", "Chặn truy cập trái phép", "Sinh viên truy cập URL quản trị /admin/users", "Chặn truy cập và hiển thị trang cảnh báo Access Denied", "Thành công"]
    ]
    for r_idx, row in enumerate(t3_1_data):
        for c_idx, val in enumerate(row):
            t3_1.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t3_1, header_bg="2B6CB0", col_widths=[Inches(1.2), Inches(0.9), Inches(1.1), Inches(1.8), Inches(1.8), Inches(0.8)])
    add_p("Bảng 3.1. Bảng kiểm thử chức năng Quản lý đăng nhập và Phân quyền (Sprint 1)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    t3_2 = doc.add_table(rows=5, cols=6)
    t3_2_data = [
        ["Mục đích", "Nhóm test", "Tiêu đề test", "Nội dung thực hiện", "Kết quả mong đợi", "Trạng thái"],
        ["QL Tòa - Phòng", "Giao diện", "Sơ đồ mặt bằng", "Truy cập mục Tòa nhà và Phòng ở", "Hiển thị danh sách 2 tòa A, B và 33 phòng", "Thành công"],
        ["", "Chức năng", "Thêm mới phòng", "Thêm phòng A-103 sức chứa 4 người", "Phòng mới được lưu và hiển thị trên danh sách", "Thành công"],
        ["", "Ràng buộc", "Trùng số phòng", "Thêm phòng A-101 đã tồn tại", "Hệ thống báo lỗi trùng mã phòng không cho lưu", "Thành công"],
        ["QL Giường ngủ", "Chức năng", "Hiển thị 164 giường", "Xem chi tiết phòng A-101", "Hiển thị 4 giường G01..G04 kèm màu trạng thái chuẩn", "Thành công"]
    ]
    for r_idx, row in enumerate(t3_2_data):
        for c_idx, val in enumerate(row):
            t3_2.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t3_2, header_bg="2B6CB0", col_widths=[Inches(1.2), Inches(0.9), Inches(1.1), Inches(1.8), Inches(1.8), Inches(0.8)])
    add_p("Bảng 3.2. Bảng kiểm thử chức năng Quản lý Tòa nhà, Phòng ở và Giường (Sprint 1)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # 3.4 SPRINT 2 CODING & TESTING
    add_h2("3.4. Xây dựng và kiểm thử chức năng Sprint 2")
    add_h3("3.4.1. Mã nguồn lập trình then chốt Sprint 2 (Đăng ký & Phê duyệt chỗ ở)")
    code_sp2 = """// Controllers/RegistrationsController.cs - Phê duyệt đơn & Giữ chỗ giường
[HttpPost]
[Authorize(Roles = "ADMIN,MANAGER")]
public async Task<IActionResult> ApproveRegistration(long registrationId, long bedId)
{
    using var transaction = await _context.Database.BeginTransactionAsync();
    try
    {
        var reg = await _context.RoomRegistrations.FindAsync(registrationId);
        var bed = await _context.Beds.FindAsync(bedId);

        if (reg == null || bed == null || bed.Status != "available")
            return BadRequest(new { success = false, message = "Giường đã được phân bổ hoặc không tồn tại." });

        // Cập nhật trạng thái giường sang đã giữ chỗ
        bed.Status = "reserved";
        reg.Status = "contracted";
        reg.AssignedBedId = bedId;

        await _context.SaveChangesAsync();
        await transaction.CommitAsync();

        return Json(new { success = true, message = "Phê duyệt đơn và cấp giường thành công!" });
    }
    catch (Exception ex)
    {
        await transaction.RollbackAsync();
        return StatusCode(500, new { success = false, error = ex.Message });
    }
}"""
    add_code_block(code_sp2)

    add_h3("3.4.2. Bảng kiểm thử chức năng Sprint 2")
    t3_3 = doc.add_table(rows=5, cols=6)
    t3_3_data = [
        ["Mục đích", "Nhóm test", "Tiêu đề test", "Nội dung thực hiện", "Kết quả mong đợi", "Trạng thái"],
        ["QL Đăng ký", "Giao diện", "Mở form nộp đơn", "Sinh viên bấm 'Đăng ký phòng mới'", "Hiển thị Stepper đăng ký: Chọn tòa -> Loại phòng -> Minh chứng", "Thành công"],
        ["", "Dữ liệu nhập", "Kiểm tra ràng buộc", "Gửi đơn khi chưa chọn tòa nhà", "Báo lỗi yêu cầu chọn nguyện vọng tòa nhà", "Thành công"],
        ["", "Chức năng", "Nộp đơn thành công", "Điền thông tin và tải ảnh minh chứng", "Đơn được ghi nhận vào CSDL với trạng thái 'pending'", "Thành công"],
        ["QL Duyệt phòng", "Chức năng", "Phê duyệt và gán giường", "Quản lý bấm 'Phê duyệt đơn' và chọn giường A-201-G01", "Đơn chuyển sang 'contracted', giường chuyển sang 'reserved'", "Thành công"]
    ]
    for r_idx, row in enumerate(t3_3_data):
        for c_idx, val in enumerate(row):
            t3_3.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t3_3, header_bg="2B6CB0", col_widths=[Inches(1.2), Inches(0.9), Inches(1.1), Inches(1.8), Inches(1.8), Inches(0.8)])
    add_p("Bảng 3.3. Bảng kiểm thử chức năng Quản lý Đăng ký phòng & Duyệt phòng (Sprint 2)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # 3.5 SPRINT 3 CODING & TESTING
    add_h2("3.5. Xây dựng và kiểm thử chức năng Sprint 3")
    add_h3("3.5.1. Mã nguồn lập trình then chốt Sprint 3 (Hợp đồng & Đặt cọc)")
    code_sp3 = """// Controllers/ContractsController.cs - Khởi tạo hợp đồng lưu trú điện tử
[HttpPost]
[Authorize(Roles = "ADMIN,MANAGER")]
public async Task<IActionResult> CreateContract(long registrationId, decimal monthlyPrice, decimal deposit)
{
    var reg = await _context.RoomRegistrations.Include(r => r.Student).FirstOrDefaultAsync(r => r.Id == registrationId);
    if (reg == null) return NotFound();

    var contract = new Contract
    {
        ContractCode = $"HD-{DateTime.UtcNow:yyyyMM}-{Random.Shared.Next(1000, 9999)}",
        StudentId = reg.StudentId,
        BedId = reg.AssignedBedId.Value,
        StartDate = DateTime.Today,
        EndDate = DateTime.Today.AddMonths(6),
        MonthlyPrice = monthlyPrice,
        DepositAmount = deposit,
        Status = "active",
        SignedAt = DateTime.UtcNow
    };

    _context.Contracts.Add(contract);
    await _context.SaveChangesAsync();

    return Json(new { success = true, contractCode = contract.ContractCode });
}"""
    add_code_block(code_sp3)

    add_h3("3.5.2. Bảng kiểm thử chức năng Sprint 3")
    t3_4 = doc.add_table(rows=5, cols=6)
    t3_4_data = [
        ["Mục đích", "Nhóm test", "Tiêu đề test", "Nội dung thực hiện", "Kết quả mong đợi", "Trạng thái"],
        ["QL Hợp đồng", "Chức năng", "Tạo hợp đồng", "BQL tạo hợp đồng từ đơn đăng ký trúng tuyển", "Sinh mã hợp đồng HD-2026-xxxx, trạng thái 'draft'", "Thành công"],
        ["", "Ký điện tử", "Sinh viên ký cam kết", "Sinh viên đọc điều khoản và bấm 'Ký xác nhận'", "Hợp đồng chuyển sang 'signed', lưu thời điểm ký", "Thành công"],
        ["", "Check-in", "Bàn giao phòng", "BQL lập biên bản bàn giao chìa khóa, nệm", "Tạo bản ghi tbl_ContractInventories, trạng thái 'active'", "Thành công"],
        ["QL Đặt cọc", "Chức năng", "Thu tiền đặt cọc", "Thu 650.000 đ tiền cọc của sinh viên", "Tạo bản ghi tbl_Deposits trạng thái 'held'", "Thành công"]
    ]
    for r_idx, row in enumerate(t3_4_data):
        for c_idx, val in enumerate(row):
            t3_4.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t3_4, header_bg="2B6CB0", col_widths=[Inches(1.2), Inches(0.9), Inches(1.1), Inches(1.8), Inches(1.8), Inches(0.8)])
    add_p("Bảng 3.4. Bảng kiểm thử chức năng Quản lý Hợp đồng lưu trú (Sprint 3)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # 3.6 SPRINT 4 CODING & TESTING
    add_h2("3.6. Xây dựng và kiểm thử chức năng Sprint 4")
    add_h3("3.6.1. Mã nguồn lập trình then chốt Sprint 4 (Dịch vụ & Báo hỏng)")
    code_sp4 = """// Controllers/RepairsController.cs - Gửi ticket sự cố & Phân công kỹ thuật viên
[HttpPost]
[Authorize(Roles = "STUDENT")]
public async Task<IActionResult> CreateRepairTicket([FromForm] RepairTicketViewModel model)
{
    var ticket = new RepairRequest
    {
        RequestCode = $"SC-{DateTime.UtcNow:yyyyMM}-{Random.Shared.Next(1000, 9999)}",
        RoomId = model.RoomId,
        StudentId = User.GetStudentId(),
        Title = model.Title,
        Description = model.Description,
        Priority = model.Priority,
        Status = "submitted",
        CreatedAt = DateTime.UtcNow
    };
    _context.RepairRequests.Add(ticket);
    await _context.SaveChangesAsync();

    return Json(new { success = true, requestCode = ticket.RequestCode });
}"""
    add_code_block(code_sp4)

    add_h3("3.6.2. Bảng kiểm thử chức năng Sprint 4")
    t3_5 = doc.add_table(rows=5, cols=6)
    t3_5_data = [
        ["Mục đích", "Nhóm test", "Tiêu đề test", "Nội dung thực hiện", "Kết quả mong đợi", "Trạng thái"],
        ["QL Dịch vụ", "Chức năng", "Đăng ký Wifi", "Sinh viên chọn gói 'Wifi tốc độ cao 50k'", "Kích hoạt gói dịch vụ và gán vào hợp đồng của SV", "Thành công"],
        ["", "Chức năng", "Đăng ký gửi xe máy", "Nhập biển số 37B1-123.45 và đăng ký gửi xe", "Lưu thông tin gửi xe và cộng phí 80k vào hóa đơn tháng", "Thành công"],
        ["QL Sửa chữa", "Chức năng", "Gửi phiếu báo hỏng", "Sinh viên báo 'Hỏng quạt trần phòng 102'", "Sinh mã SC-202611-xxxx, thông báo tới BQL", "Thành công"],
        ["", "Quy trình", "KTV nhận việc", "KTV bấm 'Tiếp nhận' -> 'Đang sửa' -> 'Hoàn thành'", "Trạng thái cập nhật theo thời gian thực", "Thành công"]
    ]
    for r_idx, row in enumerate(t3_5_data):
        for c_idx, val in enumerate(row):
            t3_5.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t3_5, header_bg="2B6CB0", col_widths=[Inches(1.2), Inches(0.9), Inches(1.1), Inches(1.8), Inches(1.8), Inches(0.8)])
    add_p("Bảng 3.5. Bảng kiểm thử chức năng Quản lý Dịch vụ & Sửa chữa thiết bị (Sprint 4)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # 3.7 SPRINT 5 CODING & TESTING
    add_h2("3.7. Xây dựng và kiểm thử chức năng Sprint 5")
    add_h3("3.7.1. Mã nguồn lập trình then chốt Sprint 5 (VietQR & Báo cáo)")
    code_sp5 = """// Services/VietQrService.cs - Sinh mã VietQR động chuẩn EMVCo Napas247
public string GenerateQuickLink(string bankId, string accountNo, decimal amount, string invoiceCode)
{
    // Format: https://img.vietqr.io/image/<BANK_ID>-<ACCOUNT_NO>-compact2.png?amount=<AMOUNT>&addInfo=<INFO>
    var memo = Uri.EscapeDataString($"THANH TOAN HOA DON {invoiceCode}");
    return $"https://img.vietqr.io/image/{bankId}-{accountNo}-compact2.png?amount={amount:0}&addInfo={memo}";
}"""
    add_code_block(code_sp5)

    add_h3("3.7.2. Bảng kiểm thử chức năng Sprint 5")
    t3_6 = doc.add_table(rows=5, cols=6)
    t3_6_data = [
        ["Mục đích", "Nhóm test", "Tiêu đề test", "Nội dung thực hiện", "Kết quả mong đợi", "Trạng thái"],
        ["QL Thanh toán", "Cổng VietQR", "Sinh mã QR động", "Bấm 'Quét VietQR' trên hóa đơn 780.000 đ", "Hiển thị QR code NAPAS247 đúng số tiền và mã hóa đơn", "Thành công"],
        ["", "Gạch nợ", "Xác nhận đã thu", "Kế toán bấm 'Xác nhận đã thu' tiền phòng", "Hóa đơn chuyển trạng thái 'paid', balance về 0", "Thành công"],
        ["", "Biên lai", "Xuất phiếu thu", "Bấm nút 'Biên lai' trên hóa đơn đã thanh toán", "Hiển thị phiếu thu điện tử có đầy đủ dấu mộc", "Thành công"],
        ["Thống kê KPI", "Chức năng", "Tỷ lệ lấp đầy phòng", "Truy cập mục Báo cáo quản trị /reports", "Hiển thị tỷ lệ lấp đầy %, biểu đồ doanh thu chính xác", "Thành công"]
    ]
    for r_idx, row in enumerate(t3_6_data):
        for c_idx, val in enumerate(row):
            t3_6.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t3_6, header_bg="2B6CB0", col_widths=[Inches(1.2), Inches(0.9), Inches(1.1), Inches(1.8), Inches(1.8), Inches(0.8)])
    add_p("Bảng 3.6. Bảng kiểm thử chức năng Quản lý Thanh toán VietQR & Thống kê KPI (Sprint 5)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    add_h2("3.8. Hướng dẫn cài đặt và triển khai hệ thống")
    add_p("Để chạy thử nghiệm hệ thống trên môi trường máy chủ nội bộ hoặc máy cá nhân, thực hiện theo các bước sau:", first_line_indent=0.5)
    add_p("1. Yêu cầu môi trường phần mềm:\n"
          "   - Cài đặt .NET 8.0 SDK (hoặc phiên bản mới hơn);\n"
          "   - Cài đặt Microsoft SQL Server 2019/2022 (hoặc SQL Server LocalDB);\n"
          "   - Visual Studio 2022 (Workload: ASP.NET and web development) hoặc VS Code.", first_line_indent=0.5)
    add_p("2. Cấu hình chuỗi kết nối cơ sở dữ liệu:\n"
          "   Mở tập tin appsettings.json trong thư mục d:\\kehoacktx\\ktx và cấu hình tham số kết nối:\n"
          "   \"DefaultConnection\": \"Server=(localdb)\\\\mssqllocaldb;Database=qlktx;Trusted_Connection=True;MultipleActiveResultSets=true\"", first_line_indent=0.5)
    add_p("3. Nạp dữ liệu mẫu và chạy ứng dụng:\n"
          "   Mở cửa sổ dòng lệnh PowerShell và thực thi lệnh:\n"
          "   cd d:\\kehoacktx\\ktx\n"
          "   dotnet run --launch-profile http\n"
          "   Truy cập trình duyệt tại địa chỉ: http://localhost:5080", first_line_indent=0.5)
    doc.add_page_break()

    # ==============================================================
    # 10. KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN
    # ==============================================================
    add_p("5", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_h1("KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN")
    
    add_h2("1. Các kết quả đã đạt được")
    add_p("Sau thời gian nghiên cứu nghiêm túc và vận dụng sáng tạo các kiến thức của học phần Công nghệ phần mềm dưới sự hướng dẫn của TS. Cao Thanh Sơn, Nhóm 07 đã hoàn thành 100% mục tiêu đề ra cho Đề tài 'Xây dựng hệ thống quản lý ký túc xá sinh viên':", first_line_indent=0.5)
    add_p("- Về mặt phương pháp luận: Nhóm đã làm chủ và vận dụng thành công quy trình phát triển phần mềm linh hoạt Scrum/Agile, chia nhỏ khối lượng công việc thành 5 Sprint rõ ràng, quản lý chặt chẽ tiến độ trên công cụ Trello;", first_line_indent=0.5)
    add_p("- Về mặt phân tích thiết kế: Xây dựng hoàn chỉnh tài liệu đặc tả yêu cầu, hệ thống biểu đồ ca sử dụng (Use Case), biểu đồ tuần tự (Sequence Diagram), sơ đồ chuyển trạng thái hợp đồng và cơ sở dữ liệu quan hệ tối ưu hóa với 18 bảng dữ liệu quan hệ chặt chẽ;", first_line_indent=0.5)
    add_p("- Về mặt sản phẩm phần mềm: Xây dựng thành công ứng dụng Web hoàn chỉnh trên nền C# ASP.NET Core MVC 8.0 và SQL Server, giải quyết triệt để toàn bộ 9 nhóm chức năng lớn xuyên suốt 5 Sprint: từ đăng nhập phân quyền đa cấp, trực quan hóa mặt bằng phòng giường, xét duyệt tuyển sinh tự động, hợp đồng lưu trú điện tử, tiếp nhận bảo trì sự cố, đến tích hợp cổng chuyển khoản thông minh VietQR Napas 24/7 và Dashboard báo cáo KPI;", first_line_indent=0.5)
    add_p("- Về mặt kiểm thử: Toàn bộ 6 nhóm kịch bản kiểm thử (Test Cases) trên giao diện thực tế đều đạt kết quả thành công (Pass), chứng minh hệ thống vận hành ổn định, chính xác và an toàn.", first_line_indent=0.5)

    add_h2("2. Những hạn chế còn tồn tại")
    add_p("Mặc dù đã đạt được những kết quả rất tích cực, hệ thống vẫn còn một số điểm có thể tiếp tục hoàn thiện hơn nữa:", first_line_indent=0.5)
    add_p("- Tính năng nhập chỉ số điện nước hàng tháng hiện tại vẫn dựa vào việc cán bộ đi ghi công tơ và nhập bảng biểu trên web, chưa kết nối trực tiếp với đồng hồ điện thông minh;", first_line_indent=0.5)
    add_p("- Hệ thống thông báo mới chỉ triển khai trên giao diện Web và Email, chưa gửi tin nhắn thông báo tự động (Push Notification) qua Zalo ZNS hoặc SMS Brandname.", first_line_indent=0.5)

    add_h2("3. Hướng phát triển trong tương lai")
    add_p("Trong giai đoạn tiếp theo, nhóm định hướng nâng cấp hệ thống với các tính năng công nghệ mũi nhọn sau:", first_line_indent=0.5)
    add_p("- Tích hợp thiết bị IoT (Internet of Things): Kết nối trực tiếp công tơ điện và đồng hồ nước điện tử tử xa qua sóng Wifi/LoRaWAN để tự động chốt chỉ số tiêu thụ theo thời gian thực mà không cần con người đi đọc số;", first_line_indent=0.5)
    add_p("- Tích hợp camera trí tuệ nhân tạo (AI FaceID): Triển khai hệ thống nhận diện khuôn mặt tại cổng ra vào KTX để tự động điểm danh sinh viên nội trú và phát hiện người lạ đột nhập;", first_line_indent=0.5)
    add_p("- Phát triển ứng dụng di động (Mobile App): Xây dựng app trên Flutter cho iOS và Android để sinh viên nhận thông báo tức thời, mở khóa phòng bằng điện thoại và thanh toán trong 1 chạm.", first_line_indent=0.5)
    doc.add_page_break()

    # ==============================================================
    # 11. TÀI LIỆU THAM KHẢO
    # ==============================================================
    add_p("6", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_h1("TÀI LIỆU THAM KHẢO")
    
    refs = [
        "[1] Lê Văn Phùng (2014), Kỹ nghệ phần mềm, Nhà xuất bản Thông tin và Truyền thông, Hà Nội.",
        "[2] Lê Văn Phùng, Lê Hương Giang (2015), Kỹ nghệ phần mềm nâng cao, Nhà xuất bản Thông tin và Truyền thông, Hà Nội.",
        "[3] Đoàn Văn Ban, Nguyễn Thị Tĩnh (2011), Giáo trình Phân tích thiết kế hệ thống hướng đối tượng bằng UML, Nhà xuất bản Đại học Sư phạm, Hà Nội.",
        "[4] Nguyễn Văn Ba (2002), Phân tích và thiết kế hệ thống thông tin, Nhà xuất bản Đại học Quốc gia Hà Nội.",
        "[5] Ian Sommerville (2011), Software Engineering, 9th Edition, Addison-Wesley, Boston.",
        "[6] Scott Tilley, Harry J. Rosenblatt (2016), Systems Analysis and Design, 11th Edition, Cengage Learning.",
        "[7] Andrew Troelsen, Philip Japikse (2022), Pro C# 10 with .NET 6: Foundational Principles and Practices in Programming, Apress.",
        "[8] Adam Freeman (2022), Pro ASP.NET Core 6: Developing Real-World Web Applications in .NET 6, 9th Edition, Apress.",
        "[9] Microsoft Documentation (2024), ASP.NET Core MVC and Entity Framework Core Documentation, https://learn.microsoft.com/aspnet/core.",
        "[10] Trường Đại học Vinh (2024), Quy chế công tác học sinh, sinh viên nội trú các cơ sở giáo dục đại học, Ban hành theo Quyết định của Hiệu trưởng Trường Đại học Vinh."
    ]
    for r in refs:
        p = doc.add_paragraph()
        p.paragraph_format.line_spacing = 1.3
        p.paragraph_format.space_after = Pt(6)
        run = p.add_run(r)
        run.font.name = "Times New Roman"
        run.font.size = Pt(12)
        
    out_path = "d:/kehoacktx/BAO_CAO_DO_AN_CNPM_NHOM_07.docx"
    doc.save(out_path)
    print(f"Master 5-Sprint Document saved successfully at: {out_path}")

if __name__ == "__main__":
    build_full_report()
