# VERIFY 5.7.12 (+5.7.13, 5.7.14) — PASS_WITH_CAVEATS
| Criterio | Evidenza |
|---|---|
| compile | `:app:installDebug` BUILD SUCCESSFUL |
| test | `:app:testDebugUnitTest`: 178 test, 0 failure (17 nuovi) |
| lint righe nuove | `ktlintCheck`: 0 violazioni su file nuovi; `detekt` residuo solo preesistente (rosso su main) |
| device | Home con tile (Vicky: peso 4,2 kg + sparkline, pannolini), Andamento Peso/Pannolini/Sonno in chiaro e Pannolini in scuro, tab, periodo, tooltip; Tema Chiaro con sistema scuro persiste dopo force-stop |
Caveats: non verificate su device le tab Temp., Pasti, Terapia e la timeline Sonno con dati (Vicky senza sonno); la scala del grafico peso di Vicky è distorta da un dato da 3390 kg (dato anomalo, vedi 05); widget in chiaro e schermate Welcome/wizard ancora non controllati (5.7.3).
