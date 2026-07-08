from pathlib import Path

from bs4 import BeautifulSoup, NavigableString, Tag
from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm
from reportlab.platypus import (
    ListFlowable,
    ListItem,
    PageBreak,
    Paragraph,
    Preformatted,
    SimpleDocTemplate,
    Spacer,
    Table,
    TableStyle,
)


ROOT = Path(__file__).resolve().parents[1]
HTML_PATH = ROOT / "docs" / "manual.html"
PDF_PATH = ROOT / "Manual-Sistema-Estoque.pdf"


def clean_text(text):
    return " ".join(text.replace("\xa0", " ").split())


def inline_html(node):
    parts = []

    for child in node.children:
        if isinstance(child, NavigableString):
            parts.append(str(child))
        elif isinstance(child, Tag):
            text = inline_html(child)
            if child.name == "strong":
                parts.append(f"<b>{text}</b>")
            elif child.name == "code":
                parts.append(f"<font face='Courier' color='#0f766e'>{text}</font>")
            elif child.name == "br":
                parts.append("<br/>")
            else:
                parts.append(text)

    return clean_text("".join(parts))


def build_styles():
    styles = getSampleStyleSheet()
    styles.add(ParagraphStyle(
        name="CoverBadge",
        parent=styles["Normal"],
        fontName="Helvetica-Bold",
        fontSize=10,
        textColor=colors.HexColor("#0f766e"),
        alignment=TA_LEFT,
        spaceAfter=14,
    ))
    styles.add(ParagraphStyle(
        name="CoverTitle",
        parent=styles["Title"],
        fontName="Helvetica-Bold",
        fontSize=30,
        leading=36,
        textColor=colors.HexColor("#0f172a"),
        alignment=TA_LEFT,
        spaceAfter=14,
    ))
    styles.add(ParagraphStyle(
        name="CoverSubtitle",
        parent=styles["Normal"],
        fontSize=14,
        leading=20,
        textColor=colors.HexColor("#52606d"),
        spaceAfter=22,
    ))
    styles.add(ParagraphStyle(
        name="Heading2Manual",
        parent=styles["Heading2"],
        fontName="Helvetica-Bold",
        fontSize=16,
        leading=20,
        textColor=colors.HexColor("#0f172a"),
        spaceBefore=16,
        spaceAfter=8,
    ))
    styles.add(ParagraphStyle(
        name="Heading3Manual",
        parent=styles["Heading3"],
        fontName="Helvetica-Bold",
        fontSize=12,
        leading=15,
        textColor=colors.HexColor("#0f172a"),
        spaceBefore=12,
        spaceAfter=6,
    ))
    styles.add(ParagraphStyle(
        name="BodyManual",
        parent=styles["BodyText"],
        fontName="Helvetica",
        fontSize=10,
        leading=14,
        textColor=colors.HexColor("#1f2933"),
        spaceAfter=7,
    ))
    styles.add(ParagraphStyle(
        name="NoteManual",
        parent=styles["BodyManual"],
        backColor=colors.HexColor("#f0fbf8"),
        borderColor=colors.HexColor("#1fa38a"),
        borderWidth=0.8,
        borderPadding=8,
        leftIndent=0,
        spaceBefore=6,
        spaceAfter=10,
    ))
    styles.add(ParagraphStyle(
        name="WarningManual",
        parent=styles["BodyManual"],
        backColor=colors.HexColor("#fff7ed"),
        borderColor=colors.HexColor("#c2410c"),
        borderWidth=0.8,
        borderPadding=8,
        leftIndent=0,
        spaceBefore=6,
        spaceAfter=10,
    ))
    styles.add(ParagraphStyle(
        name="TableCell",
        parent=styles["BodyManual"],
        fontSize=8.4,
        leading=11,
        spaceAfter=0,
    ))
    styles.add(ParagraphStyle(
        name="TableHead",
        parent=styles["TableCell"],
        fontName="Helvetica-Bold",
        textColor=colors.HexColor("#0f172a"),
    ))
    styles.add(ParagraphStyle(
        name="CodeBlock",
        parent=styles["Code"],
        fontName="Courier",
        fontSize=8.8,
        leading=11,
        backColor=colors.HexColor("#f3f6f8"),
        borderColor=colors.HexColor("#d8dee9"),
        borderWidth=0.5,
        borderPadding=7,
        spaceBefore=4,
        spaceAfter=10,
    ))
    return styles


