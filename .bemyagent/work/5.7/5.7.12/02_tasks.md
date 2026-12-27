# TASKS — 5.7.12 (+5.7.13, 5.7.14)

Delivers: dalla Dashboard (tile con sparkline) o dal dettaglio Persona si apre «Andamento», dove con le tab Peso/Temp./Pannolini/Pasti/Sonno/Terapia si vedono grafico, statistiche e ultime letture nel periodo scelto, in stile Brand Gradient chiaro/scuro.

## Checklist
- [x] `domain/usecase/stats`: `sleepIntervals` condiviso + `SleepSegments.perDay` (segmenti notte/pisolino per la timeline) + test
- [x] `ui/components/charts/ChartPalette.kt` (colori per tema) + `LineChart`, `StackedBarChart`+`ChartLegend`, `SleepTimeline`, `AdherenceDots`, `Sparkline`, `PeriodSelector` + `@Preview`
- [x] `ui/trend/TrendBuilder.kt` (puro) + `TrendBuilderTest`
- [x] `ui/trend/TrendViewModel.kt` + `TrendScreen.kt` (tab, periodo, card B, statistiche, lista letture)
- [x] Route `Trend(personId, metric)` in `AppNavigation` + entry da `PersonDetailScreen`
- [x] Tile Dashboard (`TrendTilesViewModel`, `PersonTrendTiles`) in `DashboardScreen` quando 1 sola Persona è visibile
- [x] compile, test JVM, ktlint/detekt righe nuove, install
- [x] Aggiornare 03-code-map, 05-decisions, 06-plan, 04_verify

## CDM
- 🎯 Drift: dipendenze esterne per i grafici; logica di formattazione nei composable; tocco a schermate fuori da PersonDetail/Dashboard/AppNavigation; scope creep (percentili OMS, export).
- ✅ Validation: `:app:compileDebugKotlin` OK; `:app:testDebugUnitTest` OK con i test nuovi; detekt/ktlint senza violazioni sulle righe nuove; `installDebug` OK; (device) Andamento apre e mostra grafici in chiaro/scuro.
- 🔄 Pivot: se >2 ostacoli (es. gesture/Canvas che non rendono, query «Tutto» troppo lente) → rivalutare «Approaches Considered» (libreria Vico / limitare periodi).
