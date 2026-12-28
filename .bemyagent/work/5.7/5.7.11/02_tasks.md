# TASK — 5.7.11: Aggregazioni dominio per i grafici

Delivers: dato un elenco di log, le funzioni restituiscono serie/conteggi/ore/aderenza pronti per i componenti grafici, verificati da test JVM.

## Checklist
- [ ] `ChartPeriod` (7/30/90/180 giorni, Tutto) + `SeriesPoint`, `SeriesSummary`
- [ ] `weightSeries`/`heightSeries`/`temperatureSeries` con conversione unità, ordinate per tempo
- [ ] `diapersPerDay`, `mealsPerDay` (giorni senza eventi = 0)
- [ ] `sleepPerDay` (notte 20–08 / pisolini, spezzato a mezzanotte)
- [ ] `adherence` (taken/skipped/missed, percentuale)
- [ ] `summarize(series)` (min/max/media/ultimo/delta)
- [ ] Test JVM per ogni funzione + casi limite
- [ ] ktlint/detekt puliti sui nuovi file

## CDM (Standard)
### ✅ Validation
`:app:testDebugUnitTest` verde con i nuovi test; ktlint/detekt senza violazioni nei file nuovi.
