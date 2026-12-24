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

## Overview

**Creative North Star: "A Mesa de Carteado"**

A tela é uma mesa de carteado. O feltro verde é o chão de tudo, uma borda de couro acolchoado o emoldura, e cada linha de layout (contornos dos lugares das cartas, o arco do menu, divisórias, contornos de botões) é impressa no feltro em tinta dourada. Os controles são objetos da mesa: fichas de cassino para ações de ícone, uma pílula dourada para a ação principal, pílulas de contorno dourado para as secundárias. O papel creme aparece só onde haveria papel de verdade: nas cartas e no recibo da vitória.

O app é paisagem, denso na mesa (14 posições em cima, 13 colunas embaixo) e calmo fora dela. A mesa manda; a moldura recua. Tipografia de título em versalete Marcellus SC bem espaçado, como a impressão do feltro; texto, números e índices das cartas em Source Sans 3 com algarismos tabulares. O movimento é curto e físico: botões afundam ao toque, os números do placar giram dígito a dígito.

Recusado de forma explícita na direção escolhida: caixas creme arredondadas flutuando sobre degradê, ícones emoji ou de fonte, diálogos Material de fábrica.

**Key Characteristics:**
- Feltro radial (centro a 40% da altura) com trama quase invisível, sempre o fundo.
- Borda de couro em dois marrons com costura dourada tracejada (5dp traço, 3dp vão).
- Toda linha estrutural é dourado com transparência, nunca cinza nem branco.
- Uma única ação dourada cheia por tela; o resto é contorno.
- Naipes e ícones são vetores desenhados no app, traço único 2/24.
- Números sempre tabulares.

## Colors

Paleta fixada pelo dono do projeto (verdes do feltro, creme, dourado, tinta verde, vermelho e preto dos naipes, vermelhos do verso); os dois marrons de couro entraram conscientemente com a direção "Mesa de carteado".

### Primary
- **Dourado de Mesa** (gold): a ação principal (pílula cheia), item selecionado, destaque de dica (contorno de 3dp em volta da carta sugerida e do destino), linha nova no ranking, rótulos em versalete. Também a cor do ícone nas pílulas de contorno.
- **Dourado Sombreado** (gold-shadow): fio de 1dp em volta da pílula dourada, para separá-la do feltro.

### Secondary
- **Couro** (leather) e **Couro Escuro** (leather-dark): degradê vertical da borda da mesa, da faixa da barra superior do jogo e da moldura dos painéis. Recebe um brilho branco a 8–10% na aresta de cima.
- **Dourado Impresso** (printed-line, dourado a 62%): contornos de lugares vazios, contorno das pílulas secundárias e da barra, anel interno das fichas, linha sob o título das telas, arco principal do menu.
- **Dourado Impresso Leve** (printed-line-faint, dourado a 32%): divisórias entre seções, régua sob títulos de painel, arco interno do menu, divisória vertical da vitória.
- **Costura** (stitch, dourado a 55%): só a costura tracejada do couro.

### Tertiary
- **Vermelho de Naipe** (card-red) e **Preto de Naipe** (card-black): copas/ouros e espadas/paus. A forma do naipe sozinha distingue os quatro; a cor é reforço, não a única pista.
- **Vermelho do Verso** (back-red) e **Vermelho do Verso Claro** (back-red-light): campo e treliça de losangos do verso das cartas.

### Neutral
- **Feltro Central** (felt-center) e **Feltro da Borda** (felt-edge): o degradê radial da mesa. felt-edge também é o fundo e a superfície do tema Material.
- **Feltro de Leitura** (felt-reading, aprox.: interpolação Oklab a 45% entre os dois feltros, calculada em código): centro mais escuro para telas de leitura (Opções, Como Jogar, Ranking) e para painéis/diálogos.
- **Creme de Título** (title-cream): todo texto sobre o feltro e o ícone das fichas.
- **Creme Apagado** (cream-muted, title-cream a 72%): texto secundário, ação de texto (Cancelar, Sair), colunas de apoio do ranking.
- **Tinta Verde** (ink): texto sobre dourado e sobre o papel creme; corpo da ficha de cassino.
- **Creme** (cream): papel do recibo da vitória e as marcas do aro das fichas (a 90%).
- **Papel de Carta** (card-paper) com **Fio da Carta** (card-border a 70%, 0,8dp): face das cartas.

