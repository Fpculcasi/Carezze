# Code Map — Carezze

## Hot Paths / Performance Critical

- `DashboardViewModel` — `filteredPersons: StateFlow` (combine di persons + selectedPersonId + searchQuery); `recentLogs` usa `filteredPersons.flatMapLatest`
- `ActivityLogRepositoryImpl.streamLogs(personId, from, to)` — query Firestore con range timestamp, indice composito richiesto
- `MedicationLogRepositoryImpl.streamPendingDoses(therapyId)` — polling per countdown widget
- `GlanceWidget.update()` — deve completare in < 500ms (limit Android widget framework); `TherapyWidget.provideGlance` legge Room + `getConfirmedLogsForTherapy` per istanza

## Test Coverage Overview

| Milestone | Unit Tests | Instrumented | Coverage |
|---|---|---|---|
| M1 (bootstrap) | 0 | 0 | N/A (nessun domain logic ancora) |
| M2 (auth) — task 2.1 | 5 (SignInAnonymously × 2, ObserveAuthState × 3) | 0 | domain/usecase/auth |
| M2 (auth) — task 2.3 | 6 (SignInWithEmail × 2, CreateUser × 2, LinkWithEmail × 2) | 0 | domain/usecase/auth |
| M2 (auth) — task 2.4 | 4 (SignInWithGoogle × 2, LinkWithGoogle × 2) | 0 | domain/usecase/auth |
| M2 (user) — task 2.5 | 6 (SyncUser × 2, GetUser × 2, ObserveUser × 2) | 0 | domain/usecase/user |
| **M2 total** | **21** | **0** | all auth + user use cases |
| M3 (person) — task 3.5 | 5 (CreatePerson × 1+, GetPerson × 1+, UpdatePerson × 1+, DeletePerson × 1+, ObservePersons × 1+) | 0 | domain/usecase/person |
| **M3 total** | **5** | **0** | all person use cases |
| M4 (therapy) — task 4.7 | 17 (ScheduleCalculator × 6, CreateTherapy × 2, GetTherapy × 2, UpdateTherapy × 2, DeleteTherapy × 2, ObserveTherapies × 1, LogMedication × 2) | 0 | domain/usecase/therapy |
| **M4 total** | **17** | **0** | all therapy use cases + schedule logic |

| M6 (sharing) — task 6.1 | 8 (Generate × 2, Redeem × 2, RevokeAccess × 2, ObserveInvitations × 2) | 0 | domain/usecase/invitation |
| M6 (sharing) — task 6.9 | 6 (generateCode × 2, validateRevokeArgs × 3, repeated uniqueness × 1) | 0 | data/repository/InvitationRepositoryImpl |
| M6 (sharing) — task 6.10 | 15 nuovi (alfabeto codice +1, Redeem use case +1, `InvitationLifecycleUseCasesTest` 5, `InvitationUiLogicTest` 8: mapping membri/inviti, formatter, errori redeem) | 0 | use case lifecycle + `ui/invitation` logica pura; suite completa 198 test verdi |
| M6 (sharing) — task 6.11 | 3 (`PersonTest.isOwner`: owner / editor / non-membro e null) | 0 | `domain/model/Person.isOwner`; suite completa 201 test verdi |
| M6 (sharing) — task 6.12 | 5 (`UserTest.canUseInvitations` 3, `GuestInvitationGuardTest` 2: ospite bloccato in Generate e Redeem) | 0 | `domain/model/User`, ViewModel invitation; suite completa 206 test verdi |
| **M6 total** | **37** | **0** | invitation use cases + repository helpers + UI logic + ownership + guest guard |

| M7 (notifications) — task 7.7 | 8 (computeDueDoses × 8) | 0 | data/worker/MedicationReminderWorker |
| **M7 total** | **8** | **0** | scheduling window logic |

| M8 (widget) — task 8.6 | 23 (NextDoseCalculator × 13, WidgetActionHandler × 5, WidgetFormatters × 5) | 0 (nessun device) | widget/ logica pura + azioni |
| **M8 total** | **23** | **0** | next-dose logic, action handler, formatters |

> Aggiornare dopo ogni milestone. Target: ≥ 80% su domain + data layer.

## Navigazione / Schermate

