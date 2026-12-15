---
version: 1
slug: "b-decarc-mpaciencia-ui-menu-menuscreen-kt-235050e0"
primary_target: "app/src/main/kotlin/io/github/decarc/mpaciencia/ui/menu/MenuScreen.kt"
related_targets: ["app/src/main/kotlin/io/github/decarc/mpaciencia/ui/game/GameScreen.kt"]
---

# Surface brief: app inteiro (menu, mesa, vitória, ranking, opções, regras, diálogos)

Scope: every screen of the Android app, landscape. Mode: experience (the table leads; chrome recedes).
Audience/job: casual solitaire players (many 40+) on phones and tablets; open, continue in one tap, play without friction.
Constraints: palette in Colors.kt is pinned (felt greens, cream, gold, ink, card red/black, back reds); the user chose the "Mesa de carteado" card knowing it adds a dark leather rail tone. Table geometry and touch targets stay as in TableLayout. Copy stays pt-BR.

## Direction contract

THESIS: The screen is a card-room table. Felt is the ground, a padded leather rail frames it, and every layout line (card slots, arcs, dividers, outlines) is printed on the felt in gold ink. It refuses the category default: cream rounded boxes floating on a gradient, emoji icons, stock Material dialogs.

OWN-WORLD: Radial felt (FeltCenter to FeltEdge) with a faint woven grain; leather rail in two dark browns with a gold dashed stitch; gold hairlines for every printed line; casino-chip round buttons (edge spots, inner ring, drawn icon) for icon actions; one gold pill for the primary action; gold-outlined pills for secondary actions. Cream is paper only: cards and the scoring slip. Display type: Marcellus SC caps, widely tracked, like table printing. UI and card indices: Source Sans 3, tabular numerals.

STORY: The player sees a table ready to play, continues in one tap, plays with nothing between them and the cards, and is paid out on a dealer's slip at the win.

FIRST VIEWPORT: Menu: leather rail frames the whole screen; a gold printed arc sweeps across the upper felt with PACIÊNCIA TRIPLO set in display caps beneath it; the gold Continuar pill sits centered under the title; a row of gold-outlined pills (Novo jogo, Ranking, Como jogar) beneath; sound and options chips at top-right inside the rail. Table: a slim leather rail strip on top carrying the stats and chip buttons; printed gold slot outlines on the felt.

FORM: Mesa de carteado, 1st on my grounded list (the pick); seed:99fe8a150560c80b. Signature interaction: chip buttons press down into the felt; score, moves and time roll digit by digit.

FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance
