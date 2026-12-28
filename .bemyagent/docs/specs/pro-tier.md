# Piano Free/Pro — storico a 30 giorni e codici una tantum
**Status**: specced (2026-12-27) — piano in `06-implementation-plan.md` M11; decisione D-18

## Descrizione
Ogni Persona ha uno storico cloud limitato a **30 giorni**. Il proprietario (OWNER) può sbloccare lo storico illimitato **per singola Persona** e aggiungere Persone oltre il limite di **3** per Utente (create + condivise), con **codici una tantum** ("per sempre") inseriti in Impostazioni o nell'ultimo step del wizard di primo avvio. I codici sono il primo mattone di un pagamento reale (fase 2). Le funzioni di sicurezza (promemoria farmaci, condivisione, widget) restano sempre gratuite.

## Modello
- **Free**: max 3 Persone accessibili (`User.personAccess.size`), ognuna con storico 30 gg.
- **Codice `EXTRA_PERSON`**: +1 Persona oltre il limite (nasce con storico 30 gg). **Codice `UNLOCK_HISTORY`**: storico illimitato per una Persona scelta al riscatto. Entrambi permanenti, acquistabili più volte.
- Sblocco = `persons/{id}.fullHistory = true`, effettuato dall'OWNER, vale per tutti i Membri. Slot = `entitlements/{uid}.extraPersonSlots` (`maxPersons = 3 + extra`).
- I log già scaduti non tornano: dirlo in UI prima dello sblocco.

## Dati ed enforcement
| Cosa | Meccanismo | Forza |
|---|---|---|
| Retention 30 gg | `expireAt = timestamp + 30gg` sui log (`activityLogs`, `medicationLogs`) di Persone non sbloccate; TTL policy in `firestore.indexes.json` (`fieldOverrides` `ttl: true`) | server-side |
| Sblocco | `fullHistory` → niente `expireAt`; batch rimuove `expireAt` dai log esistenti | server-side (Rules) |
| Entitlement | `entitlements/{uid}`, `proCodes/{code}` (`kind`, `used`, `usedBy`, `usedAt`): scrivibili solo dalla transazione di riscatto (Rules `getAfter()`); `users/{uid}` NON contiene entitlement (è scrivibile dall'utente) | server-side |
| Tetto Persone | controllo in `CreatePersonUseCase`/`RedeemInvitationUseCase` (le Rules non contano documenti) | **solo client** (aggirabile da un fork: accettato) |
- Invito con tetto raggiunto: l'invito **non** viene consumato (controllo prima di marcarlo `used`).
- Utenti con >3 Persone (grandfathering): nessuna rimozione, solo nuove aggiunte bloccate.
- Log esistenti (senza `expireAt`): backfill con data di grazia di 30 gg annunciata in-app (task 11.11), poi scadono come gli altri.
- Acquisto legato all'uid: l'utente anonimo va invitato a collegare un account prima di riscattare (`linkWithCredential`, D-03).
- Piano Spark (D-15) in fase 1: nessuna Cloud Function. Pagamento reale = fase 2 (Blaze + Play Billing, ADR che supersede D-15, M12).

## Call to action (visibili, non invasive: mai popup bloccanti, mai countdown ansiogeni)
1. **Home, `PersonCard`**: chip "⏳ Storico 30 gg" / "∞ Storico completo"; tocco → sheet con spiegazione, campo codice.
2. **Aggiunta oltre il limite** ("+" in Home, `PersonListScreen`, "Riscatta invito"): sheet "Hai 3/3 Persone" + "Ho un codice"; riga "Persone: 3/3" in `PersonListScreen`.
3. **Grafici/Storico**: periodi >30 gg con lucchetto per Persone limitate (`PeriodSelector`).
4. **Impostazioni**: card "Carezze Pro" con campo codice, Persone con stato storico, slot usati.
5. **Un solo avviso per Persona**, ~7 gg prima della scadenza, dismissibile (snackbar con azione "Opzioni").
6. **Wizard di primo avvio** (dopo l'auth, flag `users/{uid}.onboardingDoneAt`; riusa `StepIndicator`/`PillButton`): 1 cos'è Carezze+privacy · 2 crea prima Persona o riscatta invito · 3 notifiche/widget (opz.) · 4 **piano storico** (free = 3 Persone × 30 gg, "Ho un codice" e "Decido dopo" con pari peso).

## Prezzi (ipotesi da validare: IVA 22% inclusa, commissione Play 15% da verificare)
Storico illimitato 1 Persona €4,99 (netto ~€3,48) · Persona extra €2,99 (~€2,08) · pacchetto €5,99 (~€4,18). Una tantum (non ricorrente): un abbonamento che scade riporterebbe i dati sanitari a 30 gg → ostile e rischio GDPR. Stima ricavo: ~€157 netti ogni 1.000 installazioni (conversione 3% ipotizzata, 1,5 acquisti/pagante). Costi Firestore per Persona trascurabili **solo con sync incrementale** (letture): senza, ~$1/mese per Persona a 10 anni di dati.

## Acceptance Criteria
- [ ] AC1: log di Persone non sbloccate scritti con `expireAt = timestamp + 30 gg` (activity e medication); Persone `fullHistory` senza `expireAt` — test JVM sul mapping di scrittura
- [ ] AC2: TTL dichiarata in `firestore.indexes.json` per `activityLogs`/`medicationLogs` e deployata su `carezze-prod` — `firebase firestore:indexes --database carezze-prod` mostra `ttl`
- [ ] AC3: `CreatePersonUseCase`/`RedeemInvitationUseCase` falliscono con errore tipizzato oltre `3 + extraPersonSlots`; chi ha già >3 Persone non ne perde — test JVM; invito non consumato
- [ ] AC4: riscatto `EXTRA_PERSON` incrementa gli slot; `UNLOCK_HISTORY` imposta `fullHistory` e rimuove `expireAt` esistenti; codice usato/inesistente → errore esplicito; operazione atomica — test JVM + Rules test
- [ ] AC5: Rules impediscono a un client di scrivere `entitlements`, `proCodes` o `fullHistory` fuori dal riscatto — Rules test su Emulator
- [ ] AC6: nessun log resta solo su Room: un worker ritenta i log in stato `ERROR`/`PENDING` — test sul worker
- [ ] AC7: sync incrementale: il listener legge solo `timestamp > lastSynced`, non tutto lo storico a ogni apertura — test JVM
- [ ] AC8: UI — chip su `PersonCard`, sheet sblocco, card Impostazioni, sheet "3/3", lucchetti `PeriodSelector`, avviso unico per Persona (screenshot su device)
- [ ] AC9: wizard di primo avvio con step piano, "Decido dopo" ad uguale peso, non riappare su nuovo dispositivo (`onboardingDoneAt`)
- [ ] AC10: privacy policy aggiornata (conservazione 30 gg / illimitata a scelta); backfill tester eseguito con avviso in-app
- [ ] AC11: script admin genera codici senza committarli (`.gitignore`)

## Open Questions
- Prezzi e conversione reali (validare con la fase 1 a codici).
- Canale di vendita dei codici in fase 1: vendere codici fuori dallo store per sbloccare funzioni digitali è un rischio di policy Google Play (da verificare); ok per beta/regali/promo.
- Export CSV/PDF (backlog) rimandato a dopo Pro: l'avviso di scadenza (CTA 5) va rilasciato solo quando l'export esiste, o senza il rimando all'export.
