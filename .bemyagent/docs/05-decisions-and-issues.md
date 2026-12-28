# Decisioni & Problemi — Carezze

## Decisions Index

| # | Decisione | Sintesi | File |
|---|---|---|---|
| D-01 | Stack Android | Kotlin + Jetpack Compose (non Flutter) | inline |
| D-02 | Database | Firestore + Room (dual-layer offline-first) | inline |
| D-03 | Auth anonima | Firebase Anonymous Auth per modalità locale | inline |
| D-04 | Farmaci come array | `medications[]` nel documento Therapy, non sub-collection | inline |
| D-05 | Condivisione a due livelli | Persona O Terapia condivisibili separatamente | inline |
| D-06 | Invito monouso | Codice 8 char alfanumerico, scadenza 24h, single-use | inline |
| D-07 | Revoca con cancellazione dati | Rimozione Membro cancella i suoi dati dal profilo | inline |
| D-08 | Validazione invito lato client | Firestore transaction atomica (no Cloud Function) | inline |
| D-09 | Indici denormalizzati | `personAccess[]` e `therapyAccess[]` su `users/{id}` | inline |
| D-10 | Dose saltata: logica lazy | Dosi non confermate → marcate `SKIPPED` alla successiva somministrazione | inline |
| D-15 | No Cloud Functions (Spark plan) | M6 → Firestore transactions; M7 → WorkManager on-device | inline |
| D-17 | Accesso terapie: livello Persona (MVP) | Person members vedono tutte le terapie di quella persona; M6 estende con OR therapy-level | inline |
| D-11 | Regione Firebase | `europe-west1` per GDPR | inline |
| D-12 | Nome app | Carezze (working name, può cambiare) | inline |
| D-13 | GitFlow | `main`, `develop`, `feature/*`, `release/*`, `hotfix/*` | inline |
| D-14 | TDD | Test-Driven Development obbligatorio, coverage ≥ 80% | inline |
| D-16 | Bottom navigation shell | NavHost annidato: root (auth) + `MainScreen` con NavigationBar 4 tab | inline |
| D-21 | Ospite (senza email) non condivide né accetta inviti (6.12): `User.canUseInvitations`, dialog/avviso, rule su create invito | Identità verificabile dall'altra parte | inline |
| D-20 | Accessi (`members`) solo OWNER (6.11): i membri editano i dati, non gli accessi; «Condividi» solo OWNER | Chiude il debito di D-19 (promozione a OWNER) | inline |
| D-19 | Riscatto invito (6.10): id=codice, rules `getAfter`, anteprima+conferma, annullo, nome+email redeemer | Fix `PERMISSION_DENIED`; creatore vede chi/quando accetta | inline |
| D-18 | Monetizzazione per Persona (specced) | Free: 3 Persone × storico 30 gg (TTL server-side); codici una tantum, non ricorrenti: "+1 Persona" o "storico illimitato per questa Persona"; fase 1 su Spark, pagamento reale in M12-futuro | [specs/pro-tier.md](specs/pro-tier.md) |

## Decisioni Inline

### D-01 — Stack Android: Kotlin + Jetpack Compose
- **Problema**: iOS potrebbe essere necessario in futuro; Flutter avrebbe permesso code sharing
- **Decisione**: Kotlin + Compose per v1
- **Trade-off**: iOS richiederà rewrite o wrapper; in compenso si sfrutta l'ecosistema Android nativo (Hilt, Room, Glance, WorkManager) senza friction layer

### D-02 — Database Dual-Layer: Firestore + Room
- **Problema**: Firestore ha offline cache nativa ma limitata nelle query locali
- **Decisione**: Room come source of truth locale, Firestore come source of truth remota; sincronizzazione via WorkManager
- **Trade-off**: doppia complessità di mapping; in compenso query locali veloci, offline totale garantito, e widget Android che legge da Room senza rete

### D-03 — Modalità Locale con Anonymous Auth
- **Problema**: Utenti che non vogliono registrarsi devono comunque usare l'app
- **Decisione**: Firebase Anonymous Auth — Firestore rules trattano l'utente anonimo come qualsiasi altro; al momento della registrazione si usa `linkWithCredential()` e i dati migrano automaticamente
- **Trade-off**: Firestore usato anche per utenti locali (piccolo costo); in compenso migrazione trasparente senza perdita dati

