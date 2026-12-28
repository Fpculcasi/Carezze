# 6.10 — Tasks

Delivers: un utente con account riscatta un codice (anteprima → Accetta) senza permission denied; il creatore vede in tempo reale e in Membri nome, email e data/ora dell'accettazione; il codice è monouso, scade in 24h e può essere annullato.

## Checklist (todo / done / verified)
- [x] 1. `firestore.rules`: invitations (get/list/create/update/delete) + ramo redeem su persons e therapies
- [x] 2. `Invitation` + `usedByName`, `usedByEmail`
- [x] 3. `InvitationRepository`/`Impl`: id=codice, `SecureRandom`, `getInvitation`, `observeInvitation`, `redeemInvitation(+name,+email)`, `cancelInvitation`
- [x] 4. Use case: `RedeemInvitationUseCase` (firma), `GetInvitationUseCase`, `ObserveInvitationUseCase`, `CancelInvitationUseCase`
- [x] 5. ViewModel: `GenerateInvitationViewModel` (live), `RedeemInvitationViewModel` (anteprima/conferma/rifiuta, blocco senza email), `MembersViewModel` (nomi+inviti+annulla)
- [x] 6. Screen: Generate (live), Redeem (3B), Members (1A + dialog Annulla)
- [x] 7. Test: aggiornati Redeem/Generate/Revoke + nuovi (`generateCode` alfabeto, Get/Observe/Cancel use case, mapping inviti→membri)
- [x] 8. Docs: 03-code-map, 05-decisions (nuova D), specs/sharing, 06 plan, adr-invite-flow

## CDM
- 🎯 Drift: toccare logica non-inviti (auth, persone, terapie); aprire `update` persone a non-redeemer; introdurre Cloud Functions/dipendenze.
- ✅ Validation: `./gradlew :app:testDebugUnitTest` verde sui test invitation; `compileDebugKotlin` ok; grep rules mostra ramo redeem + delete solo non usato; review manuale delle rules contro lo scenario redeem (uid non membro, invito valido) e 4 scenari negativi (già usato, scaduto, creatore stesso, aggiunta di altro uid).
- 🔄 Pivot: se obstacles > 2 (es. rules non esprimibili con `getAfter`, compile rotto per refactor firma) → rileggere «Approaches Considered» e proporre alternativa.
