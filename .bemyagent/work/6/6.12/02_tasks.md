# 6.12 — Tasks

Delivers: un utente ospite che tocca «Condividi», «+ Nuovo invito» o guarda il Profilo vede che servono un account con email, con scorciatoie «Registrati/Accedi»; non può né generare né accettare inviti (UI, ViewModel e rules).

## Checklist (todo / done / verified)
- [x] 1. `User.canUseInvitations` (domain) + messaggi/`AccountRequiredDialog`/`AccountRequiredNotice` (`ui/invitation/AccountRequired.kt`)
- [x] 2. Guardie ViewModel: `GenerateInvitationViewModel` (prima di generare), `RedeemInvitationViewModel` (messaggio unificato)
- [x] 3. `PersonDetailScreen` + `PersonViewModel`: «Condividi» da ospite → dialog
- [x] 4. `MembersScreen` + `MembersViewModel`: «+ Nuovo invito» da ospite → dialog
- [x] 5. `ProfileScreen` ospite: avviso «Condivisione e inviti»
- [x] 6. `AppNavigation`: collegare `onNavigateToLogin/Register` a PersonDetail e Members
- [x] 7. `firestore.rules`: `create` invito richiede `'email' in request.auth.token`
- [x] 8. Test: `User.canUseInvitations`, `RedeemInvitationViewModel`/`GenerateInvitationViewModel` guardia ospite
- [x] 9. Docs: 05-decisions (D-21), 03-code-map, specs/sharing (AC18+), 06 plan (6.12)

## CDM
- 🎯 Drift: cambiare il flusso di registrazione/collegamento, vietare la creazione di Persone da ospite, toccare il riscatto per utenti con email.
- ✅ Validation: `./gradlew :app:testDebugUnitTest ktlintCheck detekt` verdi; test: ospite → `Redeem.lookup` e `Generate` restituiscono `Error(ACCOUNT_REQUIRED_MESSAGE)` senza chiamare i use case; grep mostra i 3 punti d'ingresso (Persona, Membri, Profilo) con avviso; diff rules su `create` invito. Limite dichiarato: UI non vista su device, rules non eseguite.
- 🔄 Pivot: obstacles > 2 (es. navigazione verso Register non raggiungibile da PersonDetail/Members, firma ViewModel che rompe test) → rileggere «Approaches Considered».
