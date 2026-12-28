# TASK — 8.5: Configurazione Persona/Terapia al pinning

Delivers: Configurazione Persona/Terapia al pinning — funzionante end to end dal widget sulla home screen (logica coperta da test JVM).

## Checklist
- [x] Implementazione: WidgetConfigActivity.kt (APPWIDGET_CONFIGURE, widgetFeatures=reconfigurable), WidgetStateStore/WidgetConfig (stato Glance Preferences per istanza), WidgetDataSource.persons/activeTherapies
- [x] Test: build + manifest merge (UI non testata su device)

## CDM
### ✅ Validation
- `testDebugUnitTest` verde, `assembleDebug` OK, merged manifest valido
