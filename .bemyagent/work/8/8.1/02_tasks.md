# TASK — 8.1: Setup Glance + configurazione AppWidget provider

Delivers: dopo l'installazione, "Carezze" compare nel picker dei widget Android e il widget placeholder può essere aggiunto alla home screen.

## Checklist
- [x] **Gate**: dipendenza Glance 1.2.0 approvata dall'utente ("continue, don't ask approve anymore")
- [x] `gradle/libs.versions.toml` — `glance = "1.2.0"`; librerie `androidx-glance-appwidget`, `androidx-glance-material3`
- [x] `app/build.gradle.kts` — `implementation` dei due artefatti
- [x] Build isolata (`:app:compileDebugKotlin`) per validare compatibilità versioni
- [x] `res/xml/{therapy,diaper,meal}_widget_info.xml` (variato rispetto al piano: 3 provider invece di 1 placeholder) — `appwidget-provider` (minWidth/minHeight, `updatePeriodMillis`, `initialLayout`, `description`, `resizeMode`)
- [x] initialLayout `@layout/glance_default_loading_layout` (fornito da Glance) + stringhe descrizione widget in `strings.xml`
- [x] `widget/WidgetEntryPoint.kt` — `@EntryPoint @InstallIn(SingletonComponent)` (esposizione repository/use case necessari a 8.2+; per ora vuoto di dati)
- [x] `widget/{Therapy,Diaper,Meal}Widget.kt` (variato: widget reali, nessun placeholder) con `GlanceTheme`
- [x] `widget/WidgetReceivers.kt` — 3 `GlanceAppWidgetReceiver`
- [x] `AndroidManifest.xml` — `<receiver>` exported=true + intent-filter `APPWIDGET_UPDATE` + meta-data provider
- [x] Aggiornare `03-code-map.md` (sezione Widget) + `05-decisions-and-issues.md` (se emergono gotcha)

## CDM
### 🎯 Drift
Implementare logica dati/azioni dei widget (spetta a 8.2–8.5) o refactor non legato a Glance.
### ✅ Validation
- `compileDebugKotlin` + `testDebugUnitTest` verdi; detekt/ktlint: nessuna violazione nei file `widget/` (il repo ha violazioni preesistenti)
- `assembleDebug` OK; merged manifest contiene i 3 `*WidgetReceiver` + `android.appwidget.provider` (grep)
- `grep` conferma `EntryPointAccessors`/`@EntryPoint` in `widget/`
### 🔄 Pivot
Se la build fallisce per incompatibilità Glance ↔ Kotlin/AGP/Compose BOM (obstacleThreshold=2): STOP, provare Glance 1.1.x o Approccio A (vedi 01_think).
