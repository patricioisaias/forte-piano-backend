"""
Generador unificado de PDFs oficiales desde los documentos Markdown de Forte & Piano.
Compila directamente desde los archivos .md para garantizar 100% sincronizacion:
  1. docs/ERS-FortePiano-v3.0.md                     -> docs/pdf/ERS-FortePiano-v3.0.pdf (Portrait)
  2. docs/documentacion-api-fortepiano.md            -> docs/pdf/documentacion-api-fortepiano.pdf (Landscape)
  3. docs/documentacion-pruebas-integracion-api.md   -> docs/pdf/documentacion-pruebas-integracion-api.pdf (Portrait)
"""
import os
import re
from html import escape
from reportlab.lib import colors
from reportlab.lib.pagesizes import letter, landscape
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, HRFlowable, Preformatted
)
from reportlab.pdfgen import canvas

NAVY = colors.HexColor("#0D3B66")
BLUE = colors.HexColor("#0077B6")
LIGHT_BG = colors.HexColor("#EBF4FA")
ZEBRA_BG = colors.HexColor("#F8FAFC")
BORDER = colors.HexColor("#B0C4DE")
TEXT_DARK = colors.HexColor("#1A1A1A")
MUTED = colors.HexColor("#555555")
CODE_BG = colors.HexColor("#F4F6F8")


def make_canvas_class(header_left: str, footer_left: str, is_landscape: bool):
    page_w = landscape(letter)[0] if is_landscape else letter[0]
    page_h = landscape(letter)[1] if is_landscape else letter[1]
    margin_x = 36 if is_landscape else 50

    class DecoratedCanvas(canvas.Canvas):
        def __init__(self, *args, **kwargs):
            super().__init__(*args, **kwargs)
            self._saved_page_states = []

        def showPage(self):
            self._saved_page_states.append(dict(self.__dict__))
            self._startPage()

        def save(self):
            total = len(self._saved_page_states)
            for state in self._saved_page_states:
                self.__dict__.update(state)
                self._draw_decorations(total)
                super().showPage()
            super().save()

        def _draw_decorations(self, total_pages: int):
            self.saveState()
            self.setFont("Helvetica", 8)
            self.setFillColor(MUTED)

            if self._pageNumber > 1:
                y_hdr = page_h - 28
                self.drawString(margin_x, y_hdr, header_left)
                self.drawRightString(page_w - margin_x, y_hdr, "Duoc UC | DSY1104")
                self.setStrokeColor(colors.HexColor("#CCCCCC"))
                self.setLineWidth(0.5)
                self.line(margin_x, y_hdr - 6, page_w - margin_x, y_hdr - 6)

            y_ftr = 24
            self.setStrokeColor(colors.HexColor("#CCCCCC"))
            self.setLineWidth(0.5)
            self.line(margin_x, y_ftr + 10, page_w - margin_x, y_ftr + 10)
            self.drawString(margin_x, y_ftr, footer_left)
            self.drawRightString(page_w - margin_x, y_ftr, f"Página {self._pageNumber} de {total_pages}")
            self.restoreState()

    return DecoratedCanvas


def build_styles(is_landscape: bool):
    base = getSampleStyleSheet()["Normal"]
    return {
        "h1": ParagraphStyle("H1", parent=base, fontName="Helvetica-Bold", fontSize=17 if not is_landscape else 16,
                             leading=21, textColor=NAVY, spaceBefore=6, spaceAfter=6),
        "h2": ParagraphStyle("H2", parent=base, fontName="Helvetica-Bold", fontSize=12.5 if not is_landscape else 11.5,
                             leading=16, textColor=NAVY, spaceBefore=12, spaceAfter=5, keepWithNext=True),
        "h3": ParagraphStyle("H3", parent=base, fontName="Helvetica-Bold", fontSize=10.5 if not is_landscape else 10,
                             leading=14, textColor=BLUE, spaceBefore=9, spaceAfter=4, keepWithNext=True),
        "h4": ParagraphStyle("H4", parent=base, fontName="Helvetica-Bold", fontSize=9.5,
                             leading=13, textColor=TEXT_DARK, spaceBefore=7, spaceAfter=3, keepWithNext=True),
        "body": ParagraphStyle("Body", parent=base, fontName="Helvetica", fontSize=9,
                               leading=12.5, textColor=TEXT_DARK, spaceAfter=4),
        "bullet": ParagraphStyle("Bullet", parent=base, fontName="Helvetica", fontSize=9,
                                 leading=12.5, textColor=TEXT_DARK, leftIndent=14, firstLineIndent=-8, spaceAfter=3),
        "quote": ParagraphStyle("Quote", parent=base, fontName="Helvetica-Oblique", fontSize=8.5,
                                leading=12, textColor=NAVY, leftIndent=10, spaceBefore=4, spaceAfter=6),
        "th": ParagraphStyle("TH", parent=base, fontName="Helvetica-Bold", fontSize=7.2 if is_landscape else 8,
                             leading=9.5, textColor=NAVY),
        "td": ParagraphStyle("TD", parent=base, fontName="Helvetica", fontSize=6.8 if is_landscape else 7.6,
                             leading=9.0 if is_landscape else 10.2, textColor=TEXT_DARK),
        "code": ParagraphStyle("Code", parent=base, fontName="Courier", fontSize=7.0,
                               leading=9.0, textColor=TEXT_DARK),
    }


