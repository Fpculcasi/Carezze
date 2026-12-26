# TASK — 5.7.4: Design tokens "Brand Gradient"

Delivers: i token di design (colori, gradient, shape, type) esistono in un solo posto e sono usabili da Compose e dai widget Glance.

## Checklist
- [ ] `ui/theme/BrandTokens.kt`: `BrandColors`, `BrandShapes`, `BrandType`, `brandGradient(dark)` / `@Composable rememberBrandGradient()`
- [ ] `res/drawable/widget_bg_brand.xml` + `res/drawable-night/widget_bg_brand.xml` (gradient 315°, raggio 28dp)
- [ ] Compila (`:app:compileDebugKotlin`)

## CDM (Heavy)
### 🎯 Drift
Modificare `Color.kt`/`Theme.kt`/`ColorScheme` o altri file UI esistenti; introdurre colori non presenti nel mockup.
### ✅ Validation
- `compileDebugKotlin` OK; `ktlintCheck`/`detekt` senza violazioni nei nuovi file; hex verificati col mockup via grep.
### 🔄 Pivot
Se il drawable gradient non rende nei RemoteViews (8.7.1) → colore pieno Indigo come sfondo widget.
