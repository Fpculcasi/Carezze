# Carezze Pro — Tetto Persone + storico completo per Persona

> Bozza. Decisione di prodotto in D-18 (`05-decisions-and-issues.md`). Promuovere a `specs/pro-tier.md` quando si pianifica l'implementazione.

## Problema / Opportunità

Lo storico oltre 30 giorni non è consultabile. Obiettivo: chi paga ha lo storico "dall'alba dei tempi"; il resto è un piano gratuito con storico limitato. Sblocco con **codice** inserito in Impostazioni, primo mattone di un abbonamento.

## Fatti verificati nel repo (al 2026-12-27)

- **Nessun codice cancella i log**: né client, né Rules, né `functions/` (vuota); `firestore.indexes.json` ha `fieldOverrides: []` (nessuna TTL dichiarata). Non c'è un campo `expireAt` sui log.
- **Il "30 giorni" è una finestra di sola lettura**, non una cancellazione: `HistoryViewModel.kt:54` (`minus(30, DAYS)`), `DashboardViewModel.kt:77` (7 gg), grafici `ChartPeriod` (WEEK/MONTH/QUARTER/HALF_YEAR/ALL, `ActivityStats.kt:19`). Dato che il cloud non cancella, i log più vecchi potrebbero essere ancora su Firestore: **se in console esiste una TTL, non è versionata** → controllare Console → Firestore → TTL e, se c'è, dichiararla qui.
- `ActivityLogRepositoryImpl.observeActivityLogs` fa solo `upsert` in Room, mai delete.
- `users/{uid}` è scrivibile dal proprietario (`firestore.rules:24`) → **non può contenere entitlement**. Codice open source → ogni controllo solo-client è aggirabile.
- D-15: Spark plan, zero Cloud Functions. Il numero di Persone accessibili è `User.personAccess` (denormalizzato, D-09); la creazione passa da `CreatePersonUseCase`, l'ingresso via invito da `RedeemInvitationUseCase`.

## Modello (decisioni utente + mie scelte marcate)

| Aspetto | Free | Pro |
|---|---|---|
| Persone accessibili (create + condivise = `personAccess.size`) | max 3 | 3 incluse + extra a pagamento *(mia lettura, da confermare)* |
| Storico per Persona | 30 giorni (default, = finestra UI attuale) | completo, per le Persone sbloccate |
| Persona oltre le 3 | non aggiungibile | aggiungibile con retention limitata (30 gg); **si paga lo sblocco dello storico per ciascuna Persona aggiuntiva** |

- **Unità di monetizzazione = lo sblocco per Persona**, non l'utente: `persons/{id}.fullHistoryUntil`. Un Membro vede lo storico completo se la Persona è sbloccata dall'OWNER.
- Funzioni di sicurezza (promemoria farmaci, condivisione, widget) sempre gratuite.

## Enforcement

- **Retention (forte, server-side)**: log scritti con `expireAt = timestamp + 30 gg` se la Persona non è sbloccata; TTL policy Firestore su `expireAt` (collection group `activityLogs`, e valutare `medicationLogs`). Persona sbloccata → `expireAt` assente. Attivazione: batch che rimuove `expireAt` dai log esistenti. Sul Spark plan verificare disponibilità/quote TTL.
- **Tetto Persone (debole)**: contare le Persone in Rules non è possibile (nessuna aggregazione) → controllo client in `CreatePersonUseCase`/`RedeemInvitationUseCase` + UX; un fork lo aggira, ma il costo è basso. La leva economica vera è la retention.
- **Entitlement**: `entitlements/{uid}` (`maxPersons`, scadenza) e `persons/{id}.fullHistoryUntil`, scrivibili **solo** dalla transazione di riscatto codice (Rules con `getAfter()` su `proCodes/{code}`), mai dal client liberamente.

## Codici

- `proCodes/{code}`: `type` (`UNLOCK_PERSON` | `PRO_BASE`), `durationDays`, `used`, `usedBy`. Creati da te con script admin (mai listabili dai client, solo `get`).
- Riscatto: transazione come l'Invito (D-08) → applica l'entitlement. Per `UNLOCK_PERSON` l'utente sceglie la Persona da sbloccare.
- Fase 2 (abbonamento reale): Play Billing + validazione server → Blaze/Functions → nuovo ADR che supersede D-15. **Vendere codici fuori dallo store per sbloccare funzioni digitali è un rischio di policy Play (da verificare)**; ok per beta/regali/promo.

## Promozione in-app (coerente con: open source, privacy, nessuna registrazione)

| Dove | Cosa |
|---|---|
| Impostazioni | Card "Carezze Pro": campo codice, Persone sbloccate X/3, scadenza |
| Grafici (`PeriodSelector`) | "Tutto"/"6 mesi" con lucchetto → "Sblocca lo storico completo" |
| Storico lista/calendario | Fine lista: "Mostrati ultimi 30 giorni" + CTA |
| Elenco Persone | Alla 4ª Persona: spiegazione dello sblocco per Persona |
| Pre-scadenza | "I dati del <data> scadranno tra 7 giorni" con **export CSV gratuito** accanto; niente dark pattern (dati di neonati/pazienti) |

Messaggio: "Sostieni un'app open source: storico completo e backup per chi ami".

## Rischi

- **GDPR (dati sanitari, art. 9)**: conservazione illimitata → aggiornare privacy policy/consenso; il piano free con retention breve è anche minimizzazione.
- Pro scaduto: grazia (es. 30 gg) + export prima di far tornare `expireAt`.
- Costi Firestore con storico illimitato: stimare log/giorno/Persona prima di fissare i prezzi.
- Se la Persona è condivisa e l'OWNER non rinnova, i Membri perdono lo storico → comunicarlo.

## Punti Aperti

1. Esiste una TTL in console `carezze-prod`? (verifica manuale: non versionata)
2. Conferma lettura del modello: 3 Persone incluse nel Pro base, le successive si aggiungono con storico limitato e si sbloccano a pagamento una per una.
3. Prezzi e durata dei codici (mensile/annuale/una tantum).
