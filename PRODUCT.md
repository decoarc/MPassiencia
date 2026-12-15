# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

Adult solitaire players on Android phones and tablets, held in landscape. The first player is a
family member of the author who played Paciência Triplo on an ad-heavy games website, mostly on a
phone and sometimes on a tablet. The app will then go to the Play Store for the broad audience of
casual solitaire players (many of them 40+), who play in short sessions and want a calm, readable,
ad-free table.

## Product Purpose

A native, offline, ad-free Paciência Triplo (triple-deck Klondike: 156 cards, 13 columns, 12
foundations). It must replace the website without the player missing anything. Success: the player
feels at home on the first deal, never loses a game in progress, and finds it nicer than the site.

## Positioning

Classic triple-deck rules, played the way the regulars already know it, without ads, login or data
collection. Seeded deals (game number 1–99999) give the same table on any device.

## Operating Context

- Landscape only. Reference device: Galaxy Note 10 (~869 × 411 dp). Also a small wide phone
  (~640 × 360 dp) and tablets. Full screen with system bars hidden.
- 14 positions across the top row (stock, waste, 12 foundations) and 13 columns below, so cards are
  small: legibility of rank and suit at small sizes is the hard constraint.
- Tap to move (default) and drag. Unlimited undo. Hints outline a move in yellow.
- Personal ranking: top 10 per mode (draw 1 / draw 3).

## Capabilities and Constraints

- Screens: home menu, New Game dialog, game table with top bar and in-game menu, win overlay,
  ranking, options, how to play.
- Jetpack Compose, Kotlin. Game engine in a pure Kotlin `core` module, kept portable for an iOS port.
- Cards are drawn in code (no third-party card art). Fonts may be bundled if their license allows.
- All copy in pt-BR, in `strings.xml`.
- Commercial name: **Thirteen Rows** (decided 2026-12-15; the 13 tableau columns). The game itself is Paciência Triplo. Package id stays `io.github.decarc.mpaciencia`.

## Brand Commitments

- The color palette in `app/src/main/kotlin/.../ui/theme/Colors.kt` stays: green felt (radial
  gradient), cream, gold/yellow for the primary action, red card back, red/black suits. Confirmed by
  the author on 2026-12-14.
- The green-felt classic table style was approved in the base spec.
- Never name or link the reference solitaire website in the app, repo or docs.

## Evidence on Hand

No store listing, screenshots, testimonials or user counts exist yet. Do not invent any.

## Product Principles

1. The table is the product: cards legible and easy to hit at small sizes beat decoration.
2. Never slower than the website: animations and chrome must not delay play.
3. Familiar first: regulars should feel at home on the first deal.
4. Calm and ad-free: nothing interrupts the game unless the player asks.

## Accessibility & Inclusion

Older players: large, high-contrast rank and suit glyphs, generous touch targets, red/black suit
distinction that does not rely on color alone (suit shapes stay distinct).
