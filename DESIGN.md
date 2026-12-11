---
name: "M-Film Camera"
description: "Tokyo Optical Spec Grid dual-mode analog film camera and cinema telemetry interface for Android RAW hardware."
world: "japanese-high-density-web"
colors:
  film-amber: "#E5A93C"
  film-vermilion: "#E60012"
  spec-red-text: "#FF6E7A"
  live-green: "#3DDC97"
  viewfinder: "#060606"
  darkroom-surface: "#0D0E10"
  card-surface: "#15171A"
  elevated-surface: "#1C1F24"
  hairline-rule: "#242830"
  hairline-subtle: "rgba(255, 255, 255, 0.10)"
  glass-fill: "rgba(13, 14, 16, 0.84)"
  deck-fill: "rgba(13, 14, 16, 0.97)"
  text-primary: "#F4F4F2"
  text-dim: "#B0B6C0"
  text-faint: "#88909D"
  badge-ink-dark: "#0B0C0E"
typography:
  headline:
    fontFamily: "Barlow, sans-serif"
    fontSize: "16px"
    fontWeight: 600
    letterSpacing: "0.35px"
  film-title:
    fontFamily: "Barlow Condensed, Barlow, sans-serif"
    fontSize: "15px"
    fontWeight: 600
    letterSpacing: "0.7px"
  body:
    fontFamily: "Barlow, sans-serif"
    fontSize: "13px"
    fontWeight: 500
    letterSpacing: "0.35px"
  label:
    fontFamily: "Barlow, sans-serif"
    fontSize: "12px"
    fontWeight: 500
    letterSpacing: "0.35px"
  mono-value:
    fontFamily: "JetBrains Mono, monospace"
    fontSize: "12px"
    fontWeight: 700
    fontFeature: "tnum"
  mono-micro:
    fontFamily: "JetBrains Mono, monospace"
    fontSize: "10px"
    fontWeight: 700
    fontFeature: "tnum"
rounded:
  spec-cell: "3px"
  spec-pill: "6px"
  sheet-top: "12px"
  full: "999px"
spacing:
  hairline: "1px"
  xs: "4px"
  sm: "8px"
  md: "10px"
  lg: "12px"
  touch-min: "48px"
  shutter: "72px"
components:
  shutter-button:
    width: "72px"
    height: "72px"
    backgroundColor: "{colors.card-surface}"
    rounded: "{rounded.full}"
  icon-square-button:
    width: "48px"
    height: "48px"
    backgroundColor: "{colors.card-surface}"
    textColor: "{colors.text-primary}"
    rounded: "{rounded.spec-pill}"
  icon-square-button-selected:
    backgroundColor: "{colors.elevated-surface}"
    textColor: "{colors.film-amber}"
  mode-segmented-pill:
    padding: "2px"
    backgroundColor: "{colors.card-surface}"
    textColor: "{colors.text-primary}"
    typography: "{typography.label}"
    rounded: "{rounded.spec-pill}"
  micro-tab:
    height: "48px"
    padding: "8px 10px"
    backgroundColor: "{colors.card-surface}"
    textColor: "{colors.text-dim}"
    typography: "{typography.label}"
    rounded: "{rounded.spec-cell}"
  micro-tab-selected:
    backgroundColor: "{colors.elevated-surface}"
    textColor: "{colors.text-primary}"
  chip:
    height: "48px"
    padding: "10px 14px"
    backgroundColor: "{colors.card-surface}"
    textColor: "{colors.text-dim}"
    typography: "{typography.label}"
    rounded: "{rounded.spec-pill}"
  chip-selected:
    backgroundColor: "{colors.elevated-surface}"
    textColor: "{colors.text-primary}"
  telemetry-cell:
    height: "48px"
    padding: "5px 8px"
    backgroundColor: "{colors.card-surface}"
    textColor: "{colors.text-primary}"
    typography: "{typography.mono-value}"
    rounded: "{rounded.spec-cell}"
  telemetry-cell-selected:
    backgroundColor: "{colors.elevated-surface}"
    textColor: "{colors.film-amber}"
  glass-field:
    height: "48px"
    padding: "10px 12px"
    backgroundColor: "{colors.card-surface}"
    textColor: "{colors.text-primary}"
    typography: "{typography.body}"
    rounded: "{rounded.spec-pill}"
  film-badge-card:
    backgroundColor: "{colors.card-surface}"
    textColor: "{colors.text-primary}"
    typography: "{typography.film-title}"
    rounded: "{rounded.spec-pill}"
  waveform-overlay:
    width: "112px"
    height: "56px"
    padding: "4px 6px"
    backgroundColor: "{colors.viewfinder}"
    textColor: "{colors.live-green}"
    typography: "{typography.mono-micro}"
    rounded: "{rounded.spec-cell}"
