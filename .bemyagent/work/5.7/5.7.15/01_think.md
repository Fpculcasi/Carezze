# THINK — Task 5.7.15: Variante chiara del gradient

## Context
- Oggi `brandGradient(dark=false)` = navy→indigo (identico al dark ma più chiaro): con tema chiaro le card restano scure. L'utente vuole una variante CHIARA che differisca quando si preferisce il tema chiaro, mantenendo il gradient.
- Testo/glass/chip "su gradient" sono bianchi/sky: su gradient chiaro servono navy/indigo, glass bianco opaco, chip con testo scuro.
- Widget: drawable `widget_bg_brand` (chiaro) + `drawable-night`; testi in `WidgetUi.kt` fissi bianchi.

### Context Saturation Check
- [x] Target — `BrandTokens.kt`, `BrandComponents.kt`, Dashboard/PersonDetail/Profile/Welcome, `WidgetUi.kt` + drawable chiaro
- [x] Comportamento — gradient chiaro sky→lavanda + testo navy (scelta mia: inferenza, colore da validare a schermo; facile da ritoccare in un punto)
- [x] Vincoli — contrasto ≥ 4.5:1 per il testo piccolo; tema scuro invariato
- [x] Dipendenze — nessuna
0 non spuntati → procedo.

## Approaches Considered
- A: `BrandSurfaceColors` (onSurface, muted, kind, glass, chip) forniti da `LocalBrandSurfaceColors` in base a `LocalDarkTheme`; i composable leggono `BrandTheme.colors`. **Scelta**.
- B: passare `dark` a ogni composable. Più rumoroso.
- C: far cambiare solo i colori del gradient lasciando testo bianco: illeggibile su chiaro.

## Pre-mortem
1. Testo bianco residuo su sfondo chiaro (usi statici di `BrandColors.OnGradient`) → grep esaustivo dopo il cambio.
2. Widget: `ColorProvider(day, night)` richiede Glance ≥1.0 (ok 1.2.0); drawable chiaro e night coerenti.
3. Welcome: cerchio bianco del logo poco visibile su chiaro → bordo/ombra leggera o fondo navy-tint.

## Devil's Advocate
Tema chiaro con card bianche piatte (senza gradient): scartato, l'utente chiede di mantenere il gradient.

## Verification Plan
- compile, ktlint/detekt, screenshot device chiaro+scuro (Home, Welcome, Persona) e widget.
