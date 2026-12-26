# VERIFY — 8.7.1 Widget stile B

**Verdetto: PASS_WITH_CAVEATS**
- ✅ `testDebugUnitTest` 149/0/0; `assembleDebug` OK; `detekt`/`ktlintCheck` senza violazioni in `widget/`
- ✅ Su device (Samsung SM_A536B, tema scuro, `installDebug` + screenshot adb): gradient drawable, tile "glass" con `cornerRadius`, header (kind MAIUSC sky + Persona + cerchio emoji), riga feedback "✓ Registrato: …" renderizzati per Pannolino, Pasto e Terapia (stato "nessuna dose")
- ⚠️ Non verificati: tap sui tile (per non scrivere dati reali), riga dose con chip countdown/«Preso» (nessuna dose in programma nei dati di test), chip corallo in ritardo, stato "non configurato", tema chiaro, widget ridimensionati più piccoli (altezza utile ~110dp)
- ℹ️ Dopo `installDebug` + `force-stop` i widget restano sul segnaposto di caricamento finché l'app non viene aperta (comportamento del launcher, non un bug dell'UI)