---

# Design System: M-Film Camera

## Overview

**Creative North Star: "Tokyo Optical Spec Grid"**

M-Film Camera adapts the high-density structural discipline of Japanese optical spec sheets (`japanese-high-density-web`) to an OLED darkroom and live RAW viewfinder. Every control bay frames the live GPU-debayered sensor feed without obstructing the subject: matte graphite headers, crisp `1dp` hairline grids, and compact `3dp`–`6dp` machined chamfers turn camera telemetry into calm, scannable hardware instrumentation.

Rather than wrapping controls in generic frosted capsules or blinding the frame with full-screen option modals, the interface partitions **STILL** rangefinder photography and **CINE** telemetry capture across adaptive portrait decks and a dedicated landscape thumb rail. The shipped Compose build shifts the original white-sheet world reference into zero-glare void black and instrument graphite, trading bright paper contrast for sustained night and outdoor viewfinder legibility while keeping the dense tabular grid, micro-tabs, and restrained semantic accents intact.

**Key Characteristics:**
- Unobstructed `weight(1f)` live `RAW_SENSOR` viewport bounded by non-overlapping top telemetry bars and bottom/side hardware decks.
- Zero drop shadows across the entire application; hierarchy comes solely from stepped dark tonal surfaces and `1dp` structural hairlines.
- Strict three-signal semantic palette reserving amber for optical selection, vermilion for shutter/REC events, and emerald for live signal telemetry.
- Tabular numeric alignment (`tnum`) across every live shutter, ISO, focal, and SMPTE timecode readout.
- Guaranteed `48dp` minimum touch targets (`72dp` primary shutter) and `8dp` grid spacing across portrait and landscape orientations.

## Colors

An ultra-dark OLED neutral stack built to sit silently behind color-graded film emulsions while delivering `>= 4.5:1` legibility on every control label and numeric readout.

### Primary
- **Optical Film Amber** (`film-amber`): Marks the active optical or film state—selected film stock cards, `STILL` mode highlight, optical zoom stops, manual focus/ISO/push-EV overrides, active `MicroTab` and `Chip` selections, checked switches, pairing PIN callouts, and analog roll status.

### Secondary
- **Shutter Vermilion** (`film-vermilion`): Reserved strictly for physical capture and peak warning signals—the `ShutterRecordButton` release disc and stop square, the active `REC` indicator dot, the `2dp` recording viewport border, the `ZoomSliderControl` active focal needle, and `>= 90` IRE clipping bins inside `WaveformOverlay`.
- **Spec Readable Red** (`spec-red-text`): Contrast-calibrated red label ink (`7.14:1` over `darkroom-surface`, compensating for `film-vermilion` measuring `4.02:1`) used on small `REC` timecode text, the active `CINE` mode icon, and destructive `DELETE` / `DEL` / `CONFIRM?` buttons.

