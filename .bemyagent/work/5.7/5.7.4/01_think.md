# THINK — Task 5.7.4: Design tokens "Brand Gradient"

## Context
- Portare in Kotlin i valori del mockup scelto (`work/8/8.7/mockups/index.html`, stile B) come token riusabili da Compose e Glance. Prerequisito di 8.7.

### Context Saturation Check
- [x] File/path target — `ui/theme/` (code-map); nuovo `BrandTokens.kt`, drawable gradient widget in `res/drawable{,-night}/`
- [x] Comportamento atteso — 06-plan 5.7.4 + valori nel mockup
- [x] Vincoli — Glance: niente ombre/blur, gradient solo via drawable XML, alpha via Color; `Color.kt` esistente non va rinominato (fuori scope: 5.7.1/5.7.2)
- [x] Dipendenze — nessuna nuova
0 non spuntati → procedo.

## Approaches Considered
- A: nuovo file `BrandTokens.kt` (oggetti `BrandColors/BrandShapes/BrandType` + `brandGradient()`), drawable XML che duplica i 4 hex del gradient. **Scelta**: additiva, non tocca `Color.kt`/`Theme.kt`.
- B: modificare subito `Color.kt` e `ColorScheme` (5.7.1/5.7.2). Più invasivo, cambia l'aspetto di tutta l'app prima del previsto → rimandato.

## Selected Approach & Risks
- A · costo low · rischio: duplicazione hex Kotlin↔XML → commento incrociato nei due file e menzione in code-map.

## Pre-mortem
1. Gradient drawable non renderizzato nei RemoteViews → verifica su device in 8.7.1 (fallback: colore pieno `Indigo`).
2. Angolo gradient diverso da CSS 135° → usare `android:angle="315"` (top-left→bottom-right) e `Brush.linearGradient` con start/end Offset.Zero→Infinite.

## Devil's Advocate
Estendere `MaterialTheme.colorScheme` con tutti i container (5.7.1) e derivare tutto da lì: più corretto a lungo termine ma blocca 8.7; i token sono migrabili nello scheme dopo.

## Verification Plan
- `:app:compileDebugKotlin` + ktlint/detekt puliti sui nuovi file; drawable validi (`:app:assembleDebug`).