**Struttura (post bottom-bar):** `AppNavigation` (root NavHost): Welcome → Login/Register/ForgotPassword/**EmailVerification** → `Main`. `MainScreen` = shell con `Scaffold` + `NavigationBar` a 4 tab (Home/Dashboard, Persone, Profilo, Impostazioni) + inner NavHost; la bottom bar è visibile solo sulle 4 route radice, nascosta sulle schermate di dettaglio. `EmailVerification` è nel root NavHost (non in `Main`): bloccante fino a verifica email.

**AuthUiState:** `Loading | SignedOut | Anonymous | PendingEmailVerification | Authenticated`. Mapping: anonimo → `Anonymous`; email non verificata → `PendingEmailVerification`; email verificata o Google → `Authenticated`. Root `LaunchedEffect(authState)` gestisce navigazione su `SignedOut` e `PendingEmailVerification`.

| Schermata | File (futuro) | Auth richiesta | Descrizione |
|---|---|---|---|
| Splash / Welcome | `ui/auth/WelcomeScreen.kt` ✅ | No | Entry point: locale o registrazione; hero gradient + logo su cerchio bianco + CTA pill (5.7.6) |
| Login | `ui/auth/LoginScreen.kt` ✅ | No | Email/password, Google |
| Register | `ui/auth/RegisterScreen.kt` ✅ | No | Nuovo account + migrazione locale; checkbox T&C obbligatorio |
| Verifica Email | `ui/auth/EmailVerificationScreen.kt` ✅ | Sì (email non verificata) | Blocco post-registrazione email; "Ho verificato" + resend 60s cooldown |
| Privacy & Dati | `ui/settings/PrivacyDataScreen.kt` ✅ | No | Riepilogo raccolta dati + link GitHub Pages policy |
| Dashboard | `ui/dashboard/DashboardScreen.kt` ✅ (stub) | No (locale ok) | Card view (`PersonCard` = `BrandSurface` con `PersonAvatar`, `BrandChip` eventi 7gg, `GlassIconButton` "+") / Feed view toggle (M5, 5.7.6) |
| Quick Log Sheet | `ui/dashboard/QuickLogSheet.kt` | No | Bottom sheet 1-tap event; selezione tipo con `TypeTile` tonal, titolo kind+Persona, salva pill (5.7.7) |
| Lista Persone | `ui/person/PersonListScreen.kt` ✅ | No | Tutte le Persone accessibili |
| Dettaglio Persona | `ui/person/PersonDetailScreen.kt` ✅ (stub) | No | Header `BrandSurface` con avatar + elenco terapie in card tonal (M4/M5, 5.7.6); «Condividi» solo se `Person.isOwner(currentUserId)` (`canInvite`, 6.11/D-20); da ospite «Condividi» apre `AccountRequiredDialog` (6.12/D-21) |
| Aggiungi/Modifica Persona | `ui/person/EditPersonScreen.kt` ✅ | No | Form Persona |
| Dettaglio Terapia | `ui/therapy/TherapyDetailScreen.kt` ✅ | No | Farmaci, barra progresso, contatore dosi rimanenti; FAB Modifica → EditTherapyScreen; overflow "Storico dosi" → TherapyLogScreen + "Termina" (dialog soft) + "Elimina" (dialog hard) |
| Storico Dosi | `ui/therapy/TherapyLogScreen.kt` ✅ | No | Lista cronologica MedicationLog con nome farmaco + badge stato (TAKEN/SKIPPED/PENDING) + badge "Manuale"; FAB aggiunta dose manuale (dropdown farmaco + data + ora) |
| Aggiungi Terapia | `ui/therapy/AddTherapyScreen.kt` ✅ | No | Wizard 2-step (info + farmaci) con `StepIndicator`, `PillButton`, farmaci in card tonal (5.7.7) |
| Modifica Terapia | `ui/therapy/EditTherapyScreen.kt` ✅ | No | Wizard 2-step pre-popolato (stesso stile Add, 5.7.7); salva via `UpdateTherapyUseCase` |
| Storico Lista | `ui/history/HistoryListScreen.kt` | No | Feed cronologico filtrato |
| Storico Calendario | `ui/history/HistoryCalendarScreen.kt` | No | Vista mensile + dettaglio giorno |
| Genera Invito | `ui/invitation/GenerateInvitationScreen.kt` ✅ | Sì | QR + codice + countdown scadenza + "Condividi"; **live** (listener su invito): appena accettato mostra nome/email/data + «Vedi membri»; «Annulla invito» (D-19) |
| Riscatta Invito | `ui/invitation/RedeemInvitationScreen.kt` ✅ | Sì (account con email) | Input 8-char → **anteprima** («X ti invita a P», nome+email visibili) → Accetta/Rifiuta (D-19); QR scanner rinviato |
| Account richiesto (ospite) | `ui/invitation/AccountRequired.kt` ✅ | — | `AccountRequiredDialog` (Registrati/Accedi/Annulla: Dettaglio Persona e Membri), `AccountRequiredNotice` (Profilo ospite), `ACCOUNT_REQUIRED_MESSAGE`; gating `User.canUseInvitations` (6.12/D-21) |
| Gestione Membri | `ui/invitation/MembersScreen.kt` ✅ | Sì | Sezione Membri (nome, email, «accettato il…») + «Revoca»; sezione Inviti (in attesa+Annulla / accettato da X (email) / scaduto) + «Nuovo invito»; mapping puro `buildMemberItems`/`buildInviteItems`; `InvitationFormatters.kt` (`formatRemaining`, `formatDateTime`) |
| Impostazioni | `ui/settings/SettingsScreen.kt` ✅ | No | Lingua, unità temperatura, quiet hours in card tonal (Account/notifiche: M7) |

## Use Cases (Domain)

| Use Case | File | Input | Output / Side Effect |
|---|---|---|---|
| `SaveConsentUseCase` | `domain/usecase/user/` | `userId: String` | scrive `consentGivenAt = serverTimestamp()` su Firestore `users/{uid}` |
| `SignInAnonymouslyUseCase` | `domain/usecase/auth/` | — | `Result<User>` anonimo da Firebase Auth |
| `GetCurrentUserUseCase` | `domain/usecase/auth/` | — | `User?` sincrono dal repository |
| `ObserveAuthStateUseCase` | `domain/usecase/auth/` | — | `Flow<User?>` real-time auth state |
| `CreatePersonUseCase` | `domain/usecase/person/` | `name, nickname?` | `Person` creata in Firestore + Room |
| `CreateTherapyUseCase` | `domain/usecase/therapy/` | `personId, name, startDate, duration, medications, userId` | `Result<Therapy>` |
| `GetTherapyUseCase` | `domain/usecase/therapy/` | `personId, therapyId` | `Result<Therapy>` |
| `UpdateTherapyUseCase` | `domain/usecase/therapy/` | `Therapy` | `Result<Unit>` |
| `DeleteTherapyUseCase` | `domain/usecase/therapy/` | `personId, therapyId` | `Result<Unit>` |
| `ObserveTherapiesUseCase` | `domain/usecase/therapy/` | `personId` | `Flow<List<Therapy>>` |
| `ObserveLogsUseCase` | `domain/usecase/therapy/` | `personId, therapyId` | `Flow<List<MedicationLog>>` |
| `LogMedicationUseCase` | `domain/usecase/therapy/` | `personId, therapyId, medicationId, scheduledTime, status, userId` | `Result<MedicationLog>` |
| `LogActivityUseCase` | `personId, ActivityLog` | Log scritto locale + Firestore |
| `GenerateInvitationUseCase` | `type, targetId` | `Invitation` con codice 8 char (id doc = codice) |
| `GetInvitationUseCase` | `code` | anteprima, NON consuma; fallisce se inesistente/usato/scaduto |
| `ObserveInvitationUseCase` | `code` | `Flow<Invitation?>` live (`null` = annullato) |
| `RedeemInvitationUseCase` | `code, userId, userName, userEmail` | transaction: invito `used` + nome/email/data, utente EDITOR |
| `CancelInvitationUseCase` | `code` | elimina un invito non usato (solo creatore) |
| `RevokeAccessUseCase` | `targetId, userId` | Rimuove Membro + cancella suoi dati |
| `ObservePersonsUseCase` | `userId` | `Flow<List<Person>>` real-time |
| `ObservePersonColorUseCase` | `personId` | `Flow<Int>` indice colore locale (DataStore) |
| `SetPersonColorUseCase` | `personId, colorIndex: Int` | salva indice in `PersonColorStore` |
| `ObserveActivityLogsUseCase` | `personId, DateRange` | `Flow<List<ActivityLog>>` |
| `ObservePendingDosesUseCase` | `userId` | `Flow<List<PendingDose>>` per widget |

## Utility Data Layer

| Classe | File | Funzione |
|---|---|---|
| `QrCodeGenerator` | `data/util/QrCodeGenerator.kt` | Converte stringa codice in `Bitmap` via ZXing `QRCodeWriter`; `@Singleton` Hilt; `fun generate(content, size=512): Bitmap` |

## Dati Locali (DataStore)

| Store | File | Chiavi | Nota |
|---|---|---|---|
| `PersonColorStore` | `data/local/PersonColorStore.kt` | `color_<personId>` → `Int` (0-7) | preferenza locale, mai su Firestore |

## Dati Locali (Room) — aggiunto in M5.6

`CarezzeDatabase` (versione 1) — `data/local/db/CarezzeDatabase.kt` — 3 tabelle; DI in `di/RoomModule.kt`

| Entity | Tabella | Colonne chiave | syncStatus |
|---|---|---|---|
| `ActivityLogEntity` | `activity_logs` | id, personId, type, timestampEpochSecond, loggedBy, dataJson | `String` (PENDING/SYNCED/ERROR) |
| `TherapyEntity` | `therapies` | id, personId, name, durationJson, medicationsJson, membersJson, isActive | `String` |
| `MedicationLogEntity` | `medication_logs` | id, therapyId, personId, medicationId, scheduledTimeEpochSecond, status | `String` |

| DAO | File | Operazioni |
|---|---|---|
| `ActivityLogDao` | `data/local/db/dao/` | `upsert`, `observe(personId, from, to): Flow`, `updateSyncStatus`, `getDistinctPersonIds(since)`, `getLastLogByType(personId, type)` |
| `TherapyDao` | `data/local/db/dao/` | `upsert`, `observe(personId): Flow`, `updateSyncStatus`, `getActiveTherapies(): List<TherapyEntity>` |
| `MedicationLogDao` | `data/local/db/dao/` | `upsert`, `observe(personId, therapyId): Flow`, `updateSyncStatus`, `getConfirmedLogsInWindow(therapyId, medicationId, from, to)` |

## Notifiche & WorkManager (M7)

| Classe | File | Funzione |
|---|---|---|
| `MedicationReminderWorker` | `data/worker/MedicationReminderWorker.kt` | `@HiltWorker` CoroutineWorker, 15 min periodic; legge terapie attive da Room, calcola dosi nella finestra [now, now+30min], posta notifiche locali. `companion.computeDueDoses(times, now, windowMinutes)` puro (testato) |
| `InactivityCheckWorker` | `data/worker/InactivityCheckWorker.kt` | `@HiltWorker` CoroutineWorker, 30 min periodic; controlla ultime attività per tipo per persona, avvisa se delta > soglia (4h diaper/meal, 24h sleep, 48h temperatura, 7gg peso) |
| `NotificationHelper` | `data/worker/NotificationHelper.kt` | `@Singleton`; canali `medication_reminder` + `inactivity_alert`; `postMedicationReminder(...)` con action "Preso" + PendingIntent broadcast; `postInactivityAlert(...)` |
| `CarezzeMessagingService` | `data/service/CarezzeMessagingService.kt` | `@AndroidEntryPoint FirebaseMessagingService`; `onNewToken` → `updateFcmToken`; `onMessageReceived` → parse data map → NotificationHelper |
| `NotificationActionReceiver` | `data/service/NotificationActionReceiver.kt` | `@AndroidEntryPoint BroadcastReceiver`; `ACTION_MEDICATION_TAKEN` → `LogMedicationUseCase(TAKEN)` via `goAsync()` → cancel notifica |

**Intent extras (M7):** `EXTRA_ROUTE_TYPE`, `EXTRA_PERSON_ID`, `EXTRA_THERAPY_ID` (in `CarezzeMessagingService`); `EXTRA_MEDICATION_ID`, `EXTRA_SCHEDULED_TIME`, `EXTRA_NOTIF_ID` (in `NotificationActionReceiver`).

**WorkManager config (M7):** `CarezzeApplication` implementa `Configuration.Provider` con `HiltWorkerFactory`; auto-init WorkManager disabilitato nel manifest; workers schedulati in `onCreate()` con `ExistingPeriodicWorkPolicy.KEEP`.

**FCM token:** `UserRepository.updateFcmToken(uid, token)` → `FieldValue.arrayUnion(token)` su `users/{uid}.fcmTokens`.

**Pattern Repository (M5.6):** `logActivity`/`createTherapy`/`logMedication` sono Room-first (Room PENDING → return) + `launch { syncToFirestore(...) }` con 4 tentativi backoff 1s/2s/4s. `observe*` usa `channelFlow { Firestore listener → upsert Room SYNCED; Room flow → emit }`.

**SyncStatus** — `domain/model/SyncStatus.kt` — enum SYNCED/PENDING/ERROR. Aggiunto come campo abstract su `ActivityLog` e come campo (default SYNCED) su `Therapy` e `MedicationLog`.

**UI SyncDot** — dot 8dp (tertiary=PENDING, error=ERROR, invisible=SYNCED) in `HistoryListScreen` (trailingContent) e `TherapyLogScreen` (MedicationLogCard).

**Fire-and-forget:** `QuickLogViewModel.save()` + `logMedication()` + `confirmScheduledDose()` → `isSaved=true` immediato + Toast "Registrato". `TherapyViewModel.submitTherapy()` → `onDone()` immediato + Toast "Terapia salvata". `TherapyLogScreen.AddManualLogDialog` → Toast "Dose registrata".

## Widget Glance (M8)

`widget/` — 3 widget, config per istanza nello stato Glance `Preferences` (`WidgetKeys`: person_id/person_name/therapy_id/therapy_name + ultimo feedback). UI in stile "Brand Gradient" (`WidgetUi.kt`: `WidgetSurface` con drawable `widget_bg_brand` chiaro/scuro, header kind MAIUSC + Persona, `ActionTile` glass, `PrimaryTile` sky, `CountdownChip`; colori da `BrandColors`).

| Classe | File | Funzione |
|---|---|---|
| `TherapyWidget` / `TherapyWidgetReceiver` | `widget/TherapyWidget.kt`, `WidgetReceivers.kt` | prossima dose + countdown + bottone "Preso" (`MarkTakenAction`); refresh via `MedicationReminderWorker` → `WidgetRefresher` (15 min) + `updatePeriodMillis` 30 min |
| `DiaperWidget` | `widget/DiaperWidget.kt` | Pipì / Pupù / Entrambi (`LogDiaperAction`) |
| `MealWidget` | `widget/MealWidget.kt` | Seno / Formula / Solido (`LogMealAction`, senza quantità) |
| `WidgetConfigActivity` | `widget/WidgetConfigActivity.kt` | `APPWIDGET_CONFIGURE` + `reconfigurable`: config a 2 passi (Persona → Terapia; 1 solo passo per Pannolino/Pasto) con `StepIndicator`/`SelectableCard`/`PillButton`, avatar col colore `PersonColorStore`; RESULT_CANCELED → widget non aggiunto |
| `WidgetEntryPoint` | `widget/WidgetEntryPoint.kt` | `@EntryPoint` Hilt → `WidgetDataSource`, `WidgetActionHandler` |
| `WidgetDataSource` | `widget/WidgetDataSource.kt` | `persons()`, `activeTherapies(personId)`, `nextDose(...)` (Room-first, timeout 5s sulle fetch) |
| `WidgetActionHandler` | `widget/WidgetActionHandler.kt` | `logDiaper/logMeal/markTaken` via `LogActivityUseCase`/`LogMedicationUseCase`; failure se nessun utente |
| `NextDoseCalculator` | `widget/NextDoseCalculator.kt` | puro (testato): prima dose non confermata oggi (in ritardo fino a 2h) o domani; tolleranza match 60s; rispetta `Fixed` duration |
| `WidgetStateStore` / `WidgetConfig` / `WidgetKind` | `widget/WidgetConfig.kt` | lettura/scrittura stato per istanza; `WidgetKind.fromReceiver` per riconoscere il provider |
| `WidgetFormatters` | `widget/WidgetFormatters.kt` | `durationLabel`, `timeLabel` |
| `MedicationLogDao.getConfirmedLogsForTherapy` | `data/local/db/dao/` | log TAKEN/SKIPPED di una terapia in una finestra (per `nextDose`) |

Risorse: `res/xml/{therapy,diaper,meal}_widget_info.xml`, stringhe `widget_*` (solo IT; EN in M9). Manifest: 3 `receiver` + `WidgetConfigActivity`.

## Design system "Brand Gradient" (M5.7.4/5.7.5)

Riferimento visivo: `work/8/8.7/mockups/index.html`. Token in `ui/theme/BrandTokens.kt` (`BrandColors`, `BrandShapes`, `BrandType`, `brandGradient(dark)`/`rememberBrandGradient()`); il gradient widget è duplicato in `res/drawable{,-night}/widget_bg_brand.xml` (tenere allineati). Componenti in `ui/components/BrandComponents.kt`: `PersonAvatar`, `StepIndicator`, `SelectableCard`, `BrandCard`, `PillButton` (con `@Preview`). Aggiunti `BrandSurface` (contenitore gradient cliccabile), `BrandChip`, `GlassIconButton`. `CarezzeTheme` (`Theme.kt` + `Color.kt`) espone ora un `ColorScheme` M3 completo chiaro/scuro dalla palette logo (no dynamic color). Usati da widget config, Dashboard, Persone, Profilo, Welcome, wizard terapia, `QuickLogSheet`. **Tema (5.7.15/5.7.16)**: `CarezzeTheme(darkTheme)` espone `LocalDarkTheme`; i colori sopra il gradient sono in `BrandColors.surface(dark)` → `BrandSurfaceColors` (variante chiara sky→lavanda con testo navy, scura navy con testo bianco), letti nei composable via `BrandTheme.colors`; widget: `ColorProvider(day, night)` + `drawable/widget_bg_brand` chiaro (segue il tema di SISTEMA). Preferenza Sistema/Chiaro/Scuro: `domain/model/ThemeMode.kt`, `data/local/ThemePreferenceStore.kt` (DataStore `theme_preference`, per dispositivo), letta in `MainActivity` (aggiorna anche le barre di sistema) e impostata da `SettingsScreen` (`ThemeModeSelector` a 3 segmenti).

## Statistiche grafici (M5.7.10/5.7.11)

`domain/usecase/stats/ActivityStats.kt` — funzioni pure per «Andamento»: `weightSeries`/`heightSeries`/`temperatureSeries` (+ `summarize`), `diapersPerDay`, `mealsPerDay`, `sleepPerDay` (notte 20–08 / pisolini, spezzato a mezzanotte), `adherence`; `ChartPeriod` (7/30/90/180/Tutto), `UnitConversions` (kg/lb, cm/in, °C/°F). Colori serie: `ChartColors` in `ui/theme/BrandTokens.kt`. Test: `ActivityStatsTest`.

## Grafici e «Andamento» (M5.7.12–5.7.14)

`ui/components/charts/` — Canvas stile B theme-aware: `ChartPalette` (`rememberChartPalette()`), `LineChart` (area, fasce, tooltip, tap/drag), `StackedBarChart(+Legend)`, `SleepTimeline`, `AdherenceDots`, `Sparkline`, `PeriodSelector`, `ChartCard`. `ui/trend/` — `TrendBuilder` (puro: dati → `TrendContent` per tab Peso/Temp./Pannolini/Pasti/Sonno/Terapia; periodo «Tutto» su tutte le tab, 5.7.17: sopra 90 giorni barre pannolini/pasti per settimana (somma), timeline sonno limitata agli ultimi 90 giorni, `startDate` di Tutto = più vecchio fra log e dosi), `TrendTiles` (tile Dashboard), `TrendViewModel` + `TrendScreen` (route `Trend(personId, metric?)`), `TrendTilesViewModel` + `PersonTrendTiles` (Dashboard, solo con UNA Persona visibile). Entry: riga «Andamento» in `PersonDetailScreen`, tile in `DashboardScreen`. Dominio: `SleepSegments` (timeline sonno). Test: `TrendBuilderTest`, `TrendTilesTest`, `TrendViewModelTest`, `SleepSegmentsTest`.

## Palette Persone

`ui/theme/PersonColors.kt` — 8 colori (`PersonColorPalette: List<Color>`), helper `personColor(index)`. Colore visibile in: card Dashboard, FilterChip, feed attività, lista Persone. Picker in PersonDetail (8 swatches circolari).

## Data Schemas — Firestore

> ⚠️ Flag schema mismatches with ⚠️ — the #1 source of integration bugs.

### Schema: users/{userId}

| Campo | Tipo | Esempio | Owner |
|---|---|---|---|
| `email` | `String?` | `"Francesco@email.it"` | Auth |
| `displayName` | `String` | `"Francesco Rossi"` | User |
| `language` | `String` (`"it"` \| `"en"`) | `"it"` | User |
| `temperatureUnit` | `String` (`"C"` \| `"F"`) | `"C"` | User |
| `quietHoursStart` | `String` (`"HH:mm"`) | `"22:00"` | User |
| `quietHoursEnd` | `String` (`"HH:mm"`) | `"07:00"` | User |
| `fcmTokens` | `List<String>` | `["token1"]` | System |
| `personAccess` | `List<String>` | `["pid1","pid2"]` | System |
| `therapyAccess` | `List<String>` | `["pid1_tid1"]` | System |
| `createdAt` | `Timestamp` | — | System |
| `updatedAt` | `Timestamp` | — | System |

### Schema: persons/{personId}

| Campo | Tipo | Esempio | Owner |
|---|---|---|---|
| `name` | `String` | `"Vittoria"` | User |
| `nickname` | `String?` | `"Vicky"` | User |
| `createdBy` | `String` (userId) | `"uid123"` | System |
| `members` | `Map<String, String>` | `{"uid1":"owner","uid2":"editor"}` | System |
| `memberIds` | `List<String>` | `["uid1","uid2"]` | System (denorm. per `arrayContains` query) |
| `createdAt` | `Timestamp` | — | System |
| `updatedAt` | `Timestamp` | — | System |

### Schema: persons/{personId}/therapies/{therapyId}

| Campo | Tipo | Esempio | Owner |
|---|---|---|---|
| `name` | `String` | `"Terapia post-intervento"` | User |
| `personId` | `String` | `"pid1"` | System (denorm.) |
| `createdBy` | `String` | `"uid1"` | System |
| `startDate` | `Timestamp` | — | User |
| `duration` | `Map` | `{"type":"fixed","days":7}` | User |
| `isActive` | `Boolean` | `true` | System |
| `members` | `Map<String, String>` | `{"uid1":"owner"}` | System |
| `medications` | `List<Map>` | vedi sotto | User |
| `createdAt` | `Timestamp` | — | System |
| `updatedAt` | `Timestamp` | — | System |

**Struttura elemento `medications[]`:**

| Campo | Tipo | Default | Descrizione |
|---|---|---|---|
| `id` | `String` (UUID) | generato | Identificativo univoco |
| `name` | `String` | — | Nome farmaco (testo libero) |
| `dosage` | `Double` | `1.0` | Quantità per dose |
| `dosageUnit` | `String` | `"pillola"` | Unità (pillola, ml, gocce…) |
| `frequencyHours` | `Int` | `24` | Ogni quante ore |
| `scheduledTimes` | `List<String>` | calcolato | Orari `["HH:mm"]` auto-calcolati, modificabili |
| `startDate` | `Timestamp` | oggi | Prima dose |
| `notes` | `String?` | null | Note opzionali |

### Schema: persons/{personId}/therapies/{therapyId}/medicationLogs/{logId}

| Campo | Tipo | Esempio | Owner |
|---|---|---|---|
| `medicationId` | `String` | `"med-uuid"` | System |
| `scheduledTime` | `Timestamp` | — | System (calcolato) |
| `actualTime` | `Timestamp?` | — | System (al momento della conferma) |
| `status` | `String` (`"taken"` \| `"skipped"` \| `"pending"`) | `"pending"` | System/User |
| `loggedBy` | `String?` (userId) | — | System |
| `createdAt` | `Timestamp` | — | System |

### Schema: persons/{personId}/activityLogs/{logId}

| Campo | Tipo | Valori | Owner |
|---|---|---|---|
| `type` | `String` | `meal` \| `diaper` \| `sleep_start` \| `sleep_end` \| `temperature` \| `weight` \| `hygiene` | User |
| `timestamp` | `Timestamp` | — | User |
| `loggedBy` | `String` (userId) | — | System |
| `data` | `Map` | vedi sotto | User |
| `createdAt` | `Timestamp` | — | System |

**Struttura `data` per tipo:**

| Tipo | Campi | Note |
|---|---|---|
| `meal` | `amount: Double?, amountUnit: String? (ml/min/g), mealType: String? (breast/formula/solid), notes: String?` | amount+unit obbligatori se mealType≠breast |
| `diaper` | `diaperType: String (dry/wet/dirty/both), notes: String?` | — |
| `sleep_start` | *(vuoto)* | Il timestamp del log è l'orario di inizio |
| `sleep_end` | *(vuoto)* | Il timestamp del log è l'orario di fine |
| `temperature` | `temperature: Double, unit: String (C/F), method: String? (axillary/rectal/ear/forehead), notes: String?` | — |
| `weight` | `weight: Double, weightUnit: String (kg/lb), height: Double?, heightUnit: String? (cm/in), notes: String?` | — |
| `hygiene` | `notes: String?` | — |

### Schema: invitations/{code}

> ⚠️ **Il doc id È il codice** (D-19, prima id casuale + query per `code`). Le rules agganciano l'invito dal campo `redeemedInvitationId` scritto sul doc target (persona/terapia) nella stessa transaction del riscatto.

| Campo | Tipo | Esempio | Owner |
|---|---|---|---|
| `type` | `String` (`"person"` \| `"therapy"`) | `"person"` | User |
| `targetId` | `String` | `"pid1"` | System |
| `personId` | `String?` | `"pid1"` | System (se type=therapy) |
| `targetName` | `String` | `"Vittoria"` | System (denorm.) |
| `createdBy` | `String` | `"uid1"` | System |
| `createdByName` | `String` | `"Francesco"` | System (denorm.) |
| `code` | `String` (8 char) | `"AB12CD34"` | System |
| `expiresAt` | `Timestamp` | createdAt + 24h | System |
| `used` | `Boolean` | `false` | System |
| `usedBy` | `String?` | — | System |
| `usedByName` | `String?` | `"Maria Rossi"` | System (scritto dal redeemer) |
| `usedByEmail` | `String?` | `"maria@email.it"` | System (== `auth.token.email`, imposto dalle rules) |
| `usedAt` | `Timestamp?` | — | System (`request.time`) |
| `createdAt` | `Timestamp` | — | System |

`persons/{id}` e `persons/{pid}/therapies/{tid}` hanno anche `redeemedInvitationId: String?` (ultimo invito riscattato; ignorato dai mapper).

## Domain Models (Kotlin)

> Path: `app/src/main/kotlin/com/carezze/app/domain/model/` | Package: `com.fpculcasi.carezze.domain.model`
> **Note:** Physical dir is `com/carezze/app/` but package is `com.fpculcasi.carezze` (namespace from build.gradle).

```kotlin
// --- User ---
data class User(
    val id: String,
    val email: String?,
    val displayName: String,
    val language: Language,
    val temperatureUnit: TemperatureUnit,
    val quietHoursStart: String,   // "HH:mm"
    val quietHoursEnd: String,     // "HH:mm"
    val personAccess: List<String>,
    val therapyAccess: List<String>
)
enum class Language { IT, EN }
enum class TemperatureUnit { C, F }

// --- Person ---
data class Person(
    val id: String,
    val name: String,
    val nickname: String?,
    val createdBy: String,
    val members: Map<String, MemberRole>
)
enum class MemberRole { OWNER, EDITOR }

// --- Therapy ---
data class Therapy(
    val id: String,
    val personId: String,
    val name: String,
    val createdBy: String,
    val startDate: LocalDate,
    val duration: TherapyDuration,
    val isActive: Boolean,
    val members: Map<String, MemberRole>,
    val medications: List<Medication>
)
sealed class TherapyDuration {
    object Indefinite : TherapyDuration()
    data class Fixed(val days: Int) : TherapyDuration()
}

// --- Medication ---
data class Medication(
    val id: String,
    val name: String,
    val dosage: Double,
    val dosageUnit: String,
    val frequencyHours: Int,
    val scheduledTimes: List<String>, // ["HH:mm"]
    val startDate: LocalDate,
    val notes: String?
)

// --- MedicationLog ---
data class MedicationLog(
    val id: String,
    val therapyId: String,
    val medicationId: String,
    val scheduledTime: Instant,
    val actualTime: Instant?,
    val status: MedicationStatus,
    val loggedBy: String?
)
enum class MedicationStatus { TAKEN, SKIPPED, PENDING }

// --- ActivityLog (sealed) ---
sealed class ActivityLog {
    abstract val id: String
    abstract val personId: String
    abstract val timestamp: Instant
    abstract val loggedBy: String

    data class Meal(
        override val id: String, override val personId: String,
        override val timestamp: Instant, override val loggedBy: String,
        val amount: Double?, val amountUnit: MealUnit?,
        val mealType: MealType?, val notes: String?
    ) : ActivityLog()

    data class Diaper(
        override val id: String, override val personId: String,
        override val timestamp: Instant, override val loggedBy: String,
        val diaperType: DiaperType, val notes: String?
    ) : ActivityLog()

    data class SleepStart(
        override val id: String, override val personId: String,
        override val timestamp: Instant, override val loggedBy: String
    ) : ActivityLog()

    data class SleepEnd(
        override val id: String, override val personId: String,
        override val timestamp: Instant, override val loggedBy: String
    ) : ActivityLog()

    data class Temperature(
        override val id: String, override val personId: String,
        override val timestamp: Instant, override val loggedBy: String,
        val temperature: Double, val unit: TemperatureUnit,
        val method: MeasurementMethod?, val notes: String?
    ) : ActivityLog()

    data class Weight(
        override val id: String, override val personId: String,
        override val timestamp: Instant, override val loggedBy: String,
        val weight: Double, val weightUnit: WeightUnit,
        val height: Double?, val heightUnit: HeightUnit?,
        val notes: String?
    ) : ActivityLog()

    data class Hygiene(
        override val id: String, override val personId: String,
        override val timestamp: Instant, override val loggedBy: String,
        val notes: String?
    ) : ActivityLog()
}
enum class MealUnit { ML, MIN, G }
enum class MealType { BREAST, FORMULA, SOLID }
enum class DiaperType { DRY, WET, DIRTY, BOTH }
enum class MeasurementMethod { AXILLARY, RECTAL, EAR, FOREHEAD }
enum class WeightUnit { KG, LB }
enum class HeightUnit { CM, IN }

// --- Invitation ---
data class Invitation(
    val id: String,
    val type: InvitationType,
    val targetId: String,
    val personId: String?,
    val targetName: String,
    val createdBy: String,
    val createdByName: String,
    val code: String,
    val expiresAt: Instant,
    val used: Boolean,
    val usedBy: String?,
    val usedAt: Instant?,
    val usedByName: String? = null,
    val usedByEmail: String? = null
) { fun status(now: Instant = Instant.now()): InvitationStatus }  // PENDING | ACCEPTED | EXPIRED
enum class InvitationType { PERSON, THERAPY }
```

## Indici Firestore Necessari (firestore.indexes.json)

| Collection | Campi | Query |
|---|---|---|
| `persons/{pid}/activityLogs` | `timestamp DESC` | feed cronologico (tutto lo storico, 5.9) |
| `persons/{pid}/therapies/{tid}/medicationLogs` | `scheduledTime DESC` | storico dosi |
| `invitations` | — (nessun indice composito: lookup per id=codice; lista per `createdBy ==`) | D-19 |
