# THINK — Task 5.7.11: Aggregazioni dominio per i grafici

## Context
- Input: `ActivityLog` (Weight kg/lb + altezza cm/in, Temperature C/F, Diaper, Meal, SleepStart/SleepEnd) e `MedicationLog` (TAKEN/SKIPPED/PENDING). Repo: `ObserveActivityLogsUseCase(personId, from, to)`, `ObserveLogsUseCase(personId, therapyId)`.
- Serve una libreria di funzioni PURE (nessun I/O) che il ViewModel di 5.7.13/5.7.14 userà.

### Context Saturation Check
- [x] Target — `domain/usecase/stats/ActivityStats.kt` + test `domain/usecase/stats/ActivityStatsTest.kt`
- [x] Comportamento — mockup 5.7.9 (serie con unità, barre impilate per giorno, sonno notte/pisolini, aderenza %)
- [x] Vincoli — JUnit5, nessuna dipendenza, fuso orario iniettato (`ZoneId`) per test deterministici
- [ ] Come si calcolano le dosi attese per l'aderenza (`ScheduleCalculator`?) — assunzione: v1 conta solo i `MedicationLog` esistenti (taken / skipped / pending già scaduti); dosi mai registrate non compaiono. Da rivedere in 5.7.13.
1 non spuntato → procedo con l'assunzione dichiarata.

## Approaches Considered
- A: `object ActivityStats` con funzioni pure + data class di output. **Scelta** (testabile, nessun DI).
- B: un Use Case `@Inject` per metrica (6 classi). Più boilerplate, nessun beneficio (sono pure).
- C: aggregare in SQL/Room. Accoppia a data layer, non testabile in JVM.

## Pre-mortem
1. Sonno attraverso mezzanotte / SleepStart senza End → spezzo sui giorni; start non chiuso ignorato; End senza Start ignorato.
2. Conversioni unità (kg↔lb, °C↔°F, cm↔in) imprecise → fattori standard, test con tolleranza.
3. Fuso/DST: giorno = `LocalDate` nel `ZoneId` passato; sonno calcolato su `ZonedDateTime` (ore reali del giorno).

## Devil's Advocate
Calcolare tutto nel ViewModel: meno file ma logica non riusabile da dashboard (5.7.14) e testabile solo con coroutine.

## Verification Plan
- Test JVM sui casi del pre-mortem; `testDebugUnitTest`; ktlint/detekt sui nuovi file.
