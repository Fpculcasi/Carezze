# 6.11 — Tasks

Delivers: un EDITOR non può più modificare `members`/`memberIds` (né promuoversi OWNER né aggiungere persone) né vede «Condividi»; l'OWNER continua a invitare e revocare.

## Checklist (todo / done / verified)
- [x] 1. `firestore.rules`: helper `touchesAccess()`, `isPersonOwner`; `persons` e `therapies` update → membri solo campi dati, accesso solo OWNER, ramo riscatto invariato
- [x] 2. `Person.isOwner(userId)` (domain) + `PersonViewModel.currentUserId`
- [x] 3. `PersonDetailScreen`: «Condividi» visibile solo all'OWNER (`canInvite`)
- [x] 4. Test: `PersonTest` (isOwner) + test UI-logic esistenti verdi
- [x] 5. Docs: 05-decisions (D-20), 03-code-map, specs/sharing (AC), 06 plan (6.11)

## CDM
- 🎯 Drift: cambiare il flusso di riscatto (`isValidRedeem`, `addsOnlySelfAsEditor`) o la revoca lato client; toccare i campi dati ammessi ai membri.
- ✅ Validation: `./gradlew :app:testDebugUnitTest ktlintCheck detekt` verdi; diff rules mostra: update membro vieta `members/memberIds/createdBy/redeemedInvitationId`, OWNER (persona, o OWNER terapia/persona per terapie) li può modificare, ramo riscatto intatto; limite dichiarato: rules non eseguite (nessun emulator nel repo).
- 🔄 Pivot: obstacles > 2 (es. rules non esprimibili o `updatePerson`/`updateTherapy` toccano campi di accesso) → rileggere «Approaches Considered».
