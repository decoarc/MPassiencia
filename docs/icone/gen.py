"""Gera as camadas do ícone do app (modelo A+: leque no medalhão) como páginas HTML de 1024x1024 (tela de 108dp).

Uso: py gen.py <pasta>, depois Chrome headless com --default-background-color=00000000 tira o print
de cada layer_*.html; os PNGs são reduzidos para mipmap-*/ic_launcher_{background,foreground,monochrome}.png
(108, 162, 216, 324, 432 px) e o recorte 171..853 de full.png vira docs/play-store/icone-512.png.
"""
import pathlib, sys

out = pathlib.Path(sys.argv[1])

DEFS = """
<radialGradient id="felt" cx="50%" cy="45%" r="70%"><stop offset="0" stop-color="#2F8A4C"/><stop offset="1" stop-color="#145A2C"/></radialGradient>
<radialGradient id="feltDeep" cx="50%" cy="40%" r="60%"><stop offset="0" stop-color="#1F6B39"/><stop offset="1" stop-color="#103F20"/></radialGradient>
<filter id="grain" x="0" y="0" width="100%" height="100%">
 <feTurbulence type="fractalNoise" baseFrequency="0.9" numOctaves="2" seed="7"/>
 <feColorMatrix values="0 0 0 0 0  0 0 0 0 0  0 0 0 0 0  0 0 0 0.10 0"/>
 <feComposite in2="SourceGraphic" operator="in"/>
</filter>
<filter id="shadow" x="-30%" y="-30%" width="160%" height="160%"><feDropShadow dx="0" dy="14" stdDeviation="14" flood-color="#000" flood-opacity="0.38"/></filter>
<linearGradient id="goldGrad" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFE07A"/><stop offset="1" stop-color="#C79A12"/></linearGradient>
<path id="heart" d="M50,90 C20,66 4,48 4,29 C4,14 15,4 28,4 C38,4 46,10 50,19 C54,10 62,4 72,4 C85,4 96,14 96,29 C96,48 80,66 50,90 Z"/>
<path id="spade" d="M50,3 C78,28 96,42 96,60 C96,74 85,82 73,82 C64,82 57,78 53,72 C54,82 58,90 67,97 L33,97 C42,90 46,82 47,72 C43,78 36,82 27,82 C15,82 4,74 4,60 C4,42 22,28 50,3 Z"/>
<rect id="cardShape" x="-125" y="-175" width="250" height="350" rx="26"/>
"""

CY = 530
HEART_T = "translate(596,432) rotate(15) scale(.78)"
SPADE_T = "translate(428,432) rotate(-15) scale(.78)"
HEART_PIP = "translate(-85,-72) scale(1.7)"
SPADE_PIP = "translate(-85,-80) scale(1.7)"

BACKGROUND = """<rect width="1024" height="1024" fill="url(#felt)"/>
<rect width="1024" height="1024" fill="#fff" filter="url(#grain)"/>"""

FOREGROUND = f"""<circle cx="512" cy="{CY}" r="178" fill="url(#feltDeep)"/>
<circle cx="512" cy="{CY}" r="212" fill="none" stroke="#FFD34D" stroke-opacity=".55" stroke-width="4" stroke-dasharray="14 12"/>
<circle cx="512" cy="{CY}" r="178" fill="none" stroke="url(#goldGrad)" stroke-width="16"/>
<circle cx="512" cy="{CY}" r="155" fill="none" stroke="#FFD34D" stroke-opacity=".30" stroke-width="5"/>
<g filter="url(#shadow)">
 <g transform="{HEART_T}"><use href="#cardShape" fill="#FFFDF6" stroke="#B9B2A0" stroke-width="3"/><use href="#heart" transform="{HEART_PIP}" fill="#C4161C"/></g>
 <g transform="{SPADE_T}"><use href="#cardShape" fill="#FFFDF6" stroke="#B9B2A0" stroke-width="3"/><use href="#spade" transform="{SPADE_PIP}" fill="#111"/></g>
</g>"""

# Monochrome (themed icons): only alpha matters. Cards are solid with the suits cut out,
# and a gap separates the front card from the one behind.
MONO = f"""<mask id="m" maskUnits="userSpaceOnUse" x="0" y="0" width="1024" height="1024">
 <circle cx="512" cy="{CY}" r="212" fill="none" stroke="#fff" stroke-width="5" stroke-dasharray="14 12"/>
 <circle cx="512" cy="{CY}" r="178" fill="none" stroke="#fff" stroke-width="18"/>
 <g transform="{HEART_T}"><use href="#cardShape" fill="#fff"/><use href="#heart" transform="{HEART_PIP}" fill="#000"/></g>
 <g transform="{SPADE_T}"><use href="#cardShape" fill="#000" stroke="#000" stroke-width="22"/><use href="#cardShape" fill="#fff"/><use href="#spade" transform="{SPADE_PIP}" fill="#000"/></g>
</mask>
<rect width="1024" height="1024" fill="#fff" mask="url(#m)"/>"""


def page(body: str) -> str:
    return f"""<!DOCTYPE html><html><head><meta charset="utf-8"><style>html,body{{margin:0;background:transparent}}svg{{display:block}}</style></head>
<body><svg xmlns="http://www.w3.org/2000/svg" width="1024" height="1024" viewBox="0 0 1024 1024"><defs>{DEFS}</defs>{body}</svg></body></html>"""


layers = {"background": BACKGROUND, "foreground": FOREGROUND, "monochrome": MONO, "full": BACKGROUND + FOREGROUND}
for name, body in layers.items():
    (out / f"layer_{name}.html").write_text(page(body), encoding="utf-8")
print("ok")
