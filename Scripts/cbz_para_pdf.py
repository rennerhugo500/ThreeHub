#!/usr/bin/env python3

import os
import re
import sys
import tempfile
 
try:
    import img2pdf
except ImportError:
    print("[ERRO] img2pdf nao instalado (pip install img2pdf)")
    sys.exit(1)
 
DIRETOS = {".jpg", ".jpeg", ".png"}
CONVERTER = {".webp", ".bmp", ".gif", ".tif", ".tiff"}
 
 
def chave_natural(caminho):
    partes = re.split(r"(\d+)", caminho.lower())
    return [int(p) if p.isdigit() else p for p in partes]
 
 
def tem_alfa(img):
    return img.mode in ("RGBA", "LA", "PA") or (
        img.mode == "P" and "transparency" in img.info
    )
 
 
def preparar(caminho, tmp, indice):
    ext = os.path.splitext(caminho)[1].lower()
    if ext in DIRETOS:
        if ext != ".png":
            return caminho
        try:
            from PIL import Image
        except ImportError:
            return caminho  # sem Pillow, tenta direto
        with Image.open(caminho) as img:
            if not tem_alfa(img):
                return caminho
            fundo = Image.new("RGB", img.size, (255, 255, 255))
            rgba = img.convert("RGBA")
            fundo.paste(rgba, mask=rgba.split()[-1])
            destino = os.path.join(tmp, f"p{indice:05d}.png")
            fundo.save(destino)
            return destino
 
    try:
        from PIL import Image
    except ImportError:
        print(f"[AVISO] Pillow ausente, ignorando {os.path.basename(caminho)} "
              f"(pip install pillow)")
        return None
    with Image.open(caminho) as img:
        if tem_alfa(img):
            rgba = img.convert("RGBA")
            img = Image.new("RGB", rgba.size, (255, 255, 255))
            img.paste(rgba, mask=rgba.split()[-1])
        else:
            img = img.convert("RGB")
        destino = os.path.join(tmp, f"p{indice:05d}.jpg")
        img.save(destino, "JPEG", quality=95)
        return destino
 
 
def main():
    if len(sys.argv) < 3:
        print('Uso: python cbz_para_pdf.py "PASTA_IMAGENS" "SAIDA.pdf"')
        return 1
    pasta, saida = sys.argv[1], sys.argv[2]
 
    achadas = []
    for raiz, _, arquivos in os.walk(pasta):
        for nome in arquivos:
            if os.path.splitext(nome)[1].lower() in DIRETOS | CONVERTER:
                achadas.append(os.path.join(raiz, nome))
    achadas.sort(key=lambda p: chave_natural(os.path.relpath(p, pasta)))
 
    if not achadas:
        print("[ERRO] Nenhuma imagem encontrada no arquivo.")
        return 1
 
    with tempfile.TemporaryDirectory() as tmp:
        paginas = []
        for i, caminho in enumerate(achadas, 1):
            try:
                usar = preparar(caminho, tmp, i)
            except Exception as e:
                print(f"[AVISO] Falha em {os.path.basename(caminho)}: {e}")
                continue
            if usar:
                paginas.append(usar)
 
        if not paginas:
            print("[ERRO] Nenhuma pagina utilizavel.")
            return 1
 
        print(f"Montando PDF com {len(paginas)} pagina(s)...")
        try:
            dados = img2pdf.convert(paginas)
        except Exception as e:
            print(f"[ERRO] img2pdf falhou: {e}")
            return 1
        with open(saida, "wb") as f:
            f.write(dados)
 
    kb = os.path.getsize(saida) // 1024
    print(f"[OK] {saida}  ({kb} KB, {len(paginas)} pagina(s))")
    return 0
 
 
if __name__ == "__main__":
    sys.exit(main())
 
