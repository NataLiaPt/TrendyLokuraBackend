#!/usr/bin/env python3
"""
Genera docs/Proyecto_Final_Documentacion.docx a partir del Markdown.

    pip install python-docx
    python docs/generar_documento.py

Convierte encabezados, párrafos, listas y tablas. Los bloques ```mermaid se
omiten (el diagrama se exporta como imagen desde mermaid.live y se pega en el
documento).
"""

import re
import sys
from pathlib import Path

from docx import Document
from docx.shared import Pt

RAIZ = Path(__file__).resolve().parent.parent
ORIGEN = RAIZ / "docs" / "Proyecto_Final_Documentacion.md"
DESTINO = RAIZ / "docs" / "Proyecto_Final_Documentacion.docx"


def celdas(linea):
    return [c.strip() for c in linea.strip().strip("|").split("|")]


def es_separador(linea):
    return bool(re.fullmatch(r"\|[\s:\-|]+\|", linea.strip()))


def agregar_tabla(doc, filas):
    if not filas:
        return
    cabecera = celdas(filas[0])
    tabla = doc.add_table(rows=1, cols=len(cabecera))
    tabla.style = "Light Grid Accent 1"
    for i, texto in enumerate(cabecera):
        tabla.rows[0].cells[i].text = texto
    for fila in filas[1:]:
        valores = celdas(fila)
        celdas_tabla = tabla.add_row().cells
        for i in range(min(len(valores), len(cabecera))):
            celdas_tabla[i].text = valores[i]


def convertir():
    lineas = ORIGEN.read_text(encoding="utf-8").splitlines()
    doc = Document()
    estilo = doc.styles["Normal"]
    estilo.font.name = "Calibri"
    estilo.font.size = Pt(10.5)

    en_codigo = False
    tabla = []

    def volcar_tabla():
        nonlocal tabla
        if tabla:
            agregar_tabla(doc, tabla)
            tabla = []

    for linea in lineas:
        if linea.strip().startswith("```"):
            volcar_tabla()
            en_codigo = not en_codigo
            continue
        if en_codigo:
            continue

        if linea.startswith("|"):
            if not es_separador(linea):
                tabla.append(linea)
            continue
        volcar_tabla()

        if not linea.strip():
            continue
        if linea.startswith("#"):
            nivel = len(linea) - len(linea.lstrip("#"))
            doc.add_heading(linea.strip("# ").strip(), level=min(nivel, 4))
        elif linea.strip().startswith(("- ", "* ")):
            doc.add_paragraph(linea.strip()[2:], style="List Bullet")
        elif re.match(r"^\d+\.\s", linea.strip()):
            doc.add_paragraph(re.sub(r"^\d+\.\s", "", linea.strip()), style="List Number")
        elif linea.strip().startswith(">"):
            parrafo = doc.add_paragraph(linea.strip("> ").strip())
            parrafo.runs[0].italic = True
        else:
            texto = linea.replace("**", "").replace("`", "")
            doc.add_paragraph(texto)

    volcar_tabla()
    doc.save(DESTINO)
    print("Generado:", DESTINO)


if __name__ == "__main__":
    try:
        convertir()
    except ImportError:
        sys.exit("Falta python-docx: pip install python-docx")
