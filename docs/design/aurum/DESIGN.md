---
version: alpha
name: Athar · Aurum
description: Warm gold on parchment. One serif landmark figure per money screen, grouped list rows for everything else, colour only where it carries meaning.
colors:
  primary: "#B8893C"
  secondary: "#5C6B3A"
  tertiary: "#926524"
  neutral: "#F6F1E8"
  surface: "#FFFFFF"
  surface-container: "#EFE8DB"
  ink: "#17130D"
  ink-2: "#4F4638"
  muted: "#605D56"
  line: "#E9E1D3"
  danger: "#9B2C2C"
  on-primary: "#211506"
  hero-ink: "#211506"
  hero-gradient-start: "#E8C47B"
  hero-gradient-mid: "#D8A856"
  hero-gradient-end: "#B8893C"
  hero-sub: "#211506"
  gold-ink: "#8C6224"
  tile-gold: "#F6EBD7"
  tile-gold-ink: "#8C6224"
  tile-olive: "#E6EBD6"
  tile-olive-ink: "#56663A"
  tile-terra: "#F8E3DB"
  tile-terra-ink: "#B85A3C"
  tile-plum: "#EEE3F0"
  tile-plum-ink: "#7E4F86"
  tile-teal: "#DCEDEB"
  tile-teal-ink: "#3F7F7A"
  tile-slate: "#E1E8F0"
  tile-slate-ink: "#4F6C8A"
  tile-rose: "#F8E1E4"
  tile-rose-ink: "#A33A4B"
  cat-coffee: "#B8893C"
  cat-dining: "#C86B4B"
  cat-fuel: "#8E6A2A"
  cat-transport: "#3F7F7A"
  cat-shopping: "#7E4F86"
  cat-banking: "#4F6C8A"
  cat-entertainment: "#7E4F86"
  cat-bills: "#5C6B3A"
  cat-health: "#B8893C"
darkThemeColors:
  bg: "#15120E"
  surface: "#1F1B15"
  surface-2: "#26211A"
  surface-container: "#2E2820"
  ink: "#F6EEDF"
  ink-2: "#CFC3AE"
  muted: "#ACA89F"
  line: "#312A21"
  primary: "#E2B463"
  secondary: "#9AAA6A"
  danger: "#FF9890"
  on-primary: "#1A1408"
  hero-gradient-start: "#926524"
  hero-gradient-mid: "#704715"
  hero-gradient-end: "#422C17"
  hero-sub: "#FFF8EC"
  hero-ink: "#FFF8EC"
typography:
  landmark:
    fontFamily: Thmanyah Serif Display
    fontSize: 52px
    fontWeight: 400
    lineHeight: 52px
    letterSpacing: "0px"
    fontFeature: tnum
  display:
    fontFamily: Thmanyah Sans
    fontSize: 32px
    fontWeight: 500
    lineHeight: 38px
    letterSpacing: "-0.01em"
  title:
    fontFamily: Thmanyah Sans
    fontSize: 22px
    fontWeight: 500
    lineHeight: 28px
  headline:
    fontFamily: Thmanyah Sans
    fontSize: 17px
    fontWeight: 500
    lineHeight: 24px
  body:
    fontFamily: Thmanyah Sans
    fontSize: 15px
    fontWeight: 400
    lineHeight: 22px
  caption:
    fontFamily: Thmanyah Sans
    fontSize: 13px
    fontWeight: 400
    lineHeight: 18px
  overline:
    fontFamily: Thmanyah Sans
    fontSize: 11px
    fontWeight: 500
    lineHeight: 16px
rounded:
  tile: 14px
  card: 22px
  group: 26px
  sheet: 30px
  pill: 9999px
spacing:
  xs: 4px
  sm: 8px
  md: 16px
  gutter: 20px
  lg: 24px
  xl: 32px
