---
name: Paciência Triplo
description: Mesa de carteado de bolso, com feltro verde, borda de couro e linhas impressas em dourado.
colors:
  felt-center: "#2F8A4C"
  felt-edge: "#145A2C"
  felt-reading: "#23743D"
  leather: "#5A3A1E"
  leather-dark: "#3B2512"
  gold: "#FFD34D"
  gold-shadow: "#C79A12"
  printed-line: "#FFD34D9E"
  printed-line-faint: "#FFD34D52"
  stitch: "#FFD34D8C"
  ink: "#1D4A2A"
  title-cream: "#FFF6D8"
  cream-muted: "#FFF6D8B8"
  cream: "#F3E3B3"
  card-paper: "#FFFDF6"
  card-red: "#C4161C"
  card-black: "#111111"
  card-border: "#9A9A9A"
  back-red: "#B8322A"
  back-red-light: "#D9473D"
typography:
  display:
    fontFamily: "Marcellus SC"
    fontSize: "42sp"
    letterSpacing: "0.08em"
  headline:
    fontFamily: "Marcellus SC"
    fontSize: "28sp"
    letterSpacing: "0.08em"
  title:
    fontFamily: "Marcellus SC"
    fontSize: "24sp"
    letterSpacing: "0.08em"
  body:
    fontFamily: "Source Sans 3"
    fontSize: "17sp"
    fontWeight: 400
    lineHeight: "25sp"
  label:
    fontFamily: "Marcellus SC"
    fontSize: "12sp"
    letterSpacing: "0.14em"
  label-stat:
    fontFamily: "Marcellus SC"
    fontSize: "11sp"
    lineHeight: "12sp"
    letterSpacing: "0.08em"
  number:
    fontFamily: "Source Sans 3"
    fontSize: "17sp"
    fontWeight: 600
    fontFeature: "tnum"
  button-primary:
    fontFamily: "Source Sans 3"
    fontSize: "20sp"
    fontWeight: 700
    letterSpacing: "0.01em"
  button-secondary:
    fontFamily: "Source Sans 3"
    fontSize: "17sp"
    fontWeight: 600
  card-index:
    fontFamily: "Source Sans 3"
    fontSize: "0.33 × largura da carta"
    fontWeight: 700
rounded:
  pill: "50%"
  table: "28dp"
  panel: "26dp"
  panel-felt: "18dp"
  card: "9% da largura"
  slip: "4dp"
spacing:
  rail: "14dp"
  rail-panel: "9dp"
  gap: "12dp"
  gap-tabs: "10dp"
  stat-gap: "18dp"
  screen-x: "26dp"
  panel-x: "30dp"
  panel-y: "24dp"
components:
  button-primary:
    backgroundColor: "{colors.gold}"
    textColor: "{colors.ink}"
    typography: "{typography.button-primary}"
    rounded: "{rounded.pill}"
    padding: "0 28dp"
    height: "56dp"
  button-primary-compact:
    backgroundColor: "{colors.gold}"
    textColor: "{colors.ink}"
    rounded: "{rounded.pill}"
    height: "48dp"
  button-secondary:
    backgroundColor: "#0000001A"
    textColor: "{colors.title-cream}"
    typography: "{typography.button-secondary}"
    rounded: "{rounded.pill}"
    padding: "0 22dp"
    height: "48dp"
  button-secondary-selected:
    backgroundColor: "{colors.gold}"
    textColor: "{colors.ink}"
    rounded: "{rounded.pill}"
    height: "48dp"
  bar-action:
    textColor: "{colors.title-cream}"
    rounded: "{rounded.pill}"
    padding: "0 12dp"
    height: "32dp"
  chip-button:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.title-cream}"
    rounded: "{rounded.pill}"
    size: "48dp"
  text-action:
    textColor: "{colors.cream-muted}"
    typography: "{typography.button-secondary}"
    rounded: "{rounded.pill}"
    padding: "0 16dp"
    height: "48dp"
  table-panel:
    backgroundColor: "{colors.felt-reading}"
    textColor: "{colors.title-cream}"
    rounded: "{rounded.panel}"
    padding: "24dp 30dp"
  score-slip:
    backgroundColor: "{colors.cream}"
    textColor: "{colors.ink}"
    rounded: "{rounded.slip}"
    padding: "14dp 18dp"
  card-face:
    backgroundColor: "{colors.card-paper}"
    textColor: "{colors.card-black}"
    typography: "{typography.card-index}"
    rounded: "{rounded.card}"
  empty-slot:
    backgroundColor: "#0000001A"
    textColor: "{colors.printed-line}"
    rounded: "{rounded.card}"
