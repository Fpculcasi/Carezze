# THINK — Task 5.7.9: Mockup visualizzazione dati (grafici)

## Context
- L'utente vuole vedere in grafici i dati registrati (peso e altri) con lo stesso design system "Brand Gradient" scelto in 8.7. Output: mockup HTML scelgibili, poi porting Kotlin (5.7.10–5.7.14).

### Context Saturation Check
- [x] File/path target — `work/5.7/5.7.9/mockups/charts.html` (stesso schema di `work/8/8.7/mockups`)
- [x] Comportamento atteso — grafici per i dati esistenti: `ActivityLog.{Weight,Temperature,Diaper,Meal,SleepStart/End}` + `MedicationLog` (03-code-map: schema `activity_logs`)
- [x] Vincoli — palette/token di 5.7.4; implementabili in Compose (Canvas o libreria) senza ombre/blur speciali
- [x] Dipendenze — nessuna per i mockup; libreria grafici da decidere in 5.7.10 (nuova dipendenza → 04-tech-stack prima)
0 non spuntati → procedo.

## Approaches Considered
- A: un solo HTML con SVG generati da JS (dati finti deterministici), toggle tema/stile, tooltip e selettore periodo funzionanti. **Scelta**.
- B: screenshot statici: non permettono di valutare interazioni.

## Selected Approach & Risks
- A · costo med · rischio: i mockup suggeriscono interazioni (tooltip, periodi) da replicare in Compose → elencate nel piano 5.7.12.

## Pre-mortem
1. Dati finti irrealistici (peso neonato) → serie costruita con crescita plausibile (3,2→~6,8 kg in 6 mesi; inferenza, non dati reali).
2. Mockup non fattibili in Compose → solo linee/aree/barre/rettangoli/cerchi (tutti disegnabili in Canvas).

## Devil's Advocate
Non fare grafici e mostrare solo liste/numeri: meno lavoro, ma perde trend (peso, febbre) — richiesto dall'utente.

## Verification Plan
- Apertura in Edge headless + screenshot; controllo tema chiaro/scuro, 3 stili card, galleria, 2 layout schermata.
