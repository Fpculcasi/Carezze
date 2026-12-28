# VERIFY — 5.9 Storico completo

## ✅ Validation
- Finestra rimossa: `HistoryViewModel.kt:53` → `from: Instant = Instant.EPOCH`; filtro dosi (`scheduledTime >= from`) e query log attività (`observeActivityLogs(personId, from, to)`) ora senza limite inferiore. Testo vuoto: `HistoryListScreen.kt:80` → "Nessun evento". ✅
- `./gradlew :app:compileDebugKotlin` → `BUILD SUCCESSFUL` (import `ChronoUnit` rimosso, nessun errore). ✅
- `ktlintMainSourceSetCheck` / `ktlintTestSourceSetCheck` → FAILED, ma **pre-esistente**: violazioni in decine di file non toccati (es. `AuthViewModel.kt` 143, `AppNavigation.kt` 28). Le 8 nei miei file sono a righe non modificate (`class-signature` riga 28, `chain-method-continuation` righe 62/70/102 del VM e 96/98/109 della schermata). Non riformattato (surgical scope).
- Non verificato: apertura su device con dati reali, test unitari di `HistoryViewModel` (non esistono).

## Verdetto: PASS_WITH_CAVEATS
Caveat: ktlint rosso repo-wide (da sanare a parte); il listener Firestore ora legge tutti i documenti a ogni apertura dello Storico (costo letture, vedi `specs/pro-tier.md`).