def md_inline_to_rl(text: str) -> str:
    """Convierte formato inline Markdown (**bold**, *italic*, `code`, <br>) a XML seguro de ReportLab."""
    text = text.replace("<br>", "\n").replace("<br/>", "\n")
    tokens = []

    def stash(html_snippet: str) -> str:
        idx = len(tokens)
        tokens.append(html_snippet)
        return f"@@TOK{idx}@@"

    # Inline code primero para no interpretar * dentro de `code`
    def repl_code(m):
        return stash(f'<font name="Courier" color="#0D3B66">{escape(m.group(1))}</font>')

    text = re.sub(r"`([^`]+)`", repl_code, text)
    text = escape(text)
    text = re.sub(r"\*\*([^*]+)\*\*", r"<b>\1</b>", text)
    text = re.sub(r"\*([^*]+)\*", r"<i>\1</i>", text)
    text = text.replace("\n", "<br/>")

    for idx, snippet in enumerate(tokens):
        text = text.replace(f"@@TOK{idx}@@", snippet)
    return text


def compute_col_widths(num_cols: int, avail_w: float, is_landscape: bool, headers: list[str]):
    if is_landscape and num_cols == 9:
        # Matriz de Endpoints: Metodo, Ruta, Desc, Entrada, Respuestas, Acceso, Auth, Roles, Obs
        ratios = [0.055, 0.145, 0.125, 0.17, 0.13, 0.085, 0.055, 0.085, 0.15]
        return [avail_w * r for r in ratios]
    if num_cols == 2:
        return [avail_w * 0.28, avail_w * 0.72]
    if num_cols == 3:
        return [avail_w * 0.22, avail_w * 0.28, avail_w * 0.50]
    if num_cols == 4:
        if any("Puerto" in h for h in headers):
            return [avail_w * 0.42, avail_w * 0.18, avail_w * 0.12, avail_w * 0.28]
        if any("Revisión" in h for h in headers):
            return [avail_w * 0.13, avail_w * 0.09, avail_w * 0.25, avail_w * 0.53]
        return [avail_w * 0.20, avail_w * 0.22, avail_w * 0.18, avail_w * 0.40]
    if num_cols == 5:
        if any("Microservicio" in h for h in headers) and any("ID Req" in h for h in headers):
            return [avail_w * 0.08, avail_w * 0.20, avail_w * 0.32, avail_w * 0.15, avail_w * 0.25]
        if any("Puerto" in h for h in headers):
            return [avail_w * 0.16, avail_w * 0.08, avail_w * 0.22, avail_w * 0.24, avail_w * 0.30]
        return [avail_w * 0.16, avail_w * 0.22, avail_w * 0.10, avail_w * 0.14, avail_w * 0.38]
    return [avail_w / num_cols] * num_cols


