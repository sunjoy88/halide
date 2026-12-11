# Changelog

## v0.1.3 — Brass & Anodized Obsidian Rangefinder Overhaul

- **Machined Brass & Anodized Rangefinder UI**: Replaced flat chrome with sculpted two-tier anodized hardware decks (`#1C1D20` -> `#151619` -> `#0F1012`), engraved `2dp` plate seams, recessed smoked gauge wells, radial 32-notch knurled shutter button, 35mm `FILM` canister with sprocketed leader, and beveled `DARKROOM` slide frame.
- **Top ISO / Auto (`A`) Dial & Live Camera2 Telemetry**: Direct horizontal ISO dial (`A` + hardware ISO ladder) paired with real-time aperture (`f/1.8` / `f/2.0`), shutter speed (`1/100s`), ISO (`ISO 200`), and `EV` readout bezel.
- **Real Optical Focal Window**: Displays each device's physical 35mm-equivalent lenses (`15 · [24] · 50 · 100mm`) with mechanical slider lugs and drag-triggered Vernier continuous zoom.
- **Clean `STILL` Finder vs `CINE` Monitoring**: Hides IRE waveform (`WFM`) by default in `STILL` for open viewfinder framing (toggleable inside Sliders), while enabling `WFM` + `48K L/R` VU meters + `A/B` focus pulls automatically in `CINE`.
- **Vivo-Style Tap AF + Vertical Sun EV Drag & Translucent Sheets**: Split-circle optical reticle with double-tap `AF LOCK`, vertical drag EV compensation (`-2.0 .. +2.0 EV`), live LUT sample thumbnails in both Quick Strip and 68-stock Shelf, and smoked translucent drawers that auto-dismiss on outside tap.
- **Landscape Right-Hand Grip Chassis**: Symmetrical vertical machined grip (`FILM`, focal dial, knurled shutter, mode rocker, Darkroom slide) preserving full-height wide preview real estate.

## v0.1.2 — GitHub Issues Error Reporter & Crash Guard

- Added in-app sanitized bug & feedback reporting (`FeedbackSheet`) opening structured GitHub Issues (`sunjoy88/halide`) and uncaught-crash recovery banner (`CrashRecorder`, `DiagnosticsSanitizer`).
- Added translucent smoked-glass overlay menus with automatic outside-tap dismissal.

## v0.1.1 — Tap-to-Focus AF Lock, LUT Previews & Stream Lifecycle Fix

- Added single-tap AF metering, double-tap lens focus lock (`AF LOCK`), and `unlockFocus()` control.
- Added GPU-graded thumbnail previews across all 68 film stocks in the Quick Strip and Film Shelf.
- Fixed Camera Error 3 on app switching via deterministic foreground/background lifecycle serialization (`CameraLifecyclePolicy`).
- Credited `HNGSeries/mfilm-canon-film-simulation` inspiration across docs and GitHub Pages.
