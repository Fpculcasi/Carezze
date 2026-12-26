# THINK — Task 8.7.1: Widget in stile B (Brand Gradient)

## Context
- Restyle di `WidgetUi.kt` + 3 widget secondo il mockup B. Nessun cambio di logica (state/azioni invariati).

### Context Saturation Check
- [x] File/path target — `widget/WidgetUi.kt`, `TherapyWidget.kt`, `DiaperWidget.kt`, `MealWidget.kt` (code-map M8)
- [x] Comportamento atteso — mockup B (stati: normale, in ritardo, dopo «Preso», nessuna dose, dopo tap, non configurato)
- [x] Vincoli — Glance: Box/Row/Column/Text/Image, no letterSpacing/ombre, gradient via drawable (5.7.4), cornerRadius da Android 12; `FontWeight` solo Normal/Medium/Bold
- [x] Dipendenze — nessuna nuova
0 non spuntati → procedo.

## Approaches Considered
- A: sostituire `Button` Glance con `Box` cliccabili (tile glass) e sfondo `ImageProvider(drawable)`. **Scelta**.
- B: tenere `Button` Glance e solo cambiare colori: non permette il look "glass".

## Selected Approach & Risks
- A · costo med · rischio: alpha/gradient/cornerRadius si comportano diversamente su RemoteViews → verifica su device Samsung (screenshot adb).

## Pre-mortem
1. Tile Box non cliccabile/altezza collassata → `defaultWeight()` + `fillMaxHeight()`, verifica con tap su device.
2. Layout stretto a 180dp (3 tile) → testo 12sp, label brevi; controllo a minWidth.
3. Emoji troppo grandi/piccole sul font Samsung → provo 20sp, regolo dopo screenshot.

## Devil's Advocate
Immagini PNG pre-renderizzate per i bottoni: fedeli ma non adattabili a dimensione/tema → no.

## Verification Plan
- test JVM 149 verdi, assembleDebug, install + screenshot adb dei 3 widget.