def render_table(lines: list[str], styles: dict, avail_w: float, is_landscape: bool):
    rows = []
    for line in lines:
        stripped = line.strip().strip("|")
        cells = [c.strip() for c in stripped.split("|")]
        rows.append(cells)

    if len(rows) < 2:
        return None

    headers = rows[0]
    # Saltar fila separadora (---)
    data_rows = rows[2:] if re.match(r"^[:\-\s]+$", "".join(rows[1])) else rows[1:]
    num_cols = len(headers)

    table_data = [[Paragraph(md_inline_to_rl(h), styles["th"]) for h in headers]]
    for r in data_rows:
        padded = (r + [""] * num_cols)[:num_cols]
        table_data.append([Paragraph(md_inline_to_rl(c), styles["td"]) for c in padded])

    col_widths = compute_col_widths(num_cols, avail_w, is_landscape, headers)
    tbl = Table(table_data, colWidths=col_widths, repeatRows=1)
    style_cmds = [
        ("BACKGROUND", (0, 0), (-1, 0), LIGHT_BG),
        ("GRID", (0, 0), (-1, -1), 0.4, BORDER),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("TOPPADDING", (0, 0), (-1, -1), 4),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 4),
        ("LEFTPADDING", (0, 0), (-1, -1), 4),
        ("RIGHTPADDING", (0, 0), (-1, -1), 4),
    ]
    for idx in range(1, len(table_data)):
        if idx % 2 == 0:
            style_cmds.append(("BACKGROUND", (0, idx), (-1, idx), ZEBRA_BG))
    tbl.setStyle(TableStyle(style_cmds))
    return tbl


def render_code_block(code_lines: list[str], lang: str, styles: dict, avail_w: float):
    if lang.lower() == "mermaid":
        # En PDF reemplazamos el bloque mermaid por un cuadro estructurado legible
        summary = (
            "Arquitectura Distribuida Forte & Piano:\n"
            "  [Frontend React 18 + TS + Axios (:5173)]\n"
            "          |\n"
            "          v  HTTP REST + Authorization: Bearer <JWT>\n"
            "  [API Gateway — Spring Cloud Gateway WebMVC (:8080) | CORS Centralizado]\n"
            "          |  <--->  [Eureka Server — Service Registry (:8761)]\n"
            "          +-- lb://ms-usuarios  (:8081) --> MySQL fortepiano_usuarios_db\n"
            "          +-- lb://ms-catalogo  (:8082) --> MySQL fortepiano_catalogo_db\n"
            "          +-- lb://ms-ventas    (:8083) --> MySQL fortepiano_ventas_db\n"
            "          |       `-- @LoadBalanced RestClient (Eureka + JWT) --> ms-catalogo\n"
            "          `-- lb://ms-contenido (:8084) --> MySQL fortepiano_contenido_db"
        )
        content = summary
        border_color = NAVY
        bg = LIGHT_BG
    else:
        content = "\n".join(code_lines)
        # Evidencias en marco ASCII reciben borde negro de 1px conforme a pauta
        is_evidence = any(l.strip().startswith("+---") for l in code_lines)
        border_color = colors.black if is_evidence else BORDER
        bg = colors.white if is_evidence else CODE_BG

    pre = Preformatted(content, styles["code"])
    box = Table([[pre]], colWidths=[avail_w])
    box.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, -1), bg),
        ("BOX", (0, 0), (-1, -1), 1.0, border_color),
        ("TOPPADDING", (0, 0), (-1, -1), 6),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
        ("LEFTPADDING", (0, 0), (-1, -1), 8),
        ("RIGHTPADDING", (0, 0), (-1, -1), 8),
    ]))
    return box


