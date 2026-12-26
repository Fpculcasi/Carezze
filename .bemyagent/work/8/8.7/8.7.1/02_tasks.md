# TASK — 8.7.1: Widget in stile B

Delivers: i tre widget sulla home mostrano lo stile Brand Gradient (gradient navy→indigo, tile glass, azione sky) con le stesse azioni di prima.

## Checklist
- [ ] `WidgetUi.kt`: `WidgetSurface` (gradient drawable), header (kind MAIUSC sky + Persona + cerchio emoji), `ActionTile`, `PrimaryTile`, `Chip`, `FeedbackLine`, `UnconfiguredContent(kind)`
- [ ] `TherapyWidget`: orario grande + chip countdown (corallo se in ritardo) + tile «Preso»
- [ ] `DiaperWidget`/`MealWidget`: 3 `ActionTile` con emoji
- [ ] stringa/emoji nei `res/values/strings.xml` se servono
- [ ] test 149 verdi, assembleDebug, installDebug, screenshot

## CDM (Heavy)
### 🎯 Drift
Cambiare state/azioni/`WidgetActions`, `NextDoseCalculator` o la config; aggiungere dipendenze.
### ✅ Validation
- `testDebugUnitTest` verde; `assembleDebug` OK; screenshot adb dei widget con gradient e tile visibili; tap su tile registra (feedback line).
### 🔄 Pivot
Se gradient/alpha non rendono su RemoteViews → sfondo colore pieno Indigo + tile colore pieno (pivot a stile B "flat"), riportare all'utente.
