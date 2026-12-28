# TASK — 5.7.16: Preferenza tema

Delivers: in Impostazioni scelgo Sistema/Chiaro/Scuro e l'app cambia subito aspetto, anche dopo riavvio.

## Checklist
- [ ] `ThemeMode` enum + `ThemePreferenceStore` (DataStore, default SYSTEM)
- [ ] `CarezzeTheme(themeMode)` + `LocalDarkTheme`; `MainActivity` legge la preferenza e aggiorna le barre di sistema
- [ ] `SettingsViewModel`: `themeMode` StateFlow + `setThemeMode`
- [ ] `SettingsScreen`: selettore a 3 segmenti ("Tema")
- [ ] Sostituire `isSystemInDarkTheme()` nei componenti con `LocalDarkTheme`
- [ ] Compila + lint + test; device: 3 modalità + riavvio

## CDM (Heavy)
### 🎯 Drift
Salvare la preferenza in `User`/Firestore; toccare i widget.
### ✅ Validation
Device: scelta Scuro con sistema chiaro (e viceversa) cambia l'UI; dopo `force-stop` e riavvio la scelta persiste.
### 🔄 Pivot
Se `enableEdgeToEdge` non permette di aggiornare lo stile dinamicamente → usare `WindowCompat.getInsetsController(...).isAppearanceLightStatusBars`.
