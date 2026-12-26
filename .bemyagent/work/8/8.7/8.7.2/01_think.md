# THINK — Task 8.7.2: Configurazione widget a 2 passi (Config 1)

## Context
- Restyle di `WidgetConfigActivity`: passo 1 Persona, passo 2 Terapia (solo widget Terapia); per Pannolino/Pasto un solo passo con CTA «Aggiungi widget». Usa i componenti di 5.7.5.

### Context Saturation Check
- [x] File/path target — `widget/WidgetConfigActivity.kt`, `res/values/strings.xml`
- [x] Comportamento atteso — mockup Config 1 (1ª voce preselezionata, ✕ annulla, ← indietro, CTA pill)
- [x] Vincoli — RESULT_CANCELED se si esce; `confirm()` invariato; colore Persona da `PersonColorStore` (Hilt singleton)
- [x] Dipendenze — nessuna nuova
0 non spuntati → procedo.

## Approaches Considered
- A: stato locale nel composable (step, selected person/therapy) + `StepIndicator`/`SelectableCard`/`PillButton`. **Scelta** (nessun ViewModel: stato effimero come prima).
- B: ViewModel Hilt. Overkill per stato effimero.

## Selected Approach & Risks
- A · costo low-med · rischio: perdita stato su rotazione → `rememberSaveable` per step/id selezionati.

## Pre-mortem
1. Nessuna Persona/Terapia → messaggi empty esistenti, CTA disabilitata.
2. Back di sistema al passo 2 deve tornare al passo 1 → `BackHandler`.
3. Persona senza colore salvato → default indice 0 (come `PersonColorStore`).

## Devil's Advocate
Pagina unica con anteprima (Config 2): scartata dall'utente.

## Verification Plan
- compile/test/assemble; avvio activity via adb (`am start ... --ei appWidgetId`) + screenshot; completamento flusso → widget configurato.
