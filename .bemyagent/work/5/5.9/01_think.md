# THINK — 5.9 Storico completo (rimozione finestra 30 gg)

## Context
- L'utente non vede i dati più vecchi di 30 giorni nello Storico (lista e calendario) e chiede "tutti i dati tornino nell'app". Causa verificata: `HistoryViewModel.kt:54` `from = now − 30gg`, passato a `observeActivityLogs` (query Firestore + Room) e al filtro dosi (riga 81). Nessun dato è cancellato (nessuna TTL su `carezze-prod`, nessun codice di pulizia).

### Context Saturation Check
- [x] File/path target — `ui/history/HistoryViewModel.kt`, `ui/history/HistoryListScreen.kt` (testo vuoto "ultimi 30 giorni")
- [x] Comportamento atteso — storico mostra tutto (ancora nessun limite free/Pro: D-18 è bozza)
- [x] Vincoli — Dashboard 7 gg e `ChartPeriod` restano; surgical scope
- [x] Dipendenze — nessuna nuova
0 incognite → procedo.

## Approaches Considered
- A: `from = Instant.EPOCH` nel ViewModel (1 riga) — il flow Room/Firestore resta invariato.
- B: paginazione "carica altri 30 giorni" (era previsto da 5.5 "lazy load") — più codice, non richiesto.
> Non scartata per sempre: se la lista diventa lenta con anni di dati, rivalutare B.

## Selected Approach & Risks
- A. Costo: low. Rischio: il listener Firestore legge tutti i documenti della Persona a ogni apertura (costo letture, vedi `specs/pro-tier.md`); accettabile ora (pochi dati), da ottimizzare col sync incrementale prima di Pro.

## Pre-mortem
- `to = now` fissato all'avvio del VM: invariato rispetto a prima, nessuna regressione.
- Import `ChronoUnit` resta inutilizzato → ktlint fallisce: rimuoverlo.
- Testo "Nessun evento negli ultimi 30 giorni" diventa falso: cambiato.

## Devil's Advocate
Non toccare l'app e spiegare che i dati ci sono già nei grafici "Tutto": non risolve la richiesta; scartata.
