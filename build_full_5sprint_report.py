# -*- coding: utf-8 -*-
"""
Script to generate the complete 5-Sprint Word Document for:
ĐỒ ÁN HỌC PHẦN CÔNG NGHỆ PHẦN MỀM
Đề tài: XÂY DỰNG HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ SINH VIÊN
Toàn diện từ Sprint 1 đến Sprint 5 theo chuẩn mẫu Mau-CNPM.pdf
Trường Đại học Vinh - Viện Kỹ thuật và Công nghệ - Nhóm 07 - GVHD TS. Cao Thanh Sơn
"""

import os
import docx
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_ALIGN_VERTICAL
from docx.oxml import OxmlElement, parse_xml
from docx.oxml.ns import nsdecls, qn

def create_complete_5sprint_report():
    doc = Document()
    
    # Page Setup (A4, 3-2-2-2 cm)
    for section in doc.sections:
        section.top_margin = Inches(0.79)      # 2.0 cm
        section.bottom_margin = Inches(0.79)   # 2.0 cm
        section.left_margin = Inches(1.18)     # 3.0 cm
        section.right_margin = Inches(0.79)    # 2.0 cm
        section.page_width = Inches(8.27)      # A4
        section.page_height = Inches(11.69)
        
    normal_style = doc.styles['Normal']
    normal_style.font.name = 'Times New Roman'
    normal_style.font.size = Pt(13)
    normal_style.font.color.rgb = RGBColor(0, 0, 0)
    
    def add_p(text="", align=WD_ALIGN_PARAGRAPH.LEFT, bold=False, italic=False, size=13, space_before=0, space_after=6, line_spacing=1.3, color=None, first_line_indent=None):
        p = doc.add_paragraph()
        p.alignment = align
        p.paragraph_format.space_before = Pt(space_before)
        p.paragraph_format.space_after = Pt(space_after)
        p.paragraph_format.line_spacing = line_spacing
        if first_line_indent is not None:
            p.paragraph_format.first_line_indent = Inches(first_line_indent)
        if text:
            run = p.add_run(text)
            run.font.name = 'Times New Roman'
            run.font.size = Pt(size)
            run.font.bold = bold
            run.font.italic = italic
            if color:
                run.font.color.rgb = color
        return p

    def add_h1(text):
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.LEFT
        p.paragraph_format.space_before = Pt(14)
        p.paragraph_format.space_after = Pt(6)
        p.paragraph_format.keep_with_next = True
        run = p.add_run(text)
        run.font.name = 'Times New Roman'
        run.font.size = Pt(14)
        run.font.bold = True
        return p

    def add_h2(text):
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.LEFT
        p.paragraph_format.space_before = Pt(10)
        p.paragraph_format.space_after = Pt(4)
        p.paragraph_format.keep_with_next = True
        run = p.add_run(text)
        run.font.name = 'Times New Roman'
        run.font.size = Pt(13)
        run.font.bold = True
        return p

    def add_h3(text):
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.LEFT
        p.paragraph_format.space_before = Pt(8)
        p.paragraph_format.space_after = Pt(3)
        p.paragraph_format.keep_with_next = True
        run = p.add_run(text)
        run.font.name = 'Times New Roman'
        run.font.size = Pt(13)
        run.font.bold = True
        run.font.italic = True
        return p

    def add_fig(img_path, caption, width=Inches(5.8)):
        if os.path.exists(img_path):
            p_img = doc.add_paragraph()
            p_img.alignment = WD_ALIGN_PARAGRAPH.CENTER
            p_img.paragraph_format.space_before = Pt(6)
            p_img.paragraph_format.space_after = Pt(4)
            p_img.paragraph_format.keep_with_next = True
            run = p_img.add_run()
            run.add_picture(img_path, width=width)
        p_cap = doc.add_paragraph()
        p_cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_cap.paragraph_format.space_before = Pt(0)
        p_cap.paragraph_format.space_after = Pt(10)
        run_cap = p_cap.add_run(caption)
        run_cap.font.name = 'Times New Roman'
        run_cap.font.size = Pt(11)
        run_cap.font.italic = True
        run_cap.font.bold = True

    def set_cell_props(cell, bg_color=None, top_pad=70, bot_pad=70, l_pad=90, r_pad=90):
        tcPr = cell._tc.get_or_add_tcPr()
        if bg_color:
            shd = parse_xml(f'<w:shd {nsdecls("w")} w:fill="{bg_color}"/>')
            tcPr.append(shd)
        tcMar = OxmlElement('w:tcMar')
        for m, val in [('top', top_pad), ('bottom', bot_pad), ('left', l_pad), ('right', r_pad)]:
            node = OxmlElement(f'w:{m}')
            node.set(qn('w:w'), str(val))
            node.set(qn('w:type'), 'dxa')
            tcMar.append(node)
        tcPr.append(tcMar)

    def style_table(table, header_bg="2B6CB0", alt_bg="F7FAFC", col_widths=None):
        table.alignment = WD_TABLE_ALIGNMENT.CENTER
        tblPr = table._tbl.tblPr
        borders = parse_xml(
            f'<w:tblBorders {nsdecls("w")}>\n'
            f'  <w:top w:val="single" w:sz="6" w:space="0" w:color="2B6CB0"/>\n'
            f'  <w:bottom w:val="single" w:sz="6" w:space="0" w:color="2B6CB0"/>\n'
            f'  <w:left w:val="single" w:sz="6" w:space="0" w:color="2B6CB0"/>\n'
            f'  <w:right w:val="single" w:sz="6" w:space="0" w:color="2B6CB0"/>\n'
            f'  <w:insideH w:val="single" w:sz="4" w:space="0" w:color="CBD5E0"/>\n'
            f'  <w:insideV w:val="single" w:sz="4" w:space="0" w:color="CBD5E0"/>\n'
            f'</w:tblBorders>'
        )
        tblPr.append(borders)
        
        for r_idx, row in enumerate(table.rows):
            is_header = (r_idx == 0)
            for c_idx, cell in enumerate(row.cells):
                cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
                bg = header_bg if is_header else (alt_bg if r_idx % 2 == 1 else "FFFFFF")
                set_cell_props(cell, bg_color=bg)
                if col_widths and c_idx < len(col_widths):
                    cell.width = col_widths[c_idx]
                for p in cell.paragraphs:
                    p.paragraph_format.line_spacing = 1.15
                    p.paragraph_format.space_before = Pt(2)
                    p.paragraph_format.space_after = Pt(2)
                    for run in p.runs:
                        run.font.name = 'Times New Roman'
                        run.font.size = Pt(10.5)
                        if is_header:
                            run.font.bold = True
                            run.font.color.rgb = RGBColor(255, 255, 255)
                        else:
                            run.font.color.rgb = RGBColor(45, 55, 72)

    def add_callout(text, title="HƯỚNG DẪN ĐỒ ÁN:"):
        tbl = doc.add_table(rows=1, cols=1)
        tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
        cell = tbl.cell(0, 0)
        set_cell_props(cell, bg_color="EDF2F7", top_pad=120, bot_pad=120, l_pad=160, r_pad=160)
        tcPr = cell._tc.get_or_add_tcPr()
        borders = parse_xml(
            f'<w:tcBorders {nsdecls("w")}>\n'
            f'  <w:left w:val="single" w:sz="24" w:space="0" w:color="2B6CB0"/>\n'
            f'  <w:top w:val="none"/>\n'
            f'  <w:bottom w:val="none"/>\n'
            f'  <w:right w:val="none"/>\n'
            f'</w:tcBorders>'
        )
        tcPr.append(borders)
        p = cell.paragraphs[0]
        p.paragraph_format.line_spacing = 1.2
        p.paragraph_format.space_after = Pt(0)
        r1 = p.add_run(f"<{title} ")
        r1.font.name = "Times New Roman"
        r1.font.size = Pt(11)
        r1.font.bold = True
        r1.font.italic = True
        r1.font.color.rgb = RGBColor(43, 108, 176)
        r2 = p.add_run(text + ">")
        r2.font.name = "Times New Roman"
        r2.font.size = Pt(11)
        r2.font.italic = True
        r2.font.color.rgb = RGBColor(74, 85, 104)
        doc.add_paragraph().paragraph_format.space_after = Pt(4)

    # ==============================================================
    # 1. TRANG BÌA (COVER PAGE)
    # ==============================================================
    add_p("TRƯỜNG ĐẠI HỌC VINH", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=14, space_before=12, space_after=2)
    add_p("VIỆN KỸ THUẬT VÀ CÔNG NGHỆ", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=14, space_before=0, space_after=20)
    
    logo_path = "d:/kehoacktx/extracted_images/vinhuni_logo.png"
    if os.path.exists(logo_path):
        p_logo = doc.add_paragraph()
        p_logo.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_logo.paragraph_format.space_before = Pt(8)
        p_logo.paragraph_format.space_after = Pt(18)
        p_logo.add_run().add_picture(logo_path, width=Inches(1.8))
        
    add_p("ĐỒ ÁN HỌC PHẦN", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=15, space_before=8, space_after=2)
    add_p("CÔNG NGHỆ PHẦN MỀM", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=16, space_before=0, space_after=24)
    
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
    
    add_p("Cùng với sự phát triển mạnh mẽ của công nghệ thông tin và định hướng chuyển đổi số toàn diện trong giáo dục đại học, công tác quản lý đời sống sinh viên nội trú tại các trường đại học đang ngày càng đòi hỏi sự đổi mới, hiện đại hóa và tối ưu quy trình. Ký túc xá (KTX) không chỉ đơn thuần là nơi lưu trú của sinh viên xa nhà, mà còn là một môi trường sinh hoạt, rèn luyện văn hóa, đòi hỏi công tác quản trị phải bảo đảm tính an toàn, minh bạch, công bằng và tiện lợi.", first_line_indent=0.5)
    add_p("Tại nhiều cơ sở giáo dục hiện nay, việc quản lý ký túc xá vẫn dựa trên sổ sách giấy tờ thủ công hoặc các bảng tính Excel rời rạc. Phương thức này bộc lộ rất nhiều hạn chế: việc đăng ký xếp phòng thiếu đồng bộ dẫn đến tình trạng quá tải cục bộ hoặc trùng giường; việc quản lý cơ sở vật chất (tòa, tầng, phòng, giường) không cập nhật tức thời theo thời gian thực; quy trình tính toán và chia hóa đơn điện nước cho từng cá nhân trong phòng phức tạp, dễ gây sai sót và khiếu nại; công tác kiểm tra tạm trú, tạm vắng và quản lý an ninh tiêu tốn nhiều nhân lực và thời gian của Ban Quản lý.", first_line_indent=0.5)
    add_p("Xuất phát từ thực tế cấp thiết đó, đề tài “Xây dựng hệ thống quản lý ký túc xá sinh viên” được nghiên cứu và phát triển nhằm tự động hóa, tin học hóa toàn diện quy trình vận hành ký túc xá. Hệ thống cung cấp giải pháp đồng bộ từ việc quản lý người dùng, phân quyền truy cập đa tầng (Quản trị viên, Sinh viên nội trú, Nhân viên kỹ thuật/quản lý tòa), quản lý danh mục tòa nhà, phòng ở, giường trực quan theo mô hình ma trận phòng (Visual Matrix Floorplan), cho đến quy trình xét duyệt đăng ký phòng, quản lý hợp đồng lưu trú, chia hóa đơn điện nước và tiếp nhận báo hỏng trực tuyến.", first_line_indent=0.5)
    add_p("Đồ án được xây dựng trên nền tảng công nghệ hiện đại C# ASP.NET Core MVC kết hợp hệ quản trị cơ sở dữ liệu Microsoft SQL Server (sử dụng Entity Framework Core), áp dụng mô hình phát triển phần mềm linh hoạt Scrum theo 5 Sprint chuyên sâu: Sprint 1 (Đăng nhập, phân quyền & Quản lý tòa phòng giường); Sprint 2 (Đăng ký phòng & Duyệt phòng); Sprint 3 (Hợp đồng lưu trú); Sprint 4 (Dịch vụ & Sửa chữa, nội quy); Sprint 5 (Thanh toán VietQR & Thống kê báo cáo KPI). Toàn bộ 5 Sprint đã được phân tích, thiết kế, hiện thực hóa mã nguồn và kiểm thử nghiêm ngặt.", first_line_indent=0.5)
    add_p("Nhóm tác giả xin gửi lời cảm ơn chân thành đến quý Thầy Cô đã tạo điều kiện học tập và định hướng chuyên môn để đồ án đạt được kết quả hoàn thiện và có tính ứng dụng thực tiễn cao.", first_line_indent=0.5)
    doc.add_page_break()

    # ==============================================================
    # 3. LỜI CẢM ƠN (PAGE iii)
    # ==============================================================
    add_p("iii", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_p("LỜI CẢM ƠN", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=16, space_before=0, space_after=16)
    
    add_p("Lời đầu tiên, nhóm tác giả xin được bày tỏ lòng biết ơn sâu sắc và chân thành nhất tới Thầy giáo TS. Cao Thanh Sơn — Giảng viên bộ môn Công nghệ phần mềm, Viện Kỹ thuật và Công nghệ, Trường Đại học Vinh.", first_line_indent=0.5)
    add_p("Trong suốt quá trình học tập học phần Công nghệ phần mềm cũng như thời gian thực hiện đồ án, Thầy đã luôn tận tâm truyền đạt những kiến thức chuyên môn cốt lõi, định hướng phương pháp tư duy phân tích hệ thống hướng đối tượng và quy trình phát triển phần mềm linh hoạt Agile/Scrum. Những lời góp ý tỉ mỉ, những chỉ dẫn thực tế và những lời động viên khích lệ từ Thầy là kim chỉ nam giúp nhóm định hình rõ ràng bài toán, vượt qua những khó khăn về mặt kỹ thuật, chuẩn hóa tài liệu đặc tả và từng bước xây dựng nên hệ thống quản lý ký túc xá sinh viên hoàn chỉnh xuyên suốt cả 5 Sprint nghiệp vụ.", first_line_indent=0.5)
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
        ("Hình 2.3.", "Thiết kế giao diện sơ đồ ma trận Tòa - Tầng - Phòng - Giường (Visual Matrix)", "14"),
        ("Hình 2.4.", "Biểu đồ tuần tự quy trình nộp đơn đăng ký và duyệt phòng (Sprint 2)", "16"),
        ("Hình 2.5.", "Sơ đồ vòng đời và các trạng thái chuyển giao Hợp đồng lưu trú (Sprint 3)", "18"),
        ("Hình 2.6.", "Quy trình tiếp nhận và xử lý bảo trì sự cố thiết bị ký túc xá (Sprint 4)", "20"),
        ("Hình 2.7.", "Quy trình thanh toán VietQR động NAPAS247 và gạch nợ tự động (Sprint 5)", "22"),
        ("Hình 3.1.", "Giao diện mẫu NiceAdmin được lựa chọn dành cho Quản trị viên", "24"),
        ("Hình 3.2.", "Giao diện mẫu Stocker dành cho Cổng thông tin Sinh viên nội trú", "25"),
        ("Hình 3.3.", "Quản lý tiến độ công việc toàn bộ 5 Sprint trên công cụ Trello", "26"),
        ("Hình 3.4.", "Mã nguồn C# xử lý Đăng nhập, băm mật khẩu và khóa tài khoản", "28"),
        ("Hình 3.5.", "Mã nguồn C# thêm phòng mới và tự động sinh danh mục Giường", "29"),
        ("Hình 3.6.", "Giao diện thực tế màn hình đăng nhập hệ thống", "30"),
        ("Hình 3.7.", "Giao diện thực tế bảng điều khiển danh mục Tòa nhà và Phòng ở", "31")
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
        ("Bảng 1.1.", "Minh họa sổ quản lý danh sách phòng và giường thủ công bằng Excel", "3"),
        ("Bảng 1.2.", "Bảng đặc tả các yêu cầu chức năng hệ thống mới", "5"),
        ("Bảng 2.1.", "Kế hoạch phân chia 5 Sprint trong vòng đời phát triển hệ thống KTX", "7"),
        ("Bảng 2.2.", "Bảng lưu trữ thông tin tài khoản người dùng (tbl_Users - SP1)", "10"),
        ("Bảng 2.3.", "Bảng lưu trữ thông tin danh mục tòa nhà KTX (tbl_Buildings - SP1)", "10"),
        ("Bảng 2.4.", "Bảng lưu trữ thông tin danh mục phòng ở (tbl_Rooms - SP1)", "11"),
        ("Bảng 2.5.", "Bảng lưu trữ thông tin danh mục giường lưu trú (tbl_Beds - SP1)", "12"),
        ("Bảng 2.6.", "Bảng lưu trữ hồ sơ đăng ký phòng của sinh viên (tbl_RoomRegistrations - SP2)", "15"),
        ("Bảng 2.7.", "Bảng lưu trữ hợp đồng lưu trú điện tử (tbl_Contracts - SP3)", "17"),
        ("Bảng 2.8.", "Bảng lưu trữ danh mục dịch vụ nội trú (tbl_Services - SP4)", "19"),
        ("Bảng 2.9.", "Bảng lưu trữ yêu cầu sửa chữa cơ sở vật chất (tbl_RepairRequests - SP4)", "20"),
        ("Bảng 2.10.", "Bảng lưu trữ hóa đơn tiền phòng và điện nước (tbl_Invoices - SP5)", "21"),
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
        ("  1.3. Một số ứng dụng liên quan đến đề tài", "4", False),
        ("  1.4. Các yêu cầu của hệ thống mới", "5", False),
        ("CHƯƠNG 2. PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ", "7", True),
        ("  2.1. Phân tích yêu cầu và xác định các tác nhân", "7", False),
        ("  2.2. Sprint 1: Quản lý đăng nhập, phân quyền & Quản lý tòa, phòng, giường", "9", False),
        ("  2.3. Sprint 2: Quản lý đăng ký phòng & Quản lý duyệt phòng", "15", False),
        ("  2.4. Sprint 3: Quản lý hợp đồng lưu trú điện tử", "17", False),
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
        ("TÀI LIỆU THAM KHẢO", "38", True)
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
    
    add_p("Quản lý ký túc xá là một mắt xích trọng yếu trong công tác phục vụ đào tạo và chăm lo đời sống sinh viên tại các cơ sở giáo dục đại học. Tuy nhiên, tại nhiều trường, việc quản lý hiện vẫn thực hiện theo phương thức truyền thống dựa trên hồ sơ giấy và bảng tính rời rạc, bộc lộ nhiều điểm nghẽn và hạn chế. Chương 1 sẽ tập trung giới thiệu tổng quan bài toán quản lý ký túc xá sinh viên, làm rõ quy trình vận hành thực tế khi chưa có phần mềm, từ đó chỉ ra những bất cập, sai sót thường gặp. Đồng thời, chương này cũng khảo sát các giải pháp phần mềm liên quan và thiết lập hệ thống yêu cầu chức năng, phi chức năng hoàn chỉnh cho phần mềm mới.", first_line_indent=0.5)
    
    add_callout(
        "Đầu mỗi chương nên có 1 lời dẫn tổng quan nêu rõ mục đích và cấu trúc nội dung. Hai mục đầu (1.1 và 1.2) chỉ tập trung mô tả bối cảnh và quy trình thực hiện khi CHƯA có phần mềm, tuyệt đối không đề cập vội đến giải pháp công nghệ.",
        title="HƯỚNG DẪN VIẾT CHƯƠNG 1:"
    )
    
    add_h2("1.1. Mô tả tổng quan bài toán")
    add_p("Hàng năm, mỗi kỳ tuyển sinh mới và bắt đầu năm học, các trường đại học phải đối mặt với áp lực tiếp nhận hàng nghìn sinh viên có nguyện vọng nội trú ký túc xá. Nguồn lực phòng ở ký túc xá luôn có hạn trong khi số lượng sinh viên đăng ký rất lớn, đòi hỏi quá trình xét duyệt đối tượng ưu tiên chính sách (hộ nghèo, con thương binh liệt sĩ, vùng sâu vùng xa) phải diễn ra nhanh chóng, công bằng và chính xác.", first_line_indent=0.5)
    add_p("Trong suốt kỳ lưu trú, Ban Quản lý KTX phải điều hành khối lượng công việc đồ sộ bao gồm: theo dõi hiện trạng từng tòa nhà, tầng, phòng và vị trí từng chiếc giường; kiểm soát an ninh trật tự và điểm danh giờ giới nghiêm; bàn giao và nghiệm thu cơ sở vật chất; ghi nhận chỉ số công tơ điện nước hàng tháng và bổ đầu tiền theo số người thực tế trong từng phòng; tiếp nhận xử lý sự cố báo hỏng hóc thiết bị; thu nộp và quyết toán tiền cọc khi sinh viên kết thúc hợp đồng trả phòng. Công tác vận hành này đòi hỏi sự phối hợp nhịp nhàng giữa nhiều bộ phận: Ban Quản lý ký túc xá, cán bộ quản lý tòa nhà, nhân viên kỹ thuật điện nước, bộ phận kế toán và sinh viên nội trú.", first_line_indent=0.5)
    
    add_h2("1.2. Tìm hiểu bài toán quản lý ký túc xá khi chưa có phần mềm")
    add_h3("1.2.1. Quy trình quản lý đăng nhập và phân quyền người dùng thủ công")
    add_p("Khi chưa có hệ thống phần mềm tập trung, việc quản trị người dùng và đối tượng lưu trú hoàn toàn dựa vào hồ sơ giấy tờ và các file danh sách nội bộ. Cán bộ quản lý lưu thông tin sinh viên vào các sổ tiếp nhận hoặc bảng tính Excel cá nhân. Mỗi nhân viên trực quản lý một file Excel riêng, không có cơ chế phân quyền bảo mật, ai cũng có thể chỉnh sửa dữ liệu, dẫn đến tình trạng sai lệch dữ liệu giữa các ca trực. Khi sinh viên đến làm thủ tục, nhân viên phải lật tìm từng tập hồ sơ giấy hoặc tìm kiếm thủ công trên bảng tính, gây mất thời gian và dễ xảy ra nhầm lẫn.", first_line_indent=0.5)
    
    add_h3("1.2.2. Quy trình quản lý cơ sở vật chất tòa, tầng, phòng, giường thủ công")
    add_p("Để nắm bắt tình hình chỗ ở, Ban Quản lý lập bảng theo dõi cơ sở vật chất theo từng tòa nhà. Mỗi tòa nhà gồm nhiều tầng, mỗi tầng chia thành các phòng (loại phòng 4 người, 6 người hoặc 8 người), trong mỗi phòng quy định các vị trí giường (giường tầng trên, giường tầng dưới). Quy trình cập nhật hiện trạng phòng diễn ra như sau:", first_line_indent=0.5)
    add_p("1) Lưu trữ thông tin phòng và giường: Cán bộ quản lý tòa nhà ghi chép tình trạng sinh viên vào sổ phòng. Khi có sinh viên mới chuyển vào hoặc sinh viên chuyển phòng, cán bộ phải gạch xóa tên cũ và ghi đè tên mới vào sổ theo dõi.", first_line_indent=0.5)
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
    
    add_p("2) Kiểm tra và đối chiếu: Hàng tuần cán bộ phải đi từng phòng để kiểm tra đối chiếu xem người nằm trên giường có đúng với tên ghi trong sổ hay không. Khi Ban Giám hiệu yêu cầu báo cáo nhanh số giường trống để nhận sinh viên mới, cán bộ phải đếm thủ công từng dòng trên sổ, mất nhiều giờ đồng hồ và tỷ lệ sai số cao.", first_line_indent=0.5)
    
    add_h3("1.2.3. Các khó khăn, tồn tại của phương pháp thủ công")
    add_p("- Lãng phí thời gian và nhân lực: Việc ghi chép sổ sách và nhập liệu lặp đi lặp lại khiến cán bộ quản lý mất nhiều thời gian cho việc hành chính sự vụ thay vì nâng cao chất lượng dịch vụ phục vụ sinh viên;", first_line_indent=0.5)
    add_p("- Nguy cơ mất mát, hư hỏng dữ liệu: Sổ sách lưu trữ nhiều năm dễ bị mối mọt, rách hỏng hoặc thất lạc khi chuyển giao cán bộ;", first_line_indent=0.5)
    add_p("- Thiếu tính minh bạch và tức thời: Sinh viên không thể tự tra cứu tình trạng phòng trống hay kiểm tra hóa đơn điện nước cá nhân mà phải trực tiếp lên phòng quản lý hỏi;", first_line_indent=0.5)
    add_p("- Sai sót trong xếp phòng: Do không có ràng buộc tự động, rất dễ xảy ra tình trạng xếp nhầm sinh viên nam vào tòa nhà nữ, hoặc một chiếc giường bị phân cho hai sinh viên khác nhau.", first_line_indent=0.5)
    
    add_h2("1.3. Một số ứng dụng liên quan đến đề tài")
    add_p("Nhóm đã tiến hành khảo sát và đánh giá một số hệ thống quản lý trực tuyến hiện đang được áp dụng tại các đơn vị: Cổng Elearning Đại học Vinh (Elearning.vinhuni.edu.vn), Hệ thống KTX Đại học Quốc gia (VNU Dormitory), và phần mềm VNPT Smart Dormitory.", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/p9_0_Image118.png", "Hình 1.1. Giao diện hệ thống quản lý trực quan tham khảo", width=Inches(5.5))
    
    add_h2("1.4. Các yêu cầu của hệ thống mới")
    add_h3("1.4.1. Yêu cầu chức năng")
    t1_2 = doc.add_table(rows=10, cols=3)
    t1_2_data = [
        ["STT", "Nội dung yêu cầu", "Mô tả chi tiết"],
        ["1.1", "Đăng nhập & Phân quyền (SP1)", "Đăng nhập bảo mật đa vai trò (Admin, Sinh viên, Kế toán, Kỹ thuật), khóa sau 8 lần sai."],
        ["1.2", "QL Tòa, phòng, giường (SP1)", "Mô hình hóa ma trận tầng/phòng/giường, tự động sinh giường, mã màu trực quan."],
        ["1.3", "QL Đăng ký phòng (SP2)", "Sinh viên nộp đơn online, chọn nguyện vọng, đính kèm minh chứng chính sách ưu tiên."],
        ["1.4", "QL Duyệt phòng (SP2)", "Ban Quản lý chấm điểm ưu tiên, duyệt gán giường đích danh hoặc tự động hàng loạt."],
        ["1.5", "QL Hợp đồng (SP3)", "Quản lý hợp đồng lưu trú điện tử, biên bản bàn giao kiểm kê tài sản và thủ tục gia hạn."],
        ["1.6", "QL Dịch vụ (SP4)", "Cấu hình gói dịch vụ (Wifi, Gửi xe, Giặt sấy), sinh viên đăng ký/hủy gói trực tuyến."],
        ["1.7", "QL Sửa chữa, nội quy (SP4)", "Gửi phản ánh sự cố hư hỏng thiết bị phòng, tiếp nhận xử lý và cam kết nội quy KTX."],
        ["1.8", "QL Thanh toán (SP5)", "Lập hóa đơn tiền phòng & điện nước, quét mã VietQR NAPAS247 gạch nợ tức thì, quản lý cọc."],
        ["1.9", "Thống kê báo cáo (SP5)", "Báo cáo tỷ lệ lấp đầy %, biểu đồ doanh thu tài chính, nợ đọng và tình trạng sự cố KTX."]
    ]
    for r_idx, row in enumerate(t1_2_data):
        for c_idx, val in enumerate(row):
            t1_2.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t1_2, header_bg="2B6CB0", col_widths=[Inches(0.8), Inches(2.2), Inches(3.7)])
    add_p("Bảng 1.2. Bảng đặc tả các yêu cầu chức năng hệ thống mới", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)
    
    add_h3("1.4.2. Yêu cầu phi chức năng")
    add_p("- Tính bảo mật: Mật khẩu băm BCrypt, xác thực Cookie HttpOnly/Secure, chống Brute-force;", first_line_indent=0.5)
    add_p("- Toàn vẹn dữ liệu: Ràng buộc khóa ngoại nghiêm ngặt, ngăn chặn tuyệt đối tình trạng xếp trùng giường;", first_line_indent=0.5)
    add_p("- Hiệu năng: Tốc độ truy vấn dưới 1 giây, chịu tải tốt khi sinh viên đăng ký đồng loạt đầu kỳ học;", first_line_indent=0.5)
    add_p("- Tính tương thích: Giao diện Tabler Bootstrap responsive trên máy tính và điện thoại thông minh.", first_line_indent=0.5)
    doc.add_page_break()

    # ==============================================================
    # 8. CHƯƠNG 2: PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ
    # ==============================================================
    add_p("3", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_h1("CHƯƠNG 2. PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ")
    
    add_p("Chương 2 trình bày toàn bộ quá trình phân tích và thiết kế kiến trúc hệ thống quản lý ký túc xá sinh viên theo phương pháp luận Scrum linh hoạt. Nội dung chương tập trung làm rõ việc phân rã bài toán thành 5 Sprint chức năng; xác định chi tiết các tác nhân tham gia; xây dựng mô hình cơ sở dữ liệu quan hệ chuẩn hóa; đặc tả quy trình nghiệp vụ chuyên sâu, thiết kế biểu đồ ca sử dụng (Use Case), biểu đồ tuần tự (Sequence Diagram), sơ đồ vòng đời hợp đồng, quy trình sửa chữa và luồng thanh toán VietQR.", first_line_indent=0.5)
    
    add_h2("2.1. Phân tích yêu cầu và xác định các tác nhân")
    add_h3("2.1.1. Phân tích yêu cầu hệ thống và Bảng phân chia 5 Sprint")
    t2_1 = doc.add_table(rows=6, cols=3)
    t2_1_data = [
        ["Sprint", "Nội dung chức năng", "Mục đích triển khai"],
        ["Sprint 1", "1. QL đăng nhập, phân quyền\n2. QL tòa, phòng, giường", "Xây dựng hạ tầng dữ liệu nền tảng: Xác thực người dùng đa vai trò, kiểm soát truy cập an toàn; mô hình hóa toàn bộ sơ đồ cơ sở vật chất KTX (tòa nhà, số tầng, loại phòng, danh mục giường) và giao diện ma trận phòng."],
        ["Sprint 2", "3. QL đăng ký phòng\n4. QL duyệt phòng", "Tin học hóa quy trình nộp hồ sơ xét tuyển chỗ ở của sinh viên, tải minh chứng chính sách ưu tiên; công cụ tự động xếp giường theo điểm chuẩn."],
        ["Sprint 3", "5. QL hợp đồng", "Tự động sinh hợp đồng lưu trú điện tử, biên bản bàn giao kiểm kê tài sản phòng khi nhận phòng và thủ tục gia hạn."],
        ["Sprint 4", "6. QL dịch vụ\n7. QL sửa chữa, nội quy", "Quản lý danh mục dịch vụ đăng ký (máy giặt, wifi, gửi xe); tiếp nhận yêu cầu báo hỏng thiết bị và giám sát chấp hành nội quy KTX."],
        ["Sprint 5", "8. QL thanh toán\n9. Thống kê, báo cáo", "Chốt số điện nước, chia tiền phòng bình quân theo đầu người, thanh toán mã VietQR tự động và báo cáo doanh thu, tỷ lệ lấp đầy phòng."]
    ]
    for r_idx, row in enumerate(t2_1_data):
        for c_idx, val in enumerate(row):
            t2_1.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_1, header_bg="2B6CB0", col_widths=[Inches(1.0), Inches(2.3), Inches(3.4)])
    add_p("Bảng 2.1. Kế hoạch phân chia 5 Sprint trong vòng đời phát triển hệ thống KTX", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)
    
    add_h3("2.1.2. Xác định các tác nhân trong hệ thống")
    add_p("Hệ thống xác định 4 nhóm tác nhân chính: Quản trị viên (Admin/Manager), Sinh viên nội trú (Student), Cán bộ Kế toán (Accountant), và Nhân viên Kỹ thuật (Maintenance Staff) với ma trận phân quyền RBAC chặt chẽ.", first_line_indent=0.5)

    # 2.2 SPRINT 1
    add_h2("2.2. Sprint 1: Quản lý đăng nhập, phân quyền & Quản lý tòa, phòng, giường")
    add_h3("2.2.1. Giới thiệu Sprint 1")
    add_p("Sprint 1 thiết lập nền tảng bảo mật và cấu trúc cơ sở vật chất ký túc xá: Quản lý đăng nhập, phân quyền người dùng và Quản lý danh mục tòa nhà, phòng ở, giường trực quan.", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/ktx_usecase_sp1.png", "Hình 2.1. Biểu đồ ca sử dụng hệ thống quản lý KTX — Sprint 1", width=Inches(5.8))
    
    add_h3("2.2.2. Thiết kế dữ liệu Sprint 1")
    # Table tbl_Users
    t2_2 = doc.add_table(rows=8, cols=6)
    t2_2_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính định danh tài khoản"],
        ["2", "username", "nvarchar(100)", "None", "UNIQUE, NOT NULL", "Tên đăng nhập hệ thống / Mã SV"],
        ["3", "password_hash", "nvarchar(255)", "None", "NOT NULL", "Mật khẩu băm mã hóa an toàn"],
        ["4", "full_name", "nvarchar(150)", "None", "NOT NULL", "Họ và tên đầy đủ"],
        ["5", "email", "nvarchar(150)", "NULL", "NULL", "Thư điện tử liên hệ"],
        ["6", "is_active", "bit", "1", "NOT NULL", "Trạng thái kích hoạt"],
        ["7", "created_at", "datetime2", "GETDATE()", "NOT NULL", "Thời điểm tạo tài khoản"]
    ]
    for r_idx, row in enumerate(t2_2_data):
        for c_idx, val in enumerate(row):
            t2_2.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_2, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.2. Bảng lưu trữ thông tin tài khoản người dùng (tbl_Users)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)
    
    # Table tbl_Buildings
    t2_3 = doc.add_table(rows=6, cols=6)
    t2_3_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính định danh tòa nhà"],
        ["2", "code", "varchar(30)", "None", "UNIQUE, NOT NULL", "Mã viết tắt tòa (A, B)"],
        ["3", "name", "nvarchar(150)", "None", "NOT NULL", "Tên đầy đủ (Nhà A Khu Nam)"],
        ["4", "address", "nvarchar(255)", "NULL", "NULL", "Địa chỉ / Khuôn viên"],
        ["5", "is_active", "bit", "1", "NOT NULL", "Trạng thái hoạt động"]
    ]
    for r_idx, row in enumerate(t2_3_data):
        for c_idx, val in enumerate(row):
            t2_3.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_3, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.3. Bảng lưu trữ thông tin danh mục tòa nhà (tbl_Buildings)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # Table tbl_Rooms
    t2_4 = doc.add_table(rows=8, cols=6)
    t2_4_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính phòng"],
        ["2", "building_id", "bigint", "None", "FK (buildings)", "Mã liên kết tòa nhà"],
        ["3", "room_number", "varchar(30)", "None", "NOT NULL", "Số phòng (A-203, B-102)"],
        ["4", "floor_number", "smallint", "1", "NULL", "Số tầng"],
        ["5", "room_type", "nvarchar(50)", "N'4 người'", "NOT NULL", "Loại phòng 4/6 người"],
        ["6", "capacity", "smallint", "4", "NOT NULL", "Sức chứa tối đa"],
        ["7", "status", "varchar(30)", "'available'", "NOT NULL", "available, full, maintenance"]
    ]
    for r_idx, row in enumerate(t2_4_data):
        for c_idx, val in enumerate(row):
            t2_4.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_4, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.4. Bảng lưu trữ thông tin danh mục phòng ở (tbl_Rooms)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # Table tbl_Beds
    t2_5 = doc.add_table(rows=5, cols=6)
    t2_5_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính giường"],
        ["2", "room_id", "bigint", "None", "FK (rooms)", "Mã liên kết phòng"],
        ["3", "bed_number", "varchar(30)", "None", "NOT NULL", "Mã giường (G01, G02)"],
        ["4", "status", "varchar(30)", "'available'", "NOT NULL", "available, occupied, maintenance"]
    ]
    for r_idx, row in enumerate(t2_5_data):
        for c_idx, val in enumerate(row):
            t2_5.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_5, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.5. Bảng lưu trữ thông tin danh mục giường (tbl_Beds)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    add_h3("2.2.3. Quy trình nghiệp vụ & Biểu đồ tuần tự Sprint 1")
    add_fig("d:/kehoacktx/extracted_images/ktx_sequence_sp1.png", "Hình 2.2. Biểu đồ tuần tự xử lý đăng nhập và xác thực phân quyền (Sprint 1)", width=Inches(5.8))
    add_fig("d:/kehoacktx/extracted_images/ktx_wireframe_matrix.png", "Hình 2.3. Thiết kế giao diện sơ đồ ma trận Tòa - Tầng - Phòng - Giường (Visual Matrix)", width=Inches(5.8))

    # 2.3 SPRINT 2
    add_h2("2.3. Sprint 2: Quản lý đăng ký phòng & Quản lý duyệt phòng")
    add_h3("2.3.1. Giới thiệu Sprint 2")
    add_p("Sprint 2 giải quyết bài toán tuyển sinh nội trú: Sinh viên nộp đơn đăng ký nguyện vọng loại phòng và minh chứng đối tượng chính sách ưu tiên; Ban Quản lý ký túc xá tiến hành thẩm định hồ sơ, chấm điểm ưu tiên và phân bổ giường lưu trú tự động hoặc thủ công.", first_line_indent=0.5)
    
    # Table tbl_RoomRegistrations
    t2_6 = doc.add_table(rows=8, cols=6)
    t2_6_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính đơn đăng ký"],
        ["2", "registration_code", "varchar(40)", "None", "UNIQUE, NOT NULL", "Mã đơn (DK-202611-XXXX)"],
        ["3", "student_id", "bigint", "None", "FK (students)", "Mã sinh viên nộp đơn"],
        ["4", "preferred_building_id", "bigint", "NULL", "FK (buildings)", "Nguyện vọng tòa nhà"],
        ["5", "preferred_room_type", "nvarchar(50)", "N'4 người'", "NOT NULL", "Loại phòng đăng ký"],
        ["6", "status", "varchar(30)", "'pending'", "NOT NULL", "pending, contracted, rejected, cancelled"],
        ["7", "note", "nvarchar(max)", "NULL", "NULL", "Ghi chú ưu tiên, biển số xe, liên hệ khẩn cấp"]
    ]
    for r_idx, row in enumerate(t2_6_data):
        for c_idx, val in enumerate(row):
            t2_6.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_6, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.6. Bảng lưu trữ hồ sơ đăng ký phòng của sinh viên (tbl_RoomRegistrations)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    add_h3("2.3.2. Quy trình nghiệp vụ & Biểu đồ tuần tự Sprint 2")
    add_fig("d:/kehoacktx/extracted_images/ktx_sequence_sp2.png", "Hình 2.4. Biểu đồ tuần tự quy trình nộp đơn đăng ký và duyệt phòng (Sprint 2)", width=Inches(5.8))

    # 2.4 SPRINT 3
    add_h2("2.4. Sprint 3: Quản lý hợp đồng lưu trú điện tử")
    add_h3("2.4.1. Giới thiệu Sprint 3")
    add_p("Sprint 3 số hóa toàn bộ thủ tục pháp lý lưu trú ký túc xá: Tự động khởi tạo hợp đồng lưu trú nháp khi đơn đăng ký được duyệt, quy trình ký cam kết điện tử giữa sinh viên và Ban Quản lý, biên bản bàn giao phòng và tài sản, phụ lục gia hạn hợp đồng và thủ tục thanh lý cọc khi trả phòng.", first_line_indent=0.5)

    # Table tbl_Contracts
    t2_7 = doc.add_table(rows=8, cols=6)
    t2_7_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính hợp đồng"],
        ["2", "contract_code", "varchar(40)", "None", "UNIQUE, NOT NULL", "Mã hợp đồng (HD-2026-XXXX)"],
        ["3", "student_id", "bigint", "None", "FK (students)", "Mã sinh viên đứng tên hợp đồng"],
        ["4", "bed_id", "bigint", "None", "FK (beds)", "Mã giường được phân bổ"],
        ["5", "monthly_price", "decimal(18,2)", "0", "NOT NULL", "Đơn giá thuê mỗi tháng (VND)"],
        ["6", "deposit_amount", "decimal(18,2)", "0", "NOT NULL", "Tiền đặt cọc lưu trú"],
        ["7", "status", "varchar(30)", "'draft'", "NOT NULL", "draft, signed, active, ended, terminated"]
    ]
    for r_idx, row in enumerate(t2_7_data):
        for c_idx, val in enumerate(row):
            t2_7.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_7, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.7. Bảng lưu trữ hợp đồng lưu trú điện tử (tbl_Contracts)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    add_h3("2.4.2. Vòng đời hợp đồng lưu trú (Contract Lifecycle)")
    add_fig("d:/kehoacktx/extracted_images/ktx_contract_lifecycle.png", "Hình 2.5. Sơ đồ vòng đời và các trạng thái chuyển giao Hợp đồng lưu trú (Sprint 3)", width=Inches(5.8))

    # 2.5 SPRINT 4
    add_h2("2.5. Sprint 4: Quản lý dịch vụ & Quản lý sửa chữa, nội quy")
    add_h3("2.5.1. Giới thiệu Sprint 4")
    add_p("Sprint 4 đảm bảo chất lượng sinh hoạt và trật tự nội trú: Quản lý đăng ký các gói dịch vụ gia tăng (Internet Wifi tốc độ cao, gửi xe máy, giặt sấy tự động); tiếp nhận và điều phối khắc phục sự cố hỏng hóc thiết bị; giám sát chấp hành nội quy và ký cam kết điện tử.", first_line_indent=0.5)

    # Table tbl_Services
    t2_8 = doc.add_table(rows=6, cols=6)
    t2_8_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính dịch vụ"],
        ["2", "code", "varchar(30)", "None", "UNIQUE, NOT NULL", "Mã dịch vụ (WIFI, PARK, LAUNDRY)"],
        ["3", "name", "nvarchar(150)", "None", "NOT NULL", "Tên gói dịch vụ"],
        ["4", "unit_price", "decimal(18,2)", "0", "NOT NULL", "Đơn giá gói dịch vụ"],
        ["5", "is_active", "bit", "1", "NOT NULL", "Trạng thái cung cấp"]
    ]
    for r_idx, row in enumerate(t2_8_data):
        for c_idx, val in enumerate(row):
            t2_8.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_8, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.8. Bảng lưu trữ danh mục dịch vụ nội trú (tbl_Services)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # Table tbl_RepairRequests
    t2_9 = doc.add_table(rows=8, cols=6)
    t2_9_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính yêu cầu sửa chữa"],
        ["2", "request_code", "varchar(40)", "None", "UNIQUE, NOT NULL", "Mã sự cố (SC-202611-XXXX)"],
        ["3", "room_id", "bigint", "None", "FK (rooms)", "Phòng xảy ra sự cố"],
        ["4", "student_id", "bigint", "NULL", "FK (students)", "Sinh viên phản ánh"],
        ["5", "title", "nvarchar(200)", "None", "NOT NULL", "Tiêu đề hỏng hóc"],
        ["6", "priority", "varchar(20)", "'normal'", "NOT NULL", "normal, high, urgent"],
        ["7", "status", "varchar(30)", "'submitted'", "NOT NULL", "submitted, in_progress, completed, rejected"]
    ]
    for r_idx, row in enumerate(t2_9_data):
        for c_idx, val in enumerate(row):
            t2_9.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_9, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.9. Bảng lưu trữ yêu cầu sửa chữa cơ sở vật chất (tbl_RepairRequests)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    add_h3("2.5.2. Quy trình xử lý bảo trì sự cố thiết bị KTX")
    add_fig("d:/kehoacktx/extracted_images/ktx_repair_workflow.png", "Hình 2.6. Quy trình tiếp nhận và xử lý bảo trì sự cố thiết bị ký túc xá (Sprint 4)", width=Inches(5.8))

    # 2.6 SPRINT 5
    add_h2("2.6. Sprint 5: Quản lý thanh toán VietQR & Thống kê báo cáo KPI")
    add_h3("2.6.1. Giới thiệu Sprint 5")
    add_p("Sprint 5 hoàn thiện chu trình tài chính và điều hành ký túc xá: Tự động tổng hợp hóa đơn tiền phòng, tiền điện nước và phí dịch vụ; tích hợp cổng thanh toán VietQR NAPAS247 gạch nợ tức thì; quản lý ký quỹ tiền đặt cọc; xuất biên lai điện tử và bảng báo cáo phân tích hiệu suất lấp đầy phòng.", first_line_indent=0.5)

    # Table tbl_Invoices
    t2_10 = doc.add_table(rows=7, cols=6)
    t2_10_data = [
        ["STT", "Tên trường", "Kiểu dữ liệu", "Mặc định", "Ràng buộc", "Diễn giải ý nghĩa"],
        ["1", "id", "bigint", "IDENTITY", "PK", "Khóa chính hóa đơn"],
        ["2", "invoice_code", "varchar(40)", "None", "UNIQUE, NOT NULL", "Mã hóa đơn (HD-202611-XXXX)"],
        ["3", "contract_id", "bigint", "None", "FK (contracts)", "Hợp đồng nhận hóa đơn"],
        ["4", "period_start", "date", "None", "NOT NULL", "Kỳ tính phí từ ngày"],
        ["5", "due_date", "date", "None", "NOT NULL", "Hạn chót thanh toán"],
        ["6", "status", "varchar(30)", "'issued'", "NOT NULL", "issued, paid, overdue, cancelled"]
    ]
    for r_idx, row in enumerate(t2_10_data):
        for c_idx, val in enumerate(row):
            t2_10.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t2_10, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.1), Inches(0.9), Inches(1.0), Inches(1.8)])
    add_p("Bảng 2.10. Bảng lưu trữ hóa đơn tiền phòng và điện nước (tbl_Invoices)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    add_h3("2.6.2. Quy trình thanh toán VietQR động NAPAS247")
    add_fig("d:/kehoacktx/extracted_images/ktx_payment_vietqr.png", "Hình 2.7. Quy trình thanh toán VietQR động NAPAS247 và gạch nợ tự động (Sprint 5)", width=Inches(5.8))
    doc.add_page_break()

    # ==============================================================
    # 9. CHƯƠNG 3: XÂY DỰNG VÀ KIỂM THỬ HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ
    # ==============================================================
    add_p("4", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_h1("CHƯƠNG 3. XÂY DỰNG VÀ KIỂM THỬ HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ")
    
    add_p("Chương 3 trình bày chi tiết quy trình xây dựng, hiện thực hóa mã nguồn thực tế và kiểm thử chất lượng toàn diện của cả 5 Sprint trong hệ thống quản lý ký túc xá sinh viên. Nội dung chương bao gồm: giới thiệu môi trường phát triển C# .NET 8 ASP.NET Core MVC và bộ giao diện Tabler UI; kế hoạch quản lý tiến độ trên công cụ Trello; các đoạn mã nguồn then chốt và hình ảnh giao diện thực tế; cùng hệ thống bảng kiểm thử chuyên sâu cho từng Sprint đảm bảo tính ổn định và an toàn tuyệt đối.", first_line_indent=0.5)

    add_h2("3.1. Môi trường phát triển & Lựa chọn giao diện")
    add_p("Hệ thống được phát triển trên ngăn xếp công nghệ doanh nghiệp: C# .NET 8, ASP.NET Core MVC, Entity Framework Core 8, Microsoft SQL Server trên môi trường LocalDB, Visual Studio Code và Git/GitHub. Về giao diện, nhóm lựa chọn bộ giao diện quản trị NiceAdmin (Hình 3.1) và cổng thông tin sinh viên Stocker (Hình 3.2).", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/p19_0_Image135.jpg", "Hình 3.1. Giao diện mẫu NiceAdmin được lựa chọn dành cho Quản trị viên", width=Inches(5.5))
    add_fig("d:/kehoacktx/extracted_images/p20_0_Image137.jpg", "Hình 3.2. Giao diện mẫu Stocker dành cho Cổng thông tin Sinh viên nội trú", width=Inches(5.5))

    add_h2("3.2. Quản lý dự án trên Trello toàn bộ 5 Sprint")
    add_p("Nhóm 07 đã lập bảng Kanban trên Trello để phân rã và điều phối toàn bộ các công việc từ Sprint 1 đến Sprint 5 theo quy trình nghiêm ngặt: Cần làm (To Do) -> Đang làm (Doing) -> Kiểm thử (Testing) -> Hoàn thành (Done).", first_line_indent=0.5)
    add_fig("d:/kehoacktx/extracted_images/ktx_trello_sp1.png", "Hình 3.3. Quản lý tiến độ công việc toàn bộ 5 Sprint trên công cụ Trello", width=Inches(5.8))

    add_h2("3.3. Xây dựng và kiểm thử chức năng Sprint 1")
    add_h3("3.3.1. Mã nguồn lập trình then chốt Sprint 1")
    
    p_c1 = doc.add_paragraph()
    p_c1.paragraph_format.line_spacing = 1.15
    p_c1.paragraph_format.left_indent = Inches(0.4)
    r_c1 = p_c1.add_run(
        "// AccountController.cs: Xử lý Đăng nhập, băm BCrypt & Khóa tài khoản sau 8 lần sai\n"
        "[HttpPost]\n"
        "[ValidateAntiForgeryToken]\n"
        "public async Task<IActionResult> Login(LoginViewModel model)\n"
        "{\n"
        "    if (!ModelState.IsValid) return View(model);\n"
        "    var user = await _context.Users.FirstOrDefaultAsync(u => u.username == model.Username);\n"
        "    if (user == null) { ModelState.AddModelError(\"\", \"Sai thông tin đăng nhập.\"); return View(model); }\n"
        "    if (user.lockout_end.HasValue && user.lockout_end.Value > DateTime.UtcNow)\n"
        "        throw new InvalidOperationException($\"Tài khoản bị khóa. Thử lại sau 15 phút.\");\n"
        "    if (!BCrypt.Net.BCrypt.Verify(model.Password, user.password_hash))\n"
        "    {\n"
        "        user.failed_attempts += 1;\n"
        "        if (user.failed_attempts >= 8) user.lockout_end = DateTime.UtcNow.AddMinutes(15);\n"
        "        await _context.SaveChangesAsync();\n"
        "        return View(model);\n"
        "    }\n"
        "    user.failed_attempts = 0;\n"
        "    await _context.SaveChangesAsync();\n"
        "    // Cấp Cookie Claims Authentication\n"
        "    return RedirectToAction(\"Index\", user.role == \"admin\" ? \"Dormitory\" : \"StudentPortal\");\n"
        "}"
    )
    r_c1.font.name = "Consolas"
    r_c1.font.size = Pt(9.5)
    r_c1.font.color.rgb = RGBColor(26, 54, 93)
    add_p("Hình 3.4. Mã nguồn C# xử lý Đăng nhập, băm mật khẩu và khóa tài khoản", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=2, space_after=8)

    p_c2 = doc.add_paragraph()
    p_c2.paragraph_format.line_spacing = 1.15
    p_c2.paragraph_format.left_indent = Inches(0.4)
    r_c2 = p_c2.add_run(
        "// DormitoryController.cs: Thêm phòng mới & Tự động sinh danh mục Giường\n"
        "[HttpPost]\n"
        "[Authorize(Roles = \"admin\")]\n"
        "public async Task<IActionResult> CreateRoom(RoomCreateViewModel model)\n"
        "{\n"
        "    var newRoom = new room { building_id = model.BuildingId, room_number = model.RoomNumber, capacity = model.MaxCapacity, status = \"available\" };\n"
        "    _context.Rooms.Add(newRoom);\n"
        "    await _context.SaveChangesAsync();\n"
        "    for (int i = 1; i <= model.MaxCapacity; i++)\n"
        "        _context.Beds.Add(new bed { room_id = newRoom.id, bed_number = $\"G{i:D2}\", status = \"available\" });\n"
        "    await _context.SaveChangesAsync();\n"
        "    return RedirectToAction(nameof(Workspace), new { section = \"rooms\" });\n"
        "}"
    )
    r_c2.font.name = "Consolas"
    r_c2.font.size = Pt(9.5)
    r_c2.font.color.rgb = RGBColor(26, 54, 93)
    add_p("Hình 3.5. Mã nguồn C# thêm phòng mới và tự động sinh danh mục Giường", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=2, space_after=8)

    add_fig("d:/kehoacktx/extracted_images/ktx_ui_login.png", "Hình 3.6. Giao diện thực tế màn hình đăng nhập hệ thống", width=Inches(5.5))
    add_fig("d:/kehoacktx/extracted_images/ktx_ui_dormitory.png", "Hình 3.7. Giao diện thực tế bảng điều khiển danh mục Tòa nhà và Phòng ở", width=Inches(5.8))

    add_h3("3.3.2. Bảng kiểm thử chức năng Sprint 1")
    t3_1 = doc.add_table(rows=5, cols=6)
    t3_1_data = [
        ["Mục đích", "Nhóm test", "Tiêu đề test", "Nội dung thực hiện", "Kết quả mong đợi", "Trạng thái"],
        ["QL Đăng nhập & Phân quyền", "Bảo mật", "Đăng nhập đúng Admin", "Nhập username 'admin' và pass đúng 'Demo@123'", "Đăng nhập thành công vào trang quản trị", "Thành công"],
        ["", "Bảo mật", "Khóa sau 8 lần sai", "Nhập sai mật khẩu liên tiếp 8 lần đối với 1 user", "Khóa tài khoản 15 phút, từ chối đăng nhập", "Thành công"],
        ["", "RBAC", "Chặn sinh viên vào Admin", "Tài khoản Sinh viên gõ trực tiếp URL /Dormitory/Create", "Chặn truy cập, chuyển hướng trang từ chối 403", "Thành công"],
        ["", "Dữ liệu", "Reset mật khẩu", "Admin bấm reset mật khẩu cho tài khoản sinh viên", "Mật khẩu băm mới được cập nhật trong CSDL", "Thành công"]
    ]
    for r_idx, row in enumerate(t3_1_data):
        for c_idx, val in enumerate(row):
            t3_1.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t3_1, header_bg="2B6CB0", col_widths=[Inches(1.2), Inches(0.9), Inches(1.1), Inches(1.8), Inches(1.8), Inches(0.8)])
    add_p("Bảng 3.1. Bảng kiểm thử chức năng Quản lý đăng nhập và Phân quyền", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    t3_2 = doc.add_table(rows=5, cols=6)
    t3_2_data = [
        ["Mục đích", "Nhóm test", "Tiêu đề test", "Nội dung thực hiện", "Kết quả mong đợi", "Trạng thái"],
        ["QL Tòa, Phòng, Giường", "Giao diện", "Sơ đồ Ma trận", "Hiển thị 33 phòng với mã màu Xanh (trống), Đỏ (kín)", "Màu sắc chính xác theo số giường khả dụng", "Thành công"],
        ["", "Chức năng", "Tự động sinh giường", "Tạo phòng mới sức chứa 4 người (loại 4 người)", "Tự động sinh 4 bản ghi giường G01..G04", "Thành công"],
        ["", "Chức năng", "Bật bảo trì phòng", "Nhấn nút 'Bảo trì' tại phòng A-104", "Phòng chuyển màu cam, khóa xếp giường", "Thành công"],
        ["", "Ràng buộc", "Trùng số phòng", "Thêm phòng A-203 đã tồn tại trong Tòa A", "Hệ thống báo lỗi trùng số phòng, không cho lưu", "Thành công"]
    ]
    for r_idx, row in enumerate(t3_2_data):
        for c_idx, val in enumerate(row):
            t3_2.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t3_2, header_bg="2B6CB0", col_widths=[Inches(1.2), Inches(0.9), Inches(1.1), Inches(1.8), Inches(1.8), Inches(0.8)])
    add_p("Bảng 3.2. Bảng kiểm thử chức năng Quản lý Tòa nhà, Phòng ở và Giường", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # 3.4 SPRINT 2 TESTING
    add_h2("3.4. Xây dựng và kiểm thử chức năng Sprint 2")
    t3_3 = doc.add_table(rows=5, cols=6)
    t3_3_data = [
        ["Mục đích", "Nhóm test", "Tiêu đề test", "Nội dung thực hiện", "Kết quả mong đợi", "Trạng thái"],
        ["QL Đăng ký & Duyệt phòng", "Sinh viên", "Nộp đơn đăng ký", "Sinh viên điền form chọn loại phòng 4 người và nộp", "Đơn lưu vào CSDL với trạng thái 'pending'", "Thành công"],
        ["", "Sinh viên", "Theo dõi Stepper", "Sinh viên kiểm tra tiến trình xét duyệt hồ sơ", "Hiển thị đúng 4 bước lộ trình trực quan", "Thành công"],
        ["", "Admin", "Duyệt gán giường", "BQL chọn giường trống A-203.G01 và bấm duyệt", "Giường chuyển 'occupied', sinh hợp đồng nháp", "Thành công"],
        ["", "Admin", "Tự động duyệt tất cả", "Bấm nút 'Tự động duyệt tất cả' các đơn chờ", "Thuật toán tự động phân bổ giường trống hợp lệ", "Thành công"]
    ]
    for r_idx, row in enumerate(t3_3_data):
        for c_idx, val in enumerate(row):
            t3_3.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t3_3, header_bg="2B6CB0", col_widths=[Inches(1.2), Inches(0.9), Inches(1.1), Inches(1.8), Inches(1.8), Inches(0.8)])
    add_p("Bảng 3.3. Bảng kiểm thử chức năng Quản lý Đăng ký phòng & Duyệt phòng (Sprint 2)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # 3.5 SPRINT 3 TESTING
    add_h2("3.5. Xây dựng và kiểm thử chức năng Sprint 3")
    t3_4 = doc.add_table(rows=5, cols=6)
    t3_4_data = [
        ["Mục đích", "Nhóm test", "Tiêu đề test", "Nội dung thực hiện", "Kết quả mong đợi", "Trạng thái"],
        ["QL Hợp đồng lưu trú", "Giao diện", "Xem văn bản mẫu", "Truy cập /Dormitory/ContractView/1", "Hiển thị hợp đồng chuẩn pháp lý đầy đủ điều khoản", "Thành công"],
        ["", "Nghiệp vụ", "Sinh viên ký online", "Sinh viên bấm 'Ký cam kết' trên hợp đồng nháp", "Ghi nhận signed_at và chuyển trạng thái hợp đồng", "Thành công"],
        ["", "Nghiệp vụ", "Bàn giao nhận phòng", "BQL bấm 'Bàn giao phòng' khi sinh viên đến KTX", "Hợp đồng chuyển sang trạng thái 'active'", "Thành công"],
        ["", "Nghiệp vụ", "Phụ lục gia hạn", "Mở modal gia hạn và thêm 6 tháng lưu trú", "Cập nhật ngày kết thúc hợp đồng thành công", "Thành công"]
    ]
    for r_idx, row in enumerate(t3_4_data):
        for c_idx, val in enumerate(row):
            t3_4.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t3_4, header_bg="2B6CB0", col_widths=[Inches(1.2), Inches(0.9), Inches(1.1), Inches(1.8), Inches(1.8), Inches(0.8)])
    add_p("Bảng 3.4. Bảng kiểm thử chức năng Quản lý Hợp đồng lưu trú (Sprint 3)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # 3.6 SPRINT 4 TESTING
    add_h2("3.6. Xây dựng và kiểm thử chức năng Sprint 4")
    t3_5 = doc.add_table(rows=5, cols=6)
    t3_5_data = [
        ["Mục đích", "Nhóm test", "Tiêu đề test", "Nội dung thực hiện", "Kết quả mong đợi", "Trạng thái"],
        ["QL Dịch vụ & Sửa chữa", "Dịch vụ", "Đăng ký Wifi", "Sinh viên bấm 'Đăng ký dịch vụ' gói Wifi 50k", "Thêm bản ghi service_subscriptions thành công", "Thành công"],
        ["", "Dịch vụ", "Hủy dịch vụ", "Sinh viên bấm nút 'Ngừng' gói giữ xe máy", "Trạng thái gói chuyển sang 'cancelled'", "Thành công"],
        ["", "Sửa chữa", "Báo hỏng đèn LED", "Sinh viên gửi đơn báo đèn LED chớp nhấp nháy", "Đơn xuất hiện trong danh sách bảo trì của KTV", "Thành công"],
        ["", "Sửa chữa", "Cập nhật tiến độ", "KTV bấm 'Tiếp nhận' -> 'Đang xử lý' -> 'Hoàn tất'", "Trạng thái chuyển đổi mượt mà và lưu lịch sử", "Thành công"]
    ]
    for r_idx, row in enumerate(t3_5_data):
        for c_idx, val in enumerate(row):
            t3_5.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t3_5, header_bg="2B6CB0", col_widths=[Inches(1.2), Inches(0.9), Inches(1.1), Inches(1.8), Inches(1.8), Inches(0.8)])
    add_p("Bảng 3.5. Bảng kiểm thử chức năng Quản lý Dịch vụ & Sửa chữa thiết bị (Sprint 4)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # 3.7 SPRINT 5 TESTING
    add_h2("3.7. Xây dựng và kiểm thử chức năng Sprint 5")
    t3_6 = doc.add_table(rows=5, cols=6)
    t3_6_data = [
        ["Mục đích", "Nhóm test", "Tiêu đề test", "Nội dung thực hiện", "Kết quả mong đợi", "Trạng thái"],
        ["QL Thanh toán & Thống kê", "Cổng VietQR", "Sinh mã VietQR động", "Bấm 'Quét VietQR' trên hóa đơn 780.000 đ", "Hiển thị QR code NAPAS247 đúng số tiền và mã hóa đơn", "Thành công"],
        ["", "Gạch nợ", "Xác nhận đã thu", "Kế toán bấm 'Xác nhận đã thu' tiền phòng", "Hóa đơn chuyển trạng thái 'paid', balance về 0", "Thành công"],
        ["", "Biên lai", "Xuất phiếu thu", "Bấm nút 'Biên lai' trên hóa đơn đã thanh toán", "Hiển thị phiếu thu điện tử có đầy đủ dấu mộc", "Thành công"],
        ["", "Thống kê", "KPI tỷ lệ lấp đầy", "Truy cập mục Báo cáo quản trị /reports", "Hiển thị tỷ lệ lấp đầy %, biểu đồ doanh thu chính xác", "Thành công"]
    ]
    for r_idx, row in enumerate(t3_6_data):
        for c_idx, val in enumerate(row):
            t3_6.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t3_6, header_bg="2B6CB0", col_widths=[Inches(1.2), Inches(0.9), Inches(1.1), Inches(1.8), Inches(1.8), Inches(0.8)])
    add_p("Bảng 3.6. Bảng kiểm thử chức năng Quản lý Thanh toán VietQR & Thống kê KPI (Sprint 5)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)
    doc.add_page_break()

    # ==============================================================
    # 10. TÀI LIỆU THAM KHẢO (PAGE 38)
    # ==============================================================
    add_p("5", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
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
        "[10] Trường Đại học Vinh (2024), Quy định về công tác quản lý sinh viên nội trú ký túc xá, Ban hành theo Quyết định của Hiệu trưởng Trường Đại học Vinh."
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
    print(f"Complete 5-Sprint Document saved successfully at: {out_path}")

if __name__ == "__main__":
    create_complete_5sprint_report()
