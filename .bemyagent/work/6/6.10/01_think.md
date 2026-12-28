# 6.10 — Fix riscatto invito (permission denied) + inviti monouso tracciati

## Context Saturation Check
- Causa bug: NOTA — `firestore.rules` `persons/{id}` e `therapies/{id}` `update` richiedono `uid in memberIds`; chi riscatta non è ancora membro → transaction `redeemInvitation` negata (verificato: rules righe 33-34 + `addMemberToTarget`).
- Deploy rules: NON eseguibile dall'agente (come 6.8) → l'utente lancia `firebase deploy --only firestore:rules`. Assunzione dichiarata.
- Account anonimo (nessuna email)? Assunzione: per riscattare serve un account con email (altrimenti il creatore non può verificare chi è). Messaggio dedicato. Da confermare in verify.
- Ignoti ≤1 → procedo.

## Decisioni UX (mock `mockups/index.html`, scelte utente)
1A Membri + sezione «Inviti» · 2B Genera live · 3B anteprima+conferma · 4 Annulla invito sì · in più: email del redeemer visibile al creatore (e nell'anteprima: «nome ed email saranno visibili a X»).

## Design
- Doc invito: **ID = codice** → `get` diretto (niente query/index), rules usano `get()/getAfter()`.
- Campi nuovi sull'invito: `usedByName`, `usedByEmail` (scritti dal redeemer nella stessa transaction; `usedAt = request.time`).
- Rules invito: `get` autenticati; `list` solo `createdBy == uid`; `create` con `code == docId`, `used==false`, scadenza ≤ +2gg; `update` solo `used/usedBy/usedByName/usedByEmail/usedAt`, `used==false`, non scaduto, `usedBy == uid`, `usedByEmail == auth.token.email`, redeemer ≠ creatore; `delete` solo creatore e `used==false`.
- Rules target (persona/terapia): ramo redeem = l'update aggiunge SOLO `auth.uid` come EDITOR + `redeemedInvitationId`; `getAfter(invito).used && usedBy==uid`; `get(invito)` non usato, non scaduto, `targetId` (e `personId`) coerenti, tipo giusto.
- Client: `generateCode` con `SecureRandom` + alfabeto senza caratteri ambigui (0/O, 1/I); `redeemInvitation(code,userId,userName,userEmail)`; `getInvitation(code)` per anteprima; `observeInvitation(code)` per 2B; `cancelInvitation(code)`.
- UI: `GenerateInvitationScreen` (live), `RedeemInvitationScreen` (3B), `MembersScreen` (1A: nomi, email, data, inviti con Annulla).

## Approaches Considered
1. **Rules con `getAfter` + `redeemedInvitationId` sul doc target (scelta)** — Spark, atomico, no server.
2. Cloud Function callable — scartata (D-15).
3. Collection `memberships` separata — refactor dei listener `memberIds`, troppo invasivo.

## Pre-mortem
- `getAfter` non vede la write dell'invito → stessa transaction = commit atomico, valido; verifica in emulator/console post-deploy.
- Vecchi inviti con ID random non più riscattabili → accettato (24h di vita).
- `redeemedInvitationId` rompe i mapper Person/Therapy → verificare che leggano campi espliciti.
- `auth.token.email` assente/diverso (provider) → il redeem fallirebbe: usare la stessa fonte (`FirebaseUser.email`) lato client.

## Devil's Advocate
Aprire `update` a ogni autenticato: banale ma chiunque si auto-aggiunge a qualunque Persona. Scartata.
