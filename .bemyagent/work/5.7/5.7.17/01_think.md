# THINK — 5.7.17 Periodo "Tutto" negli altri grafici

## Context
- Solo Peso ha il periodo "Tutto" (`TrendMetric.WEIGHT`, `TrendModels.kt:19-23`). Richiesta utente: aggiungerlo a Temp., Pannolini, Pasti, Sonno, Terapia.
- Il ViewModel già carica tutti i log per `ALL` (`TrendViewModel.kt:86`, `from ?: EPOCH`) e tutte le dosi: serve solo la UI/Builder.

### Context Saturation Check
- [x] File — `ui/trend/TrendModels.kt`, `TrendBuilder.kt`, test `TrendBuilderTest.kt`
- [x] Comportamento — pulsante "Tutto" per ognuna; grafici leggibili con anni di dati
- [x] Vincoli — nessuna nuova dipendenza; il limite free a 30 gg (D-18) non è ancora implementato, quindi "Tutto" mostra tutto
- [x] Dipendenze — nessuna
0 incognite → procedo.

## Problemi trovati leggendo il codice
1. `BuildContext.startDate` per `ALL` usa solo il log di attività più vecchio (`TrendBuilder.kt:377`): per Terapia (dosi) senza log attività → `today` → "Nessuna dose". Va esteso alle dosi.
2. Barre pannolini/pasti: una barra per giorno; con 400+ giorni sono sub-pixel. Con >90 giorni → barre per **settimana (somma)**, finestre da 7 giorni ancorate a oggi.
3. Timeline sonno: una riga da 12dp per giorno → 500 giorni = 6000dp. Con >90 giorni si disegnano solo gli ultimi 90 (statistiche e chip restano su tutto il periodo).

## Approaches Considered
- A (scelta): aggiungere `ALL` + startDate corretto + bucket settimanale barre + cap timeline sonno.
- B: aggiungere solo `ALL` alla lista — banale ma barre illeggibili e Terapia vuota; scartata.
- C: periodi intermedi (90 g, 180 g) anche per gli altri — non richiesto.
> Se EXECUTE trova ostacoli, rivalutare.

## Pre-mortem
- Bucket settimanale cambia la semantica del tooltip/descrizione ("per giorno") → descrizione adattata.
- `days.size` ≤ 90 deve restare identico a prima (test esistenti): bucket solo sopra soglia.
- Headline/stat "Oggi/Ieri/medie" restano calcolati sui giorni, non sui bucket.

## Devil's Advocate
Un'unica vista "riepilogo mensile" per tutti i grafici anziché per-giorno: più coerente ma riscrive i chart; non richiesto.
