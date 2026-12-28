# VERIFY — 5.7.17 Periodo "Tutto" negli altri grafici

## ✅ Validation
- Test scritti prima (rossi: 4 falliti su 13), poi verdi: `TEST-…TrendBuilderTest.xml` → `tests="13" failures="0" errors="0"`. Suite completa `testDebugUnitTest` → 183 test, 0 fallimenti. ✅
- Nuovi test: ogni metrica offre `ALL`; terapia `ALL` con sole dosi vecchie → "50" / "1 di 2 dosi" (prima: vuoto); pannolini `ALL` a 200 giorni → 29 barre settimanali, somma conservata (3), ultima [1,1,0], prima [0,0,1]; pannolini `ALL` ≤90 gg → 41 barre giornaliere (regressione); sonno `ALL` a 200 giorni → 90 righe, headline "7 h 00". ✅
- `ktlintMainSourceSetCheck` → rosso repo-wide **pre-esistente**, ma 0 violazioni in `TrendBuilder.kt`/`TrendModels.kt` (grep sul report). ✅
- Non verificato: resa visiva su device (barre settimanali, timeline 90 righe, etichette asse con 29 barre), performance con anni di dati.

## Verdetto: PASS_WITH_CAVEATS
Caveat: solo JVM; la timeline sonno su "Tutto" mostra solo gli ultimi 90 giorni (statistiche e media su tutto il periodo) — scelta documentata nel chart `description`.
