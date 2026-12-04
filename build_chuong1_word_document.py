# -*- coding: utf-8 -*-
"""
Script to generate the complete Word Document (.docx) for:
ĐỒ ÁN HỌC PHẦN CÔNG NGHỆ PHẦN MỀM
Đề tài: XÂY DỰNG HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ SINH VIÊN
Nhóm: 07 - GVHD: TS. Cao Thanh Sơn - Trường Đại học Vinh
Hoàn thiện toàn bộ CHƯƠNG 1 theo đúng chuẩn Mau-CNPM.pdf
"""

import os
import docx
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_ALIGN_VERTICAL
from docx.oxml import OxmlElement, parse_xml
from docx.oxml.ns import nsdecls, qn

def set_cell_props(cell, bg_color=None, top_pad=100, bot_pad=100, l_pad=140, r_pad=140):
    tcPr = cell._tc.get_or_add_tcPr()
    if bg_color:
        shd = parse_xml(f'<w:shd {nsdecls("w")} w:fill="{bg_color}"/>')
        tcPr.append(shd)
    tcMar = parse_xml(
        f'<w:tcMar {nsdecls("w")}>\n'
        f'  <w:top w:w="{top_pad}" w:type="dxa"/>\n'
        f'  <w:bottom w:w="{bot_pad}" w:type="dxa"/>\n'
        f'  <w:left w:w="{l_pad}" w:type="dxa"/>\n'
        f'  <w:right w:w="{r_pad}" w:type="dxa"/>\n'
        f'</w:tcMar>'
    )
    tcPr.append(tcMar)
    cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER

def style_table(table, header_bg="2B6CB0", col_widths=None):
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    tblPr = table._tbl.tblPr
    borders = parse_xml(
        f'<w:tblBorders {nsdecls("w")}>\n'
        f'  <w:top w:val="single" w:sz="6" w:space="0" w:color="CBD5E0"/>\n'
        f'  <w:bottom w:val="single" w:sz="6" w:space="0" w:color="CBD5E0"/>\n'
        f'  <w:left w:val="single" w:sz="6" w:space="0" w:color="CBD5E0"/>\n'
        f'  <w:right w:val="single" w:sz="6" w:space="0" w:color="CBD5E0"/>\n'
        f'  <w:insideH w:val="single" w:sz="4" w:space="0" w:color="E2E8F0"/>\n'
        f'  <w:insideV w:val="single" w:sz="4" w:space="0" w:color="E2E8F0"/>\n'
        f'</w:tblBorders>'
    )
    tblPr.append(borders)
    
    for r_idx, row in enumerate(table.rows):
        is_header = (r_idx == 0)
        trPr = row._tr.get_or_add_trPr()
        trPr.append(parse_xml(f'<w:cantSplit {nsdecls("w")}/>'))
        if is_header:
            trPr.append(parse_xml(f'<w:tblHeader {nsdecls("w")}/>'))
            
        for c_idx, cell in enumerate(row.cells):
            bg = header_bg if is_header else ("F8FAFC" if r_idx % 2 == 1 else "FFFFFF")
            set_cell_props(cell, bg_color=bg)
            if col_widths and c_idx < len(col_widths):
                cell.width = col_widths[c_idx]
            for p in cell.paragraphs:
                p.paragraph_format.line_spacing = 1.15
                p.paragraph_format.space_before = Pt(2)
                p.paragraph_format.space_after = Pt(2)
                for run in p.runs:
                    run.font.name = 'Times New Roman'
                    run.font.size = Pt(11)
                    if is_header:
                        run.font.bold = True
                        run.font.color.rgb = RGBColor(255, 255, 255)
                    else:
                        run.font.color.rgb = RGBColor(45, 55, 72)

