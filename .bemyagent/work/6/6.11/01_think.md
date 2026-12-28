# 6.11 — THINK: solo OWNER gestisce accessi (`members`) e invita

## Obiettivo
Chiudere il debito noto di 6.10: oggi ogni membro (anche EDITOR) può fare `update` libero su `persons/{id}` e `therapies/{id}`, quindi può riscrivere `members`/`memberIds` e promuoversi OWNER o aggiungere chiunque. Regola voluta: **solo l'OWNER cambia gli accessi e crea inviti**; l'EDITOR modifica solo i dati.

## Context Saturation Check
- Chi scrive `members`/`memberIds`/`redeemedInvitationId` nel codice? → noto: `InvitationRepositoryImpl.addMemberToTarget` (riscatto, non membro), `revokeInternal` (revoca, UI già gated `isOwner`), create persona/terapia (create, non update). `updatePerson`/`updateTherapy` usano `set(merge)` solo su name/nickname/updatedAt/startDate/… (letto).
- Inviti: `create` già richiede OWNER del target (rules 6.10). Il bottone «Condividi» in `PersonDetailScreen` è però visibile a tutti → EDITOR vede un flusso che finisce in permission denied. → da nascondere.
- Chi è OWNER di una terapia creata da un EDITOR della persona? Il creatore (members[uid]=OWNER sulla terapia), non l'OWNER persona. → l'OWNER persona deve poter gestire anche gli accessi delle terapie (vecchio comportamento: qualsiasi membro persona poteva).
- Emulator/rules test nel repo: assente (non verificabile qui) → assunzione esplicita: verifica per lettura + Rules Playground; l'automazione con emulator è un task a parte.
0 incognite bloccanti → procedo.

## Approaches Considered
1. **(scelta) Rules: campi di accesso protetti da `affectedKeys().hasAny(['members','memberIds','createdBy','redeemedInvitationId'])`**: i membri aggiornano il resto; chi tocca quei campi deve essere OWNER (persona; per terapie OWNER terapia o OWNER persona) oppure passare dal ramo riscatto (`addsOnlySelfAsEditor` + `isValidRedeem`, invariato).
2. Spostare i ruoli in una subcollection `members/` con regole per-doc: più sicuro ma migrazione dati + query `memberIds` da riscrivere → scartato (fuori scope, D-15).
3. Cloud Function per revoca/invito: vietata (D-15, Spark).

## Pre-mortem
- La revoca dell'OWNER smette di funzionare (update su `members`/`memberIds`) → il ramo owner permette ogni campo; verifico nel diff delle rules.
- `members[uid]` su chiave assente → errore nelle rules → uso `.get(uid, null)`.
- Una `set(merge)` di `updatePerson`/`updateTherapy` tocca `createdBy`/`members` → già verificato: no.

## Devil's Advocate
Alternativa radicale: nessun filtro per campo, ma UI-only gating. Scartata: il gating UI non protegge da client modificati; il bug è proprio nelle rules.

## Fuori scope
Blocco utenti anonimi in UI (task 6.12), test automatici con emulator (task successivo).
