# THINK — Task 5.7.5: Componenti Compose condivisi

## Context
- `StepIndicator`, `SelectableCard`, `PersonAvatar`, `BrandCard` (+ `PillButton`) dai mockup (Config 1 e header widget B). Usati da 8.7.2 e poi dai wizard (5.7.7) e dalle schermate (5.7.6).

### Context Saturation Check
- [x] File/path target — nuovo package `ui/components/` (code-map da aggiornare)
- [x] Comportamento atteso — mockup + plan 5.7.5
- [x] Vincoli — M3 esistente; `personColor(index)` già in `PersonColors.kt`; dark mode via `isSystemInDarkTheme()`
- [x] Dipendenze — nessuna (ui-tooling-preview già presente per i @Preview)
0 non spuntati → procedo.

## Approaches Considered
- A: un unico `BrandComponents.kt` con 5 composable piccoli. **Scelta** (minimo, facile da spostare).
- B: un file per componente. Più ordine ma overhead per 5 funzioni da ~25 righe.

## Selected Approach & Risks
- A · costo low-med · rischio: colori "container" non presenti nello scheme (5.7.1) → li metto in `BrandColors` (sky/surface tonal, light/dark) e li scelgo con `isSystemInDarkTheme()`.

## Pre-mortem
1. Contrasto testo su card selezionata in dark → colori presi dal mockup già verificato in entrambi i temi.
2. Accessibilità: `SelectableCard` deve avere semantics `selected`/`Role.RadioButton` → usare `Modifier.selectable(role = RadioButton)`.

## Devil's Advocate
Usare solo `ListItem`/`Card` M3 con colori custom: meno codice, ma non rende il look del mockup (bordo sky, radio con ✓).

## Verification Plan
- compile + ktlint/detekt + `@Preview` per ogni componente; uso reale in 8.7.2 verificato su device.
