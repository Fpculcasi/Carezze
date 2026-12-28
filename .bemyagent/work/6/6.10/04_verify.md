# 6.10 — VERIFY

Verdict: **PASS_WITH_CAVEATS**

| Criterio (CDM) | Evidenza | Esito |
|---|---|---|
| Unit test verdi | `./gradlew :app:testDebugUnitTest` → exit 0; somma dei `TEST-*.xml`: 198 test, 0 failures, 0 errors (invitation: 26+3+3+2+5+2+3+2+8) | ✅ |
| Compila (main+test, Compose) | stesso run (i test richiedono compileDebugKotlin) | ✅ |
| Lint | `./gradlew ktlintCheck detekt` → exit 0 dopo `ktlintFormat` + fix `require`/`check` | ✅ |
| Rules: ramo redeem + delete solo non usato | rilettura `firestore.rules`: `isValidRedeem`/`addsOnlySelfAsEditor` su persons e therapies; `delete` = creatore && `used==false` | ✅ (revisione manuale) |
| Scenari negativi rules | già usato (`before.used==false`), scaduto (`request.time < before.expiresAt`), creatore stesso (`createdBy != uid`), aggiunta di altro uid (`hasOnly([auth.uid])` + `memberIds == concat([uid])`) — ragionati sul testo delle rules | ⚠️ non eseguiti (nessun emulator/rules test nel repo) |
| Scope | `git status`: solo file `ui/invitation`, domain/data invitation, nav, rules, test, docs | ✅ |

## Caveat (da decidere/eseguire dall'utente)
1. **Rules da deployare**: `firebase deploy --only firestore:rules` — senza deploy il fix NON ha effetto (e la nuova app non è compatibile con le vecchie rules: `list`/`get`/create con id=codice).
2. **Verifica end-to-end su device non fatta** (2 account, rules deployate). Punti da guardare: `getAfter` nella transaction; `request.auth.token.email` == `FirebaseUser.email` (case); sintassi rules (`firebase deploy` la valida, `Rules Playground` per i casi negativi).
3. Account anonimi non possono riscattare (messaggio dedicato): assunzione mia, da confermare.
4. Inviti pre-6.10 (id casuale) non riscattabili: scadono entro 24h.
5. Debito preesistente non toccato: ogni membro può fare `update` generico su `persons` (anche `members`).