def compile_markdown_to_pdf(md_path: str, pdf_path: str, header_left: str, footer_left: str, is_landscape: bool = False):
    with open(md_path, "r", encoding="utf-8") as f:
        lines = f.read().splitlines()

    pagesize = landscape(letter) if is_landscape else letter
    margin_x = 36 if is_landscape else 50
    margin_y = 42 if is_landscape else 48
    avail_w = pagesize[0] - (2 * margin_x)

    doc = SimpleDocTemplate(
        pdf_path,
        pagesize=pagesize,
        leftMargin=margin_x,
        rightMargin=margin_x,
        topMargin=margin_y,
        bottomMargin=margin_y,
    )
    styles = build_styles(is_landscape)
    story = []

    i = 0
    n = len(lines)
    while i < n:
        line = lines[i]
        stripped = line.strip()

        if not stripped:
            i += 1
            continue

        # Bloque de codigo / evidencia / mermaid
        if stripped.startswith("```"):
            lang = stripped[3:].strip()
            i += 1
            code_lines = []
            while i < n and not lines[i].strip().startswith("```"):
                code_lines.append(lines[i])
                i += 1
            i += 1  # cerrar ```
            story.append(render_code_block(code_lines, lang, styles, avail_w))
            story.append(Spacer(1, 6))
            continue

        # Regla horizontal
        if re.match(r"^-{3,}$", stripped):
            story.append(Spacer(1, 4))
            story.append(HRFlowable(width="100%", thickness=0.6, color=BORDER))
            story.append(Spacer(1, 6))
            i += 1
            continue

        # Tabla Markdown
        if stripped.startswith("|") and "|" in stripped[1:]:
            tbl_lines = []
            while i < n and lines[i].strip().startswith("|"):
                tbl_lines.append(lines[i])
                i += 1
            tbl = render_table(tbl_lines, styles, avail_w, is_landscape)
            if tbl:
                story.append(tbl)
                story.append(Spacer(1, 7))
            continue

        # Encabezados
        m_hdr = re.match(r"^(#{1,4})\s+(.*)$", stripped)
        if m_hdr:
            level = len(m_hdr.group(1))
            text = md_inline_to_rl(m_hdr.group(2).strip())
            story.append(Paragraph(text, styles[f"h{level}"]))
            i += 1
            continue

        # Cita / Nota
        if stripped.startswith(">"):
            quote_text = stripped.lstrip(">").strip()
            story.append(Paragraph(md_inline_to_rl(quote_text), styles["quote"]))
            i += 1
            continue

        # Listas con vinetas o numeradas
        m_ul = re.match(r"^[-*]\s+(.*)$", stripped)
        m_ol = re.match(r"^(\d+\.)\s+(.*)$", stripped)
        if m_ul:
            story.append(Paragraph(f"&bull; {md_inline_to_rl(m_ul.group(1))}", styles["bullet"]))
            i += 1
            continue
        if m_ol:
            story.append(Paragraph(f"<b>{m_ol.group(1)}</b> {md_inline_to_rl(m_ol.group(2))}", styles["bullet"]))
            i += 1
            continue

        # Parrafo regular (agrupa lineas consecutivas simples)
        para_parts = [stripped]
        i += 1
        while i < n:
            nxt = lines[i].strip()
            if (not nxt or nxt.startswith("#") or nxt.startswith("|") or nxt.startswith("```")
                    or nxt.startswith(">") or re.match(r"^[-*]\s+", nxt) or re.match(r"^\d+\.\s+", nxt)
                    or re.match(r"^-{3,}$", nxt)):
                break
            para_parts.append(nxt)
            i += 1

        joined = " ".join(para_parts)
        story.append(Paragraph(md_inline_to_rl(joined), styles["body"]))

    canvas_cls = make_canvas_class(header_left, footer_left, is_landscape)
    doc.build(story, canvasmaker=canvas_cls)


def main():
    os.makedirs("docs/pdf", exist_ok=True)
    jobs = [
        (
            "docs/ERS-FortePiano-v3.0.md",
            "docs/pdf/ERS-FortePiano-v3.0.pdf",
            "Forte & Piano — Especificación de Requisitos de Software (ERS v3.0)",
            "DSY1104 — Desarrollo Fullstack II | Arquitectura de Microservicios + Axios",
            False,
        ),
        (
            "docs/documentacion-api-fortepiano.md",
            "docs/pdf/documentacion-api-fortepiano.pdf",
            "Documentación de API — Forte & Piano Microservices (API Gateway + Eureka + 4 MS)",
            "DSY1104 — Desarrollo Fullstack II | Matriz Oficial de Endpoints v2.0",
            True,
        ),
        (
            "docs/documentacion-pruebas-integracion-api.md",
            "docs/pdf/documentacion-pruebas-integracion-api.pdf",
            "Forte & Piano — Documentación de Integración Microservicios + Axios y Pruebas v3.0",
            "DSY1104 — Desarrollo Fullstack II | Evidencias E2E y 66 Pruebas Automatizadas",
            False,
        ),
    ]

    for md_path, pdf_path, hdr, ftr, is_land in jobs:
        compile_markdown_to_pdf(md_path, pdf_path, hdr, ftr, is_land)
        size_kb = os.path.getsize(pdf_path) / 1024.0
        print(f"[OK] {pdf_path} ({size_kb:.1f} KB)")


if __name__ == "__main__":
    main()