### Tertiary
- **Live Telemetry Emerald** (`live-green`): Signals active real-time instrumentation and log color pipelines—`WaveformOverlay` luminance dots and header, stereo `AUDIO 48K` `VuMeter` gradients (`live-green` -> `film-amber` -> `film-vermilion`), `PRO LOG` pipeline tabs and transfer chips, active `C-AF` focus readouts, `DIGI` zoom badges during recording, and running sequence transport controls.

### Neutral
- **Viewfinder Void Black** (`viewfinder`): True OLED black canvas behind the live `SurfaceView`, the full-screen `GalleryScreen` light table, and checked switch thumbs.
- **Instrument Graphite** (`darkroom-surface`): Base hardware deck fill for `StillTopBar`, `CineTopTelemetryHeader`, portrait bottom control bays, `LandscapeRightRail`, and `LightTableInspectorPane`.
- **Spec Cell Charcoal** (`card-surface`): Resting background for `RuledTelemetryCell`, `Chip`, `MicroTab`, `IconSquareButton`, `GlassField`, `VuMeter`, `GalleryThumbButton`, `ShutterRecordButton` bezel, and `FilmBadgeCard` metadata footers.
- **Active Instrument Slate** (`elevated-surface`): Pressed/selected fill inside active `Chip`, `MicroTab`, `IconSquareButton`, `RuledTelemetryCell`, `ModeSegmentItem`, and the `"68"` film-shelf button.
- **Structural Hairline Slate** (`hairline-rule`): Uniform `1dp` perimeter rules, `SectionLabel` underlines, `VuMeter` tracks, and ruler tick marks.
- **Graticule Subtle Hairline** (`hairline-subtle`): Low-opacity white stroke used for `WaveformOverlay` `0 / 50 / 100 IRE` graticules and `FramingGuideOverlay` aspect-ratio crop borders.
- **Smoked Instrument Glass** (`glass-fill`) & **Darkroom Deck Graphite** (`deck-fill`): Translucent darkroom layers used for lightweight glass containers (`glass-fill`) and slide-over sheet drawers (`deck-fill`) so partial viewfinder context remains grounded.
- **Optical Ivory Ink** (`text-primary`), **Muted Steel Text** (`text-dim`), & **Telemetry Caption Steel** (`text-faint`): Three-step high-contrast text ramp (`text-faint` still holds `5.58:1` on `card-surface`), paired with **Cassette Light-Badge Ink** (`badge-ink-dark`) computed dynamically by `contrastForegroundFor()` whenever a film stock canister header has luminance `> 0.179`.

### Named Rules
**The Tri-Signal Telemetry Rule.** Never use `film-amber`, `film-vermilion`, and `live-green` interchangeably: amber means optical/manual state, vermilion means shutter/REC/clipping, and emerald means live signal or Pro Log monitoring.
**The Spec-Red Legibility Rule.** Use `spec-red-text`—never `film-vermilion`—whenever red appears as text (`<= 14sp`) over `darkroom-surface` or `card-surface` so destructive and `REC` labels remain above `4.5:1` contrast.
**The Dynamic Cassette Ink Rule.** Any 35mm film badge header that adopts a stock's `bgHex` must compute its ink through `contrastForegroundFor()` (`badge-ink-dark` on bright canisters, `text-primary` on dark canisters) rather than hardcoding white text.

## Typography

**Display & UI Font:** `Barlow` (bundled `barlow_medium`, `barlow_semibold`, `barlow_bold`; note `Manrope` is aliased to `Barlow` in `Theme.kt`)
**Cassette Title Font:** `Barlow Condensed` (bundled `barlow_condensed_medium`, `barlow_condensed_semibold`)
**Label & Telemetry Mono Font:** `JetBrains Mono` (bundled variable TTF weights `400`, `500`, `700` with OpenType `tnum`)

**Character:** Precision optical instrumentation pairing wide-tracking industrial sans (`Barlow`), condensed 35mm cassette stamping (`Barlow Condensed`), and strict monospaced tabular telemetry (`JetBrains Mono`) so rapidly changing exposure and timecode readouts stay horizontally locked.