def add_cover(story, cover, styles):
    badge = cover.select_one(".badge")
    title = cover.select_one("h1")
    subtitle = cover.select_one(".subtitle")

    story.append(Spacer(1, 6 * cm))
    if badge:
        story.append(Paragraph(inline_html(badge), styles["CoverBadge"]))
    if title:
        story.append(Paragraph(inline_html(title), styles["CoverTitle"]))
    if subtitle:
        story.append(Paragraph(inline_html(subtitle), styles["CoverSubtitle"]))

    for p in cover.find_all("p", recursive=False):
        if "subtitle" not in p.get("class", []):
            story.append(Paragraph(inline_html(p), styles["BodyManual"]))

    story.append(PageBreak())


def add_list(story, element, styles, ordered=False):
    items = []
    for li in element.find_all("li", recursive=False):
        items.append(ListItem(Paragraph(inline_html(li), styles["BodyManual"]), leftIndent=14))

    bullet_type = "1" if ordered else "bullet"
    story.append(ListFlowable(
        items,
        bulletType=bullet_type,
        start="1",
        leftIndent=18,
        bulletFontName="Helvetica",
        bulletFontSize=9,
        spaceAfter=8,
    ))


def add_table(story, element, styles):
    rows = []
    for tr in element.find_all("tr"):
        cells = tr.find_all(["th", "td"], recursive=False)
        if not cells:
            continue
        row = []
        for cell in cells:
            style = styles["TableHead"] if cell.name == "th" else styles["TableCell"]
            row.append(Paragraph(inline_html(cell), style))
        rows.append(row)

    if not rows:
        return

    max_cols = max(len(row) for row in rows)
    for row in rows:
        while len(row) < max_cols:
            row.append("")

    table = Table(rows, repeatRows=1 if element.find("thead") else 0, hAlign="LEFT")
    table.setStyle(TableStyle([
        ("GRID", (0, 0), (-1, -1), 0.35, colors.HexColor("#d8dee9")),
        ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#eef2f6")),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("LEFTPADDING", (0, 0), (-1, -1), 5),
        ("RIGHTPADDING", (0, 0), (-1, -1), 5),
        ("TOPPADDING", (0, 0), (-1, -1), 5),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 5),
    ]))
    story.append(table)
    story.append(Spacer(1, 8))


def add_element(story, element, styles):
    if isinstance(element, NavigableString) or not isinstance(element, Tag):
        return

    if element.name == "section" and "cover" in element.get("class", []):
        add_cover(story, element, styles)
    elif element.name == "h2":
        story.append(Paragraph(inline_html(element), styles["Heading2Manual"]))
    elif element.name == "h3":
        story.append(Paragraph(inline_html(element), styles["Heading3Manual"]))
    elif element.name == "p":
        story.append(Paragraph(inline_html(element), styles["BodyManual"]))
    elif element.name == "ul":
        add_list(story, element, styles, ordered=False)
    elif element.name == "ol":
        add_list(story, element, styles, ordered=True)
    elif element.name == "table":
        add_table(story, element, styles)
    elif element.name == "pre":
        story.append(Preformatted(element.get_text("\n").strip(), styles["CodeBlock"]))
    elif element.name == "div" and "note" in element.get("class", []):
        story.append(Paragraph(inline_html(element), styles["NoteManual"]))
    elif element.name == "div" and "warning" in element.get("class", []):
        story.append(Paragraph(inline_html(element), styles["WarningManual"]))


def footer(canvas, doc):
    canvas.saveState()
    canvas.setFont("Helvetica", 8)
    canvas.setFillColor(colors.HexColor("#52606d"))
    canvas.drawString(doc.leftMargin, 1.0 * cm, "Manual do Sistema de Estoque")
    canvas.drawRightString(A4[0] - doc.rightMargin, 1.0 * cm, f"Página {doc.page}")
    canvas.restoreState()


def main():
    soup = BeautifulSoup(HTML_PATH.read_text(encoding="utf-8"), "html.parser")
    styles = build_styles()
    story = []

    for element in soup.body.children:
        add_element(story, element, styles)

    doc = SimpleDocTemplate(
        str(PDF_PATH),
        pagesize=A4,
        rightMargin=1.6 * cm,
        leftMargin=1.6 * cm,
        topMargin=1.6 * cm,
        bottomMargin=1.6 * cm,
        title="Manual do Sistema de Estoque",
        author="Sistema de Estoque",
    )
    doc.build(story, onFirstPage=footer, onLaterPages=footer)


if __name__ == "__main__":
    main()
