#!/usr/bin/env python3

import os
import sys

try:
    from fpdf import FPDF
except ImportError:
    print("[ERRO] fpdf2 nao instalado (pip install fpdf2)")
    sys.exit(1)

WIN = os.environ.get("WINDIR", r"C:\Windows")
FONTES = {
    "1": [
        os.path.join(WIN, "Fonts", "arial.ttf"),
        "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
    ],
    "2": [
        os.path.join(WIN, "Fonts", "consola.ttf"),
        os.path.join(WIN, "Fonts", "cour.ttf"),
        "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf",
    ],
}


def ler_texto(caminho):
    with open(caminho, "rb") as f:
        dados = f.read()
    for enc in ("utf-8-sig", "cp1252", "latin-1"):
        try:
            return dados.decode(enc)
        except UnicodeDecodeError:
            continue
    return dados.decode("utf-8", errors="replace")


def achar_fonte(opcao):
    for caminho in FONTES.get(opcao, FONTES["1"]):
        if os.path.isfile(caminho):
            return caminho
    return None


def main():
    if len(sys.argv) < 3:
        print('Uso: python txt_para_pdf.py "ENTRADA.txt" "SAIDA.pdf" [TAMANHO] [FONTE]')
        return 1

    entrada, saida = sys.argv[1], sys.argv[2]
    try:
        tamanho = float(sys.argv[3]) if len(sys.argv) > 3 and sys.argv[3] else 11
    except ValueError:
        print("[AVISO] Tamanho de fonte invalido, usando 11.")
        tamanho = 11
    tamanho = min(max(tamanho, 6), 48)
    opcao = sys.argv[4] if len(sys.argv) > 4 and sys.argv[4] else "1"

    fonte = achar_fonte(opcao)
    if not fonte:
        print("[ERRO] Nenhuma fonte TrueType encontrada (Arial/Consolas).")
        return 1

    texto = ler_texto(entrada)
    texto = texto.replace("\r\n", "\n").replace("\r", "\n")
    texto = texto.replace("\t", "    ").replace("\f", "\n").replace("\x00", "")

    pdf = FPDF(format="A4")
    pdf.set_margins(20, 20, 20)
    pdf.set_auto_page_break(True, margin=20)
    pdf.add_font("corpo", "", fonte)
    pdf.set_font("corpo", size=tamanho)
    pdf.add_page()

    altura = tamanho * 0.5  # altura da linha em mm (~1.4x o corpo da fonte)
    for linha in texto.split("\n"):
        if linha.strip() == "":
            pdf.ln(altura)
        else:
            pdf.multi_cell(0, altura, linha, new_x="LMARGIN", new_y="NEXT")

    pdf.output(saida)
    kb = os.path.getsize(saida) // 1024
    print(f"[OK] {saida}  ({kb} KB, {pdf.page} pagina(s))")
    return 0


if __name__ == "__main__":
    sys.exit(main())
