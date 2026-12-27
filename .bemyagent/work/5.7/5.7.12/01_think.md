# THINK — Task 5.7.12 (assorbe 5.7.13 e 5.7.14): Grafici, schermata «Andamento», tile Dashboard

## Context
- 5.7.10/5.7.11 pronti: `ActivityStats` (serie, aggregazioni, aderenza) + `ChartColors`. Scelto in 5.7.9: card B (Brand Gradient) + Layout 1 (tab metriche) + tile C (sparkline).
- Componenti, schermata e tile sono un'unica fetta verticale (i componenti da soli non sono dimostrabili): un solo leaf, 5.7.13/5.7.14 consegnati qui.
- Stile B ora è theme-aware (5.7.15): colori serie/griglia/tooltip devono dipendere da `LocalDarkTheme` (gradient chiaro vs scuro).

### Context Saturation Check
- [x] Target — `ui/components/charts/`, `ui/trend/` (schermata + VM + builder puro), `AppNavigation`, `PersonDetailScreen`, `DashboardScreen`
- [x] Unità — utente ha solo `temperatureUnit`; peso sempre kg, altezza cm (inferenza: nessuna preferenza peso nel modello `User`)
- [x] Dashboard — tile mostrati quando è visibile UNA sola Persona (1 sola in totale o filtro attivo) per non caricare N×(serie 90 gg); con più Persone l'accesso è dal dettaglio Persona (scelta mia, da validare)
- [x] Dipendenze — nessuna (Canvas Compose, `rememberTextMeasurer`)
0 non spuntati → procedo.

## Approaches Considered
- A: Canvas custom (decisione 5.7.10) + builder puro `TrendBuilder` (dati → `TrendContent` testabile JVM) + ViewModel sottile. **Scelta**.
- B: libreria Vico — scartata in 5.7.10.
- C: logica di formattazione nei composable — non testabile, scartata.

## Pre-mortem
1. Tooltip/selezione con gesture in `LazyColumn`/scroll verticale (conflitto drag orizzontale) → `detectHorizontalDragGestures` + tap, non intercetta lo scroll verticale.
2. Periodo "Tutto" = `Instant.EPOCH` → query Firestore/Room pesante: la query parte dal log più vecchio solo per il peso; per gli altri periodi max 30 gg.
3. Sonno a cavallo di mezzanotte / start senza end → già gestito in `ActivityStats`; la timeline deve usare gli stessi intervalli (`sleepIntervals` condiviso).
4. Colori illeggibili su gradient chiaro → palette dedicata `ChartPalette` per tema chiaro/scuro, verifica a schermo.

## Devil's Advocate
Una sola schermata scrollabile con tutti i grafici (Layout 2): scartato dall'utente (Layout 1).

## Verification Plan
- compile + detekt/ktlint sulle righe nuove; test JVM `TrendBuilderTest` (+ segmenti sonno); install e screenshot (chiaro/scuro) di Andamento e tile Dashboard quando il telefono è sbloccato.