### Named Rules
**The Printed Ink Rule.** Toda linha estrutural no feltro é dourado com transparência (printed-line ou printed-line-faint). Nenhuma divisória cinza, branca ou preta sólida sobre o feltro.

**The Paper Is Paper Rule.** Creme como superfície só onde existiria papel: cartas (card-paper) e o recibo da vitória (cream). Painéis, diálogos e telas são feltro com couro, nunca caixas creme. As marcas do aro da ficha são a única outra aparição de cream, porque fichas reais têm essas marcas.

**The One Gold Rule.** Cada tela, diálogo ou painel tem no máximo uma pílula dourada cheia (Continuar, Novo Jogo, Jogar, Descartar, Terminar). Escolhas mutuamente exclusivas usam argola (ChoiceRow) ou abas, nunca duas pílulas douradas.

## Typography

**Display Font:** Marcellus SC (fonte empacotada, OFL)
**Body Font:** Source Sans 3 variável, pesos 400–900 (fonte empacotada, OFL)

**Character:** Versalete clássico e espaçado como as letras impressas numa mesa de jogo, ao lado de uma sans humanista robusta que carrega leitura, números e índices de carta com legibilidade em tamanho pequeno.

### Hierarchy
- **Display** (Marcellus SC, 42sp, 34sp quando a altura útil < 340dp, espaçamento 0.08em, title-cream): só o nome do jogo no menu.
- **Headline** (Marcellus SC, 28sp base; 30sp dourado em "Você venceu!"; 26sp no título de telas secundárias): títulos impressos.
- **Title** (Marcellus SC, 24sp): título de painel e diálogo.
- **Body** (Source Sans 3, 400, 17sp, entrelinha 25sp): textos de regras, diálogos, opções; 16sp nas linhas do recibo.
- **Label** (Marcellus SC, 12sp, 0.14em, maiúsculas, dourado): cabeçalhos de grupo, rótulos das regras, título do ranking na vitória. Variantes apertadas: 11sp/0.08em no placar da barra; 11sp/0.04em nas colunas do ranking.
- **Number** (Source Sans 3, 600, tnum): placar (17sp), ranking (15–16sp), recibo (17sp; total 24sp bold), contador do monte (12sp).
- **Botões** (Source Sans 3): pílula dourada 20sp bold; pílula de contorno e ação de texto 17sp semibold; ação da barra 15sp semibold.
- **Índice da carta** (Source Sans 3 bold, 33% da largura da carta, valor e naipe na mesma linha): grande porque é o que aparece na tira de uma coluna apertada. Figuras levam a letra em Marcellus SC (36% da largura) numa moldura fina.

### Named Rules
**The Eleven Floor Rule.** Rótulos em versalete nunca abaixo de 11sp; texto corrido nunca abaixo de 15sp. O público inclui muitos jogadores com mais de 40 anos.

**The Tabular Rule.** Todo número que muda ou se compara (pontos, jogadas, tempo, ranking, recibo) usa `tnum` (NumberStyle). Os dígitos não "dançam". As posições ordinais do ranking (1º, 2º) são a exceção: vão em Marcellus SC dourado, como numeração impressa.

## Layout

Paisagem sempre, tela cheia, conteúdo protegido do recorte da câmera (displayCutout) enquanto o couro e o feltro correm por baixo dele de ponta a ponta.