---

# Design System: Paciência Triplo

<!-- impeccable:design-map -->
Name: Paciência Triplo
Colors: primary: gold #FFD34D; secondary: leather #5A3A1E; tertiary: card-red #C4161C; neutral: felt-center #2F8A4C; primary: gold-shadow #C79A12; secondary: leather-dark #3B2512 (+14 more in the sidecar)
Fonts: Marcellus SC (display, headline, title, label, label-stat); Source Sans 3 (body, number, button-primary, button-secondary, card-index)
Type sizes: display 42sp, headline 28sp, title 24sp, body 17sp, label 12sp, label-stat 11sp, number 17sp, button-primary 20sp, button-secondary 17sp, card-index 0.33 × largura da carta
Spacing: rail 14dp, rail-panel 9dp, gap 12dp, gap-tabs 10dp, stat-gap 18dp, screen-x 26dp, panel-x 30dp, panel-y 24dp
Radius: pill 50%, table 28dp, panel 26dp, panel-felt 18dp, card 9% da largura, slip 4dp
North Star: "A Mesa de Carteado"
Rules:
- The Printed Ink Rule. Toda linha estrutural no feltro é dourado com transparência (printed-line ou printed-line-faint).
- The Paper Is Paper Rule. Creme como superfície só onde existiria papel: cartas (card-paper) e o recibo da vitória (cream).
- The One Gold Rule. Cada tela, diálogo ou painel tem no máximo uma pílula dourada cheia (Continuar, Novo Jogo, Jogar, Descartar, Terminar).
- The Eleven Floor Rule. Rótulos em versalete nunca abaixo de 11sp; texto corrido nunca abaixo de 15sp.
- The Tabular Rule. Todo número que muda ou se compara (pontos, jogadas, tempo, ranking, recibo) usa `tnum` (NumberStyle).
- The Pressed Into Felt Rule. O toque afunda o objeto: pílulas encolhem para 95% em 90ms; fichas descem 2dp, encolhem 3% e perdem a sombra.
Elevation:
- Ficha (elevação 4dp, cai para 1dp quando apertada): fichas de cassino.
- Pílula dourada (elevação 6dp, ambient e spot pretos): a ação principal.
- Painel (elevação 18dp): diálogos e painel da vitória.
- Recibo (elevação 4dp): o papel da vitória sobre o painel.
- (+2 more)
Don't:
- Don't usar caracteres unicode de naipe (♥ ♦ ♠ ♣), emoji ou fontes de ícone: o aparelho pode trocá-los por emoji.
- Don't usar creme como superfície de painel, diálogo ou botão; creme é papel (cartas, recibo).
- Don't usar rótulos em versalete abaixo de 11sp nem texto corrido abaixo de 15sp.
- Don't usar diálogos, ripples ou cartões Material de fábrica; diálogos são TableDialog.
- Don't usar sombras duras deslocadas; profundidade é sombra difusa de objeto pousado.
- Don't introduzir cores fora de Colors.kt; a paleta é fixada pelo dono.
Components (13): Buttons, Chips, Navigation, Cartas (signature), Lugares vazios, Placar e movimento, Pílula dourada, Pílula de contorno, Ação da barra, Ficha de cassino, Painel de mesa, Recibo da vitória, Opção de argola
Full: .impeccable/design-full.md (read a section when you need its detail)
