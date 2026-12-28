# Piano di Implementazione — Carezze

> Index ad alto livello. Le tracce di esecuzione vivono in `work/X/X.Y/`.

---

## Milestone 1 — Project Setup & Fondamenta
**Goal**: Repository GitHub funzionante con Android project, Firebase configurato, GitFlow attivo | **Status**: done

| Task | Descrizione | Status |
|---|---|---|
| 1.1 | Init Android project (Kotlin 2.x, Compose BOM, minSdk 26) | done |
| 1.2 | Configurazione Firebase (Auth, Firestore, FCM) + `google-services.json` template | done |
| 1.3 | Setup Hilt, Room, Navigation Compose, WorkManager | done |
| 1.4 | Init GitFlow: branch `main` + `develop`, GitHub Actions CI (build + lint + test) | done |
| 1.5 | Setup Detekt + Ktlint con regole condivise | done |
| 1.6 | Struttura package MVVM: `data/`, `domain/`, `ui/`, `widget/` | done |
| 1.7 | `firestore.rules` skeleton + `firestore.indexes.json` | done |

**Git commit message (proposta):**
```
feat: [M1] project bootstrap — Android + Firebase + CI/CD skeleton

Sets up Kotlin/Compose project, Firebase integration, Hilt DI,
Room, Navigation Compose, GitFlow structure, and GitHub Actions pipeline.
```

| Spec | Status |
|---|---|
| [project-setup](specs/project-setup.md) | todo → specced prima di M1 |

---

## Milestone 1.5 — Firebase App Distribution CI/CD
**Goal**: APK di release firmato distribuito automaticamente ai beta-tester su Firebase App Distribution ad ogni tag `v*.*.*-beta` via GitHub Actions | **Status**: in-progress (1.5.1–1.5.2 richiedono azione manuale umana)

| Task | Descrizione | Status |
|---|---|---|
| 1.5.1 | Firebase Console: abilita App Distribution, crea gruppo tester `beta-testers` | requires-human-action |
| 1.5.2 | Google Cloud: Service Account con ruolo `Firebase App Distribution Admin` → JSON key → GitHub Secrets (`FIREBASE_SERVICE_ACCOUNT`, `FIREBASE_APP_ID`, `GOOGLE_SERVICES_JSON`) | requires-human-action |
| 1.5.3 | Keystore: genera con `keytool`, codifica Base64, configura `build.gradle.kts` signing config da env var, salva secrets GitHub (`KEYSTORE_BASE64`, `KEYSTORE_ALIAS`, `KEYSTORE_STORE_PASSWORD`, `KEYSTORE_KEY_PASSWORD`) — signing config in Gradle: **done** (keytool + secrets: requires-human-action) | partial |
| 1.5.4 | GitHub Actions workflow `firebase-distribute.yml`: trigger su tag `v*.*.*-beta`, build release APK firmato, release notes da `git log` dall'ultimo tag, upload su Firebase App Distribution → gruppo `beta-testers` | done |

**Scelte architetturali:**
- Trigger: tag git `v*.*.*-beta` su qualsiasi branch
- Variante: release APK firmato (R8 abilitato)
- Auth Firebase: Service Account JSON (`FIREBASE_SERVICE_ACCOUNT` secret)
- Tester: gruppo unico `beta-testers` in Firebase Console
- Release notes: estratte automaticamente da `git log --pretty=format:"- %s" <prev-tag>..HEAD`
- Keystore: creato ad-hoc, mai committato — solo in GitHub Secrets come Base64

**Git commit message (proposta):**
```
feat: [M1.5] firebase app distribution — automated beta release on tag

Release APK signed and uploaded to Firebase App Distribution on v*-beta tag.
GitHub Actions handles signing, release notes from git log, and tester notification.
```

---

## Milestone 2 — Auth & Onboarding
**Goal**: Utente può usare l'app in locale (anonimo) o registrarsi, con migrazione dati garantita | **Status**: done

| Task | Descrizione | Status |
|---|---|---|
| 2.1 | Firebase Anonymous Auth + AuthViewModel + flusso locale | done |
| 2.2 | Schermata Welcome (locale vs registrati) | done |
| 2.3 | Registrazione email/password + `linkWithCredential()` migrazione | done |
| 2.4 | Google Sign-In | done |
| 2.5 | Gestione `users/{userId}` documento: creazione e update | done |
| 2.6 | Schermata Settings: lingua, unità temperatura, quiet hours | done |

**Git commit message (proposta):**
```
feat: [M2] auth flow — anonymous, email, Google + data migration

Implements all auth modes with seamless local→account migration.
Settings screen covers language, temperature unit, and quiet hours.
```

---