- **Menu:** borda de couro de 14dp na tela inteira e o mesmo recuo para o conteúdo. Arco duplo dourado no terço de cima, título centrado sob ele, pílula dourada de 280dp, fila de pílulas de contorno com 12dp entre si; fichas de som e opções no canto superior direito, 12dp entre elas.
- **Mesa de jogo:** sem borda lateral; uma faixa de couro no alto (altura TableLayout.TOP_BAR) com o placar à esquerda (18dp entre estatísticas) e as ações à direita. A geometria das cartas e alvos de toque vem de TableLayout e não se altera por estilo. "Terminar" aparece como pílula dourada centrada a 14dp do pé.
- **Telas secundárias (TableScreen):** feltro de leitura com couro, uma coluna centrada (máx. 560dp em Opções e Ranking, 720dp em Como Jogar, padrão 640dp), margens 26dp laterais, 22dp topo, 24dp pé. Cabeçalho: ficha de voltar, 18dp, título; 12dp; linha dourada.
- **Painéis e diálogos:** 460–520dp de largura, padding 30dp × 24dp, ações alinhadas à direita com 12dp entre elas, 18dp acima das ações.
- **Ritmo:** 12dp é o intervalo padrão entre controles; 10dp entre abas; 14–16dp entre grupos.

## Elevation & Depth

Profundidade física e suave: o feltro é plano, o couro afunda sobre ele, e os objetos (pílula, ficha, painel, recibo) projetam sombra preta difusa como coisas pousadas na mesa. Nada de sombra dura deslocada.

### Shadow Vocabulary
- **Ficha** (elevação 4dp, cai para 1dp quando apertada): fichas de cassino.
- **Pílula dourada** (elevação 6dp, ambient e spot pretos): a ação principal.
- **Painel** (elevação 18dp): diálogos e painel da vitória.
- **Recibo** (elevação 4dp): o papel da vitória sobre o painel.
- **Sombra do couro** (traço preto a 28%, 5dp, por dentro da borda do feltro): o couro acolchoado caindo sobre o feltro.
- **Véu** (preto a 45% na tela inteira): por trás do painel de vitória.

### Named Rules
**The Pressed Into Felt Rule.** O toque afunda o objeto: pílulas encolhem para 95% em 90ms; fichas descem 2dp, encolhem 3% e perdem a sombra. Nenhum ripple Material.

## Shapes

Pílula total para tudo que se toca (botões, abas, ações da barra, linha nova do ranking); círculo para as fichas. Cantos de carta a 9% da largura, repetidos nos lugares vazios e no contorno de dica. A mesa e os painéis têm cantos amplos (feltro 28dp na tela, 18dp nos painéis; painel externo 26dp), com a costura seguindo o mesmo raio deslocado. O recibo é quase reto (4dp), como papel cortado.

## Components

### Buttons
Táteis e firmes, como fichas e placas de mesa.
- **Shape:** pílula total (50%).
- **Primary (GoldPill):** degradê vertical do dourado para #F2C334, fio de 1dp gold-shadow, texto e ícone opcional (20dp) em tinta verde; altura mínima 56dp (48dp em diálogos e na vitória), padding 28dp.
- **Secondary (LinePill):** fundo preto a 10%, contorno printed-line de 1,2dp, texto title-cream, ícone dourado de 18dp; altura mínima 48dp. Selecionada: cheia de dourado com texto em tinta verde.
- **Press:** escala 95% em 90ms, sem indicação de ripple.
- **Text Action:** só texto cream-muted 17sp semibold, alvo de 48dp, para Cancelar e Sair para o menu.

### Chips
- **Ficha de cassino (ChipButton):** 48dp, corpo em tinta verde, seis marcas creme no aro, disco interno escurecido, anel printed-line, ícone title-cream a 42% do diâmetro. Só para ações de ícone sem rótulo: som, opções, voltar, sortear número. Sempre com descrição de acessibilidade.
- **Abas (PillTabs):** pílulas de contorno lado a lado, a selecionada cheia de dourado (modo do ranking, velocidade das animações).

### Barra do jogo (BarAction)
Pílula de contorno printed-line de 32dp com ícone dourado de 17dp e rótulo title-cream 15sp; a área de toque ocupa a altura inteira da faixa de couro. É pílula com rótulo e não ficha porque a acessibilidade do PRODUCT.md (jogadores mais velhos, alvos generosos, ação nomeada) pesa mais que a forma de ficha pedida na direção.

