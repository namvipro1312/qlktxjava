# -*- coding: utf-8 -*-
import docx
from docx.oxml import OxmlElement, parse_xml
from docx.oxml.ns import nsdecls, qn

doc = docx.Document('d:/kehoacktx/BAO_CAO_DO_AN_CNPM_NHOM_07.docx')

def fix_run_fonts(r, font_name='Times New Roman'):
    rPr = r._r.get_or_add_rPr()
    rFonts = rPr.find(qn('w:rFonts'))
    if rFonts is None:
        rFonts = parse_xml(f'<w:rFonts {nsdecls("w")} w:ascii="{font_name}" w:hAnsi="{font_name}" w:cs="{font_name}" w:eastAsia="{font_name}"/>')
        rPr.append(rFonts)
    else:
        rFonts.set(qn('w:ascii'), font_name)
        rFonts.set(qn('w:hAnsi'), font_name)
        rFonts.set(qn('w:cs'), font_name)
        rFonts.set(qn('w:eastAsia'), font_name)

# 1. Styles
for style in doc.styles:
    try:
        rPr = style._element.get_or_add_rPr()
        rFonts = rPr.find(qn('w:rFonts'))
        if rFonts is None:
            rFonts = parse_xml(f'<w:rFonts {nsdecls("w")} w:ascii="Times New Roman" w:hAnsi="Times New Roman" w:cs="Times New Roman" w:eastAsia="Times New Roman"/>')
            rPr.append(rFonts)
        else:
            rFonts.set(qn('w:ascii'), 'Times New Roman')
            rFonts.set(qn('w:hAnsi'), 'Times New Roman')
            rFonts.set(qn('w:cs'), 'Times New Roman')
            rFonts.set(qn('w:eastAsia'), 'Times New Roman')
    except:
        pass

count_runs = 0
# 2. Document paragraphs
for p in doc.paragraphs:
    for r in p.runs:
        count_runs += 1
        fn = 'Consolas' if r.font.name == 'Consolas' else 'Times New Roman'
        fix_run_fonts(r, fn)

# 3. Tables
for t in doc.tables:
    for row in t.rows:
        for cell in row.cells:
            for p in cell.paragraphs:
                for r in p.runs:
                    count_runs += 1
                    fn = 'Consolas' if r.font.name == 'Consolas' else 'Times New Roman'
                    fix_run_fonts(r, fn)

# 4. Also update generate_massive_word_report.py to always output complete rFonts
doc.save('d:/kehoacktx/BAO_CAO_DO_AN_CNPM_NHOM_07.docx')
print(f'Successfully fixed {count_runs} text runs with complete Times New Roman Unicode/CS fonts!')