### Hierarchy
- **Headline** (`600` SemiBold, `16sp`, `0.35sp` tracking): Drawer titles (`QuickControlsSheet`, `StudioSettingsSheet`) and empty-state titles (`GalleryScreen`).
- **Film Title** (`600` SemiBold via `BarlowCondensed`, `11sp`–`16sp`, `0.7sp` tracking): Uppercase film stock names on `QuickFilmStrip` (`11sp`), `FilmBadgePill` (`12sp`), `FilmBadgeCard` (`15sp`), and Light Table headers (`16sp`).
- **Body** (`500` Medium, `13sp`, `0.35sp` tracking): `SwitchRow` labels, `GlassField` text input and placeholders, and empty-state/credits copy (`12sp`).
- **Label** (`500`–`700`, `11sp`–`12sp`, `0.35sp` tracking): `Chip`s, `MicroTab`s, `ModeSegmentItem`, `TransientBanner`, and `TactileRulerSlider` labels.
- **Mono Value** (`700` Bold, `12sp`, `tnum`): Primary telemetry cell values, `REC` SMPTE timecode, and slider numeric readouts.
- **Mono Micro** (`500`–`700`, `9sp`–`11sp`, `tnum`): Uppercase `SectionLabel` dividers (`10sp`), cell headers (`9sp`), `StillMeterReadoutPill` / `CinePortraitSlatePill` (`10sp`), zoom stops (`11sp`), and `VuMeter` labels (`9sp`).

### Named Rules
**The Tabular Telemetry Rule.** Every dynamic numeric readout (shutter, ISO, EV push, Kelvin, focal length, timecode, frame counter, bitrate) must render through `MonoText` with `fontFeatureSettings = "tnum"` so frame-to-frame engine updates never shift adjacent columns.
**The Font-Scale Tolerance Rule.** Every text slot uses `sp` sizing with `maxLines` and `TextOverflow.Ellipsis` guarding narrow grids; dense portrait CINE telemetry splits into a 4+3 two-row matrix so `1.3x` system font scaling never clips values.

## Layout

M-Film uses an edge-to-edge (`WindowInsets.safeDrawing`) full-viewport layout without scrolling chrome on the main camera screen. Orientation switches dynamically via `BoxWithConstraints` (`isLandscape = maxWidth > maxHeight`):
- **Portrait (`STILL` & `CINE`):** Vertical `Column` stacking the top bar (`StillTopBar` or `2-row 4+3` `CineTopTelemetryHeader`), the flexible `weight(1f)` viewfinder canvas (hosting `FramingGuideOverlay`, top-end `WaveformOverlay`, bottom-start `StillMeterReadoutPill` or top-start `CinePortraitSlatePill`, and centered `TransientBanner`), and the bottom `DarkroomSurface` deck (`QuickFilmStrip` or `VuMeter` + `FocusPullRowControls`, `ZoomSliderControl`, and `PortraitActionRow`).
- **Landscape (`STILL` & `CINE`):** Horizontal `Row` pairing the `weight(1f)` viewfinder + compact bottom strip (`QuickFilmStrip` + `ZoomSliderControl` in `STILL`; `WaveformOverlay` + `VuMeter` + `ZoomSliderControl` in `CINE`) on the left with a dedicated `136dp` `LandscapeRightRail` housing optical/shelf triggers, `FocusPullStackedControls` (in `CINE`), centered `ShutterRecordButton`, `GalleryThumbButton`, and `StudioGrid` on the right.
- **Slide-Over Sheets & Light Table:** `FilmShelfSheet`, `QuickControlsSheet`, and `StudioSettingsSheet` dock to the bottom (`66%`–`76%` height) in portrait and to the trailing edge (`50%`–`56%` width) in landscape rather than replacing the screen. `GalleryScreen` switches from a `3`-column contact sheet + modal inspector in portrait to an adaptive `132dp` grid beside a persistent `340dp` `LightTableInspectorPane` at `maxWidth > maxHeight && maxWidth >= 680.dp`.

