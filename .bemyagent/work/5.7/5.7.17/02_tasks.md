# TASKS — 5.7.17 Periodo "Tutto" negli altri grafici

**Delivers:** in «Andamento», Temp./Pannolini/Pasti/Sonno/Terapia hanno il pulsante "Tutto" e mostrano grafici leggibili su tutto lo storico.

- [ ] 1. `TrendModels.kt`: aggiungere `ChartPeriod.ALL` ai periodi di TEMPERATURE, DIAPER, MEAL, SLEEP, THERAPY
- [ ] 2. `TrendBuilder.kt`: `startDate` per `ALL` considera anche le dosi
- [ ] 3. `TrendBuilder.kt`: barre (pannolini/pasti) per settimana se giorni > 90; descrizione adattata
- [ ] 4. `TrendBuilder.kt`: timeline sonno limitata agli ultimi 90 giorni se più lunga; stats su tutto
- [ ] 5. Test in `TrendBuilderTest.kt`: ALL terapia con sole dosi; ALL pannolini → barre settimanali e somma conservata; sleep ALL → righe ≤ 90
- [ ] 6. Doc: riga 5.7.17 nel piano, code-map «Andamento»

## CDM (Standard → ✅ Validation)
✅ Validation: `:app:testDebugUnitTest --tests "*TrendBuilderTest*"` verde (inclusi i nuovi), `:app:compileDebugKotlin` verde, nessuna nuova violazione ktlint nelle righe aggiunte.