### D-04 — Farmaci come Array nel Documento Therapy
- **Problema**: Sub-collection vs array per i farmaci di una terapia
- **Decisione**: Array `medications[]` nel documento Therapy
- **Trade-off**: Limite 1MB per documento Firestore; accettabile perché N farmaci per terapia è tipicamente < 10 (raramente > 20). Vantaggio: lettura terapia + farmaci in un solo round-trip; condivisione terapia include automaticamente tutti i farmaci

### D-05 — Condivisione a Due Livelli (Persona e Terapia)
- **Problema**: L'utente vuole condividere selettivamente
- **Decisione**: Condivisione indipendente a livello Persona (tutti i dati) o Terapia (solo log farmaci di quella terapia)
- **Trade-off**: Security rules più complesse; in compenso privacy granulare (es. condivido la terapia antibiotico col pediatra senza dargli accesso ai pannolini del bambino)

### D-06 — Invito Monouso con Scadenza 24h
- **Problema**: Link permanenti sono un rischio sicurezza (forwarding non autorizzato)
- **Decisione**: Codice 8 char alfanumerico (≈ 36^8 ≈ 2.8 trilioni combinazioni), monouso, scadenza 24h dall'emissione
- **Trade-off**: L'utente deve ricreare il codice se scade; accettabile perché la condivisione è un'azione deliberata non frequente

### D-07 — Revoca con Cancellazione Dati
- **Problema**: Cosa succede ai Log inseriti da un Membro rimosso?
- **Decisione**: I dati si cancellano lato client nella stessa transazione Firestore che rimuove il membro (vedi D-15)
- **Trade-off**: Perdita dati irreversibile; accettabile perché l'utente che revoca l'accesso si aspetta di "annullare" la condivisione; avvisare con dialog di conferma prima della revoca

### D-08 — Validazione Invito: Firestore Transaction (no Cloud Function)
- **Problema**: Garantire atomicità del riscatto codice (single-use, scadenza, scrittura accesso) senza server-side logic
- **Decisione**: Firestore transaction sul client: legge il documento invito, verifica `used=false` + scadenza, scrive `used=true` + aggiorna `personAccess[]`/`therapyAccess[]` in un'unica operazione atomica; Security Rules bloccano scritture non autorizzate
- **Trade-off**: Un client malevolo con SDK custom potrebbe tentare abusi; mitigato dalle Security Rules (il documento invito è write-once su `used`) e dal codice 8-char monouso con entropia sufficiente. Upgrade futuro a Cloud Function è trasparente.