### Named Rules
**The Dual-Mode Adaptive Deck Rule.** `STILL` and `CINE` share the same shell geometry and `8dp` spatial rhythm, but `STILL` exposes only framing/film essentials while `CINE` expands exposure triangle cells, SMPTE timecode, stereo `VuMeter`, and `A/B` focus-pull controls in both portrait and landscape.
**The 48dp Touch & 8dp Rhythm Rule.** Interactive controls enforce `48dp` minimum width/height (`72dp` on primary shutter) with `8dp` horizontal and vertical spacing (`4dp` for tightly coupled icon-text pairs, `10dp`–`14dp` for container padding).
**The Single Source of Truth Rule.** Film looks and grain/halation live strictly in `FilmShelfSheet`; physical sensors, framing guides, exposure, focus, and scopes live strictly in `QuickControlsSheet`; roll darkroom, video hardware/codecs, automated moves, and credits live strictly in `StudioSettingsSheet`.

## Elevation & Depth

This design system uses **no shadows** (`0dp` elevation everywhere). Depth and focal separation are conveyed entirely through three structural mechanisms:
1. **Stepped Tonal Stacking:** Advancing luminance steps (`viewfinder` -> `darkroom-surface` -> `card-surface` -> `elevated-surface`) distinguish backdrop canvas, structural decks, resting cells, and active controls.
2. **1dp Structural Perimeter Hairlines:** Every `specCell`, `Chip`, `MicroTab`, `IconSquareButton`, `GlassField`, `WaveformOverlay`, and slide-over sheet is bounded by a crisp `1dp` `hairline-rule` stroke (upgrading to `film-amber` at `85%` alpha on selection or `film-vermilion` when recording).
3. **Controlled Viewfinder Translucency:** Floating HUD readouts (`WaveformOverlay`, `StillMeterReadoutPill`, `CinePortraitSlatePill`, `TransientBanner`) and slide-over sheets (`deck-fill`) layer over the live `SurfaceView` via high-opacity dark fills rather than blur or elevation shadows.

### Named Rules
**The Flat-By-Default Rule.** Surfaces remain flat (`0dp` shadow) in both resting and active states; state emphasis is expressed through border hue shift, `elevated-surface` fill, and semantic text ink.

## Shapes

M-Film uses machined optical instrument rectangles with tightly stepped corner radii:
- **Sharp Spec Cells (`3dp` `spec-cell`):** `RuledTelemetryCell`, `MicroTab`, `WaveformOverlay`, `ZoomSliderControl` optical stop chips, `QuickFilmStrip` cards, `FilmBadgePill`, `MarkFocusButton`, `PullExecuteButton`, `StillMeterReadoutPill`, `CinePortraitSlatePill`, `ContactSheetFrame`, and `LightTableInspectorPane` frame.
- **Instrument Pills (`6dp` `spec-pill`):** `Chip`, `IconSquareButton`, `GlassField`, `ModeSegmentedPill`, `FilmBadgeCard`, `GalleryThumbButton`, `TransientBanner`, `ZoomSliderControl` outer housing, and `ClipsPanel` / `PresetsPanel` action buttons.
- **Sheet & Drawer Chamfers (`12dp` `sheet-top`):** Top corners on portrait bottom sheets (`topStart`/`topEnd`) and leading corners on landscape side sheets (`topStart`/`bottomStart`).
- **Circular Optical Hardware (`999dp` `full` / `CircleShape`):** Strictly reserved for the `72dp` `ShutterRecordButton` ring (`56dp` inner circle morphing to a rounded square while recording) and the `8dp` `REC` tally indicator dot.