def build_word_document():
    doc = Document()
    
    # ---------------- PAGE SETUP (A4, 3-2-2-2 cm) ----------------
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

    def add_heading_1(text):
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.LEFT
        p.paragraph_format.space_before = Pt(16)
        p.paragraph_format.space_after = Pt(8)
        p.paragraph_format.keep_with_next = True
        run = p.add_run(text)
        run.font.name = 'Times New Roman'
        run.font.size = Pt(14)
        run.font.bold = True
        run.font.color.rgb = RGBColor(0, 0, 0)
        return p

    def add_heading_2(text):
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.LEFT
        p.paragraph_format.space_before = Pt(12)
        p.paragraph_format.space_after = Pt(5)
        p.paragraph_format.keep_with_next = True
        run = p.add_run(text)
        run.font.name = 'Times New Roman'
        run.font.size = Pt(13)
        run.font.bold = True
        run.font.color.rgb = RGBColor(0, 0, 0)
        return p

    def add_heading_3(text):
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.LEFT
        p.paragraph_format.space_before = Pt(10)
        p.paragraph_format.space_after = Pt(4)
        p.paragraph_format.keep_with_next = True
        run = p.add_run(text)
        run.font.name = 'Times New Roman'
        run.font.size = Pt(13)
        run.font.bold = True
        run.font.italic = True
        run.font.color.rgb = RGBColor(0, 0, 0)
        return p

    def add_fig(img_path, caption, width=Inches(5.8)):
        if os.path.exists(img_path):
            p_img = doc.add_paragraph()
            p_img.alignment = WD_ALIGN_PARAGRAPH.CENTER
            p_img.paragraph_format.space_before = Pt(8)
            p_img.paragraph_format.space_after = Pt(4)
            run_img = p_img.add_run()
            run_img.add_picture(img_path, width=width)
        p_cap = doc.add_paragraph()
        p_cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_cap.paragraph_format.space_before = Pt(2)
        p_cap.paragraph_format.space_after = Pt(10)
        run_cap = p_cap.add_run(caption)
        run_cap.font.name = 'Times New Roman'
        run_cap.font.size = Pt(11)
        run_cap.font.bold = True
        run_cap.font.italic = True
        return p_cap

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
    add_p("VIỆN KỸ THUẬT VÀ CÔNG NGHỆ", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=14, space_before=0, space_after=24)
    
    logo_path = "d:/kehoacktx/extracted_images/vinhuni_logo.png"
    if os.path.exists(logo_path):
        p_logo = doc.add_paragraph()
        p_logo.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_logo.paragraph_format.space_before = Pt(8)
        p_logo.paragraph_format.space_after = Pt(20)
        run_logo = p_logo.add_run()
        run_logo.add_picture(logo_path, width=Inches(1.8))
        
    add_p("ĐỒ ÁN HỌC PHẦN", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=15, space_before=10, space_after=2)
    add_p("CÔNG NGHỆ PHẦN MỀM", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=16, space_before=0, space_after=26)
    
    add_p("ĐỀ TÀI:", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=14, space_before=10, space_after=4)
    add_p("XÂY DỰNG HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ SINH VIÊN", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=18, space_before=0, space_after=35, color=RGBColor(26, 54, 93))
    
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
        
    add_p("", space_after=40)
    add_p("Nghệ An, 12/2024", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=13, space_before=20, space_after=0)
    
    doc.add_page_break()

    # ==============================================================
    # 2. MỞ ĐẦU (PAGE ii)
    # ==============================================================
    add_p("ii", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_p("MỞ ĐẦU", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=16, space_before=0, space_after=16)
    
    add_p("Cùng với sự phát triển mạnh mẽ của công nghệ thông tin và định hướng chuyển đổi số toàn diện trong giáo dục đại học, công tác quản lý đời sống sinh viên nội trú tại các trường đại học đang ngày càng đòi hỏi sự đổi mới, hiện đại hóa và tối ưu quy trình. Ký túc xá (KTX) không chỉ đơn thuần là nơi lưu trú của sinh viên xa nhà, mà còn là một môi trường sinh hoạt, rèn luyện văn hóa, đòi hỏi công tác quản trị phải bảo đảm tính an toàn, minh bạch, công bằng và tiện lợi.", first_line_indent=0.5)
    
    add_p("Tại nhiều cơ sở giáo dục hiện nay, việc quản lý ký túc xá vẫn dựa trên sổ sách giấy tờ thủ công hoặc các bảng tính Excel rời rạc. Phương thức này bộc lộ rất nhiều hạn chế: việc đăng ký xếp phòng thiếu đồng bộ dẫn đến tình trạng quá tải cục bộ hoặc trùng giường; việc quản lý cơ sở vật chất (tòa, tầng, phòng, giường) không cập nhật tức thời theo thời gian thực; quy trình tính toán và chia hóa đơn điện nước cho từng cá nhân trong phòng phức tạp, dễ gây sai sót và khiếu nại; công tác kiểm tra tạm trú, tạm vắng và quản lý an ninh tiêu tốn nhiều nhân lực và thời gian của Ban Quản lý.", first_line_indent=0.5)
    
    add_p("Xuất phát từ thực tế cấp thiết đó, đề tài “Xây dựng hệ thống quản lý ký túc xá sinh viên” được nghiên cứu và phát triển nhằm tự động hóa, tin học hóa toàn diện quy trình vận hành ký túc xá. Hệ thống cung cấp giải pháp đồng bộ từ việc quản lý người dùng, phân quyền truy cập đa tầng (Quản trị viên, Sinh viên nội trú, Nhân viên kỹ thuật/quản lý tòa), quản lý danh mục tòa nhà, phòng ở, giường trực quan theo mô hình ma trận phòng (Visual Matrix Floorplan), cho đến quy trình xét duyệt đăng ký phòng, quản lý hợp đồng lưu trú, chia hóa đơn điện nước và tiếp nhận báo hỏng trực tuyến.", first_line_indent=0.5)
    
    add_p("Đồ án được xây dựng dựa trên khảo sát thực tiễn sâu sắc tại Trường Đại học Vinh kết hợp mô hình phát triển phần mềm linh hoạt Scrum theo từng tuần làm việc (Sprint). Báo cáo tập trung hoàn thiện đầy đủ, chuyên sâu Chương 1: Mô tả bài toán quản lý ký túc xá sinh viên, bao gồm bối cảnh bài toán, quy trình nghiệp vụ thủ công khi chưa có phần mềm, khảo sát các hệ thống liên quan và thiết lập hệ thống yêu cầu chức năng, phi chức năng chi tiết cho hệ thống mới.", first_line_indent=0.5)
    
    add_p("Mặc dù nhóm đã nỗ lực tìm hiểu khảo sát nghiệp vụ thực tế và áp dụng các kỹ thuật bài bản, song do thời gian và kiến thức còn hạn chế nên sản phẩm không thể tránh khỏi những thiếu sót nhất định. Nhóm chúng em rất mong nhận được những nhận xét, góp ý quý báu của Thầy giáo hướng dẫn để hệ thống ngày càng được hoàn thiện và có tính ứng dụng cao hơn trong thực tiễn.", first_line_indent=0.5)
    
    doc.add_page_break()

    # ==============================================================
    # 3. LỜI CẢM ƠN (PAGE iii)
    # ==============================================================
    add_p("iii", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_p("LỜI CẢM ƠN", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=16, space_before=0, space_after=16)
    
    add_p("Lời đầu tiên, nhóm tác giả xin được bày tỏ lòng biết ơn sâu sắc và chân thành nhất tới Thầy giáo TS. Cao Thanh Sơn — Giảng viên bộ môn Công nghệ phần mềm, Viện Kỹ thuật và Công nghệ, Trường Đại học Vinh.", first_line_indent=0.5)
    
    add_p("Trong suốt quá trình học tập học phần Công nghệ phần mềm cũng như thời gian thực hiện đồ án, Thầy đã luôn tận tâm truyền đạt những kiến thức chuyên môn cốt lõi, định hướng phương pháp tư duy phân tích hệ thống hướng đối tượng và quy trình phát triển phần mềm linh hoạt Agile/Scrum. Những lời góp ý tỉ mỉ, những chỉ dẫn thực tế và những lời động viên khích lệ từ Thầy là kim chỉ nam giúp nhóm định hình rõ ràng bài toán, vượt qua những khó khăn về mặt kỹ thuật, chuẩn hóa tài liệu đặc tả và từng bước xây dựng nên hệ thống quản lý ký túc xá sinh viên hoàn chỉnh.", first_line_indent=0.5)
    
    add_p("Nhờ có sự hướng dẫn sát sao của Thầy, các thành viên trong nhóm không chỉ nắm vững kiến thức lý thuyết về vòng đời phát triển phần mềm mà còn được tôi luyện kỹ năng làm việc nhóm, kỹ năng phân tích đặc tả yêu cầu, thiết kế cơ sở dữ liệu quan hệ và thiết lập kịch bản kiểm thử phần mềm chuyên nghiệp. Đây chính là hành trang kiến thức vô cùng quý báu cho chúng em trên con đường trở thành những kỹ sư công nghệ thông tin trong tương lai.", first_line_indent=0.5)
    
    add_p("Nhóm cũng xin chân thành cảm ơn các thầy cô giáo trong Viện Kỹ thuật và Công nghệ — Trường Đại học Vinh đã tạo điều kiện học tập tốt nhất cho sinh viên. Kính chúc Thầy TS. Cao Thanh Sơn cùng toàn thể quý Thầy Cô luôn dồi dào sức khỏe, hạnh phúc và luôn giữ vững ngọn lửa nhiệt huyết để tiếp tục dẫn dắt nhiều thế hệ sinh viên cập bến tri thức.", first_line_indent=0.5)
    
    add_p("Chúng em xin chân thành cảm ơn!", align=WD_ALIGN_PARAGRAPH.RIGHT, bold=True, italic=True, size=13, space_before=20)
    add_p("Nhóm sinh viên thực hiện: Nhóm 07", align=WD_ALIGN_PARAGRAPH.RIGHT, bold=True, size=13, space_before=2)
    
    doc.add_page_break()

    # ==============================================================
    # 4. DANH MỤC CÁC HÌNH (PAGE iv)
    # ==============================================================
    add_p("iv", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_p("DANH MỤC CÁC HÌNH", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=16, space_before=0, space_after=16)
    
    figs_list = [
        ("Hình 1.1.", "Giao diện hệ thống quản lý ký túc xá tham khảo", "6"),
        ("Hình 2.1.", "Biểu đồ ca sử dụng hệ thống quản lý KTX — Sprint 1", "12"),
        ("Hình 2.2.", "Biểu đồ tuần tự xử lý đăng nhập và xác thực phân quyền", "15"),
        ("Hình 2.3.", "Thiết kế giao diện sơ đồ ma trận Tòa - Tầng - Phòng - Giường (Visual Matrix)", "16"),
        ("Hình 3.1.", "Giao diện mẫu NiceAdmin được lựa chọn dành cho Quản trị viên", "18"),
        ("Hình 3.2.", "Giao diện mẫu Stocker dành cho Cổng thông tin Sinh viên nội trú", "19"),
        ("Hình 3.3.", "Quản lý tiến độ công việc trên công cụ Trello của Nhóm 07", "20"),
        ("Hình 3.4.", "Mã nguồn xử lý nghiệp vụ Quản lý phòng và giường", "21"),
        ("Hình 3.5.", "Giao diện thực tế bảng điều khiển danh mục Tòa nhà và Phòng ở", "22")
    ]
    
    for code, desc, page_str in figs_list:
        p = doc.add_paragraph()
        p.paragraph_format.line_spacing = 1.3
        p.paragraph_format.space_after = Pt(4)
        r_code = p.add_run(code + " ")
        r_code.bold = True
        r_desc = p.add_run(desc + " ")
        dots_len = max(5, 75 - len(code) - len(desc))
        r_dots = p.add_run("." * dots_len + " ")
        r_page = p.add_run(page_str)
        r_page.bold = True
        
    doc.add_page_break()

    # ==============================================================
    # 5. DANH MỤC CÁC BẢNG (PAGE v)
    # ==============================================================
    add_p("v", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_p("DANH MỤC CÁC BẢNG", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=16, space_before=0, space_after=16)
    
    tbls_list = [
        ("Bảng 1.1.", "Minh họa sổ theo dõi danh mục phòng và giường thủ công bằng Excel", "3"),
        ("Bảng 1.2.", "Minh họa sổ theo dõi tiếp nhận hồ sơ xét duyệt nội trú thủ công", "4"),
        ("Bảng 1.3.", "Minh họa sổ tính toán điện nước và chia tiền bình quân theo phòng thủ công", "5"),
        ("Bảng 1.4.", "So sánh, đánh giá các hệ thống quản lý ký túc xá liên quan", "7"),
        ("Bảng 1.5.", "Bảng đặc tả yêu cầu chức năng Giao diện Quản trị (Ban Quản lý KTX)", "8"),
        ("Bảng 1.6.", "Bảng đặc tả yêu cầu chức năng Giao diện Sinh viên nội trú", "9"),
        ("Bảng 1.7.", "Bảng đặc tả yêu cầu chức năng Giao diện Nhân viên (Kỹ thuật / Quản lý tòa)", "10"),
        ("Bảng 2.1.", "Kế hoạch phân chia 5 Sprint trong vòng đời phát triển hệ thống KTX", "11"),
        ("Bảng 2.2.", "Bảng lưu trữ thông tin tài khoản người dùng (tbl_Users)", "13"),
        ("Bảng 2.3.", "Bảng lưu trữ thông tin danh mục tòa nhà KTX (tbl_Buildings)", "14"),
        ("Bảng 3.1.", "Kiểm thử chức năng Quản lý đăng nhập và Phân quyền", "23"),
        ("Bảng 3.2.", "Kiểm thử chức năng Quản lý Tòa nhà, Phòng ở và Giường", "24")
    ]
    
    for code, desc, page_str in tbls_list:
        p = doc.add_paragraph()
        p.paragraph_format.line_spacing = 1.3
        p.paragraph_format.space_after = Pt(4)
        r_code = p.add_run(code + " ")
        r_code.bold = True
        r_desc = p.add_run(desc + " ")
        dots_len = max(5, 75 - len(code) - len(desc))
        r_dots = p.add_run("." * dots_len + " ")
        r_page = p.add_run(page_str)
        r_page.bold = True
        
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
        ("    1.2.1. Quy trình quản lý cơ sở vật chất tòa, phòng và giường thủ công", "3", False),
        ("    1.2.2. Quy trình tiếp nhận hồ sơ và xét duyệt chỗ ở KTX thủ công", "4", False),
        ("    1.2.3. Quy trình tiếp nhận phòng, lưu trú và quản lý an ninh thủ công", "4", False),
        ("    1.2.4. Quy trình ghi chỉ số và tính toán hóa đơn điện nước bổ đầu người thủ công", "5", False),
        ("    1.2.5. Quy trình báo hỏng, sửa chữa và trả phòng (Check-out) thủ công", "5", False),
        ("    1.2.6. Các khó khăn, tồn tại của phương pháp thủ công khi chưa có phần mềm", "6", False),
        ("  1.3. Một số ứng dụng liên quan đến đề tài", "6", False),
        ("  1.4. Các yêu cầu của hệ thống mới", "8", False),
        ("    1.4.1. Yêu cầu chức năng", "8", False),
        ("      1. Giao diện Quản trị (Ban Quản lý KTX)", "8", False),
        ("      2. Giao diện Sinh viên nội trú", "9", False),
        ("      3. Giao diện Nhân viên (Kỹ thuật / Bảo vệ / Quản lý tòa)", "10", False),
        ("    1.4.2. Yêu cầu phi chức năng", "10", False),
        ("CHƯƠNG 2. PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ", "11", True),
        ("  2.1. Phân tích yêu cầu và xác định các tác nhân", "11", False),
        ("  2.2. Sprint 1: Quản lý đăng nhập, phân quyền & Quản lý tòa, phòng, giường", "12", False),
        ("CHƯƠNG 3. XÂY DỰNG HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ", "17", True),
        ("  3.1. Môi trường phát triển và Lựa chọn giao diện", "17", False),
        ("  3.2. Quản lý dự án trên Trello", "20", False),
        ("  3.3. Xây dựng chức năng và Kiểm thử Sprint 1", "21", False),
        ("TÀI LIỆU THAM KHẢO", "25", True)
    ]
    
    for item, page_str, is_bold in toc_items:
        p = doc.add_paragraph()
        p.paragraph_format.line_spacing = 1.2
        p.paragraph_format.space_after = Pt(3)
        r_item = p.add_run(item + " ")
        r_item.bold = is_bold
        dots_len = max(5, 78 - len(item))
        r_dots = p.add_run("." * dots_len + " ")
        r_page = p.add_run(page_str)
        r_page.bold = is_bold
        
    doc.add_page_break()

    # ==============================================================
    # 7. CHƯƠNG 1: MÔ TẢ BÀI TOÁN QUẢN LÝ KÝ TÚC XÁ SINH VIÊN (HOÀN THIỆN ĐẦY ĐỦ 100%)
    # ==============================================================
    add_p("2", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_heading_1("CHƯƠNG 1. MÔ TẢ BÀI TOÁN QUẢN LÝ KÝ TÚC XÁ SINH VIÊN")
    
    add_p("Quản lý ký túc xá sinh viên là một trong những mắt xích trọng yếu trong công tác bảo đảm điều kiện sinh hoạt, học tập và rèn luyện cho sinh viên tại các cơ sở giáo dục đại học. Tuy nhiên, tại nhiều trường đại học hiện nay, quy trình quản lý ký túc xá vẫn chủ yếu được thực hiện bằng phương pháp thủ công, dựa vào hệ thống sổ sách giấy tờ truyền thống kết hợp các bảng tính rời rạc, dẫn đến nhiều bất cập, quá tải và rủi ro sai sót. Chương 1 sẽ tập trung giới thiệu tổng quan về bài toán quản lý ký túc xá sinh viên, đi sâu mô tả chi tiết các quy trình nghiệp vụ thực tế khi chưa có sự hỗ trợ của phần mềm, từ đó chỉ ra những hạn chế và khó khăn mà phương pháp thủ công mang lại. Đồng thời, chương này cũng tiến hành khảo sát các mô hình ứng dụng liên quan hiện có, phân tích các yêu cầu chức năng theo từng đối tượng sử dụng và xác định hệ thống yêu cầu phi chức năng nhằm định hình rõ ràng bài toán cần giải quyết cho hệ thống mới.", first_line_indent=0.5)
    
    add_callout(
        "Đầu mỗi chương nên có 1 lời dẫn như trên (áp dụng cho tất cả các chương khác), trong chương này 2 mục đầu (1.1 và 1.2) mô tả các thông tin KHÔNG NÊN đề cập đến hệ thống, phần mềm mà chỉ tập trung mô tả quy trình thực hiện khi CHƯA có phần mềm.",
        title="HƯỚNG DẪN ĐỒ ÁN:"
    )
    
    # 1.1. MÔ TẢ TỔNG QUAN BÀI TOÁN
    add_heading_2("1.1. Mô tả tổng quan bài toán")
    add_p("Hàng năm, mỗi dịp khai giảng năm học mới và tiếp nhận các khóa sinh viên trúng tuyển, các trường đại học luôn phải đối mặt với áp lực khổng lồ trong công tác quản lý đời sống sinh viên, đặc biệt là nhu cầu đăng ký nội trú tại ký túc xá. Ký túc xá không đơn thuần chỉ là nơi cung cấp chỗ ngủ nghỉ cho sinh viên xa nhà, mà còn là một môi trường văn hóa học đường thu nhỏ, nơi rèn luyện nếp sống kỷ luật, tinh thần tự lập và bảo đảm an ninh trật tự cho hàng nghìn cá nhân. Tuy nhiên, nguồn lực cơ sở vật chất phòng ở ký túc xá luôn có hạn, trong khi số lượng sinh viên có nguyện vọng nội trú lại rất lớn, tạo nên một bài toán quản trị vô cùng phức tạp đối với nhà trường.", first_line_indent=0.5)
    
    add_p("Trong suốt chu kỳ một năm học, Ban Quản lý Ký túc xá phải điều hành một khối lượng công việc đồ sộ và đa dạng, bao gồm rất nhiều khâu nghiệp vụ đan xen:", first_line_indent=0.5)
    add_p("- Công tác tiếp nhận và xét duyệt chỗ ở đầu năm: Thu nhận hàng nghìn bộ hồ sơ xin lưu trú từ tân sinh viên và sinh viên các khóa cũ; kiểm tra, thẩm định hồ sơ minh chứng chính sách ưu tiên (con thương binh - liệt sĩ, hộ nghèo, cận nghèo, sinh viên mồ côi, vùng sâu vùng xa); chấm điểm ưu tiên và xét tuyển từ cao xuống thấp; phân bổ chỗ ở vào các tòa nhà theo đúng nguyên tắc phân chia giới tính Nam/Nữ và tiêu chuẩn sức chứa từng phòng;", first_line_indent=0.5)
    add_p("- Công tác tiếp nhận sinh viên và bàn giao cơ sở vật chất: Lập biên bản bàn giao phòng ở, kiểm kê hiện trạng từng món đồ đạc trang bị sẵn (giường tầng, tủ đồ cá nhân, bóng đèn, quạt trần, đồng hồ điện nước); thu nộp tiền bảo đảm tài sản (tiền cọc thế chân); cấp thẻ nội trú và đăng ký gửi phương tiện giao thông (xe máy, xe đạp);", first_line_indent=0.5)
    add_p("- Công tác vận hành thường nhật và quản lý an ninh: Quản lý di biến động quân số; theo dõi các trường hợp sinh viên tạm vắng (về quê, thực tập, đi viện); tổ chức kiểm tra phòng và điểm danh đêm sau giờ giới nghiêm (23h00); phát hiện, lập biên bản và xử lý các hành vi vi phạm nội quy KTX (sử dụng bếp điện sinh nhiệt, đánh bạc, gây mất trật tự, đưa người lạ vào phòng qua đêm);", first_line_indent=0.5)
    add_p("- Công tác quản lý điện nước và dịch vụ: Định kỳ hàng tháng phải cử cán bộ đi từng phòng ghi chép chỉ số công tơ điện và đồng hồ nước sạch; tính toán lũy tiến theo biểu giá sinh hoạt; thực hiện bài toán chia đều (bổ đầu người) chi phí điện nước cho từng cá nhân sinh sống trong phòng; thông báo thu tiền, theo dõi công nợ và thu nộp tiền mặt;", first_line_indent=0.5)
    add_p("- Công tác bảo trì và giải quyết sự cố: Tiếp nhận hàng trăm lượt phản ánh hỏng hóc cơ sở vật chất mỗi tháng (cháy bóng đèn, rò rỉ đường ống nước, hỏng quạt, hỏng ổ khóa phòng); điều động thợ sửa chữa và theo dõi nghiệm thu;", first_line_indent=0.5)
    add_p("- Công tác trả phòng và quyết toán cuối kỳ: Khi sinh viên kết thúc khóa học hoặc xin thôi ở, cán bộ phải kiểm tra lại hiện trạng phòng ở, xác định hao hụt tài sản do lỗi chủ quan để cấn trừ tiền bồi thường vào khoản cọc ban đầu; chốt chỉ số điện nước lẻ ngày và làm thủ tục hoàn trả tiền cọc thừa;", first_line_indent=0.5)
    add_p("- Công tác phối hợp quản lý nhà nước: Xuất trích và tổng hợp danh sách tạm trú của toàn bộ sinh viên nội trú gửi cơ quan Công an phường theo định kỳ và đột xuất để phục vụ công tác an ninh trật tự địa bàn.", first_line_indent=0.5)
    
    add_p("Hiện nay, tại phần lớn các trường đại học quy mô vừa và nhỏ, quy trình quản trị nói trên vẫn được thực hiện theo phương thức truyền thống, chủ yếu dựa trên sổ sách giấy tờ, đơn từ in sẵn và các bảng tính Excel rời rạc lưu trên máy tính cá nhân của từng cán bộ. Phương thức này gây ra áp lực quá tải rất lớn cho cán bộ phụ trách, tiêu tốn nhiều thời gian và nhân lực, đồng thời tiềm ẩn vô số nguy cơ sai sót, nhầm lẫn dữ liệu, mất mát hồ sơ và thiếu sự minh bạch trong công tác thu chi tài chính. Những hạn chế này đặt ra yêu cầu cấp thiết về một giải pháp phần mềm hiện đại, ứng dụng công nghệ thông tin để tự động hóa toàn diện quy trình vận hành ký túc xá, nâng cao chất lượng phục vụ sinh viên và hỗ trợ đắc lực cho công tác quản trị của nhà trường.", first_line_indent=0.5)
    
    # 1.2. TÌM HIỂU BÀI TOÁN QUẢN LÝ KÝ TÚC XÁ KHI CHƯA CÓ PHẦN MỀM
    add_heading_2("1.2. Tìm hiểu bài toán quản lý ký túc xá khi chưa có phần mềm")
    add_p("Để làm rõ cơ sở thực tiễn cho việc xây dựng giải pháp tin học hóa, phần này sẽ đi sâu phân tích chi tiết quy trình thực tế của từng phân hệ nghiệp vụ khi chưa có phần mềm hỗ trợ, mô tả cách thức lưu trữ, xử lý thông tin bằng các công cụ thô sơ và chỉ ra những điểm nghẽn, khó khăn điển hình.", first_line_indent=0.5)
    
    # 1.2.1. Quy trình quản lý cơ sở vật chất tòa, phòng và giường thủ công
    add_heading_3("1.2.1. Quy trình quản lý cơ sở vật chất tòa, phòng và giường thủ công")
    add_p("Cơ sở vật chất là tài sản cố định quan trọng của ký túc xá. Trong điều kiện chưa có phần mềm tập trung, Ban Quản lý theo dõi hiện trạng tòa nhà, phòng ở và giường lưu trú thông qua sổ đăng ký phòng kết hợp các tệp bảng tính Excel phân tán. Các bước thực hiện cụ thể như sau:", first_line_indent=0.5)
    add_p("1) Lưu trữ thông tin phòng và giường: Bộ phận quản lý hành chính KTX lập một bảng tính Excel danh mục cơ sở vật chất. Dữ liệu bao gồm các thuộc tính: Tòa nhà (Mã tòa, tên tòa, số tầng, quy định đối tượng nam/nữ), Số hiệu phòng (phòng 101, 102, 201...), Tầng, Loại phòng (phòng 4 chỗ, 6 chỗ, 8 chỗ, có máy lạnh hay quạt trần) và Danh sách mã giường (Giường 01 tầng dưới, Giường 02 tầng trên...). Cán bộ phải gõ tay từng dòng thông tin phòng và ghi chú tên sinh viên đang nằm trên từng chiếc giường đó.", first_line_indent=0.5)
    add_p("Bảng 1.1 dưới đây minh họa phương thức ghi chép và theo dõi danh mục phòng và giường thủ công trên bảng tính Excel:", first_line_indent=0.5)
    
    # Table 1.1
    t1_1 = doc.add_table(rows=6, cols=6)
    t1_1_data = [
        ["STT", "Tòa nhà", "Số phòng", "Tầng", "Loại phòng", "Tình trạng giường (Ghi chép thủ công trên Excel)"],
        ["1", "Tòa A1 (Nam)", "Phòng 101", "Tầng 1", "4 người", "G1: Nguyễn Văn An, G2: Lê Văn Nam, G3: Trống, G4: Trống"],
        ["2", "Tòa A1 (Nam)", "Phòng 102", "Tầng 1", "4 người", "G1: Đỗ Hải Nam, G2: Hỏng quạt trần, G3: Trần Hưng, G4: Trống"],
        ["3", "Tòa A1 (Nam)", "Phòng 201", "Tầng 2", "6 người", "Đủ 6 người (SV Nguyễn Văn Bình làm Trưởng phòng)"],
        ["4", "Tòa B2 (Nữ)", "Phòng 301", "Tầng 3", "4 người", "G1: Lê Na, G2: Ngọc Linh, G3: Nguyễn Mai, G4: Trống"],
        ["5", "Tòa B2 (Nữ)", "Phòng 302", "Tầng 3", "6 người", "Khóa phòng do đang sửa chữa đường ống thoát nước sàn"]
    ]
    for r_idx, row in enumerate(t1_1_data):
        for c_idx, val in enumerate(row):
            t1_1.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t1_1, header_bg="2B6CB0", col_widths=[Inches(0.6), Inches(1.3), Inches(1.0), Inches(0.8), Inches(1.1), Inches(2.5)])
    add_p("Bảng 1.1. Minh họa sổ theo dõi danh mục phòng và giường thủ công bằng Excel", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)
    
    add_p("2) Kiểm tra và cập nhật thông tin: Mỗi khi có sự thay đổi (sinh viên mới nhận giường, sinh viên chuyển phòng, hoặc giường bị hư hỏng), cán bộ quản lý phải mở file Excel ra tìm dòng phòng tương ứng để sửa lại nội dung bằng tay. Khi lãnh đạo trường yêu cầu báo cáo nhanh số lượng giường trống theo từng tòa nhà để tiếp nhận đợt sinh viên mới, cán bộ phải ngồi đếm thủ công từng ô trên bảng tính, tốn nhiều giờ đồng hồ và rất dễ xảy ra sai sót bỏ sót giường trống hoặc báo nhầm giường đã có người.", first_line_indent=0.5)

    # 1.2.2. Quy trình tiếp nhận hồ sơ và xét duyệt chỗ ở KTX thủ công
    add_heading_3("1.2.2. Quy trình tiếp nhận hồ sơ và xét duyệt chỗ ở KTX thủ công")
    add_p("Quy trình tuyển chọn và xét duyệt sinh viên vào ở ký túc xá khi chưa có phần mềm trải qua các bước thủ công sau:", first_line_indent=0.5)
    add_p("1) Thu nhận hồ sơ giấy tờ: Vào đầu năm học, Ban Quản lý in hàng nghìn bản mẫu 'Đơn đăng ký nội trú ký túc xá'. Sinh viên có nguyện vọng phải xếp hàng tại văn phòng BQL để mua đơn, tự điền thông tin cá nhân (họ tên, ngày sinh, mã số sinh viên, lớp, quê quán) và đính kèm hồ sơ minh chứng (bản sao công chứng CCCD, sổ hộ nghèo, giấy xác nhận con thương binh - bệnh binh, bản sao giấy khen rèn luyện). Cán bộ tiếp nhận kiểm tra đối chiếu hồ sơ gốc, viết giấy biên nhận và xếp các bộ hồ sơ thành từng tập dày cộp theo ngày nộp.", first_line_indent=0.5)
    add_p("2) Thẩm định và chấm điểm ưu tiên thủ công: Cán bộ quản lý phải ngồi lật từng bộ hồ sơ giấy, đối chiếu các giấy tờ minh chứng với bảng tiêu chuẩn ưu tiên của Nhà trường, dùng máy tính bỏ túi để cộng điểm cơ bản và điểm ưu tiên cho từng sinh viên, sau đó ghi số điểm tổng vào góc tờ đơn.", first_line_indent=0.5)
    add_p("Bảng 1.2 dưới đây minh họa sổ ghi chép tiếp nhận hồ sơ xét duyệt nội trú thủ công:", first_line_indent=0.5)
    
    # Table 1.2
    t1_2 = doc.add_table(rows=5, cols=6)
    t1_2_data = [
        ["Mã đơn", "Mã SV", "Họ và tên", "Đối tượng ưu tiên minh chứng", "Điểm XT", "Kết quả xét duyệt thủ công"],
        ["ĐK-001", "21574802", "Nguyễn Thị Lê Na", "Hộ nghèo xã đặc biệt khó khăn (Có bản sao)", "9.5 đ", "Trúng tuyển — Xếp Tòa B2, P.301, G1"],
        ["ĐK-002", "21574805", "Nguyễn Thị Ngọc Linh", "Con thương binh 3/4 (Có sổ chứng nhận)", "9.0 đ", "Trúng tuyển — Xếp Tòa B2, P.301, G2"],
        ["ĐK-003", "22574810", "Trần Văn Hoàng", "Sinh viên diện đại trà, khu vực 3", "6.5 đ", "Trúng tuyển — Xếp Tòa A1, P.102, G3"],
        ["ĐK-004", "23574899", "Lê Đình Bảo", "Không có minh chứng đối tượng chính sách", "5.0 đ", "Danh sách chờ (Hết chỉ tiêu giường Nam)"]
    ]
    for r_idx, row in enumerate(t1_2_data):
        for c_idx, val in enumerate(row):
            t1_2.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t1_2, header_bg="2B6CB0", col_widths=[Inches(0.9), Inches(1.1), Inches(1.5), Inches(2.0), Inches(0.8), Inches(1.8)])
    add_p("Bảng 1.2. Minh họa sổ theo dõi tiếp nhận hồ sơ xét duyệt nội trú thủ công", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)
    
    add_p("3) Phê duyệt và xếp giường thủ công: Cán bộ sắp xếp lại danh sách từ điểm cao xuống thấp, phân loại theo giới tính, sau đó lần lượt gán tên sinh viên vào từng mã giường còn trống trên file Excel hoặc sổ phòng. Danh sách trúng tuyển sau đó được in ra giấy A4 và đem dán lên bảng tin trước cổng ký túc xá để sinh viên tự tìm xem kết quả.", first_line_indent=0.5)

    # 1.2.3. Quy trình tiếp nhận phòng, lưu trú và quản lý an ninh thủ công
    add_heading_3("1.2.3. Quy trình tiếp nhận phòng, lưu trú và quản lý an ninh thủ công")
    add_p("Sau khi trúng tuyển, quy trình nhập trú và quản lý sinh hoạt hàng ngày diễn ra như sau:", first_line_indent=0.5)
    add_p("1) Thủ tục nhận phòng (Check-in) và bàn giao tài sản: Sinh viên cầm theo CCCD đến nhận phòng. Cán bộ quản lý tòa lập 'Biên bản bàn giao cơ sở vật chất phòng ở' gồm 02 liên giấy cacbon. Cán bộ dẫn sinh viên vào phòng, cùng kiểm đếm từng tài sản: số lượng giường sắt, chìa khóa tủ đồ, gương soi, vòi sen, công tơ điện và đồng hồ nước ở thời điểm bàn giao. Hai bên ký tên xác nhận vào biên bản; cán bộ lưu liên 1 vào cặp hồ sơ phòng, sinh viên giữ liên 2.", first_line_indent=0.5)
    add_p("2) Thu nộp tiền cọc thế chân và đăng ký xe: Sinh viên phải nộp một khoản tiền cọc bảo vệ tài sản (500.000 đ – 1.000.000 đ) bằng tiền mặt. Kế toán viết phiếu thu giấy giao cho sinh viên giữ. Sinh viên đăng ký biển số xe máy để cán bộ viết thẻ giữ xe bằng bìa giấy ép plastic.", first_line_indent=0.5)
    add_p("3) Quản lý lưu trú, khai báo tạm vắng và điểm danh đêm: Sinh viên có việc về quê hoặc thực tập qua đêm phải trực tiếp viết 'Giấy xin phép tạm vắng' nộp cho ban quản lý tòa trước 17h00. Vào đúng 23h00 hàng đêm (giờ giới nghiêm), tổ bảo vệ và cán bộ trực mang sổ danh sách sinh viên đi gõ cửa từng phòng, đếm từng người và đối chiếu với danh sách. Những sinh viên vắng mặt không phép sẽ bị đánh dấu vào sổ trực đêm để hôm sau gọi lên lập biên bản xử lý kỷ luật.", first_line_indent=0.5)

    # 1.2.4. Quy trình ghi chỉ số và tính toán hóa đơn điện nước bổ đầu người thủ công
    add_heading_3("1.2.4. Quy trình ghi chỉ số và tính toán hóa đơn điện nước bổ đầu người thủ công")
    add_p("Đây là quy trình phức tạp, tốn kém thời gian nhất và thường xuyên phát sinh mâu thuẫn trong quản lý KTX thủ công:", first_line_indent=0.5)
    add_p("1) Ghi chép chỉ số tiêu thụ thực tế: Từ ngày 25 đến 28 hàng tháng, nhân viên kỹ thuật cầm sổ tay và bút đi từng dãy hành lang, ngửa cổ nhìn công tơ điện trên cao hoặc mở nắp hố đồng hồ nước để chép chỉ số cũ và mới vào sổ tay.", first_line_indent=0.5)
    add_p("2) Nhập liệu và tính toán phân bổ trên Excel: Nhân viên hành chính thu sổ tay, nhập lại số liệu vào máy tính. Hệ thống tính lượng điện năng tiêu thụ, áp biểu giá điện sinh hoạt bậc thang của EVN và đơn giá nước sạch. Sau đó, cán bộ phải thực hiện bài toán 'Bổ đầu người': Lấy tổng tiền điện nước của cả phòng chia đều cho số sinh viên thực tế đang lưu trú trong phòng đó trong tháng (có trừ lùi số ngày đối với những sinh viên mới đến hoặc chuyển phòng giữa kỳ).", first_line_indent=0.5)
    add_p("Bảng 1.3 dưới đây minh họa sổ tính toán điện nước và chia tiền bình quân theo phòng thủ công bằng Excel:", first_line_indent=0.5)
    
    # Table 1.3
    t1_3 = doc.add_table(rows=5, cols=7)
    t1_3_data = [
        ["Phòng", "Chỉ số Điện (Cũ - Mới)", "Điện TT", "Chỉ số Nước (Cũ - Mới)", "Nước TT", "Tổng tiền phòng (VNĐ)", "Chia bổ đầu người (VNĐ/SV)"],
        ["P.101", "1250 - 1380", "130 kWh", "45 - 53", "8 m³", "365.000 đ", "91.250 đ (Chia đều cho 4 người)"],
        ["P.102", "0980 - 1150", "170 kWh", "60 - 71", "11 m³", "482.000 đ", "160.667 đ (Chia cho 3 người ở)"],
        ["P.201", "2100 - 2380", "280 kWh", "110 - 128", "18 m³", "795.000 đ", "132.500 đ (Chia đều cho 6 người)"],
        ["P.301", "0850 - 0970", "120 kWh", "32 - 39", "7 m³", "334.000 đ", "111.333 đ (Chia cho 3 người ở)"]
    ]
    for r_idx, row in enumerate(t1_3_data):
        for c_idx, val in enumerate(row):
            t1_3.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t1_3, header_bg="2B6CB0", col_widths=[Inches(0.8), Inches(1.4), Inches(0.9), Inches(1.4), Inches(0.8), Inches(1.3), Inches(1.8)])
    add_p("Bảng 1.3. Minh họa sổ tính toán điện nước và chia tiền bình quân theo phòng thủ công", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)
    
    add_p("3) Thông báo thu tiền và gạch nợ: Cán bộ in các mẩu giấy báo tiền dán trước cửa từng phòng. Trưởng phòng có trách nhiệm đi thu tiền mặt lẻ của từng thành viên trong phòng, sau đó mang cả xấp tiền lên văn phòng BQL nộp. Thủ quỹ đếm tiền, viết phiếu thu giấy và gạch sổ bằng tay. Quá trình này dễ xảy ra nhầm lẫn tiền lẻ, rủi ro mất tiền mặt và mất rất nhiều thời gian chờ đợi.", first_line_indent=0.5)

    # 1.2.5. Quy trình báo hỏng, sửa chữa và trả phòng (Check-out) thủ công
    add_heading_3("1.2.5. Quy trình báo hỏng, sửa chữa và trả phòng (Check-out) thủ công")
    add_p("1) Tiếp nhận báo hỏng và điều phối thợ sửa chữa: Khi thiết bị trong phòng gặp sự cố (cháy bóng điện, hỏng van nước, hỏng quạt), đại diện phòng phải đi bộ lên bàn trực BQL để ghi vào cuốn 'Sổ tiếp nhận báo hỏng cơ sở vật chất'. Cán bộ trực gom các yêu cầu trong ngày và gọi thợ kỹ thuật đến kiểm tra. Do ghi sổ giấy, nhiều sự cố bị trôi, quên hoặc không có thiết bị thay thế dẫn đến việc xử lý kéo dài nhiều ngày, ảnh hưởng lớn đến sinh hoạt của sinh viên.", first_line_indent=0.5)
    add_p("2) Quy trình trả phòng (Check-out) và hoàn trả tiền cọc: Khi sinh viên ra trường hoặc thôi ở, sinh viên nộp đơn xin trả phòng. Cán bộ quản lý tòa cùng sinh viên xuống phòng kiểm tra thực tế, đối chiếu với Biên bản bàn giao tài sản ban đầu xem có mất mát hay làm vỡ đồ đạc gì không. Nếu hư hỏng do lỗi chủ quan, cán bộ tính tiền đền bù để cấn trừ vào tiền cọc thế chân ban đầu. Tiếp đó, kế toán chốt lại số tiền điện nước lẻ ngày của phòng, tính toán số tiền còn thừa và làm thủ tục chi tiền mặt trả lại cho sinh viên.", first_line_indent=0.5)

    # 1.2.6. Các khó khăn, tồn tại của phương pháp thủ công khi chưa có phần mềm
    add_heading_3("1.2.6. Các khó khăn, tồn tại của phương pháp thủ công khi chưa có phần mềm")
    add_p("Từ việc khảo sát và phân tích thực tế các quy trình nghiệp vụ thủ công nêu trên, nhóm tác giả rút ra các khó khăn, bất cập cốt lõi sau:", first_line_indent=0.5)
    add_p("1. Lãng phí thời gian và nguồn nhân lực: Cán bộ quản lý phải dành hơn 70% thời gian cho các công tác giấy tờ, nhập liệu lặp đi lặp lại, kiểm tra đối chiếu danh sách và tính toán số học thủ công thay vì tập trung nâng cao chất lượng dịch vụ và đời sống cho sinh viên. Sinh viên cũng mất nhiều thời gian xếp hàng mua đơn, nộp hồ sơ, đóng tiền mặt và hỏi thăm kết quả;", first_line_indent=0.5)
    add_p("2. Nguy cơ sai sót dữ liệu và rủi ro thất lạc hồ sơ: Hồ sơ giấy tờ lưu trữ qua nhiều năm dễ bị ẩm mốc, hư hỏng, rách nát hoặc mối mọt. Các file Excel phân tán trên máy tính cá nhân dễ bị ghi đè, xóa nhầm, không có lịch sử chỉnh sửa và nguy cơ mất toàn bộ dữ liệu do virus hoặc hỏng ổ cứng;", first_line_indent=0.5)
    add_p("3. Dễ xảy ra sai sót trong xếp phòng và tranh chấp tiền điện nước: Việc gán phòng bằng tay dễ dẫn đến các lỗi nghiêm trọng như xếp trùng một chiếc giường cho hai sinh viên, xếp nhầm giới tính Nam vào tòa Nữ. Phép tính chia tiền điện nước bổ đầu người làm bằng tay dễ nhầm số lẻ, gây nghi ngờ, mất đoàn kết nội bộ sinh viên và khiếu nại kéo dài đối với ban quản lý;", first_line_indent=0.5)
    add_p("4. Thiếu tính minh bạch và cập nhật thời gian thực: Ban Giám hiệu nhà trường không thể nắm bắt ngay tỷ lệ lấp đầy phòng, tình hình thu chi hay các tồn đọng về an ninh trật tự. Sinh viên không thể tự tra cứu số giường trống, tiến độ xử lý báo hỏng hay công nợ cá nhân một cách chủ động;", first_line_indent=0.5)
    add_p("5. Bất cập trong quản lý an ninh và báo cáo cơ quan chức năng: Điểm danh đêm bằng sổ giấy tốn nhiều giờ và dễ xảy ra tình trạng điểm danh hộ. Khi Công an phường yêu cầu kiểm tra đột xuất hoặc báo cáo danh sách tạm trú, cán bộ phải mất vài ngày để lọc dữ liệu từ các tập hồ sơ giấy, không đáp ứng kịp thời yêu cầu quản lý an ninh trật tự của địa phương.", first_line_indent=0.5)

    # 1.3. MỘT SỐ ỨNG DỤNG LIÊN QUAN ĐẾN ĐỀ TÀI
    add_heading_2("1.3. Một số ứng dụng liên quan đến đề tài")
    add_p("Để có cái nhìn toàn diện và học hỏi kinh nghiệm thực tiễn, nhóm tác giả đã tiến hành khảo sát, tìm hiểu các giải pháp phần mềm quản lý ký túc xá và cổng thông tin sinh viên hiện đang được triển khai tại các đơn vị giáo dục tiêu biểu:", first_line_indent=0.5)
    
    add_p("1. Cổng thông tin đào tạo và Ký túc xá Đại học Vinh (Elearning / Portal VinhUni - Elearning.vinhuni.edu.vn):", bold=True)
    add_p("Là nền tảng quản lý đào tạo trực tuyến của Trường Đại học Vinh, hỗ trợ việc tổ chức lớp học, thi trực tuyến và tra cứu thông tin sinh viên. Về phân hệ KTX, hệ thống cho phép sinh viên đăng ký nguyện vọng nội trú cơ bản trên cổng thông tin cá nhân. Ưu điểm nổi bật là dữ liệu được liên thông với hồ sơ sinh viên toàn trường, tài khoản đăng nhập đồng nhất. Tuy nhiên, hệ thống chưa có sơ đồ ma trận phòng trực quan theo thời gian thực, chưa có cơ chế tính toán bổ đầu người điện nước tự động và chưa hỗ trợ kênh báo hỏng chuyên dụng.", first_line_indent=0.5)
    
    add_p("2. Hệ thống Quản lý Ký túc xá Đại học Quốc gia TP.HCM (KTX ĐHQG - vnuhcm-dorm.edu.vn):", bold=True)
    add_p("Là một trong những hệ thống quản lý KTX quy mô lớn nhất cả nước, phục vụ hơn 40.000 sinh viên nội trú. Hệ thống đã tin học hóa toàn diện: nộp hồ sơ xét tuyển online, chấm điểm ưu tiên tự động, ký hợp đồng điện tử, tích hợp ứng dụng di động cho sinh viên theo dõi điện nước và thanh toán qua cổng ngân hàng. Đây là mô hình tiêu chuẩn rất đáng học hỏi. Tuy nhiên, hệ thống này được thiết kế cho quy mô đại đô thị đại học, cấu trúc rất đồ sộ, chi phí bản quyền và duy trì máy chủ rất cao, khó áp dụng nguyên mẫu cho các trường có quy mô vừa và nhỏ.", first_line_indent=0.5)
    
    add_p("3. Giải pháp Phần mềm Ký túc xá thông minh VNPT (VNPT Smart Dormitory):", bold=True)
    add_p("Là gói phần mềm thương mại do Tập đoàn VNPT phát triển, cung cấp các tính năng quản lý danh mục phòng ở, kết nối công tơ điện tử thông minh và xuất báo cáo lưu trú. Ưu điểm là giao diện hiện đại, tính ổn định cao. Nhược điểm là giải pháp đóng gói thương mại có chi phí bản quyền định kỳ hàng năm cao, khó tùy biến sâu theo những quy định chấm điểm ưu tiên và phân bổ hóa đơn điện nước đặc thù của từng trường đại học.", first_line_indent=0.5)
    
    ref_img = "d:/kehoacktx/extracted_images/ktx_reference_ui.png"
    if not os.path.exists(ref_img):
        ref_img = "d:/kehoacktx/extracted_images/p9_0_Image118.png"
    add_fig(ref_img, "Hình 1.1. Giao diện hệ thống quản lý ký túc xá tham khảo", width=Inches(5.8))
    
    add_p("Bảng 1.4 dưới đây tổng hợp so sánh ưu điểm, nhược điểm của các hệ thống tham khảo và định hướng xây dựng cho đề tài:", first_line_indent=0.5)
    
    # Table 1.4
    t1_4 = doc.add_table(rows=5, cols=4)
    t1_4_data = [
        ["Hệ thống khảo sát", "Ưu điểm nổi bật", "Hạn chế, tồn tại", "Định hướng rút ra cho đề tài"],
        ["Cổng Portal Đại học Vinh", "Liên thông cơ sở dữ liệu sinh viên toàn trường, đăng nhập một lần (SSO)", "Chưa có sơ đồ phòng trực quan, chưa hỗ trợ chia điện nước bổ đầu người tự động", "Tận dụng định dạng mã sinh viên, thiết kế module chuyên sâu về nghiệp vụ KTX"],
        ["KTX Đại học Quốc gia TP.HCM", "Quy trình online khép kín, ứng dụng di động tiện lợi, thanh toán ngân hàng trực tuyến", "Kiến trúc quá cồng kềnh, chi phí bản quyền rất lớn, khó triển khai cho trường quy mô vừa", "Học hỏi quy trình nghiệp vụ xét duyệt ưu tiên, xếp giường và thanh toán VietQR động"],
        ["VNPT Smart Dormitory", "Giao diện đẹp, chuyên nghiệp, hỗ trợ quản lý cơ sở vật chất đồng bộ", "Chi phí định kỳ cao, là phần mềm đóng gói nên khó tùy biến quy định chấm điểm", "Xây dựng kiến trúc module linh hoạt, tối ưu chi phí và bám sát quy chế nội bộ"],
        ["Hệ thống đề tài (Nhóm 07)", "Thiết kế may đo chuẩn nghiệp vụ thực tế, sơ đồ ma trận phòng, chia điện nước tự động, VietQR 5s", "Giai đoạn đầu tập trung thử nghiệm và hoàn thiện theo từng Sprint của mô hình Scrum", "Mục tiêu xây dựng hệ thống gọn nhẹ, an toàn, giao diện thân thiện và dễ sử dụng"]
    ]
    for r_idx, row in enumerate(t1_4_data):
        for c_idx, val in enumerate(row):
            t1_4.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t1_4, header_bg="2B6CB0", col_widths=[Inches(1.4), Inches(2.0), Inches(2.0), Inches(2.1)])
    add_p("Bảng 1.4. So sánh, đánh giá các hệ thống quản lý ký túc xá liên quan", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # 1.4. CÁC YÊU CẦU CỦA HỆ THỐNG MỚI
    add_heading_2("1.4. Các yêu cầu của hệ thống mới")
    add_p("Dựa trên kết quả khảo sát nghiệp vụ thực tế và phân tích những hạn chế của phương pháp thủ công, hệ thống mới được xác định hệ thống yêu cầu chức năng và phi chức năng cụ thể như sau:", first_line_indent=0.5)
    
    # 1.4.1. Yêu cầu chức năng
    add_heading_3("1.4.1. Yêu cầu chức năng")
    add_p("Các yêu cầu chức năng của hệ thống được phân rã chi tiết theo từng giao diện người dùng tương ứng với các nhóm tác nhân chính tham gia vận hành:")
    
    # 1. GIAO DIỆN QUẢN TRỊ (BAN QUẢN LÝ KTX)
    add_p("1. GIAO DIỆN QUẢN TRỊ (DÀNH CHO BAN QUẢN LÝ KÝ TÚC XÁ / QUẢN TRỊ VIÊN)", bold=True, size=12, space_before=6, space_after=4)
    t1_5 = doc.add_table(rows=15, cols=3)
    t1_5_data = [
        ["STT", "Nội dung yêu cầu", "Mô tả chi tiết chức năng"],
        ["1.1", "Đăng nhập và phân quyền hệ thống", "Cho phép Quản trị viên đăng nhập an toàn, phân quyền truy cập đa vai trò (Admin, Sinh viên, Kỹ thuật, Bảo vệ), quản lý danh sách tài khoản và kích hoạt/khóa tài khoản."],
        ["1.2", "Quản lý danh mục Tòa nhà & Tầng", "Thêm mới, sửa đổi, xóa thông tin tòa nhà (mã tòa, tên tòa, số tầng, quy định giới tính Nam/Nữ, mô tả cơ sở vật chất)."],
        ["1.3", "Quản lý Phòng ở và Loại phòng", "Cấu hình danh mục phòng theo từng tòa và tầng; thiết lập loại phòng (4 chỗ, 6 chỗ, 8 chỗ; tiêu chuẩn hoặc điều hòa); định mức đơn giá lưu trú theo học kỳ."],
        ["1.4", "Quản lý Giường và Sơ đồ Matrix trực quan", "Tự động sinh danh mục mã giường theo sức chứa của phòng; hiển thị sơ đồ mặt bằng trực quan đổi màu theo trạng thái (Xanh: Còn trống, Đỏ: Đã kín, Vàng: Bảo trì, Xám: Đang khóa)."],
        ["1.5", "Quản lý Đợt tuyển sinh KTX", "Khởi tạo đợt nhận hồ sơ mới, thiết lập thời gian bắt đầu - kết thúc, cấu hình chỉ tiêu số chỗ ở theo từng tòa nhà và loại phòng."],
        ["1.6", "Xét duyệt hồ sơ & Chấm điểm tự động", "Xem danh sách hồ sơ đăng ký online của sinh viên; tự động tính điểm theo chính sách ưu tiên (hộ nghèo, thương binh, vùng cao); phê duyệt hoặc từ chối hồ sơ."],
        ["1.7", "Xếp giường thông minh (Auto-allocation)", "Công cụ tự động phân bổ giường cho sinh viên trúng tuyển theo nguyên tắc đúng giới tính, ưu tiên cùng ngành/khóa; hỗ trợ kéo-thả thủ công khi cần điều chỉnh."],
        ["1.8", "Quản lý Hợp đồng lưu trú điện tử", "Tự động sinh hợp đồng điện tử theo học kỳ kèm cam kết thực hiện nội quy; lưu trữ và theo dõi trạng thái ký kết của sinh viên."],
        ["1.9", "Quản lý Tiền cọc thế chân & Đăng ký xe", "Ghi nhận thu tiền cọc bảo vệ tài sản (500.000 đ – 1.000.000 đ); quản lý danh mục phương tiện xe máy/xe đạp của sinh viên nội trú."],
        ["1.10", "Quản lý Chỉ số Điện - Nước & Bổ đầu người", "Nhập chỉ số công tơ điện nước hàng tháng theo phòng; tự động tính lũy tiến theo giá EVN và TỰ ĐỘNG CHIA ĐỀU cho số lượng sinh viên thực tế đang ở trong phòng."],
        ["1.11", "Quản lý Thu nợ & VietQR gạch nợ tự động", "Phát hành hóa đơn điện nước và tiền phòng; tích hợp mã VietQR động gạch nợ tự động sau 5 giây qua Webhook ngân hàng; dashboard theo dõi công nợ."],
        ["1.12", "Quản lý An ninh, Tạm trú, Tạm vắng", "Theo dõi biến động quân số; phê duyệt đơn tạm vắng; xuất file báo cáo danh sách tạm trú của sinh viên nội trú theo mẫu quy định của cơ quan Công an."],
        ["1.13", "Quản lý Báo hỏng & Điều phối sửa chữa", "Tiếp nhận ticket báo hỏng từ sinh viên; phân công nhân viên kỹ thuật đi sửa chữa; giám sát tiến độ và đánh giá nghiệm thu."],
        ["1.14", "Dashboard Thống kê & Báo cáo", "Biểu đồ trực quan tỷ lệ lấp đầy phòng theo từng tòa nhà; thống kê doanh thu tiền phòng, tiền điện nước theo tháng/năm; báo cáo danh sách nợ."]
    ]
    for r_idx, row in enumerate(t1_5_data):
        for c_idx, val in enumerate(row):
            t1_5.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t1_5, header_bg="2B6CB0", col_widths=[Inches(0.8), Inches(2.2), Inches(4.5)])
    add_p("Bảng 1.5. Bảng đặc tả yêu cầu chức năng Giao diện Quản trị (Ban Quản lý KTX)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)
    
    # 2. GIAO DIỆN SINH VIÊN
    add_p("2. GIAO DIỆN SINH VIÊN NỘI TRÚ (CỔNG THÔNG TIN SINH VIÊN)", bold=True, size=12, space_before=6, space_after=4)
    t1_6 = doc.add_table(rows=11, cols=3)
    t1_6_data = [
        ["STT", "Nội dung yêu cầu", "Mô tả chi tiết chức năng"],
        ["2.1", "Đăng nhập tài khoản sinh viên", "Sinh viên đăng nhập vào hệ thống bằng tài khoản do nhà trường cấp hoặc mã số sinh viên, hỗ trợ đổi mật khẩu và cập nhật thông tin cá nhân."],
        ["2.2", "Tra cứu phòng trống & Nộp hồ sơ online", "Xem sơ đồ trực quan các tòa nhà, loại phòng và số giường còn trống; điền biểu mẫu đăng ký nội trú và tải tệp ảnh CCCD, giấy tờ ưu tiên minh chứng."],
        ["2.3", "Theo dõi kết quả & Nhận giường", "Tra cứu tiến độ thẩm định hồ sơ theo thời gian thực; nhận thông báo trúng tuyển kèm thông tin chi tiết: Tòa nhà, Số phòng, Mã giường được phân bổ."],
        ["2.4", "Ký hợp đồng & Xác nhận biên bản bàn giao", "Ký xác nhận hợp đồng nội trú điện tử; xác nhận 'Biên bản bàn giao cơ sở vật chất phòng' trực tuyến khi nhận phòng."],
        ["2.5", "Xem thông tin bạn cùng phòng", "Xem danh sách các thành viên đang cùng lưu trú trong phòng và thông tin liên hệ Trưởng phòng để phân công lịch trực nhật."],
        ["2.6", "Tra cứu Điện nước & Chi tiết chia bổ đầu người", "Xem chỉ số đồng hồ điện nước cũ - mới của phòng, ảnh chụp công tơ và bảng tính chi tiết số tiền điện nước cá nhân phải đóng."],
        ["2.7", "Thanh toán VietQR động tức thì", "Quét mã VietQR chuẩn NAPAS247 hiển thị trực tiếp trên màn hình có gắn sẵn số tiền lẻ và nội dung chuyển khoản để thanh toán gạch nợ trong 5 giây."],
        ["2.8", "Khai báo tạm vắng trực tuyến", "Gửi đơn xin phép vắng mặt (về quê, thực tập) ghi rõ ngày đi, ngày về và lý do để ban quản lý nắm quân số an toàn PCCC ban đêm."],
        ["2.9", "Gửi phiếu báo hỏng thiết bị", "Tạo yêu cầu sửa chữa thiết bị hư hỏng kèm ảnh chụp hiện trường; theo dõi tiến độ xử lý của thợ và chấm sao đánh giá chất lượng sau sửa chữa."],
        ["2.10", "Nộp đơn Chuyển phòng & Check-out", "Nộp đơn xin chuyển phòng lưu trú hoặc đăng ký trả phòng (check-out) khi kết thúc năm học để làm thủ tục hoàn trả tiền cọc."]
    ]
    for r_idx, row in enumerate(t1_6_data):
        for c_idx, val in enumerate(row):
            t1_6.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t1_6, header_bg="2B6CB0", col_widths=[Inches(0.8), Inches(2.2), Inches(4.5)])
    add_p("Bảng 1.6. Bảng đặc tả yêu cầu chức năng Giao diện Sinh viên nội trú", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)
    
    # 3. GIAO DIỆN NHÂN VIÊN
    add_p("3. GIAO DIỆN NHÂN VIÊN (KỸ THUẬT / BẢO VỆ / QUẢN LÝ TÒA)", bold=True, size=12, space_before=6, space_after=4)
    t1_7 = doc.add_table(rows=7, cols=3)
    t1_7_data = [
        ["STT", "Nội dung yêu cầu", "Mô tả chi tiết chức năng"],
        ["3.1", "Đăng nhập tài khoản nhân viên", "Nhân viên kỹ thuật và cán bộ bảo vệ đăng nhập vào giao diện được phân quyền nhiệm vụ theo ca trực."],
        ["3.2", "Ghi chỉ số Điện - Nước trên di động", "Giao diện nhập nhanh chỉ số công tơ điện và đồng hồ nước từng phòng trên điện thoại; hỗ trợ chụp ảnh đồng hồ để đối soát chống nhập sai."],
        ["3.3", "Tiếp nhận & Cập nhật sửa chữa báo hỏng", "Nhận danh sách ticket báo hỏng cơ sở vật chất từ sinh viên; cập nhật trạng thái: Đã tiếp nhận -> Đang sửa chữa -> Đã hoàn thành kèm ghi chú."],
        ["3.4", "Điểm danh đêm sau giờ giới nghiêm", "Bảo vệ sử dụng máy tính bảng hoặc điện thoại thông minh để điểm danh sinh viên từng phòng sau 23h00; đối chiếu danh sách sinh viên tạm vắng hợp lệ."],
        ["3.5", "Lập biên bản vi phạm nội quy KTX", "Lập biên bản điện tử ghi nhận các trường hợp sinh viên vi phạm (nấu ăn trái phép, đưa người ngoài vào, gây gổ) gửi về Ban Quản lý xử lý kỷ luật."],
        ["3.6", "Kiểm tra bàn giao tài sản khi Check-out", "Nhân viên quản lý tòa kiểm tra hiện trạng thiết bị phòng khi sinh viên trả phòng; xác nhận mức độ hao mòn để BQL cấn trừ tiền cọc."]
    ]
    for r_idx, row in enumerate(t1_7_data):
        for c_idx, val in enumerate(row):
            t1_7.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    style_table(t1_7, header_bg="2B6CB0", col_widths=[Inches(0.8), Inches(2.2), Inches(4.5)])
    add_p("Bảng 1.7. Bảng đặc tả yêu cầu chức năng Giao diện Nhân viên (Kỹ thuật / Quản lý tòa)", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, italic=True, size=11, space_before=4, space_after=10)

    # 1.4.2. Yêu cầu phi chức năng
    add_heading_3("1.4.2. Yêu cầu phi chức năng")
    add_p("Bên cạnh các yêu cầu nghiệp vụ chức năng, hệ thống mới bắt buộc phải đáp ứng các tiêu chuẩn kỹ thuật phi chức năng khắt khe nhằm đảm bảo an toàn, ổn định và hiệu năng cao trong môi trường giáo dục:")
    
    add_p("1. Tính bảo mật (Security):", bold=True)
    add_p("- Cơ chế xác thực an toàn: Mật khẩu người dùng được băm mã hóa một chiều an toàn bằng thuật toán BCrypt kết hợp chuỗi muối (Salt) ngẫu nhiên, tuyệt đối không lưu trữ mật khẩu ở dạng văn bản rõ (plain-text);", first_line_indent=0.5)
    add_p("- Quản lý phiên làm việc bảo mật: Ứng dụng Cookie Authentication / JWT Token có thiết lập các cờ bảo vệ bắt buộc (HttpOnly, Secure, SameSite=Strict) nhằm ngăn ngừa tấn công Cross-Site Scripting (XSS) và CSRF;", first_line_indent=0.5)
    add_p("- Chống tấn công dò quét mật khẩu (Brute-Force): Hệ thống tự động ghi nhận số lần đăng nhập thất bại. Nếu nhập sai mật khẩu quá 8 lần liên tiếp, tài khoản sẽ tự động bị khóa tạm thời trong 15 phút;", first_line_indent=0.5)
    add_p("- Phân quyền truy cập đa tầng (Role-Based Access Control - RBAC): Kiểm soát phân quyền nghiêm ngặt theo vai trò Quản trị viên, Sinh viên và Nhân viên, ngăn chặn triệt để hành vi truy cập trái phép qua URL.", first_line_indent=0.5)
    
    add_p("2. Tính toàn vẹn và nhất quán dữ liệu (Data Integrity):", bold=True)
    add_p("- Cơ sở dữ liệu quan hệ chuẩn hóa 3NF: Thiết lập đầy đủ các khóa chính (PK), khóa ngoại (FK) và chỉ mục tìm kiếm (Indexes) để bảo đảm tính toàn vẹn tham chiếu;", first_line_indent=0.5)
    add_p("- Ràng buộc nghiệp vụ chặt chẽ: Áp dụng các quy tắc kiểm tra logic mức CSDL và mã nguồn (Check Constraints, Unique Indexes) nhằm ngăn chặn hoàn toàn nguy cơ xếp trùng một giường cho 2 sinh viên, hoặc xếp nhầm sinh viên nam vào khu phòng nữ;", first_line_indent=0.5)
    add_p("- Giao dịch an toàn (Database Transactions): Mọi thao tác tài chính (thanh toán điện nước, cấn trừ cọc) và gán giường đều được bọc trong các Transaction với mức cô lập phù hợp để đảm bảo tính trọn vẹn (ACID) ngay cả khi xảy ra sự cố gián đoạn mạng.", first_line_indent=0.5)
    
    add_p("3. Hiệu năng hệ thống (Performance):", bold=True)
    add_p("- Tốc độ phản hồi trang: Thời gian tải và hiển thị danh sách phòng, sơ đồ ma trận trực quan dưới 1.5 giây trong điều kiện hoạt động bình thường;", first_line_indent=0.5)
    add_p("- Khả năng chịu tải cao: Hệ thống được thiết kế tối ưu hóa truy vấn (sử dụng phân trang, truy vấn không theo dõi AsNoTracking cho thao tác đọc) và bộ nhớ đệm (Caching) dữ liệu sơ đồ phòng để đáp ứng tốt tải cao điểm trong các đợt sinh viên đổ xô đăng ký nội trú hoặc ngày chốt hóa đơn điện nước đầu tháng.", first_line_indent=0.5)
    
    add_p("4. Tính khả dụng và tương thích giao diện (Usability & Responsive):", bold=True)
    add_p("- Giao diện thân thiện và trực quan: Thiết kế theo phong cách hiện đại, bố cục khoa học, sử dụng quy chuẩn màu sắc trực quan (Xanh lá: Còn trống, Đỏ: Đã kín, Vàng: Đang bảo trì, Xám: Khóa) giúp người dùng dễ dàng thao tác mà không cần đào tạo phức tạp;", first_line_indent=0.5)
    add_p("- Tương thích đa thiết bị (Responsive Design): Giao diện tự động co giãn và thích ứng mượt mà trên mọi loại màn hình, từ máy tính để bàn (Desktop), máy tính xách tay (Laptop), máy tính bảng (Tablet) cho đến điện thoại thông minh (Smart phone), đặc biệt tối ưu cho bảo vệ điểm danh đêm và nhân viên ghi điện nước trên thiết bị cầm tay.", first_line_indent=0.5)
    
    add_p("5. Khả năng mở rộng và tích hợp (Scalability & Integrability):", bold=True)
    add_p("- Kiến trúc phần mềm module hóa: Dễ dàng mở rộng hoặc bổ sung các module chức năng mới trong tương lai như kết nối thiết bị cảm biến IoT công tơ điện nước thông minh, tích hợp camera AI nhận diện khuôn mặt tại cổng KTX;", first_line_indent=0.5)
    add_p("- Tích hợp thanh toán số: Kết nối cổng thanh toán ngân hàng chuẩn VietQR (SePay / PayOS) với cơ chế Webhook tự động gạch nợ tức thì;", first_line_indent=0.5)
    add_p("- Xuất dữ liệu báo cáo chuẩn: Hỗ trợ trích xuất dữ liệu danh sách tạm trú của sinh viên ra các định dạng chuẩn (Excel, PDF) phục vụ công tác báo cáo cho Ban Giám hiệu và cơ quan Công an phường.", first_line_indent=0.5)
    
    doc.add_page_break()

    # ==============================================================
    # 8. TÓM TẮT ĐỊNH HƯỚNG CHƯƠNG 2 VÀ CHƯƠNG 3
    # ==============================================================
    add_p("11", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_heading_1("CHƯƠNG 2. PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ")
    add_p("Chương 2 trình bày toàn bộ quá trình phân tích và thiết kế kiến trúc hệ thống quản lý ký túc xá sinh viên theo phương pháp luận Scrum linh hoạt. Nội dung chương tập trung làm rõ việc phân rã bài toán thành các phân hệ và Sprint chức năng; xác định chi tiết các tác nhân tham gia vào hệ thống; xây dựng mô hình cơ sở dữ liệu quan hệ chuẩn hóa; đặc tả các quy trình nghiệp vụ và thiết kế biểu đồ ca sử dụng (Use Case), biểu đồ tuần tự (Sequence Diagram) cùng thiết kế giao diện ma trận phòng trực quan. Trọng tâm của chương là hoàn thiện chi tiết phân tích và thiết kế cho Sprint 1: Quản lý đăng nhập, phân quyền và Quản lý tòa nhà, phòng ở, giường.", first_line_indent=0.5)
    
    add_callout(
        "Chương 2 phân tích kỹ lưỡng các Use Case, thiết kế cơ sở dữ liệu và các biểu đồ nghiệp vụ. Trong giai đoạn 1, tập trung hoàn thiện đầy đủ Sprint 1, đồng thời thiết lập khung cấu trúc định hướng cho Sprint 2.",
        title="HƯỚNG DẪN ĐỒ ÁN:"
    )
    
    add_heading_2("2.1. Phân tích yêu cầu và xác định các tác nhân")
    add_heading_3("2.1.1. Phân tích yêu cầu hệ thống và Bảng phân chia Sprint")
    add_p("Theo mô hình Agile/Scrum, toàn bộ phạm vi công việc của hệ thống Quản lý Ký túc xá được chia nhỏ thành 5 Sprint kế tiếp nhau. Mỗi Sprint là một chu kỳ phát triển độc lập tạo ra một phần sản phẩm có thể chuyển giao và kiểm thử được. Bảng 2.1 mô tả lộ trình phân chia 5 Sprint của dự án:")
    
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
    
    add_fig("d:/kehoacktx/extracted_images/ktx_usecase_sp1.png", "Hình 2.1. Biểu đồ ca sử dụng hệ thống quản lý KTX — Sprint 1", width=Inches(5.8))
    
    add_heading_2("2.2. Sprint 1: Quản lý đăng nhập, phân quyền & Quản lý tòa, phòng, giường")
    add_p("Sprint 1 đóng vai trò xây dựng kiến trúc nền móng cho hệ thống, tập trung vào việc thiết kế cơ sở dữ liệu quan hệ gồm các bảng tbl_Users, tbl_Buildings, tbl_Rooms, tbl_Beds; xây dựng cơ chế xác thực phân quyền RBAC và sơ đồ ma trận trực quan.", first_line_indent=0.5)
    
    doc.add_page_break()

    # ==============================================================
    # 9. TÀI LIỆU THAM KHẢO
    # ==============================================================
    add_p("25", align=WD_ALIGN_PARAGRAPH.RIGHT, size=11, space_after=10)
    add_heading_1("TÀI LIỆU THAM KHẢO")
    
    refs = [
        "[1] Bộ Giáo dục và Đào tạo, Quy chế công tác học sinh, sinh viên nội trú trong các cơ sở giáo dục đại học, Thông tư số 27/2011/TT-BGDĐT.",
        "[2] TS. Cao Thanh Sơn, Bài giảng học phần Công nghệ phần mềm, Viện Kỹ thuật và Công nghệ — Trường Đại học Vinh, 2024.",
        "[3] Ian Sommerville, Software Engineering (10th Edition), Pearson Education, 2015.",
        "[4] Ken Schwaber, Jeff Sutherland, The Scrum Guide: The Definitive Guide to Scrum: The Rules of the Game, Scrum.org, 2020.",
        "[5] Microsoft Corporation, ASP.NET Core MVC Documentation & Security Guidelines, Microsoft Learn, 2024.",
        "[6] Andrew Lock, ASP.NET Core in Action (3rd Edition), Manning Publications, 2023.",
        "[7] Cổng thông tin đào tạo Trường Đại học Vinh: https://elearning.vinhuni.edu.vn",
        "[8] Trung tâm Quản lý Ký túc xá Đại học Quốc gia TP.HCM: https://vnuhcm-dorm.edu.vn"
    ]
    for r in refs:
        p = doc.add_paragraph()
        p.paragraph_format.line_spacing = 1.3
        p.paragraph_format.space_after = Pt(4)
        run = p.add_run(r)
        run.font.name = 'Times New Roman'
        run.font.size = Pt(12)
        
    output_path = "d:/kehoacktx/BAO_CAO_DO_AN_CNPM_NHOM_07.docx"
    doc.save(output_path)
    print(f"Successfully generated full Word document at: {output_path}")

if __name__ == "__main__":
    build_word_document()
