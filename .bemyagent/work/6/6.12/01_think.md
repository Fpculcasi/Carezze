# 6.12 — THINK: utenti anonimi non possono condividere né accettare inviti

## Obiettivo
Un utente ospite (anonimo, senza email) deve ricevere un messaggio chiaro che **condividere una Persona e accettare un invito richiede un account con email**, con la via d'uscita «Registrati / Accedi» (collegamento account già esistente: `linkWithEmail`, D-19 lo assumeva ma non lo comunicava ovunque).

## Context Saturation Check
- Stato oggi: il Profilo anonimo (`AnonymousProfileContent`) non mostra né «Riscatta Invito» né alcun avviso; `RedeemInvitationViewModel.lookup` blocca già senza email (messaggio solo se si arriva alla schermata). Condivisione: l'ospite è OWNER delle proprie Persone → vede «Condividi» (dopo 6.11) e «+ Nuovo invito», e `GenerateInvitationViewModel` genera comunque l'invito; le rules di `create` NON richiedono email → buco lato server.
- Punti d'ingresso condivisione: `PersonDetailScreen` («Condividi»), `MembersScreen` («+ Nuovo invito»), route `GenerateInvitation`. Accettazione: `ProfileScreen` → `RedeemInvitation`.
- Collegamento account: `ProfileScreen` ha già `onNavigateToRegister`/`onNavigateToLogin` (root nav in `MainScreen`); `AuthViewModel` collega se l'utente è anonimo. Dopo la registrazione il root naviga a `Main` con `popUpTo(Welcome)` → i ViewModel vengono ricreati (lettura di `currentUser` a init sufficiente).
- Vincoli utente: messaggio UI esplicito; test automatici con terzo utente anonimo (task emulator successivo, non qui).
0 incognite → procedo. Assunzione: «anonimo» = `email` nulla/vuota (stessa definizione di `UserRepositoryImpl`).

## Approaches Considered
1. **(scelta)** Fonte unica `User.canUseInvitations` (= email valorizzata) + `AccountRequiredDialog`/`AccountRequiredNotice` riusabili: dialog quando l'ospite tocca «Condividi» / «+ Nuovo invito», avviso fisso nel Profilo ospite, guardia nei ViewModel (Generate, Redeem) e **rule server-side** su `create` invito (`'email' in request.auth.token`) come difesa in profondità.
2. Nascondere i bottoni all'ospite: scartato, l'utente non capirebbe perché la funzione manca (richiesto un messaggio).
3. Solo guardie nei ViewModel: scartato, nessun messaggio proattivo e nessun percorso verso la registrazione.

## Pre-mortem
- Dialog che porta a Register/Login ma l'utente non torna alla Persona → accettato (dopo link il root riapre `Main`).
- Rule `'email' in request.auth.token` sbagliata sintatticamente → blocca TUTTE le creazioni invito: rischio alto perché non eseguibile qui → forma standard documentata, verifica manuale con Rules Playground (account con email e anonimo) prima del deploy; caveat esplicito.
- Account email non verificato: ha il claim `email` (anche con `email_verified=false`) → può invitare; il flusso `PendingEmailVerification` già blocca l'accesso a Main (non toccato).

## Devil's Advocate
Alternativa: impedire del tutto di creare Persone da ospite. Scartata: cambia il prodotto (modalità ospite offline), fuori scope.

## Fuori scope
Test automatici su emulator con 2 utenti + 1 anonimo (task successivo).
