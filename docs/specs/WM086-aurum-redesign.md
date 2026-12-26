# WM086 — Aurum redesign, waves 1 & 2 (Settings IA · dock · Today canopy · subscriptions calendar · numeral & money policy)

## Goal
Replace the "card wall" feel with the approved **Aurum** visual world (DESIGN.md: ember canopy, coloured tiles, floating dock) while keeping Athar's brand DNA (Thmanyah Sans/Serif, ember `#B8893C`, parchment, Arabic-first RTL). Settings first — the weakest screen — then Today, the recurring-rules board and the Plan goal cards. Two product decisions ride along and **override WM077 / WM079 / WM081**: Latin digits `0-9` in every language (no Arabic-Indic captions), and the currency code before the figure (`ر.س 4,280`).

## Inputs
- Clickable HTML prototype (`~/Projects/athar-design/index.html`, both worlds, AR/EN, light/dark) — direction chosen by the owner: Aurum, dock with icons + centre `+`.
- `DESIGN.md` tokens (spacing 4·8·12·16·24·32·48·64, tile 14 · card 22 · group 26 · sheet 30, 7 tile tints, hero gradient, goldInk for text on gold) and `COPY.md` (AR/EN strings).
- Existing screens: `SettingsScreen.kt` (2,977 lines, ~25 cards), `AtharBottomBar` (label-less), `TodayHeaderSection`, `RecurringRulesScreen`, `GoalsContent`.

## Outputs
- `core/design-system`: `AtharCanopy`, `AtharSplitBar`, `AtharRingGauge`, `AtharQuickTile`, `AtharSubscriptionCalendar`, `AtharSettingRow`, `AtharGroupCard`, `AtharDock`, `AtharSheet`, `AtharPageHeader`; `AtharTint.{container,content,solid}`; `AtharShapes`; `AtharNumerals.{localize,toLatinDigits,latinDigitsLocale}`; `MoneyTextFormat.{format,number}`; `@Preview`s; 8 Paparazzi goldens (`recordPaparazziDebug`).
- `feature/settings`: `SettingsHome` split into root + models + 3 pushed pages (`SettingsMessagesScreen`, `SettingsImportExportScreen`, `SettingsCategorizationScreen`) + `SettingsSheets`; `SubscriptionsBoard` (hero, ring calendar, next up) with `subscriptionOccurrences()` / `initials()` tested.
- `feature/today`: fixed canopy (date + Hijri, cream landmark, month-net, split bar), list rides 22 dp up over the edge, quick tiles Add · Review · Subscriptions; footer FAB removed.
- `feature/plan`: `GoalCard` with tinted illustrated header + ring (empty ring when coverage is withheld).
- `app`: `AtharDock` replaces the bottom bar; `LocalStatusBarInset`; three settings routes; `LocaleHelper` pins `ar-u-nu-latn`; `AtharApp` passes `addRequest` / `onOpenRecurring`.
- `CHANGELOG.md` (Unreleased), `docs/screenshots/aurum/` (API 35 emulator, Arabic, light + dark).

## Edges
- `Resources.getString(id, %d)` renders Arabic-Indic digits under `ar` on device (seen as `المعلّقة الآن: ٠`); fixed at the locale level (`ar-u-nu-latn`), not per call site. The latn pin also makes `%` the percent sign in Arabic.
- `Int.toDp()` is a `Density` member extension — needs `with(LocalDensity.current)`; `consumeWindowInsets` zeroes `WindowInsets.statusBars` inside the NavHost, hence `LocalStatusBarInset` read above it.
- Home widget stripped the symbol with `substringBeforeLast(' ')`; once the code moved in front it dropped the number entirely — now `MoneyTextFormat.number() + ISO code`.
- JVM's Arabic percent format appends U+061C after `٪`; `toLatinDigits` strips bidi marks. Auto-mirrored arrows must not be flipped again for RTL (double flip found on device).
- Paparazzi is JUnit 4 inside a JUnit 5 module → `junit-vintage-engine`; its Compose API has no `rtl` flag (theme forces RTL).
- Two stale tests surfaced by the full run (`SeedRulesAssetTest` 729→787, `StartupPreferencesReadinessTest` missing `appLocale()` mock) repaired.

## Acceptance
- `./gradlew` full unit suite green across both flavours (≈2,190 test executions incl. release variants); `assemblePersonalFullSmsDebug` + `assembleStoreSafeDebug` build.
- On an API 35 emulator in Arabic: onboarding → Today (light + dark) → dock `اليوم · النمط · + · الخطة | ⚙` → Settings groups with search, ⓘ sheets, pickers in sheets → Messages / Import & export / Categorization pushed pages → Today › Subscriptions tile → board with three rules (✓ / count badges, month arrows) → Plan › Goals. No Arabic-Indic digit anywhere; every money string reads `SYM figure`.
- Every reusable composable has a `@Preview`; no new file above 300 lines except the settings root hub (367 incl. imports).

## Non-goals (next waves)
Trends / Budget restyle, Appearance (light/dark/system) preference, restyling the legacy import cards' internals, base-palette warm-up to the exact Aurum base tokens, exporting the prototype + DESIGN.md into the repo.
