# StullGlaze — Visual & UX Design Identity

## 1. Design Archetype
**Kiln Stoneware & Ceramic Folio** — an editorial ceramicist's lab notebook fused with a precision studio chemistry instrument. Warm kaolin clay surfaces, fine bisque dividers, oxide-coded Stull chart zones, and tabular monospace molar readouts give potters an immediately trustworthy offline tool with zero ad clutter or forced sign-in.

## 2. Color System (WCAG AA `>= 4.5:1` Verified)

### Light Theme (Daylight Clay Studio)
- `background` / `surface`: `#F7F3EE` (Raw Kaolin Clay)
- `surfaceContainerLow`: `#F1ECE4`
- `surfaceContainer`: `#EBE4DA` (Warm Bisque)
- `surfaceContainerHigh`: `#E2D9CC`
- `onSurface`: `#1C1917` (Iron Oxide Charcoal — 16.1:1 on `#F7F3EE`)
- `onSurfaceVariant`: `#504943` (7.8:1 on `#F7F3EE`)
- `primary`: `#3A6EA5` (Cobalt Carbonate Glaze — 5.31:1 with `#FFFFFF`, 4.82:1 on `#F7F3EE`)
- `onPrimary`: `#FFFFFF`
- `primaryContainer`: `#D7E6F7` · `onPrimaryContainer`: `#102D4B`
- `secondary`: `#A84326` (Terracotta Iron Slip — 6.01:1 with `#FFFFFF`, 5.46:1 on `#F7F3EE`)
- `onSecondary`: `#FFFFFF`
- `secondaryContainer`: `#FADCD3` · `onSecondaryContainer`: `#431507`
- `tertiary`: `#4B6342` (Celadon Sage — 6.8:1 with `#FFFFFF`)
- `onTertiary`: `#FFFFFF`
- `error`: `#B3261E` · `onError`: `#FFFFFF`
- `outline`: `#7A7067` · `outlineVariant`: `#D4CAC0`

### Dark Theme (Reduction Kiln Night)
- `background` / `surface`: `#1B1816` (Kiln Soot Stoneware)
- `surfaceContainerLow`: `#221E1B`
- `surfaceContainer`: `#2A2521`
- `surfaceContainerHigh`: `#352F2A`
- `onSurface`: `#F2ECE4` (14.5:1 on `#1B1816`)
- `onSurfaceVariant`: `#C7BDB2` (9.1:1 on `#1B1816`)
- `primary`: `#7FB2E8` (Cobalt Light — `onPrimary`: `#0B243D`, 7.6:1)
- `primaryContainer`: `#204870` · `onPrimaryContainer`: `#D7E6F7`
- `secondary`: `#EC8E70` (Warm Terracotta — `onSecondary`: `#3B1206`, 7.1:1)
- `secondaryContainer`: `#6E2B16` · `onSecondaryContainer`: `#FADCD3`
- `tertiary`: `#9CC28E` (Celadon Mist — `onTertiary`: `#182913`)
- `error`: `#F2B8B5` · `onError`: `#601410`
- `outline`: `#968B81` · `outlineVariant`: `#463F39`

### Stull Chart Zone Semantics
- Matte Zone (`SiO2:Al2O3 < 5.0` or low `SiO2`): `#6B7B5C` (Sage Ash Matte)
- Satin Zone (Balanced `SiO2:Al2O3 5.0–7.5`): `#3A6EA5` (Cobalt Satin)
- Gloss Zone (`SiO2:Al2O3 > 7.5` within melt envelope): `#C45B3B` (Amber Iron Gloss)
- Crazing / High-COE Risk Zone: `#9C5700` (Light) / `#F0A84B` (Dark)

### Dynamic Color Policy
- Material You dynamic color is available as an **opt-in toggle** in Studio Settings (default `false`), keeping the Kiln Stoneware & Ceramic Folio palette active out of the box.

## 3. Typography & Tabular Numerals
- **Display / Editorial Headers (`display*`, `headline*`, `titleLarge`)**: `Newsreader` (serif studio notebook headers).
- **Body & UI Controls (`titleMedium`, `body*`, `label*`)**: `Inter` (clean sans-serif legibility at `100%–150%` `fontScale`).
- **Oxide Molar Values, Ratios, Temperatures & Batch Weights**: `JetBrains Mono` with `fontFeatureSettings = "tnum"` everywhere numeric metrics appear.

## 4. Bespoke UX Paradigm & Interactive `Canvas`
- **Navigation Paradigm**: **Interactive Stull Map XY Canvas & Firing Timeline Strip**
  - Top **Firing & Folio Strip** (`statusBarsPadding()`): active glaze switcher pills, live `SiO₂ / Al₂O₃` coordinate readout, Cone target badge, and direct studio navigation pills (Workbench, Materials DB, Kiln & Tiles, Blend/Pro, Settings).
  - **Centerpiece Interactive Stull Map XY Canvas**: full-gesture pinch/pan/tap Compose `Canvas` rendering:
    - `Al₂O₃` (`0.10..1.00`) X-axis and `SiO₂` (`1.00..6.00`) Y-axis with crisp gridlines.
    - Shaded Matte / Satin / Gloss / Unmelted / Crazing boundary polygons (based on Stull 1912 & modern Orton Cone 6/10 stoneware envelopes).
    - **Dragged Ingredient Vector Arrows**: live directional vectors radiating from the active glaze coordinate showing where `+5% Silica`, `+5% EPK Kaolin`, `+5% Custer Feldspar`, or `+5% Whiting` pulls the formula across the Stull map.
    - Direct tap/drag target inspection with `HapticFeedbackType.TextHandleMove` when crossing zone boundaries.

## 5. Native Android Superpowers
1. **Android Photo Picker Test-Tile Comparison Strip**: zero-permission `PickVisualMedia` strips for attaching and comparing fired test tiles side-by-side (`100%` offline local URI persistence).
2. **Android Share-Target & Batch Exporter**: receives shared `.json` / `.csv` community glaze recipes via `ACTION_SEND` / `ACTION_VIEW` and exports formula-escaped CSV, JSON, plain-text bucket sheets (`100g` / `5kg` / `10kg`), and Pro PDF Glaze Dossier binders.
3. **Jetpack Glance Home Screen Widget (`StullGlazeWidget`)**: shows the pinned glaze name, `SiO₂:Al₂O₃` ratio, Stull surface zone, and target Orton cone directly on the home screen.
4. **App Shortcuts (`shortcuts.xml`)**: instant launch into New Formula or Kiln Firing Logger.

## 6. Accessibility & Edge-to-Edge Standards
- Full edge-to-edge (`enableEdgeToEdge()`), `statusBarsPadding()`, `navigationBarsPadding()`, and `imePadding()`.
- Minimum `48.dp` touch targets on all interactive buttons, chips, sliders, and canvas controls.
- Full support for `150%` system `fontScale` via scrollable containers, `heightIn(min = 48.dp)`, and `maxLines`/`TextOverflow.Ellipsis` guards without horizontal clipping.
- Every root screen, `ModalBottomSheet`, and `AlertDialog` sets `Modifier.semantics { testTagsAsResourceId = true }` with deterministic `Modifier.testTag(...)` hooks.
