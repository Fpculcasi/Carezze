# Condivisione & Inviti
**Status**: done (2026-09-15)

## Descrizione
Sistema che permette a un Utente (OWNER) di condividere una Persona o una Terapia con un altro Utente tramite codice alfanumerico 8 char o QR code. L'invito è monouso, scade dopo 24h, e la validazione avviene tramite Firestore transaction atomica lato client (D-08/D-15 — no Cloud Functions). L'accesso può essere revocato con cascade client-side sui dati del membro rimosso.

## Acceptance Criteria
- [x] AC1: L'OWNER di una Persona può generare un Invito (codice 8 char + QR bitmap) e condividerlo via Intent Android — `GenerateInvitationScreen.kt` + `GenerateInvitationViewModel.kt`; icona Share in `PersonDetailScreen`
- [x] AC2: L'invito è monouso e scade dopo 24h — un codice già usato o scaduto restituisce errore esplicito all'utente — `validateInvitation()` in `InvitationRepositoryImpl` + messaggi leggibili in `RedeemInvitationViewModel`
- [x] AC3: L'Utente B che riscatta un codice valido diventa EDITOR della Persona o Terapia — `RedeemInvitationScreen.kt` (input manuale); transaction Firestore aggiunge uid a `members` + `memberIds`; snapshot listener propaga
- [x] AC4: L'OWNER può revocare l'accesso di un Membro; la revoca cancella i dati del membro (cascade client-side) — `revokeAccess` in `InvitationRepositoryImpl`: transaction + batch delete `activityLogs`/`medicationLogs`
- [x] AC5: Schermata Gestione Membri mostra la lista degli EDITOR con pulsante revoca + dialog di conferma — `MembersScreen.kt` + `MembersViewModel.kt`
- [x] AC6: Le Firestore Security Rules impediscono a un non-membro di leggere/scrivere dati altrui — `firestore.rules` aggiornato (therapy-level sharing + invitations create/update restricted)
- [x] AC7: I use case domain (Generate, Redeem, Revoke, Observe) sono coperti da test unitari JVM puri — 14 test totali M6 (8 use case + 6 repository helpers)

## Evoluzione 6.10 (D-19) — inviti tracciati
**Status**: implementato, in attesa di deploy rules + verifica su device

- [x] AC8: il riscatto non dà più `PERMISSION_DENIED` — ramo «redeem» nelle rules di `persons`/`therapies` (`isValidRedeem` + `addsOnlySelfAsEditor`, `firestore.rules`)
- [x] AC9: il codice è temporaneo (24h, enforced anche dalle rules via `request.time`) e monouso (`used` + transaction); doc id = codice; `SecureRandom` — `InvitationRepositoryImpl`
- [x] AC10: chi condivide vede chi ha accettato, con nome, **email** e data/ora: in tempo reale su «Condividi Persona» (`GenerateInvitationViewModel` ascolta l'invito) e in «Membri» (membri arricchiti + sezione Inviti) — `MembersViewModel.buildMemberItems/buildInviteItems`
- [x] AC11: chi riceve vede un'anteprima (invitante + Persona, nome ed email che condividerà) e conferma; «Rifiuta» non consuma il codice — `RedeemInvitationViewModel.lookup/confirm`
- [x] AC12: il creatore può annullare un invito non usato (`delete` rule + dialog) — `CancelInvitationUseCase`
- [ ] AC13: verifica end-to-end su device/emulator con rules deployate (2 account) — **non eseguibile dall'agente**

Limiti noti: serve un account con email (anonimo bloccato con messaggio); inviti pre-6.10 non riscattabili; solo Persona (la UI non genera inviti Terapia, le rules li supportano).

## Evoluzione 6.11 (D-20) — solo OWNER gestisce gli accessi
**Status**: implementato, in attesa di deploy rules + verifica

- [x] AC14: un EDITOR non può modificare `members`/`memberIds`/`createdBy`/`redeemedInvitationId` di Persona né Terapia (`touchesAccess()` in `firestore.rules`); può ancora modificare i dati (nome, nickname, terapia)
- [x] AC15: solo l'OWNER invita: rules `create` invito già richiedono OWNER del target; UI «Condividi» in `PersonDetailScreen` solo per OWNER — `Person.isOwner`, `PersonTest` (3 test)
- [x] AC16: l'OWNER può ancora revocare (update `members`/`memberIds`) ma non può togliersi il ruolo (`ownerKeepsAccess()`) e il riscatto non cambia (`addsOnlySelfAsEditor` + `isValidRedeem` invariati) — lettura rules; **non eseguito su emulator**
- [ ] AC17: scenari negativi su rules eseguiti (EDITOR che si promuove, EDITOR che aggiunge un uid) — richiede il task emulator

## Evoluzione 6.12 (D-21) — ospite non condivide né accetta inviti
**Status**: implementato, in attesa di deploy rules + verifica su device

- [x] AC18: `User.canUseInvitations` (email valorizzata) è la fonte unica — `UserTest` (3 test)
- [x] AC19: da ospite, «Condividi» (Dettaglio Persona) e «+ Nuovo invito» (Membri) mostrano `AccountRequiredDialog` con «Registrati»/«Accedi»; il Profilo ospite mostra `AccountRequiredNotice` — `AccountRequired.kt`, `PersonDetailScreen`, `MembersScreen`, `ProfileScreen`
- [x] AC20: `GenerateInvitationViewModel` e `RedeemInvitationViewModel` rifiutano l'ospite senza chiamare i use case — `GuestInvitationGuardTest` (2 test)
- [x] AC21: rules `create` invito richiede `'email' in request.auth.token` — `firestore.rules` (**non eseguito su emulator**)
- [ ] AC22: verifica su device (ospite vede dialog/avviso; dopo la registrazione condivide) e rule provata con 3 utenti (2 con email + 1 anonimo) — task emulator

## Firestore Security Rules — Evoluzione per M6

Le rules MVP usano accesso person-level per therapies (vedi D-17). Per supportare therapy-level sharing, le rules dovranno evolvere così:

**Therapy read/update (attuale MVP):**
```
allow read, update: if isAuthenticated() &&
    request.auth.uid in get(/databases/$(database)/documents/persons/$(personId)).data.memberIds;
```

**Therapy read/update (M6 — share therapy-level):**
```
allow read, update: if isAuthenticated() && (
    request.auth.uid in get(/databases/$(database)/documents/persons/$(personId)).data.memberIds ||
    request.auth.uid in resource.data.memberIds
);
```

**MedicationLogs read/create/update (M6):**
```
allow read, create, update: if isAuthenticated() && (
    request.auth.uid in get(/databases/$(database)/documents/persons/$(personId)/therapies/$(therapyId)).data.memberIds ||
    request.auth.uid in get(/databases/$(database)/documents/persons/$(personId)).data.memberIds
);
```
Nota: 2 `get()` per operazione medicationLog — accettabile per il volume atteso, ma da monitorare.

**`redeemInvitation` dovrà scrivere:**
- Share Persona → aggiungi uid a `person.members` (Map) + `person.memberIds` (Array)
- Share Terapia → aggiungi uid a `therapy.members` (Map) + `therapy.memberIds` (Array); NON scrivere su person

## Note implementazione — Invito (ADR)
> ✅ Inconsistenza risolta (2026-09-15): `adr-invite-flow.md` aggiornato a Opzione A (Firestore transaction client-side), allineato a D-08/D-15. Task 6.2/6.3 implementati con questo approccio.

## Open Questions
- Nessuna open question bloccante.