components:
  button-primary:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.neutral}"
    rounded: "{rounded.pill}"
    height: 50px
    padding: 22px
  button-secondary:
    backgroundColor: "{colors.surface-container}"
    textColor: "{colors.ink}"
    rounded: "{rounded.pill}"
    height: 50px
    padding: 22px
  button-danger:
    backgroundColor: "{colors.danger}"
    textColor: "#FFFFFF"
    rounded: "{rounded.pill}"
    height: 50px
    padding: 22px
  setting-row:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink}"
    rounded: "{rounded.group}"
    height: 60px
    padding: 14px
  setting-row-value:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.muted}"
    typography: "{typography.caption}"
  icon-tile:
    backgroundColor: "{colors.tile-gold}"
    textColor: "{colors.gold-ink}"
    rounded: "{rounded.tile}"
    size: 38px
  group-title:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.muted}"
    typography: "{typography.overline}"
  chip-ok:
    backgroundColor: "{colors.tile-olive}"
    textColor: "{colors.tile-olive-ink}"
    rounded: "{rounded.pill}"
    padding: 8px
  chip-warn:
    backgroundColor: "{colors.tile-gold}"
    textColor: "{colors.gold-ink}"
    rounded: "{rounded.pill}"
    padding: 8px
  chip-danger:
    backgroundColor: "{colors.tile-rose}"
    textColor: "{colors.tile-rose-ink}"
    rounded: "{rounded.pill}"
    padding: 8px
  badge-count:
    backgroundColor: "{colors.danger}"
    textColor: "#FFFFFF"
    rounded: "{rounded.pill}"
    padding: 6px
  dock:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.muted}"
    rounded: "{rounded.pill}"
    padding: 6px
  dock-active:
    backgroundColor: "{colors.tile-gold}"
    textColor: "{colors.gold-ink}"
    rounded: "{rounded.pill}"
    padding: 14px
  dock-add:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.on-primary}"
    rounded: "{rounded.pill}"
    size: 50px
  hero-value:
    backgroundColor: "{colors.hero-gradient-mid}"
    textColor: "{colors.hero-ink}"
    typography: "{typography.landmark}"
  headline-value:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink}"
    typography: "{typography.landmark}"
---

## Overview

Athar is a local-first, Arabic-first personal-finance app (Jetpack Compose, Material 3). **Aurum** is its locked visual world: warm gold on parchment, Thmanyah type, and one idea per screen — a single serif landmark figure on money screens, and grouped list rows everywhere the user is configuring rather than reading money.

Modes: money screens (Today, Trends, Plan, Subscriptions, Goals) are **Operate** surfaces that may be expressive — a gradient canopy, a ring-bound calendar, illustrated goal cards. Settings and its sub-flows are **Operate** surfaces that must stay calm and scannable: 60 dp rows, one line of value, explanation one tap away.

Direction follows the app language (RTL for Arabic). Every layout is written with start/end semantics; chevrons are auto-mirrored; money is always LTR-isolated.

## Colors

