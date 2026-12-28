# 6.12 — VERIFY

Verdetto: **PASS_WITH_CAVEATS**

| Criterio (CDM) | Evidenza | Esito |
|---|---|---|
| Test/ktlint/detekt verdi | `./gradlew :app:testDebugUnitTest ktlintCheck detekt` exit 0; XML: 206 test, 0 failures, 0 errors (+5: `UserTest` 3, `GuestInvitationGuardTest` 2) | ✅ |
| Ospite bloccato nei ViewModel senza chiamare i use case | `GuestInvitationGuardTest`: `Redeem.lookup` e `Generate` → `Error(ACCOUNT_REQUIRED_MESSAGE)`, `coVerify(exactly = 0)` sui use case | ✅ |
| 3 punti d'ingresso con avviso | grep: `PersonDetailScreen.kt:147,235` (dialog), `MembersScreen.kt:113,127` (dialog), `ProfileScreen.kt:146` (notice) | ✅ |
| Rules su create invito | `git diff firestore.rules`: solo `+ 'email' in request.auth.token &&` in `create` | ✅ (lettura) |
| Drift | registrazione/collegamento account e riscatto per utenti con email non toccati | ✅ |

## Caveat
1. **UI non vista su device/emulator**: dialog, avviso nel Profilo e raggiungibilità di Registrati/Accedi da PersonDetail/Members compilano e sono collegati in `AppNavigation`, ma non li ho visti girare (nessun test Compose/strumentato).
2. **Rule non eseguita**: `'email' in request.auth.token` blocca tutte le creazioni se sbagliata; da provare nel Rules Playground (utente con email vs anonimo) prima del deploy. AC22 aperto → task emulator con 3 utenti (2 con email + 1 anonimo).
3. Dopo «Registrati» il root riapre `Main` (popUpTo Welcome): l'utente atterra sulla dashboard, non torna alla Persona da cui aveva provato a condividere.
4. `PersonViewModel.canUseInvitations` è letto da `currentUser` a ogni recomposizione, non è un flow: si aggiorna dopo la ricreazione di `Main` (comportamento atteso dopo il collegamento).