### Cards / Containers
- **Painel (TablePanel / TableDialog):** mesinha de couro (borda 9dp, costura dourada) com feltro de leitura, cantos 26dp por fora e 18dp no feltro, elevação 18dp, padding 30dp × 24dp. Título impresso opcional seguido de linha dourada leve.
- **Recibo da vitória:** papel cream, canto 4dp, padding 18dp × 14dp, rótulo do jogo em versalete tinta a 75%, linhas nome/valor em tinta, total depois de um traço de 1,5dp tinta a 70%.

### Inputs / Fields
- **Opção (ChoiceRow):** argola dourada de 22dp (traço 1,6dp; printed-line quando desmarcada, centro cheio quando marcada), rótulo body, detalhe opcional em cream-muted; linha com 48dp mínimos.
- **Interruptor:** Switch Material recolorido: trilho dourado e polegar tinta quando ligado; trilho felt-edge, contorno printed-line e polegar title-cream a 80% quando desligado. Linha com 52dp mínimos.

### Navigation
Sem barra de navegação: o menu é a raiz; telas secundárias voltam pela ficha de voltar no canto superior esquerdo; o menu do jogo é um painel com Continuar em dourado, quatro pílulas de contorno em duas filas e "Sair para o menu" como ação de texto.

### Cartas (signature)
Desenhadas em código, proporção 1,4. Face em card-paper com fio card-border; canto superior com valor e naipe na mesma linha; canto inferior invertido; naipe grande no centro (60% da largura no Ás, 48% nos demais); figuras com a letra em Marcellus SC numa moldura de 4dp com a cor do naipe a 8%/45%. O baralho clássico, escolhido nas Opções, mantém o canto e troca o miolo (45% a 135% da largura, sem canto invertido): naipes contados a 26% da largura (21% no 9 e no 10) e retratos chapados de Valete, Dama e Rei, com a roupa na cor do naipe. Verso próprio: campo back-red com treliça back-red-light, filete branco a 75% e medalhão oval com losango.

### Lugares vazios
Contorno printed-line de 1,2dp sobre preto a 10%, canto de carta; letra impressa em Marcellus SC (A nas fundações, K nas colunas) ou ícone (reciclar no monte vazio).

### Placar e movimento
Estatísticas em rótulo versalete 11sp dourado a 90% sobre número tabular 17sp; pontos e jogadas giram dígito a dígito (deslize vertical + fade, 180ms); o tempo troca sem giro. Movimentos de carta usam a duração da opção de velocidade (desligado = instantâneo); jogada inválida treme a carta ±4dp em três passos de 40ms. Na vitória, 24 cartas caem em ciclo de 2600ms e a lista do ranking revela-se com FastOutSlowIn após 250ms; ambos somem com animações desligadas.

## Do's and Don'ts

### Do:
- **Do** desenhar toda linha estrutural no feltro em printed-line (62%) ou printed-line-faint (32%).
- **Do** usar uma pílula dourada cheia por tela para a ação principal; o resto em pílula de contorno ou ação de texto.
- **Do** usar a ficha de cassino (48dp) só para ações de ícone sem rótulo, sempre com descrição de acessibilidade.
- **Do** dar a ações com nome, inclusive na barra do jogo, ícone + rótulo numa pílula de contorno.
- **Do** manter alvos de toque com no mínimo 48dp em telas e diálogos.
- **Do** usar NumberStyle (`tnum`) para todo placar, tempo, ranking e recibo.
- **Do** desenhar naipes e ícones como vetores próprios (TableIcons, traço 2/24 arredondado; naipes preenchidos).
- **Do** enquadrar telas e painéis com tableSurface (couro + costura + feltro); telas de leitura usam reading = true.

### Don't:
- **Don't** usar caracteres unicode de naipe (♥ ♦ ♠ ♣), emoji ou fontes de ícone: o aparelho pode trocá-los por emoji.
- **Don't** usar creme como superfície de painel, diálogo ou botão; creme é papel (cartas, recibo).
- **Don't** usar rótulos em versalete abaixo de 11sp nem texto corrido abaixo de 15sp.
- **Don't** usar diálogos, ripples ou cartões Material de fábrica; diálogos são TableDialog.
- **Don't** usar sombras duras deslocadas; profundidade é sombra difusa de objeto pousado.
- **Don't** introduzir cores fora de Colors.kt; a paleta é fixada pelo dono.
