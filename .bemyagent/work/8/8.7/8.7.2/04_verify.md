# VERIFY — 8.7.2 Config a 2 passi

**Verdetto: PASS_WITH_CAVEATS**
- ✅ compile, lint, 149 test, assembleDebug
- ✅ Su device (tema scuro): passo 1 (Pannolino, 1 solo passo) con `SelectableCard`, preselezione della 1ª Persona, avatar, CTA «Aggiungi widget»; conferma → activity chiusa e widget Pannolino riconfigurato ("papà", feedback azzerato)
- ⚠️ Non provati: passo 2 Terapia (+ ←/BackHandler, `StepIndicator` visibile solo con 2 passi), annullamento (✕), tema chiaro, rotazione (`rememberSaveable`)
