# TASK — 5.7.6: Design system sulle schermate principali

Delivers: aprendo l'app, Home, Persone, Impostazioni/Profilo e Welcome hanno lo stesso look del widget/config (navy→indigo, sky, card arrotondate, avatar con colore Persona), in chiaro e scuro.

## Checklist
- [ ] S1 Tema: `Color.kt` token logo rinominati (Navy/Indigo/Sky/…); `Theme.kt` `ColorScheme` chiaro/scuro completo da `BrandColors`; `dynamicColor` resta off (5.7.1, 5.7.2)
- [ ] S2 `BrandCard` con `onClick` opzionale; (eventuale) `BrandChip`/glass icon button in `BrandComponents.kt`
- [ ] S3 Dashboard: `PersonCard` → `BrandCard` + `PersonAvatar` + chip eventi + bottone "+" glass; `FilterChip`/ricerca allineati
- [ ] S4 Persone: `PersonItem` con `PersonAvatar`; FAB colori brand; stato vuoto
- [ ] S5 Settings/Profile/PersonDetail: sezioni in card tonal, header BrandCard dove c'è un titolo/identità
- [ ] S6 Welcome: sfondo gradient, logo, CTA pill
- [ ] Compila + ktlint/detekt + test JVM
- [ ] Device: screenshot chiaro/scuro Home, Persone, Impostazioni

## CDM (Heavy)
### 🎯 Drift
Modificare ViewModel/domain/navigazione, o migrare le stringhe a `strings.xml`; toccare wizard terapia/`QuickLogSheet` (5.7.7).
### ✅ Validation
- `compileDebugKotlin` OK; ktlint/detekt senza nuove violazioni nei file toccati; `testDebugUnitTest` verde; screenshot device chiaro+scuro delle schermate S3–S6 senza colori fuori palette.
### 🔄 Pivot
Se >2 ostacoli (es. scheme M3 che rompe contrasto in molte schermate) → rivalutare Approach C (solo tema) e rimandare le card custom.
