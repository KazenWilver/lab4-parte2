"""Gera docs/Memorando.pdf a partir de docs/MEMORANDO.md.

Uso: python docs/gerar_pdf.py
Precisa do pacote "markdown" (pip install markdown) e do Google Chrome.
"""

import re
import subprocess
import tempfile
from pathlib import Path

import markdown

DOCS_DIR = Path(__file__).resolve().parent
MARKDOWN_FILE = DOCS_DIR / "MEMORANDO.md"
PDF_FILE = DOCS_DIR / "Memorando.pdf"
CHROME = Path(r"C:\Program Files\Google\Chrome\Application\chrome.exe")

# Estilo próximo do modelo: Arial, títulos grandes e código em Courier New 8.
PAGE_STYLE = """
@page { size: A4; margin: 2.5cm 2.2cm; }
body { font-family: Arial, Helvetica, sans-serif; font-size: 10.5pt; line-height: 1.45; color: #000; }
h1 { font-size: 26pt; font-weight: normal; margin: 0 0 2pt; }
h2 { font-size: 18pt; font-weight: normal; margin: 22pt 0 8pt; page-break-after: avoid; }
h3 { font-size: 11.5pt; font-weight: bold; margin: 14pt 0 6pt; page-break-after: avoid; }
p.subtitle { font-size: 15pt; color: #8a8a8a; margin: 0 0 22pt; }
p.header-fields { margin: 0 0 12pt; }
pre, code { font-family: "Courier New", Courier, monospace; font-size: 8pt; }
pre { background: #f6f6f6; border: 1px solid #e2e2e2; padding: 6pt 8pt; white-space: pre-wrap; page-break-inside: avoid; }
p code, li code, td code { background: #f2f2f2; padding: 0 2px; }
table { border-collapse: collapse; width: 100%; font-size: 9.5pt; margin: 6pt 0 2pt; page-break-inside: avoid; }
th, td { border: 1px solid #bbb; padding: 4pt 6pt; text-align: left; vertical-align: top; }
th { background: #eee; }
figure { margin: 10pt 0 4pt; text-align: center; page-break-inside: avoid; }
figure img { max-width: 100%; border: 1px solid #ccc; }
figure img.phone { height: 7cm; }
figcaption, p.caption { font-size: 9pt; font-style: italic; text-align: center; margin: 4pt 0 10pt; }
hr { display: none; }
"""

PHONE_SCREENSHOTS = ("02-notas-room", "03-ficheiro", "04-tema-escuro", "05-app-sincronizada")


def build_html() -> str:
    body = markdown.markdown(
        MARKDOWN_FILE.read_text(encoding="utf-8"),
        extensions=["tables", "fenced_code"],
    )
    body = body.replace("<p><em>Aplicações", '<p class="subtitle"><em>Aplicações', 1)
    body = body.replace("<p><strong>De:", '<p class="header-fields"><strong>De:', 1)
    body = body.replace("<p><strong>Assunto:", '<p class="header-fields"><strong>Assunto:', 1)
    body = wrap_figures(body)
    body = body.replace("<p><em>Tabela", '<p class="caption"><em>Tabela')
    body = body.replace("<p><em>Figura 6", '<p class="caption"><em>Figura 6')
    return (
        '<!DOCTYPE html><html lang="pt"><head><meta charset="utf-8">'
        f'<base href="{DOCS_DIR.as_uri()}/"><style>{PAGE_STYLE}</style></head>'
        f"<body>{body}</body></html>"
    )


def wrap_figures(html: str) -> str:
    """Junta cada imagem à legenda seguinte num <figure>."""
    for name in PHONE_SCREENSHOTS:
        html = html.replace(f'src="capturas/{name}', f'class="phone" src="capturas/{name}')
    return re.sub(
        r"<p>(<img [^>]*/>)</p>\s*<p>(<em>Figura .*?</em>)</p>",
        r"<figure>\1<figcaption>\2</figcaption></figure>",
        html,
    )


def main() -> None:
    with tempfile.TemporaryDirectory() as temp_dir:
        html_file = Path(temp_dir) / "memorando.html"
        html_file.write_text(build_html(), encoding="utf-8")
        subprocess.run(
            [
                str(CHROME),
                "--headless",
                "--disable-gpu",
                "--no-pdf-header-footer",
                "--allow-file-access-from-files",
                f"--print-to-pdf={PDF_FILE}",
                html_file.as_uri(),
            ],
            check=True,
            capture_output=True,
        )
    print(f"PDF criado: {PDF_FILE}")


if __name__ == "__main__":
    main()
