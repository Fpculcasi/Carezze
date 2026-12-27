# TASK — 5.7.15: Variante chiara del gradient

Delivers: con tema chiaro Home, dettaglio Persona, Profilo, Welcome e widget mostrano un gradient chiaro con testo leggibile; con tema scuro restano come ora.

## Checklist
- [ ] `BrandTokens.kt`: gradient chiaro, `BrandSurfaceColors`, `LocalBrandSurfaceColors`, `BrandTheme.colors`
- [ ] `LocalDarkTheme` (in `Theme.kt`) usato da `brandGradient`/componenti Brand
- [ ] `BrandComponents.kt`: `BrandSurface`/`BrandCard`/`BrandChip`/`GlassIconButton`/`PillButton`/`SelectableCard`/`StepIndicator` tematici
- [ ] Dashboard, PersonDetail, Profile, Welcome: sostituire `BrandColors.OnGradient*` con `BrandTheme.colors`
- [ ] Widget: drawable chiaro, `ColorProvider(day,night)` per testi/glass/chip; `WidgetConfigActivity` coerente
- [ ] Compila + ktlint/detekt + test; screenshot device

## CDM (Heavy)
### 🎯 Drift
Cambiare il tema scuro o la palette M3 dell'app; toccare logica/ViewModel.
### ✅ Validation
Nessun `BrandColors.OnGradient*`/`Glass` statico residuo fuori da `BrandTokens`/widget; screenshot chiaro+scuro leggibili.
### 🔄 Pivot
Se il gradient chiaro non convince visivamente dopo 2 iterazioni → mostrare alternative all'utente (mockup) prima di proseguire.