### Named Rules
**The Machined Chamfer Rule.** Use `3dp` (`spec-cell`) for dense tabular cells/readouts and `6dp` (`spec-pill`) for tactile controls and cards; reserve full circular geometry strictly for the primary hardware shutter release and tally dots.

## Components

Every interactive component pairs `1dp` hairline geometry with `48dp` minimum hit targets, `24×24dp` uniform `1.75dp`-stroke `MFilmIcons` vectors (never Unicode symbol glyphs or emojis), and tactile haptics on critical camera triggers.

### Shutter Record Button
- **Character:** Heavy circular optical release anchor with hardware-like detent and unmistakable recording state morph.
- **Shape & Size:** `72dp` circular `card-surface` housing (`full`), `2.5dp` outer ring (`text-dim` in `STILL`, `film-amber` in `CINE`), `56dp` `film-vermilion` inner disc shrinking to `0.90x` over `90ms` on press (`isCapturingPhoto`) and morphing to a `30dp` rounded square when `CINE` is recording.

### Icon Square Button
- **Character:** Compact `48×48dp` hardware key for top-bar, dock, and sheet-close triggers.
- **Shape & Padding:** `6dp` (`spec-pill`) square with `1dp` border, housing an `18dp`–`20dp` `MFilmIcons` vector (`48dp` target).
- **States:** Resting `card-surface` fill with `hairline-rule` border and `text-primary` icon; Selected `elevated-surface` fill with `85%` accent border (`film-amber` or `live-green`) and matching accent icon tint.

### Micro Tab
- **Character:** Compact horizontal segment with `16dp` vector icon + `11sp` label used across sheet switchers, gallery tabs, roll actions, and export/delete controls.
- **Shape & Padding:** `3dp` (`spec-cell`), `48dp` min height, `8dp` vertical / `10dp` horizontal padding, `6dp` icon-to-label gap.
- **States:** Resting `card-surface` / `hairline-rule` / `text-dim`; Selected `elevated-surface` / `85%` accent border / `text-primary` text + accent icon (`film-amber`, `live-green`, or `spec-red-text`).

### Mode Segmented Pill (`STILL` | `CINE`)
- **Character:** Paired two-segment mode switch anchored in the top telemetry bar.
- **Shape & Behavior:** `6dp` (`spec-pill`) `card-surface` container with `1dp` `hairline-rule` and `2dp` inner padding; each `56×48dp` minimum segment elevates to `elevated-surface` when active (`film-amber` icon in `STILL`, `spec-red-text` icon in `CINE`) and locks while recording.

### Filter & Option Chip
- **Character:** Rectangular selector chip for film categories, sensors, aspect guides, shutter angles, scopes, and roll sizes.
- **Shape & Padding:** `6dp` (`spec-pill`), `48dp` min height/width, `10dp` vertical / `14dp` horizontal padding; `8dp` gap inside scrollable rows or `FlowRow`s.
- **States:** Resting `card-surface` / `hairline-rule` / `text-dim`; Selected `elevated-surface` / `85%` accent border / `text-primary` SemiBold label.

### Ruled Telemetry Cell
- **Character:** Signature Tokyo Optical Spec Grid box stacking a `9sp` `text-faint` mono key over a `12sp` bold tabular value.
- **Shape & Behavior:** `3dp` (`spec-cell`), `48dp` min height when clickable, `5dp` vertical / `8dp` horizontal padding; shifts to `elevated-surface` + `film-amber` border when active (`GRAIN`, `HALATION`, `PUSH EV`, `DATE`, `FRAME / EXP`).

### Glass Search & Slate Field
- **Character:** Flat obsidian input (`GlassField`) for filtering the 68 film stocks, naming presets/sequences, and editing `ROLL`/`SCENE`/`TAKE` slate metadata.
- **Shape & States:** `6dp` (`spec-pill`), `48dp` min height, `10dp` vertical / `12dp` horizontal padding, `card-surface` fill, `1dp` `hairline-rule` border, `18dp` leading icon (`text-dim`), `text-faint` placeholder, and `film-amber` cursor (`JetBrains Mono` when numeric, `Barlow` otherwise).

