"""
Converte docs/MEMORANDO.md em docs/MEMORANDO.pdf com o estilo do modelo da cadeira.

Uso (na pasta Lab5):
    python docs/build_pdf.py
Precisa de: pip install markdown, e do Microsoft Edge instalado.
"""
import subprocess
import sys
from pathlib import Path

import markdown

DOCS_DIR = Path(__file__).resolve().parent
MARKDOWN_FILE = DOCS_DIR / "MEMORANDO.md"
HTML_FILE = DOCS_DIR / "MEMORANDO.html"
PDF_FILE = DOCS_DIR / "MEMORANDO.pdf"
EDGE_PATH = Path(r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe")

# Estilo próximo do modelo: Arial, títulos leves, código em Courier New 8.
PAGE_STYLE = """
@page { size: A4; margin: 2.2cm 2.5cm; }
body { font-family: Arial, Helvetica, sans-serif; font-size: 10.5pt; line-height: 1.45; color: #000; }
h1 { font-size: 30pt; font-weight: normal; margin: 0 0 4pt; }
p.subtitle { font-size: 17pt; color: #777; font-style: italic; text-align: left; margin-top: 0; }
h2 { font-size: 19pt; font-weight: normal; margin: 22pt 0 8pt; page-break-after: avoid; }
h3 { font-size: 11.5pt; margin: 14pt 0 6pt; page-break-after: avoid; }
p { text-align: justify; }
ol li { word-break: break-all; }
pre, code { font-family: "Courier New", Courier, monospace; font-size: 8pt; }
pre { background: #f6f6f6; padding: 6pt 8pt; white-space: pre-wrap; page-break-inside: avoid; }
table { border-collapse: collapse; margin: 6pt 0 2pt; width: 100%; page-break-inside: avoid; }
th, td { border: 1px solid #bbb; padding: 3pt 6pt; font-size: 9.5pt; vertical-align: top; }
th { background: #eee; }
td img { display: block; margin: 0 auto; max-height: 9.5cm; }
table.figures td, table.figures th { border: none; text-align: center; }
p:not(.subtitle) > em:only-child { display: block; text-align: center; font-size: 9pt; }
"""


def build_html() -> str:
    body = markdown.markdown(
        MARKDOWN_FILE.read_text(encoding="utf-8"),
        extensions=["tables", "fenced_code"],
    )
    body = body.replace("<p><em>Aplicações Móveis", '<p class="subtitle"><em>Aplicações Móveis', 1)
    # A tabela das capturas de ecrã não deve ter linhas nem cabeçalho visível.
    body = body.replace("<table>\n<thead>\n<tr>\n<th></th>\n<th></th>", '<table class="figures">\n<thead>\n<tr>\n<th></th>\n<th></th>', 1)
    return (
        "<!DOCTYPE html><html lang='pt'><head><meta charset='utf-8'>"
        f"<title>Memorando</title><style>{PAGE_STYLE}</style></head>"
        f"<body>{body}</body></html>"
    )


def print_to_pdf() -> None:
    subprocess.run(
        [
            str(EDGE_PATH),
            "--headless",
            "--disable-gpu",
            "--no-pdf-header-footer",
            f"--print-to-pdf={PDF_FILE}",
            HTML_FILE.as_uri(),
        ],
        check=True,
    )


if __name__ == "__main__":
    HTML_FILE.write_text(build_html(), encoding="utf-8")
    print_to_pdf()
    HTML_FILE.unlink()
    print(f"PDF criado: {PDF_FILE}" if PDF_FILE.exists() else "Falhou", file=sys.stderr)