### D-19 — Riscatto Invito: id=codice, rules con `getAfter`, anteprima+conferma (6.10, fix bug)
- **Problema**: il riscatto dava `PERMISSION_DENIED`: la transaction fa `update` su `persons/{id}`/`therapies/{id}`, ma le rules ammettevano l'update solo ai membri già presenti (chi riscatta non lo è ancora). In più: nessun modo per il creatore di sapere chi/quando aveva accettato (la riga membro mostrava l'UID), codici generati con `Random` non crittografico, `read` aperto su tutta `invitations` (enumerazione dei codici).
- **Decisione**: (1) il **doc id dell'invito è il codice** → lookup per `get`, niente query/indice, `list` consentito solo al creatore; (2) rules sul target: l'update di un non-membro è ammesso SOLO se aggiunge sé stesso come EDITOR (`members`+`memberIds`+`redeemedInvitationId`) e, nella stessa transaction, l'invito passa a `used=true, usedBy=uid` (`getAfter`), era `used=false`, non scaduto, stesso `targetId`/tipo, redeemer ≠ creatore; (3) l'invito registra `usedByName`, `usedByEmail` (deve coincidere con `request.auth.token.email`), `usedAt = request.time`; (4) UX scelta da mock: Membri con sezione «Inviti», Genera live (listener sull'invito), Riscatta con anteprima+conferma (il codice si consuma solo su «Accetta»), Annulla invito (`delete` creatore, solo non usato); (5) `SecureRandom` + alfabeto senza caratteri ambigui (31 simboli, 8 char ≈ 40 bit).
- **Trade-off**: serve un account con email per riscattare (un anonimo non è verificabile dal creatore); campo extra `redeemedInvitationId` resta sul doc target; inviti vecchi (id casuale) non riscattabili dopo il deploy (vita 24h); rules da deployare a mano (`firebase deploy --only firestore:rules`). Debito noto (chiuso da D-20): l'`update` generico su `persons` consentiva a ogni membro di modificare `members` (promozione a OWNER).

### D-20 — Solo l'OWNER gestisce gli accessi (`members`/`memberIds`) e invita (6.11)
- **Problema**: l'`update` su `persons/{id}` e `therapies/{id}` era libero per ogni membro: un EDITOR poteva riscrivere `members` (promuoversi OWNER, aggiungere chiunque, rimuovere l'OWNER). Il bottone «Condividi» era visibile anche agli EDITOR (flusso che finiva in permission denied: `create` invito già richiede OWNER).
- **Decisione**: rules con `touchesAccess()` (`affectedKeys().hasAny(['members','memberIds','createdBy','redeemedInvitationId'])`): un membro aggiorna solo se NON tocca quei campi; chi li tocca deve essere OWNER della Persona (per le Terapie: OWNER terapia **o** OWNER persona, perché l'EDITOR che crea una terapia ne è OWNER) oppure passare dal ramo riscatto (invariato). UI: `Person.isOwner(userId)`; «Condividi» in `PersonDetailScreen` solo se OWNER (Membri era già gated).
- **Trade-off**: rules non eseguite in test automatici (nessun emulator nel repo) — verifica manuale/Rules Playground finché non arriva il task emulator. `ownerKeepsAccess()`: l'OWNER può cambiare gli accessi solo se dopo l'update resta OWNER e in `memberIds` (il doc non resta senza OWNER; niente trasferimento di proprietà). Per le Terapie l'OWNER persona può rimuovere anche l'OWNER terapia (EDITOR creatore).

### D-21 — Ospite (anonimo) non può condividere né accettare inviti (6.12)
- **Problema**: l'ospite (account anonimo, senza email) può creare Persone ed è OWNER → vedeva «Condividi»/«+ Nuovo invito» e poteva generare inviti (le rules non richiedevano email); chi accetta senza email non è riconoscibile dal creatore (D-19). Nessun messaggio spiegava il perché.
- **Decisione**: fonte unica `User.canUseInvitations` (= email valorizzata). UI: tocco su «Condividi» (Dettaglio Persona) o «+ Nuovo invito» (Membri) da ospite → `AccountRequiredDialog` (spiegazione + «Registrati»/«Accedi»); il Profilo ospite mostra `AccountRequiredNotice`; guardie nei ViewModel (`GenerateInvitationViewModel`, `RedeemInvitationViewModel` → `Error(ACCOUNT_REQUIRED_MESSAGE)` senza chiamare i use case); rules: `create` invito richiede `'email' in request.auth.token` (difesa in profondità; il riscatto già richiede `usedByEmail == token.email`).
- **Trade-off**: l'ospite continua a creare/usare Persone locali; «Registrati» (collegamento account, dati conservati) è l'unico percorso per sbloccare. Rules non eseguite su emulator: `'email' in request.auth.token` da provare nel Rules Playground (ospite vs account con email) prima del deploy.

### D-09 — Indici Denormalizzati su users/{userId}
- **Problema**: Firestore non supporta `JOIN`; per listare "tutte le Persone a cui ho accesso" serve un indice
- **Decisione**: Array `personAccess: [personId, ...]` e `therapyAccess: ["personId_therapyId", ...]` nel documento utente, aggiornati nella transaction di riscatto invito lato client (vedi D-08)
- **Trade-off**: Duplicazione dati; in compenso query O(1) per il listing della Dashboard

### D-10 — Dosi Saltate: Logica Lazy On-Device
- **Problema**: Se l'utente non conferma una dose, quando marcarla `SKIPPED`?
- **Decisione**: Non marcare automaticamente a orario fisso; alla successiva apertura app (o tick WorkManager), il repository crea retrospettivamente i `MedicationLog` con `status=SKIPPED` per tutti gli Orari Schedulati passati non confermati
- **Trade-off**: Lo storico non è aggiornato in tempo reale se il dispositivo è spento; accettabile perché l'importante è che il progresso totale della terapia sia sempre corretto alla riapertura

### D-17 — Accesso Terapie: Livello Persona (MVP) → OR Therapy-Level (M6)
- **Problema**: Le therapy security rules usavano `uid in resource.data.memberIds` (therapy-level), ma la query `therapiesCollection(personId)` non ha filtro su `memberIds` → Firestore non può verificare staticamente l'autorizzazione → PERMISSION_DENIED.
- **Decisione (MVP)**: `allow read/update: uid in get(person).data.memberIds` — qualsiasi membro della Persona può vedere tutte le sue Terapie. Elimina il problema della query authorization perché `personId` è fisso nel path e la condizione non dipende da campi del documento Therapy.
- **Evoluzione (M6 — Share)**: quando si aggiunge la condivisione a livello Terapia, la rule diventa `uid in person.memberIds OR uid in therapy.memberIds`. I MedicationLogs dovranno analogamente accettare sia l'accesso person-level che therapy-level (due `get()` per operazione — costo accettabile dato il volume atteso).
- **Trade-off**: In MVP tutti i caregiver di una Persona vedono tutte le sue Terapie (no privacy granulare tra terapie). Accettabile perché la condivisione a livello Terapia è M6; nel frattempo un unico caregiver usa l'app.
- **Pattern `members` (Map) + `memberIds` (Array)**: entrambi i campi coesistono in Person e Therapy. La Map (`{"uid": "OWNER"}`) serve per i role-check (`members[uid] == "OWNER"`). L'Array (`["uid"]`) serve per `whereArrayContains` queries e `in` checks nelle rules. Devono essere sempre tenuti in sync ad ogni write (create/update/revoke).

### D-15 — No Cloud Functions: Spark Plan + Scelta Architetturale
- **Problema**: Cloud Functions richiedono piano Blaze (pay-as-you-go); ma c'è anche una ragione di design
- **Decisione**: Zero Cloud Functions per v1. M6 usa Firestore transactions atomiche lato client; M7 usa WorkManager per scheduling on-device. La logica server-side è garantita dalle Security Rules.
- **Trade-off**: Enforcement meno forte rispetto a una Function server-side (ma sufficiente con Rules ben scritte); in compenso: piano gratuito, app funziona offline totale, nessun cold start, nessun timeout Functions, architettura più portabile. Migrabile a Functions in futuro senza cambiare il domain layer.

### D-11 — Regione Firebase: europe-west1
- **Problema**: Compliance GDPR per dati sanitari (anche se non è un dispositivo medico certificato)
- **Decisione**: Tutti i servizi Firebase in `europe-west1` (Belgio)
- **Trade-off**: Latenza leggermente maggiore per utenti extra-EU; accettabile per un'app pensata per il mercato italiano/europeo

### D-12 — Nome App: Carezze
- **Problema**: Scegliere un nome warm/familiare, bilingue, portfolio-friendly
- **Decisione**: Carezze (working name — può cambiare prima del lancio). In italiano: tenerezza, gesto d'affetto. In inglese: contiene "Care" — cura, attenzione. Doppio significato senza spiegazioni.
- **Trade-off**: Potrebbe sembrare troppo neonatale per utenti adulti in terapia; in compenso è unico, memorabile, e racconta già la storia dell'app nel nome stesso

### D-13 — GitFlow
- **Problema**: Più agenti AI lavorano in parallelo su worktree separati
- **Decisione**: GitFlow standard con branch naming `bma/X.Y` per task agente
- **Trade-off**: Overhead merge; in compenso history pulita, milestones chiaramente isolate, PR review possibile a ogni task

### D-16 — Bottom Navigation Shell (NavHost annidato)
- **Problema**: la navigazione piatta metteva Dashboard, Persone e Impostazioni sullo stesso livello con back-stack confuso (freccia "indietro" da schermate che sono pari-livello)
- **Decisione**: shell `MainScreen` post-auth con `NavigationBar` Material 3 a 4 tab (Home, Persone, Profilo, Impostazioni) e inner NavHost; root NavHost gestisce solo il flusso auth. Tab switch con `saveState`/`restoreState` + `launchSingleTop`; bottom bar nascosta sulle schermate di dettaglio
- **Trade-off**: due NavController da coordinare; in compenso back-stack corretto per tab e gerarchia visiva chiara

### D-14 — TDD Obbligatorio
- **Problema**: Progetto portfolio deve dimostrare qualità ingegneristica
- **Decisione**: Test scritti prima dell'implementazione (red-green-refactor); coverage minima 80%
- **Trade-off**: Velocità di sviluppo iniziale ridotta; in compenso codebase testabile, domain layer puro (no Android SDK), refactoring sicuro

## Engineering Learnings

> Aggiornare durante lo sviluppo con pattern e gotcha scoperti.

- **Firestore query authorization**: per una query `list`, la rule deve essere verificabile staticamente da Firestore dato il set di filtri della query. Se la rule controlla `uid in resource.data.memberIds` ma la query non ha `.whereArrayContains("memberIds", uid)`, Firestore restituisce PERMISSION_DENIED sull'intera query. Soluzioni: (a) aggiungere `whereArrayContains` alla query, oppure (b) cambiare la rule con `get()` su un documento padre il cui path è fisso nel match — in quel caso Firestore valuta la condizione una volta sola per tutta la query.
- **Subcollection path nelle Firestore rules**: una rule su `match /activityLogs/{id}` copre solo la collezione top-level `/activityLogs`. Le subcollection (es. `persons/{personId}/activityLogs`) cadono nel catch-all `allow read, write: if false` se non esplicitamente coperte nel blocco `match /persons/{personId}`. Verificare sempre che il path nella rule rispecchi il path usato nel codice.
- **Firestore Timestamp**: mai esporre `com.google.firebase.Timestamp` al domain layer — mappare sempre in `java.time.Instant` nel data layer
- **Glance + Hilt**: usare `EntryPointAccessors.fromApplication()` per inject in GlanceAppWidget
- **Anonymous → Linked Auth**: `FirebaseAuth.currentUser.linkWithCredential()` preserva l'UID e quindi tutti i documenti Firestore esistenti
- **Versioni Gradle/Kotlin (M1)**: la macchina ha versioni più recenti del training LLM. Versioni verified in cache locale: AGP 8.9.1, Kotlin 2.2.10, KSP 2.2.10-2.0.2, Hilt 2.56.1. Aggiornare `libs.versions.toml` controllando sempre `~/.gradle/caches/modules-2/files-2.1/` prima di specificare versioni.
- **Detekt FunctionNaming + Compose**: le funzioni `@Composable` iniziano con maiuscola per convenzione. Aggiungere `ignoreAnnotated: ['Composable', 'Preview']` nella regola `FunctionNaming` di `config/detekt/detekt.yml`.
- **Ktlint Composable naming**: aggiungere `ktlint_function_naming_ignore_when_annotated_with = Composable,Preview` in `.editorconfig`.

- **Lint allineato (ktlint ↔ detekt)**: `max_line_length = 120` in `.editorconfig` è obbligatorio — senza, `ktlintFormat` ri-unisce le righe che detekt (MaxLineLength 120) boccia. Config detekt Compose-aware: `ignoreAnnotated: [Composable]` su LongMethod/LongParameterList, `[Preview]` su UnusedPrivateMember, `ignoreAnnotatedFunctions` su TooManyFunctions, `[Inject]` sui costruttori DI. `ReturnCount.excludeGuardClauses: true` esclude SOLO le guardie in testa alla funzione: gli elvis-return dentro un'espressione (es. argomenti di un costruttore) contano — hoistarli in `val x = ... ?: return null` iniziali. `InvalidPackageDeclaration` disattivata (mismatch dir/package documentato in 03). Niente `@Suppress`: preferire refactor (helper `enumOrNull`, mapper per tipo) o taratura config.
- **ViewModel UseCase shadowing → ANR**: se un `@HiltViewModel` ha una `private val` iniettata con lo stesso nome di una `fun` membro pubblica (es. `val updatePerson: UpdatePersonUseCase` + `fun updatePerson(...)`), Kotlin risolve la chiamata alla funzione membro — non all'invoke del use case — causando ricorsione infinita sul `viewModelScope`, CPU al 100% e ANR dopo 10 s. **Regola:** rinominare sempre le proprietà iniettate con suffisso `UseCase` (es. `updatePersonUseCase`) quando il nome collide con un metodo pubblico del ViewModel.

- **Widget (M8)**: config per istanza nello stato Glance `Preferences` (non DataStore globale): `getGlanceIdBy(appWidgetId)` nella config activity, poi `updateAppWidgetState` + `widget.update`. Le `ActionCallback` leggono Persona/Terapia dallo stato (non dai parametri) e delegano a `WidgetActionHandler` (testabile in JVM). Il countdown è statico al render: refresh da `MedicationReminderWorker` (`updateAll`) + `updatePeriodMillis` (min. effettivo ~30 min). Scelto di non usare `glance-appwidget-testing`/androidTest: logica estratta in classi pure + unit test (nessuna nuova dipendenza di test).
- **Glance: `provideGlance` gira UNA volta per sessione** — `update()` ricompone solo il contenuto di `provideContent` e rilegge `currentState()`. Leggere lo stato/dati fuori da `provideContent` lascia il widget congelato (bug trovato su device in M8: "Tocca per configurare" restava dopo la config). Regola: stato via `currentState<Preferences>()` dentro `provideContent`; dati async via `produceState` con chiavi = stato; per forzare un refresh senza cambio di stato incrementare una chiave (`WidgetKeys.REFRESH_TICK`, vedi `WidgetRefresher`).
- **Widget Pasto senza quantità**: il widget logga solo il `MealType` (amount/unit null) per restare 1-tap (Success Metric ≤ 2 tap); i dettagli si aggiungono dall'app.
- **`ktlintFormat` sull'intero repo è pericoloso**: il repo ha ~50 file con violazioni ktlint preesistenti (anche `detekt` è rosso su main); `./gradlew :app:ktlintFormat` li riscrive tutti. Per un task: formattare, poi `git checkout` dei file non di task. Debito tecnico da ripulire in M10.
- **Glance 1.2.0 + Kotlin 2.4.20/AGP 9.4.1/Compose BOM 2026.09**: compatibili (build verificata in 8.1).
- **Design system UI (8.7 → 5.7)**: da 3 mockup HTML (A Soft Card / B Brand Gradient / C Tiles; config: 1 due passi / 2 pagina unica / 3 bottom sheet) scelti **Widget B + Config 1**. Rifiutati: A (poca identità), C (più colori da tarare in dark), Config 2/3. Il design vale per tutta l'app: token e componenti condivisi in M5.7 (5.7.4–5.7.8); 8.7 li consuma. Trade-off B: gradiente = drawable XML in Glance, identico in chiaro/scuro.
- **Grafici dati (5.7.9)**: mockup HTML con card A/B, tile C, galleria per tipo di dato e 2 layout della schermata «Andamento»; **scelti: card B + Layout 1 (tab metriche)**; tile C in dashboard confermati (5.7.14); libreria (Canvas vs Vico) da decidere in 5.7.10. Dati dei mockup finti (peso 3,2→6,8 kg in 6 mesi: inferenza plausibile, non dati reali).
- **Tema M3 dalla palette logo (5.7.1/5.7.2/5.7.6)**: `Color.kt`/`Theme.kt` espongono un `ColorScheme` completo (primary navy/sky, secondary indigo/lavanda, tertiary violetto, `surfaceContainer*` bluastri); niente dynamic color. Le schermate esistenti si allineano ereditando il tema; solo i punti "firma" usano componenti Brand (`BrandSurface` gradient per card Persona/header/Welcome, `PersonAvatar`, `BrandChip`, `GlassIconButton`, `PillButton`, `StepIndicator`). Stringhe restano inline (fuori scope). Test device (screenshot) NON eseguiti in 5.7.6/5.7.7: telefono bloccato (PIN) — da fare in 5.7.3.
- **Gradient chiaro + preferenza tema (5.7.15/5.7.16, richiesta utente)**: con tema chiaro card/hero/widget usano un gradient chiaro (`#EAF5FD→#C9DAF6`, testo navy, glass bianco 70%, chip con testo scuro); in scuro resta navy (`#0A0E2C→#1F2D66`). Colori scelti da me (inferenza): ritoccabili in `BrandColors.LightSurface`. Tema scelto in Impostazioni (Sistema/Chiaro/Scuro) salvato in DataStore locale (NON in `User`/Firestore: per dispositivo, niente migrazione schema). Scartato `AppCompatDelegate` (app Compose-only). I widget Glance seguono sempre il tema di sistema (non vedono la preferenza app).
- **Grafici (5.7.10/5.7.11)**: libreria = Compose Canvas custom (nessuna nuova dipendenza: servono solo linee/aree/barre/punti, stile B pieno controllo). Colori serie e bande febbre in `ChartColors` (`BrandTokens.kt`). Aggregazioni in `ActivityStats` (oggetto puro, fuso orario iniettato) + `UnitConversions`; l'aderenza usa solo i `MedicationLog` esistenti (limite noto).
- **Procedura ktlintFormat sicura (aggiornata)**: con file in staging `git checkout -- <file>` ripristina dall'INDICE e sovrascrive il lavoro non ancora aggiunto (perso 5 file widget in 8.7). Usare invece: backup `cp -r app/src /tmp/bk_src` → `ktlintFormat` → ripristino dal backup (`cmp`) dei soli file non di task.
- **Andamento (5.7.12–5.7.14)**: un solo leaf TTEV (componenti+schermata+tile non dimostrabili separatamente). Peso sempre in kg (il `User` ha solo `temperatureUnit`; conversione da lb), temperatura nell'unità del profilo. Tile Dashboard solo quando è visibile UNA Persona (evita N query da 90 gg); con più Persone l'accesso è dalla riga «Andamento» nel dettaglio Persona (scelta mia, da validare). Periodi per metrica: Peso 30/90/180/Tutto, le altre 7/30 g. Aderenza = solo `MedicationLog` esistenti (dosi mai registrate non contano). Palette serie diversa per gradient chiaro (`Series*OnLight`) e scuro (`Series*OnGradient`).
- **Storico "30 giorni" = finestra UI, non cancellazione (verificato 2026-12-27)**: nessun codice/Rules/indice cancella i log (`fieldOverrides: []`, `functions/` vuota); i 30 gg erano `HistoryViewModel` (`minus(30, DAYS)`), **rimossi in 5.9** (`from = Instant.EPOCH`, Storico mostra tutto); restano 7 gg in `DashboardViewModel` e `ChartPeriod`. La finestra 30 gg tornerà solo come limite free di D-18. Nessuna TTL su `carezze-prod` (verificato con `firebase firestore:indexes --database carezze-prod`): i log oltre 30 gg sono ancora su Firestore. Dettagli e piano Pro: [specs/pro-tier.md](specs/pro-tier.md) (D-18, M11).
- **Lint verde (2026-12-28)**: `ktlintCheck` e `detekt` a 0. Config `detekt.yml`: `UnusedPrivateMember` ignora anche `@PreviewLightDark` (31 preview, prima solo `@Preview`); `CyclomaticComplexMethod` ignora `@Composable` (come già `LongMethod`/`LongParameterList`). `@Suppress` motivati e locali: `LongParameterList` su `NotificationHelper.postMedicationReminder`, `TooManyFunctions` su `AuthRepository`, `TooGenericExceptionCaught` su `NotificationActionReceiver.onReceive` (un receiver non deve crashare e deve chiamare `pending.finish()`). Refactor a comportamento invariato: `MedicationReminderWorker.doWork` (estratti `dueSlot`/`remindIfUnconfirmed`), `InvitationRepositoryImpl.revokeInternal` (estratto `deleteLogsLoggedBy`), `MembersScreen` senza il parametro `personId` inutilizzato (lo legge il ViewModel da `SavedStateHandle`).
- **GitHub Actions su Node 24 (2026-12-28)**: i warning «Node.js 20 is deprecated» venivano dalle action `@v4`. Aggiornate in `ci.yml` e `firebase-distribute.yml`: `checkout@v6`, `setup-java@v5`, `upload-artifact@v6` (tutte `node24`). Non verificato in CI (serve un run); `npm install -g firebase-tools` usa il Node del runner, non è una action.

## Known Issues

_(tutte le issue aperte di M5.5 chiuse in 5.5.1–5.5.8: QuickLog per-persona, evento farmaco, titolo sheet, back su tab radice, preview duplicate, tab Profilo — vedere work/5.5/)_
- **Dato anomalo (visto su device in 5.7.12)**: Vicky ha un `Weight` da `3390` con unità KG (grammi inseriti come kg) che schiaccia la scala del grafico; l'app non valida il range in input. Possibile task: validazione/avviso su peso e conversione grammi.
