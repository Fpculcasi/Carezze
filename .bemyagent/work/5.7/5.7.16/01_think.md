# THINK — Task 5.7.16: Preferenza tema (Sistema/Chiaro/Scuro)

## Context
- Il tema è oggi solo `isSystemInDarkTheme()`. Settings (`SettingsScreen`/`SettingsViewModel`) salva lingua/unità/quiet hours nel modello `User` (Room/Firestore). La preferenza tema è per-dispositivo.
- DataStore preferences già in uso (`PersonColorStore`), nessuna nuova dipendenza.

### Context Saturation Check
- [x] Target — nuovi `domain/model/ThemeMode.kt`, `data/local/ThemePreferenceStore.kt`; `SettingsViewModel`, `SettingsScreen`, `MainActivity`, `Theme.kt`
- [x] Comportamento — 3 opzioni; default Sistema; applicazione immediata
- [x] Vincoli — widget Glance seguono sempre il sistema; edge-to-edge: icone barre di sistema devono seguire il tema scelto
- [x] Dipendenze — nessuna
0 non spuntati → procedo.

## Approaches Considered
- A: DataStore locale + `ThemePreferenceStore` iniettato in `MainActivity` e `SettingsViewModel`. **Scelta** (per-dispositivo, nessuna modifica a `User`/Firestore).
- B: campo `themeMode` in `User` (sincronizzato). Cambia schema Room/Firestore, migrazione: sproporzionato.

## Pre-mortem
1. Flash del tema sbagliato all'avvio (DataStore asincrono) → stato iniziale `SYSTEM`; accettabile, valore letto in pochi ms.
2. Barre di sistema con icone illeggibili se tema forzato ≠ sistema → `enableEdgeToEdge` riapplicato con `SystemBarStyle` in base al tema.
3. Componenti con `isSystemInDarkTheme()` ignorano la preferenza → sostituiti con `LocalDarkTheme` (grep).

## Devil's Advocate
Usare `AppCompatDelegate.setDefaultNightMode`: richiederebbe AppCompat/tema XML; l'app è Compose-only (`Theme.Carezze` è android:Theme.Material) → non pratico.

## Verification Plan
- Test JVM del mapping/store dove fattibile (`ThemeMode` ↔ chiave); compile; screenshot device con le 3 modalità.