## Milestone 2.5 — GDPR & Compliance
**Goal**: App compliant GDPR per il lancio pubblico — diritto all'oblio, recupero password, consenso esplicito, verifica email | **Status**: done

| Task | Descrizione | Status |
|---|---|---|
| 2.5.1 | Password reset (email): `SendPasswordResetEmailUseCase`, `ForgotPasswordScreen`, link "Password dimenticata?" in `LoginScreen` | done |
| 2.5.2 | Elimina account (Art. 17 — diritto all'oblio): `DeleteAccountUseCase`, `deleteAccount()` su Firebase Auth, dialog conferma; disponibile sia per utenti autenticati che anonimi | done |
| 2.5.3 | Consenso T&C / Privacy Policy alla registrazione: checkbox obbligatorio in `RegisterScreen` con link `LinkAnnotation.Url` a GitHub Pages; bottone "Registrati" disabilitato senza consenso; `consentGivenAt = FieldValue.serverTimestamp()` via `SaveConsentUseCase` su Firestore `users/{uid}` | done |
| 2.5.4 | Verifica email post-registrazione: `sendEmailVerification()` in `createUserWithEmail`+`linkWithEmail`; `AuthUiState.PendingEmailVerification`; `EmailVerificationScreen` con `checkEmailVerified()` (reload + `_emailVerified` StateFlow) + resend cooldown 60s; blocco totale pre-verifica; Google/anonimi esclusi | done |
| 2.5.5 | Schermata "Privacy & Dati" in Impostazioni: riepilogo sintetico raccolta dati + link GitHub Pages policy completa | done |

**Scelte architetturali:**
- Consenso (2.5.3): `users/{uid}.consentGivenAt: Timestamp` via `SetOptions.merge()` — non sovrascritta da `syncUser` (non nel map)
- Verifica email (2.5.4): `reload()` non triggera `AuthStateListener` → `_emailVerified: MutableStateFlow<Boolean>` per navigazione; `AuthUiState.PendingEmailVerification` inserito tra `Anonymous` e `Authenticated` nel mapping
- URL policy: GitHub Pages `https://fpculcasi.github.io/carezze/privacy` (costante in `RegisterScreen` e `PrivacyDataScreen`)
- Blocco verifica: totale (nessun accesso parziale pre-verifica)

**Git commit message (proposta):**
```
feat: [M2.5] GDPR — T&C consent, email verification, privacy screen

Adds mandatory T&C checkbox with GitHub Pages link at registration,
email verification wall (full block) with resend cooldown, and
Privacy & Data screen in Settings. consentGivenAt saved on Firestore.
```

---

## Milestone 3 — Gestione Persone
**Goal**: Utente può creare, visualizzare e modificare Profili Persona | **Status**: done

| Task | Descrizione | Status |
|---|---|---|
| 3.1 | Domain: `Person` model + `PersonRepository` interface + Use Cases | done |
| 3.2 | Data: `PersonRepositoryImpl` (Firestore + Room) con snapshot listener | done |
| 3.3 | UI: Lista Persone + schermata Aggiungi/Modifica Persona | done |
| 3.4 | Firestore Security Rules per `persons/{personId}` — regole scritte + deploy completato | done |
| 3.5 | Test unitari: Use Cases Persona (TDD) | done |

**Git commit message (proposta):**
```
feat: [M3] person management — CRUD, real-time sync, security rules

Persons can be created, edited, and observed in real-time via
Firestore snapshot listeners with full offline support.
```

---

## Milestone 4 — Gestione Terapie
**Goal**: Utente può creare terapie con farmaci multipli, schedule automatiche e progresso | **Status**: done

| Task | Descrizione | Status |
|---|---|---|
| 4.1 | Domain: `Therapy`, `Medication`, `TherapyDuration` + Use Cases | done |
| 4.2 | Logica calcolo `scheduledTimes[]` da `frequencyHours` + orario inizio | done |
| 4.3 | Data: `TherapyRepositoryImpl` + `MedicationLogRepositoryImpl` | done |
| 4.4 | UI: Wizard Aggiungi Terapia (multi-step) + Dettaglio Terapia | done |
| 4.5 | Progresso terapia: barra avanzamento + calendario dosi + contatore rimanenti | done |
| 4.6 | Firestore Security Rules per `therapies/` e `medicationLogs/` | done |
| 4.7 | Test unitari: Use Cases Terapia + logica schedule (TDD) | done |

**Git commit message (proposta):**
```
feat: [M4] therapy management — multi-drug schedules, progress tracking

Therapies support multiple medications with auto-calculated schedules.
Progress shown as bar, calendar, and remaining dose counter.
```

---

## Milestone 4.5 — Gestione Terapie: Edit / Termina / Elimina + Log Somministrazioni
**Goal**: Utente può modificare tutti i campi di una terapia, terminarla (soft-stop con storico conservato), eliminarla (hard delete con cascade), e visualizzare/aggiungere manualmente dosi al di fuori del Quick Log | **Status**: done

| Task | Descrizione | Status |
|---|---|---|
| 4.5.1 | Domain: `TherapyStatus` enum (ACTIVE, COMPLETED) + Use Cases `updateTherapy`, `terminateTherapy`, `deleteTherapy`, `addManualMedicationLog` | done |
| 4.5.2 | Data: `TherapyRepositoryImpl` — update (tutti i campi) + terminate (endDate=today, status=COMPLETED) + delete (hard, cascade `MedicationLog`) | done |
| 4.5.3 | UI: `EditTherapyScreen` — wizard pre-popolato, tutti i campi modificabili | done |
| 4.5.4 | UI: `TherapyDetailScreen` — FAB "Modifica" + menu overflow con "Termina" (dialog soft) e "Elimina" (dialog hard con warning perdita dati) | done |
| 4.5.5 | UI: `TherapyLogScreen` — lista cronologica dosi prese (da `MedicationLog`) + FAB aggiunta manuale con DateTimePicker e selezione farmaco | done |
| 4.5.6 | Firestore Security Rules: permesso `delete` su `therapies/{id}` + `medicationLogs` cascade | done |
| 4.5.7 | UI: QuickLogSheet — tile "Farmaci", flusso terapia→farmaco→azione (segna presa / vai storico), nessuna terapia→naviga a AddTherapy | done |
| 4.5.8 | Test unitari: Use Cases `updateTherapy`, `terminateTherapy`, `deleteTherapy`, `addManualMedicationLog` + `QuickLogViewModel` metodi terapia (`selectType(THERAPY)`, `logMedication`, `loadTherapies` con fakes) | done |

**Scelte architetturali:**
- Termina = soft-stop: `endDate = today`, `status = COMPLETED`; terapia rimane visibile in lista con badge "Conclusa"; log esistenti conservati
- Elimina = hard delete: dialog con warning esplicito "I log saranno cancellati"; cancella `therapy` doc + tutti i `medicationLogs` correlati (batch Firestore)
- Log manuale: riutilizza il model `MedicationLog` esistente con flag `isManual = true`

---

## Milestone 5 — Activity Logging & Dashboard
**Goal**: Dashboard operativa, Quick Log 1-tap, storico 30 giorni in lista e calendario | **Status**: done

| Task | Descrizione | Status |
|---|---|---|
| 5.1 | Domain: `ActivityLog` sealed class + `ActivityLogRepository` + Use Cases | done |
| 5.2 | Data: `ActivityLogRepositoryImpl` (tutti i tipi: pasto, pannolino, sonno, temperatura, peso, igiene) | done |
| 5.3 | UI: Dashboard — card view per Persona + feed cronologico con toggle | done |
| 5.4 | UI: Quick Log Bottom Sheet (1 tap + dettagli opzionali espandibili) | done |
| 5.5 | UI: Storico Lista (feed 30gg, lazy load per date precedenti) | done |
| 5.6 | UI: Storico Calendario (vista mensile + dettaglio giorno) | done |
| 5.7 | Filtro Dashboard per singola Persona | done |
| 5.8 | Test unitari: Use Cases log attività (TDD) | done |
| 5.9 | Storico lista/calendario senza finestra 30gg (`from = EPOCH`); finestra torna come limite free in D-18 | done |

**Git commit message (proposta):**
```
feat: [M5] activity logging + dashboard — all event types, history views

Quick Log records any event in 1 tap. Dashboard toggles between
card and feed view. History shows 30 days in list or calendar mode.
```

---

## Milestone 5.5 — UX Rework: Dashboard, Navigazione, Persone
**Goal**: Quick Log per-persona (incluso farmaco), pagina Account, navigazione coerente, persone distinguibili | **Status**: done | **Spec**: [ux-rework](specs/ux-rework.md)

| Task | Descrizione | Status |
|---|---|---|
| 5.5.1 | Bottom navigation shell 4 tab (Home, Persone, Profilo, Impostazioni) + inner NavHost | done |
| 5.5.2 | Quick Log per-persona: azione "+" nella card, sheet vincolato alla persona, header con nome (R2) | done |
| 5.5.3 | Evento "Farmaco" nel Quick Log: dosi schedulate terapie attive → conferma TAKEN (R3) | done |
| 5.5.4 | Tab Profilo/Account: vedi/modifica profilo se loggato, CTA login se anonimo (R4) | done |
| 5.5.5 | Navigazione: no back su tab radice; PersonDetail unica pagina persona, EditPersonScreen assorbita (R5) | done |
| 5.5.6 | Distinzione persone: colore locale per-utente e/o icona fascia d'età (R6) | done |
| 5.5.7 | Filtro Home: card singola su selezione + search bar nome/nickname (R7) | done |
| 5.5.8 | Pulizia: preview duplicate Dashboard, titolo QuickLogSheet con nome, test unit nuovi ViewModel | done |

---

## Milestone 5.6 — Salvataggio Non Bloccante + Pending Indicator
**Goal**: Tutte le operazioni di salvataggio (activity log, creazione terapia, log terapia) sono fire-and-forget: l'UI si chiude immediatamente con un toast, lo stato di sincronizzazione è visibile nell'app, gli errori sono gestiti con retry silenzioso | **Status**: done

| Task | Descrizione | Status |
|---|---|---|
| 5.6.1 | Infrastruttura: `SyncStatus` enum (SYNCED, PENDING, ERROR) + colonna `syncStatus` nelle Room entities `ActivityLog`, `Therapy`, `MedicationLog` | done |
| 5.6.2 | Repository pattern: scrittura Room-first → Firestore in coroutine background; in caso di errore: 3 retry esponenziali silenziosi → imposta `syncStatus = ERROR` | done |
| 5.6.3 | UI: indicatore pending — dot 8dp (tertiary=PENDING, error=ERROR) in HistoryListScreen e TherapyLogScreen | done |
| 5.6.4 | Activity Log non bloccante: Quick Log Bottom Sheet si chiude al tap "Salva" + toast "Registrato"; log appare in lista immediatamente con stato PENDING | done |
| 5.6.5 | Creazione terapia non bloccante: ultimo step wizard chiude la schermata immediatamente + toast "Terapia salvata"; terapia appare in lista con stato PENDING | done |
| 5.6.6 | Log terapia non bloccante: `TherapyLogScreen` aggiunta manuale chiude dialog immediatamente + toast "Dose registrata" + entry in lista con PENDING | done |

**Scelte architetturali:**
- Room è la source of truth locale; Firestore è il target di sync
- Nessun WorkManager per ora: retry gestito in-process con `retry` su coroutine (3 tentativi, backoff 1s/2s/4s)
- Se tutti i retry falliscono → `syncStatus = ERROR` → l'utente vede l'indicatore ma non viene disturbato
- Toast: `Snackbar` breve (2s), nessun tasto Retry esposto in UI

---

## Milestone 5.7 — Branding: Tema Allineato al Logo
**Goal**: Il tema Compose riflette l'identità visiva del logo (navy, gradiente blu-viola); `dynamicColor` disabilitato per coerenza su tutti i dispositivi; l'intera UI adotta il design system "Brand Gradient" scelto in 8.7 (mockup: `work/8/8.7/mockups/index.html`, stile B + stepper Config 1) ; i dati registrati (peso, temperatura, pannolini, pasti, sonno, aderenza) sono visualizzati in grafici coerenti col design system (mockup: `work/5.7/5.7.9/mockups/charts.html`) | **Status**: todo (5.7.4–5.7.5 anticipati: prerequisiti di 8.7)

| Task | Descrizione | Status |
|---|---|---|
| 5.7.0 | Ridisegna il logo PNG in SVG, sia foreground che background con i rispettivi gradienti | todo |
| 5.7.1 | Estrai palette M3 dal logo: primary navy `~ #1B2763` (` #141c4d`), secondary blue-cyan `~ #40C8F5` (` #3aaee7`), tertiary violet `~ #B868E8` (` #a456e0`) → genera token M3 completi (container, on*, surface) | done (assorbito da 5.7.6: palette logo nel `ColorScheme`) |
| 5.7.2 | `Color.kt`: sostituisci token default Material3 purple con palette logo; `Theme.kt`: imposta `dynamicColor = false` | done (assorbito da 5.7.6: `Color.kt`/`Theme.kt`, `dynamicColor` off) |
| 5.7.3 | Verifica visiva: bottom nav, card, FAB, dialog, QuickLog sheet — nessun colore fuori palette (eseguire per ultimo, dopo 5.7.8 e 5.7.14) | todo |
| 5.7.4 | Design tokens "Brand Gradient" in `ui/theme/` (single source, letti anche da `widget/WidgetUi.kt`): `BrandGradient` 135° (chiaro `#141c4d→#324788`, scuro `#0a0e2c→#1f2d66`), accento sky `#3AAEE7`, "glass" = bianco @13%, errore corallo (`#FF8A8A` / `#FFB4AC` su gradient), shape (card 28dp, tile 18–20dp, bottoni/pill full), type (kind-label 10sp MAIUSC +1.3sp, titolo 17sp bold, headline 22sp ExtraBold). Prerequisito di 8.7 | done (compila, lint pulito; drawable gradient verificato su device in 8.7.1) |
| 5.7.5 | Componenti condivisi Compose: `StepIndicator` ("PASSO X DI Y" + barra a segmenti sky), `SelectableCard` (radio/✓, bordo+fondo sky se selezionata), `PersonAvatar` (cerchio `personColor` + iniziale), `BrandCard` (gradient + header kind/titolo). Prerequisito di 8.7 | done (compila, lint pulito, @Preview) |
| 5.7.6 | Applica design system alle schermate principali: Home/Dashboard (card Persona con `PersonAvatar`, header `BrandCard`), PersonList/Detail, Settings, Auth/Welcome | done (compila, lint pulito sul nuovo codice; verifica device in 5.7.3 — telefono bloccato) |
| 5.7.7 | Wizard `AddTherapyScreen`/`EditTherapyScreen` (2-step): adotta `StepIndicator` + `SelectableCard`/CTA pill a fondo schermata, stesso pattern della config widget; `QuickLogSheet`: azioni come tile "glass"/tonal, CTA primaria sky | done (StepIndicator + PillButton + card farmaco; `QuickLogSheet` tile tonal; verifica device in 5.7.3) |
| 5.7.8 | Passata tema scuro su tutte le schermate toccate (surface, contrasto testo su gradient, error) | in corso (schermate non toccate — Auth Login/Register, History, TherapyDetail/Log, Inviti — ereditano il tema; controllo contrasto su device) |
| 5.7.9 | Mockup grafici dati (`work/5.7/5.7.9/mockups/charts.html`): card A/B + tile C con sparkline, galleria (peso, temperatura con bande febbre, pannolini e pasti a barre impilate, sonno a timeline, aderenza terapia), schermata «Andamento» in 2 layout | done — **scelto: card B (Brand Gradient) + Layout 1 (tab metriche)** |
| 5.7.10 | Libreria grafici: decidere Canvas Compose custom vs libreria Compose (es. Vico); se nuova dipendenza aggiornare `04-tech-stack.md` PRIMA. Aggiungere a `BrandTokens` colori serie (s1 sky, s2 ambra, s3 viola) e bande febbre | done (Canvas custom, nessuna dipendenza; `ChartColors` in `BrandTokens.kt`) |
| 5.7.11 | Domain: Use Case di aggregazione per Persona e periodo (serie peso e temperatura, conteggi pannolini/pasti per giorno, ore di sonno per giorno da `SleepStart`/`SleepEnd`, aderenza da `MedicationLog`); puri, test JVM; unità (kg/lb, °C/°F) coerenti con le impostazioni dove disponibili | done (`domain/usecase/stats/ActivityStats.kt`, 10 test JVM; aderenza = solo `MedicationLog` esistenti) |
| 5.7.12 | Componenti in `ui/components/charts/`: `LineChart` (area, selezione/tooltip, bande), `StackedBarChart` + legenda, `SleepTimeline`, `AdherenceDots`, `Sparkline`, selettore periodo; stile B (gradient, linea bianca, controllo "glass"); `@Preview`; `contentDescription` per accessibilità | done (`ui/components/charts/`; verificato su device, chiaro e scuro) |
| 5.7.13 | Schermata «Andamento» per Persona (Layout 1): tab metriche (Peso, Temp., Pannolini, Pasti, Sonno, Terapia), periodo, statistiche, lista letture; ViewModel + test; entry point da PersonDetail e Dashboard | done (`ui/trend/`, route `Trend`, entry da PersonDetail e tile Dashboard; 12 test JVM) |
| 5.7.14 | Dashboard: tile compatti con sparkline (ultimo valore + trend) che aprono «Andamento» | done (`PersonTrendTiles`, solo con una Persona visibile) |
| 5.7.15 | Variante CHIARA del gradient (richiesta utente): con tema chiaro card/hero/widget usano un gradient chiaro (sky→lavanda) con testo navy; con tema scuro resta navy→indigo con testo bianco. Token "su gradient" dipendenti dal tema (`BrandTheme.colors`), widget con `ColorProvider(day, night)` + drawable chiaro; da applicare prima dei grafici (5.7.12) | done in codice (compila, lint ok; verifica device parziale: Home chiara OK, resto in 5.7.3 — telefono ribloccato) |
| 5.7.16 | Preferenza tema Sistema/Chiaro/Scuro in Impostazioni: `ThemeMode` + `ThemePreferenceStore` (DataStore locale, già in uso), `CarezzeTheme(darkTheme)` da preferenza + `LocalDarkTheme` per i componenti Brand, barre di sistema coerenti; i widget seguono sempre il tema di sistema (Glance non vede la preferenza app) | done in codice (`ThemeMode`, `ThemePreferenceStore`, selettore in Impostazioni, 2 test JVM; verifica device in 5.7.3) |
| 5.7.17 | «Andamento»: periodo «Tutto» anche per Temp./Pannolini/Pasti/Sonno/Terapia (barre settimanali >90 gg, timeline sonno ultimi 90 gg, startDate include le dosi) | done (`TrendBuilderTest` 13/13, suite 183/0 fail; da vedere su device) |

**Note:**
- Riferimento design: `work/8/8.7/mockups/index.html` (HTML aperto nel browser; toggle chiaro/scuro). Valori colore/shape di 5.7.4 derivano da lì; in caso di conflitto con `Color.kt` prevale il logo (5.7.1)
- Vincoli Glance (widget): niente ombre/blur; sfumature via drawable XML, alpha via `ColorProvider`; `cornerRadius` effettivo da Android 12
- Grafici: ordine 5.7.10 → 5.7.11 → 5.7.12 → 5.7.13/5.7.14 (5.7.9 serve solo per scegliere lo stile). Altezza (`ActivityLog.Weight.height`, opzionale) = possibile serie secondaria; curve percentili OMS fuori scope (tabelle non presenti nel repo)
- Colori logo (da `ic_launcher.webp` xxxhdpi): sfondo **navy** `~#1B2763`, cuore **gradiente** `~#40C8F5 → #B868E8`, testo bianco
- Dark scheme: primary → versione chiara del navy (`~#8BB4FF`), secondary/tertiary chiariti proporzionalmente
- M9.5 ("colori pastello nel tema") rimpiazzato da questa milestone — aggiornare M9.5 a "verifica accessibilità contrasto + touch target" quando M5.7 è done

---

## Milestone 6 — Condivisione & Inviti
**Goal**: Utente può condividere Persona o Terapia tramite QR/codice, revocare accesso | **Status**: done

| Task | Descrizione | Status |
|---|---|---|
| 6.1 | Domain: `Invitation` model + `InvitationRepository` + Use Cases | done |
| 6.2 | Firestore transaction: `redeemInvitation` (atomica lato client, single-use + scadenza) | done |
| 6.3 | Client-side cascade: `onMemberRevoked` (transazione revoca + cancellazione dati membro) | done |
| 6.4 | Data: `InvitationRepositoryImpl` (generazione codice + QR bitmap) | done |
| 6.5 | UI: Genera Invito (QR + codice testo, condivisibile via Intent) | done |
| 6.6 | UI: Riscatta Invito (input manuale; QR scanner rinviato — richiede CameraX + ML Kit) | done |
| 6.7 | UI: Gestione Membri (lista + revoca con dialog conferma) | done |
| 6.8 | Firestore Security Rules aggiornate per sharing granulare | done |
| 6.9 | Test: `generateCode` + `validateRevokeArgs` (re-scoped da Cloud Functions a unit test JVM) | done |
| 6.10 | Fix riscatto (`PERMISSION_DENIED`) + inviti monouso tracciati: nome/email/data accettazione, anteprima+conferma, live, annulla (D-19) — [work/6/6.10](../work/6/6.10/) | done (rules da deployare, verifica su device pendente) |
| 6.11 | Solo OWNER gestisce accessi: rules `touchesAccess()` su persons/therapies + «Condividi» solo OWNER (D-20) — [work/6/6.11](../work/6/6.11/) | done (rules da deployare, scenari negativi non eseguiti) |
| 6.12 | Ospite non condivide né accetta inviti: `canUseInvitations`, dialog/avviso Registrati/Accedi, guardie ViewModel, rule su create invito (D-21) — [work/6/6.12](../work/6/6.12/) | done (rules da deployare, UI non vista su device) |

**Git commit message (proposta):**
```
feat: [M6] secure sharing — QR/code invites, member management, revocation

Single-use 8-char codes with 24h expiry. Cloud Function validates
atomically. Revocation cascades to delete shared member's data.
```

---

## Milestone 7 — Notifiche FCM
**Goal**: Notifiche push per terapie, inattività e conferma familiare | **Status**: done (7.6 deferred — no Cloud Functions)

| Task | Descrizione | Status |
|---|---|---|
| 7.1 | FCM token management: salvataggio + refresh in `users/{id}.fcmTokens` | done |
| 7.2 | WorkManager: `MedicationReminderWorker` (periodic, dosi imminenti on-device) | done |
| 7.3 | WorkManager: `InactivityCheckWorker` (periodic 30min, soglia configurabile per tipo) | done |
| 7.4 | FCM Service Android: routing notifiche → deep link schermata corretta | done (navigazione profonda stub — TODO M9 polish) |
| 7.5 | Conferma familiare: tap "Preso" → update `MedicationLog` → dismiss notifica tutti | done (dismiss locale; multi-device via FCM gestito da 7.6) |
| 7.6 | Rispetto quiet hours: Cloud Function legge `quietHoursStart/End` utente | deferred (Firebase Functions non utilizzato — quiet hours rispettate solo lato Worker on-device in futuro) |
| 7.7 | Test: logica scheduling (unit) + FCM service (integration) | done (8 unit test su computeDueDoses; FCM service integration test rinviato — richiede emulatore) |

**Git commit message (proposta):**
```
feat: [M7] FCM notifications — medication reminders, inactivity alerts, family ack

Push notifications for all members on shared therapies. Family
confirmation dismisses the alert on all devices in real-time.
```

---

## Milestone 8 — Widget Android
**Goal**: 3 widget Glance operativi sulla home screen del telefono | **Status**: done (smoke test manuale su device pendente)

| Task | Descrizione | Status |
|---|---|---|
| 8.1 | Setup Glance + configurazione AppWidget provider | done |
| 8.2 | Widget Terapia: countdown prossima dose + bottone "Preso" per farmaco | done |
| 8.3 | Widget Pannolino: bottoni rapidi (pipì / pupù / entrambi) per Persona | done |
| 8.4 | Widget Pasto: bottone rapido con selezione tipo (seno/formula/solido) | done |
| 8.5 | Widget configurazione: scelta Persona/Terapia al pinning | done |
| 8.6 | Test: Glance widget actions (integration) | done (unit JVM; androidTest non eseguiti: nessun device) |
| 8.7 | Restyle UI widget + configurazione — **scelto: Widget B "Brand Gradient", Config 1 "Due passi a liste"** (mockup `work/8/8.7/mockups/index.html`); dipende da 5.7.4–5.7.5 | done (vedi 8.7.1/8.7.2) |
| 8.7.1 | 3 widget in stile B: sfondo gradient (drawable), header kind MAIUSC + Persona, tile "glass", azione primaria sky («Preso»), chip countdown (corallo se in ritardo), stato non configurato | done (verificato su device: gradient, tile, header, feedback; non provati: riga dose/«Preso», stato non configurato, tema chiaro) |
| 8.7.2 | `WidgetConfigActivity` a 2 passi (Persona → Terapia; solo passo Persona per Pannolino/Pasto, CTA «Aggiungi widget») con `StepIndicator`/`SelectableCard` | done (verificato su device: passo Persona + conferma; non provati: passo Terapia, ✕, tema chiaro) |

**Git commit message (proposta):**
```
feat: [M8] home screen widgets — therapy countdown, diaper, meal quick-log

Three Glance widgets allow logging without opening the app.
Each widget is configurable per Person or Therapy at pin time.
```

---

## Milestone 9 — Localizzazione & Polish
**Goal**: App completamente localizzata IT/EN, accessibilità base, icon e branding | **Status**: next

| Task | Descrizione | Status |
|---|---|---|
| 9.1 | String resources: tutte le stringhe in `strings.xml` (IT) + `strings-en.xml` | todo |
| 9.2 | Language toggle in Settings (in-app, non solo system locale) | todo |
| 9.3 | Content descriptions per screen reader (accessibilità base) | todo |
| 9.4 | Touch target size ≥ 48dp su tutti i controlli interattivi | todo |
| 9.5 | App icon, splash screen, colori pastello definiti nel tema Compose | todo |
| 9.6 | README.md in inglese (portfolio-grade) | todo |

**Git commit message (proposta):**
```
feat: [M9] localization + polish — IT/EN, accessibility, branding

Full Italian and English support with in-app language switch.
Pastel color theme, app icon, and portfolio-grade README.
```

---

## Milestone 10 — Testing & Release Preparation
**Goal**: Coverage ≥ 80%, CI verde, release candidate su Play Store internal track | **Status**: next

| Task | Descrizione | Status |
|---|---|---|
| 10.1 | Audit coverage con JaCoCo, colmare gap fino a 80% | todo |
| 10.2 | UI test suite Compose (golden path per ogni schermata) | todo |
| 10.3 | Firestore Security Rules test (Firebase Emulator) | todo |
| 10.4 | GitHub Actions: matrix build (debug + release), test report, coverage badge | todo |
| 10.5 | Signing + ProGuard/R8 config per release build | todo |
| 10.6 | Play Store: internal track release + screenshot | todo |

**Git commit message (proposta):**
```
feat: [M10] release prep — 80%+ coverage, CI matrix, Play Store internal track

Full test suite passing. Security rules validated against emulator.
R8 optimized release build published to internal testing.
```

---

## Milestone 11 — Piano Free/Pro: storico 30 gg + codici
**Goal**: storico cloud a 30 gg per Persona (TTL server-side), tetto 3 Persone, sblocco illimitato per Persona e Persone extra con codici una tantum, promossi con CTA discrete e wizard di primo avvio | **Status**: todo | Spec: [pro-tier](specs/pro-tier.md) · D-18

| Task | Descrizione | Status |
|---|---|---|
| 11.0 | Spike: abilitare una TTL di prova su Spark, verificare disponibilità/quote (cancellazioni 20K/giorno); esito in `05-decisions` | requires-human-action |
| 11.1 | Sync affidabile: worker che ritenta i log `ERROR`/`PENDING` (activity + medication) + test (oggi falliti 4 volte restano solo su Room, `ActivityLogRepositoryImpl.syncToFirestore`) | todo |
| 11.2 | Sync incrementale `activityLogs` (`lastSynced` per Persona, query `timestamp > lastSynced`) + test — prerequisito di costo | todo |
| 11.3 | Domain: `FreeTierPolicy` (30 gg, tetto 3), `Entitlement`, `ProCode`, errore `PersonLimitReached`; test JVM puri | todo |
| 11.4 | Data: `expireAt` alla scrittura per Persone non sbloccate (ActivityLog + MedicationLog), `Person.fullHistory`; TTL in `firestore.indexes.json` | todo |
| 11.5 | Rules + test su Emulator: `entitlements`, `proCodes`, `fullHistory` scrivibili solo dal riscatto (`getAfter()`); nuova dipendenza di test (`@firebase/rules-unit-testing`) → aggiornare `04-tech-stack.md` PRIMA; coordinarsi con 10.3 | todo |
| 11.6 | `RedeemProCodeUseCase` + transazione (+ batch rimozione `expireAt` su `UNLOCK_HISTORY`) + test | todo |
| 11.7 | Tetto Persone in `CreatePersonUseCase`/`RedeemInvitationUseCase` con grandfathering; invito non consumato oltre tetto + test | todo |
| 11.8 | UI CTA: chip storico su `PersonCard` + sheet sblocco, card Impostazioni, sheet "3/3" e riga "Persone 3/3", lucchetti `PeriodSelector`, avviso unico per Persona | todo |
| 11.9 | Wizard di primo avvio (4 step, ultimo = piano) + `onboardingDoneAt` (assorbe il backlog "onboarding") | todo |
| 11.10 | Script admin generazione codici (`scripts/pro-codes`, Node + firebase-admin, output ignorato da git) | requires-human-action (service account) |
| 11.11 | Migrazione tester: backfill `expireAt` con grazia di 30 gg + avviso in-app | todo |
| 11.12 | Privacy policy/consenso: conservazione 30 gg vs illimitata (dati sanitari, art. 9 GDPR) | todo |
| 11.13 | Deploy indici/TTL + rules su `carezze-prod` | requires-human-action |

**Ordine**: 11.0 → 11.1/11.2 (affidabilità e costi, prima di vendere "backup") → 11.3 → 11.4/11.5 → 11.6/11.7 → 11.10 → 11.8/11.9 → 11.11/11.12 → 11.13. 11.8 e 11.9 sono grandi: frammentare in leaf (`11.8.x`, `11.9.x`) al THINK.

**Fase 2 (non schedulata finché i codici non validano la domanda)**: pagamento in-app (Play Billing, prodotti consumabili, Blaze + validazione server) → nuovo ADR che supersede D-15.

---

## Backlog (non schedulato)

| Idea | Draft |
|---|---|
| Export PDF/CSV per il pediatra | [drafts/export-data.md](drafts/export-data.md) |
| Dark mode | [drafts/dark-mode.md](drafts/dark-mode.md) |
| iOS (Flutter migration o KMP) | [drafts/ios-support.md](drafts/ios-support.md) |
| Onboarding wizard overlay (primo avvio) | assorbito da M11.9 ([specs/pro-tier.md](specs/pro-tier.md)) |
| Snooze notifica farmaco | [drafts/notification-snooze.md](drafts/notification-snooze.md) |
| Apple Sign-In (quando iOS attivo) | [drafts/apple-signin.md](drafts/apple-signin.md) |
| Database farmaci predefiniti | [drafts/drug-database.md](drafts/drug-database.md) |
| Ruoli utente granulari (viewer/editor/admin) | [drafts/granular-roles.md](drafts/granular-roles.md) |
| i18n lingue aggiuntive (FR, DE, ES) | [drafts/more-languages.md](drafts/more-languages.md) |
| Post Medium/LinkedIn per milestone | [drafts/content-strategy.md](drafts/content-strategy.md) |