- **Primary · ember (#B8893C)** — brand gold. Used for the active nav item, the dock **+**, the FAB, progress bars and the hero gradient. **Never for small text on white** (3.2:1): ember carries icons and fills, not labels.
- **Secondary · olive (#5C6B3A)** — income, positive deltas, "on track". State colour, not decoration.
- **Tertiary · dust (#926524)** — gradient highlight only.
- **Ink (#17130D) on parchment (#F6F1E8)/surface (#FFFFFF)** — text. Primary buttons are ink with parchment text (14:1); gold is reserved for surfaces and icons.
- **Muted (#605D56)** — values, captions, group titles. 4.7:1 on surface; do not use muted on `surface-container` for anything smaller than 14 sp.
- **Danger (#9B2C2C)** — destructive actions only (rescan, delete). Normal spending is **ember**, never red.
- **Hero ink** — dark brown on sunlit gold by day; cream on deep bronze by night. Use the same foreground for the value, caption and legends. Do not tint normal labels toward the background.
- **Gold ink (#8C6224)** — the text/label colour that stands in for ember where text needs 4.5:1: chips, tile icons, the active dock label. Ember itself remains fill/icon-only.
- **Icon tiles** — seven soft/ink pairs (gold, olive, terra, plum, teal, slate, rose). One tile colour per *setting group* in Settings (gold = preferences/data, olive = messages/catalog, terra = recording/recurring, plum = AI/activity, teal = currency/import, slate = accounts/templates/updates, rose = categories/diagnostics/community). In dark theme each pair is a 20 %-alpha-looking dark tint with a lifted ink.
- **Category monograms** — merchant initials on a tile coloured by category (coffee gold, dining terra, fuel bronze, transport teal, shopping plum, banking slate, bills olive). Monograms, never third-party logos.
- **Dark theme** — charcoal #0E0F12 with raised #161719 surfaces and #D0A055 ember. The canopy uses cream #FFF8EC against #926524 → #704715 → #422C17.

## Typography

Thmanyah is the voice. **Serif Display** appears exactly once per screen — the landmark figure (up to 52 sp, tabular lining numerals). **Sans** does everything else: display 32/38 medium for screen titles, title 22/28 for sheet and card titles, headline 17/24 medium for row titles and money in lists, body 15/22, caption 13/18 for values and metadata, overline 11/16 medium for group titles and labels.

Arabic rules: no `letterSpacing` on Arabic text (it breaks joining) — overline tracking (+0.08 em, uppercase) applies only when the UI language is English. **Latin digits (0-9) in every language, for everything** — counts, dates, percentages, durations and money (product decision 2026-12-25; replaces the earlier Arabic-Indic captions). Numbers are LTR-isolated and tabular; Arabic locales are pinned to the `latn` numbering system, which gives `.`/`,` separators. The percent sign follows the language — `٪` in Arabic, `%` in English — never inferred from the locale tag (under `latn` the JDK hands `ar-u-nu-latn` a Latin `%` but `ar-SA-u-nu-latn` the Arabic `٪`); currency symbols stay. Currency code is placed before the figure (`ر.س 44.00` in Arabic, `SAR 44.00` in English).

## Layout

4-pt grid: xs 4 · sm 8 · md 16 · gutter 20 · lg 24 · xl 32. Screen gutter is 20 dp; cards in a stack are 14 dp apart; sections 24 dp apart. Rows are 60 dp (56 dp minimum) with 14 dp horizontal padding and a 38 dp leading tile; dividers start at 64 dp (tile + gap) so they never cross the icon. Content clears a floating dock with 128 dp bottom padding. Target size ≥ 48 dp for every interactive element.

## Elevation & Depth

Tonal, not shadowed: depth comes from `surface` on `bg` and `surface-container` for wells (search, segmented controls). One soft shadow (y 14, blur 34, 18 % warm) lifts cards off parchment; the dock and the **+** button get a slightly stronger one. No borders in light theme (a 4 % ink hairline is enough); dark theme uses a 4.5 % cream hairline because shadows vanish on charcoal.

## Shapes

Tile 14 · card 22 · group 26 · sheet 30 (top only) · pill for buttons, chips, dock, badges. Subscription tiles on the calendar are rotated −5° and carry a 9 dp corner to feel like stickers on a page.

## Components

- **Home** — use the central plus for entry, the first shortcut for History. Keep the full financial position and goals together behind a disclosure. Lead with seven days of confirmed expense activity. Each day opens its own scoped ledger and returns there after editing. Compare seven calendar days including today with the preceding seven; no projection or liquidity claim.
- **Review** — a warning is not proof of a duplicate. Same-account, merchant, currency, type, amount and nearby timestamp are required. No automatic merge or deletion. Preserve the distinction between editing and confirmation.
- **History** — day headings separate dates; direction and status are communicated by words as well as glyphs. Keep transaction actions above the keyboard.


- **Setting row** — `icon-tile` + title (headline) + optional ⓘ (next to the title, so "about this" reads as part of it) + optional one-line value (caption, muted) or subtitle (caption, muted) + trailing switch *or* auto-mirrored chevron. Rows with a switch show state in the subtitle, never a value.
- **Group** — a `setting-row` stack inside one 26 dp card with a 64 dp-inset divider between rows; an overline group title above; an optional one-line group note below (privacy promises live here, once).
- **Buttons** — primary (ink/parchment), secondary (container/ink), danger (crimson/white), all 50 dp pills, full-width in sheets, stacked safe-action-first in destructive dialogs.
- **Dock** — floating pill: Home · Trends · **+** (ember, 50 dp) · Plan · Settings gear. Active item = gold tint + ember icon. Labels 11 sp.
- **Canopy hero** — ember gradient from the status bar to the first card; overline label, landmark figure with currency code first, one line of context (delta, rate), income/spending split bar (cream vs dark brown) with legend. The first content card overlaps the canopy by 22 dp.
- **Chips** — ok (olive), warn (gold), danger (rose); 12 sp medium, 8 dp padding.
- **Ring calendar** — 7 columns, Sunday-first in Arabic, 52 dp cells; merchant tile replaces the day number; ✓ badge when paid, count badge when two or more; today is an ink circle with the number. Month change tears the sheet (rotateX −14°, fade) and the headline number morphs to the new total.
- **Goal card** — 132 dp illustrated header (original SVG art: car, home, plane), % pill at start-top, name at start-bottom over a 35 % text shadow; saved/target, progress bar, two stat cells (monthly deposit, reaches-goal).

## Do's and Don'ts

- Do keep **one landmark figure per screen** and make everything else quieter than it.
- Do write every number with Latin digits (0-9), in Arabic too — never ٠-٩.
- Do write list rows as *title + value*; move every explanation to an ⓘ sheet — never a paragraph inside a row.
- Do confirm destructive actions in a dialog that names what will be lost, with the safe action first.
- Do use `start/end` paddings, auto-mirrored chevrons, `LocalLayoutDirection`-aware layouts; test Arabic and English on the narrowest device.
- Don't put ember (#B8893C) text on white or gold tint (2.7–3.1:1) — use gold ink; don't use red for ordinary spending; no letter-spacing on Arabic; no Arabic-Indic digits.
- Don't render third-party merchant logos; monograms coloured by category are the pattern.
- Don't nest a wizard (CSV import, bulk categorize, backup passphrase) inside a scrolling settings list — push a page or open a sheet.
- Don't add streaks, shame banners or "scream red" bars; Athar's third promise is no friction that makes you feel bad.