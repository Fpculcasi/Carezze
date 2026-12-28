# TASKS — 5.9 Storico completo (rimozione finestra 30 gg)

**Delivers:** Storico (lista e calendario) di una Persona mostra tutti i Log di Attività e di Farmaco, non solo gli ultimi 30 giorni.

- [ ] 1. `HistoryViewModel`: `from = Instant.EPOCH`, rimuovere import `ChronoUnit` se inutilizzato
- [ ] 2. `HistoryListScreen`: testo vuoto → "Nessun evento"
- [ ] 3. `03-code-map.md` (riga indici "feed cronologico 30gg") e `05-decisions-and-issues.md` (nota finestra 30gg) allineati
- [ ] 4. Riga 5.9 in `06-implementation-plan.md`

## CDM (Standard → ✅ Validation)
✅ Validation: `grep "30" HistoryViewModel.kt HistoryListScreen.kt` senza finestra; `:app:compileDebugKotlin` e `:app:ktlintCheck` verdi.
