"""Converte docs/documentacao.md em PDF: Markdown -> HTML estilizado -> Chrome headless."""
import pathlib
import subprocess
import markdown

pasta = pathlib.Path(__file__).parent
corpo = markdown.markdown(
    (pasta / "documentacao.md").read_text(encoding="utf-8"),
    extensions=["fenced_code", "tables", "sane_lists"],
)

css = """
@page { size: A4; margin: 18mm 16mm; }
body { font-family: 'Delius', 'DejaVu Sans', sans-serif; color: #000; font-size: 11pt; line-height: 1.5; }
h1 { font-size: 24pt; border-bottom: 5px solid; border-image: linear-gradient(90deg,#d91fb4,#ff4f8b,#22c56b,#1e93f0,#7c4dff) 1; padding-bottom: 6px; }
h2 { font-size: 16pt; color: #5f30e0; margin-top: 26px; page-break-after: avoid; }
h3 { font-size: 13pt; color: #b3138f; page-break-after: avoid; }
code { background: #fde4f8; padding: 1px 4px; border-radius: 4px; font-family: 'DejaVu Sans Mono', monospace; font-size: 9pt; }
pre { background: #f4f0ff; border-left: 5px solid #7c4dff; padding: 10px; border-radius: 6px; white-space: pre-wrap; page-break-inside: avoid; }
pre code { background: none; padding: 0; }
table { border-collapse: collapse; width: 100%; margin: 10px 0; page-break-inside: avoid; font-size: 10pt; }
th { background: #ece4ff; }
th, td { border: 1px solid #9b78ff; padding: 5px 8px; text-align: left; vertical-align: top; }
hr { border: 0; border-top: 2px dashed #ee4fd0; margin: 24px 0; }
"""

html = pasta / "documentacao.html"
html.write_text(
    f"<!doctype html><html lang='pt-BR'><head><meta charset='utf-8'>"
    f"<link href='https://fonts.googleapis.com/css2?family=Delius&display=swap' rel='stylesheet'>"
    f"<style>{css}</style></head><body>{corpo}</body></html>",
    encoding="utf-8",
)

pdf = pasta / "Documentacao_Armazem_Clientes.pdf"
subprocess.run(
    ["google-chrome", "--headless", "--no-sandbox", "--disable-gpu",
     "--virtual-time-budget=8000", "--no-pdf-header-footer",
     f"--print-to-pdf={pdf}", html.as_uri()],
    check=True,
)
print("PDF gerado em:", pdf)