### Film Cassette Badge Card & Strip Item
- **Character:** Analog 35mm canister badge pairing a dynamic stock-colored top plate with a `3dp` color tongue (`bandHex`), ISO pill, and stock specs.
- **Shape & Behavior:** `FilmBadgeCard` (`6dp` `spec-pill`, `2dp` stock `accentHex` border when selected) includes a `48×48dp` favorite star toggle; `QuickFilmStrip` items (`68×48dp` min, `3dp` `spec-cell`) preview active stock color on selection followed by a `"68"` amber-bordered index trigger.

### Tactile Ruler Slider & Optical Vernier Zoom
- **Character:** Custom Canvas precision rangefinder ruler replacing generic Material sliders for EV push, WB warmth, ISO, manual focus, and continuous sensor-to-digital zoom.
- **Behavior:** `48dp` touch track drawing `28` (`TactileRulerSlider`) or `36` (`ZoomSliderControl`) vertical tick marks, `film-amber` active bar, `film-vermilion` (`ZoomSliderControl`) or `text-primary` (`TactileRulerSlider`) needle thumb, and haptic detents (`TextHandleMove` across ticks, `LongPress` on optical stops).

### Live Scopes & Telemetry Meters (`WaveformOverlay` & `VuMeter`)
- **Character:** Real-time GPU/audio readouts engineered as compact ruled cells.
- **Behavior:** `WaveformOverlay` (`112×56dp` compact or `160×74dp` full, `3dp` radius, translucent `viewfinder` fill) renders `0/50/100 IRE` graticules and `LiveGreen`/`FilmVermilion` luminance bins; `VuMeter` (`AUDIO 48K` header + `L`/`R` `4dp` tracks) sweeps `AudioLevelBrush` (`live-green` -> `film-amber` -> `film-vermilion`).

## Do's and Don'ts

### Do:
- **Do** keep every interactive target at `48dp` minimum touch bounds (`72dp` on the primary shutter) with `8dp` separation and `WindowInsets.safeDrawing` clearance.
- **Do** enforce `MonoText` (`JetBrains Mono` with `tnum`) for every numeric telemetry cell, slider value, ISO badge, and SMPTE timecode.
- **Do** compute foreground ink dynamically via `contrastForegroundFor()` whenever a component paints a film stock's custom `bgHex` or `numHex`.
- **Do** use `spec-red-text` for all red typography (`<= 14sp`) on dark graphite surfaces so contrast stays `>= 4.5:1`.
- **Do** keep `STILL` and `CINE` controls in their single designated sheet (`FilmShelfSheet`, `QuickControlsSheet`, or `StudioSettingsSheet`) without duplicating settings across drawers.
- **Do** build every icon on `MFilmIcons`'s `24×24dp` vector grid with `1.75dp` stroke weight and supply semantic `Role` / `contentDescription` attributes.

### Don't:
- **Don't** add drop shadows or Material elevation to cards, chips, HUD overlays, or sheets—rely strictly on stepped tonal fills and `1dp` `hairline-rule` borders.
- **Don't** use Unicode symbols, emoji glyphs, or third-party icon fonts in place of `MFilmIcons` vector paths.
- **Don't** obscure the full viewfinder with 85%–100% opaque modal sheets during framing (`FilmShelfSheet`, `QuickControlsSheet`, and `StudioSettingsSheet` stay bounded slide-over decks).
- **Don't** collapse `CINE` telemetry into hidden menus or leak `CINE` rig clutter (`VuMeter`, SMPTE timecode, focus pulls) into `STILL` mode.
- **Don't** hardcode raw `film-vermilion` on small text labels or reintroduce full-capsule (`999dp`) action pills on standard panel controls.
