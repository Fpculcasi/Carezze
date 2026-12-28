# 6.11 — VERIFY

Verdetto: **PASS_WITH_CAVEATS**

| Criterio (CDM) | Evidenza | Esito |
|---|---|---|
| Test/ktlint/detekt verdi | `./gradlew :app:testDebugUnitTest ktlintCheck detekt` exit 0; XML: 201 test, 0 failures, 0 errors (+3 `PersonTest`) | ✅ |
| Rules: membro non tocca accessi | `git diff firestore.rules`: update persons/therapies → `... && !touchesAccess()` con `hasAny(['members','memberIds','createdBy','redeemedInvitationId'])` | ✅ (lettura) |
| Rules: OWNER può ancora revocare | ramo `members.get(uid, null) == 'OWNER'` (persona) e `OWNER` terapia / `isPersonOwner` (terapie), nessun filtro campi | ✅ (lettura) |
| Ramo riscatto intatto | `addsOnlySelfAsEditor()`/`isValidRedeem` non modificati nel diff | ✅ |
| Drift | `updatePerson`/`updateTherapy` non toccano campi di accesso (letto) | ✅ |

## Caveat
1. **Rules non eseguite** (nessun emulator nel repo): sintassi (`Map.get(key, default)`, `hasAny`) e scenari negativi (EDITOR si promuove / aggiunge uid) solo ragionati. AC17 aperto → task emulator.
2. Rules da deployare (`firebase deploy --only firestore:rules`).
3. Vincolo `ownerKeepsAccess()` aggiunto: l'OWNER non può degradare sé stesso né uscire da `memberIds` (stesso caveat 1: non eseguito su emulator).
4. Un OWNER persona ora può modificare gli accessi delle terapie create da un EDITOR (scelta voluta; prima poteva qualsiasi membro).
