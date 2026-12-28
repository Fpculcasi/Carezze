# THINK — Task 8.5: Configurazione Persona/Terapia al pinning

## Context
- Parte di M8; riusa le fondamenta di 8.1 (EntryPoint Hilt, stato Glance per istanza, Use Case esistenti Room-first).

### Context Saturation Check
- [x] File/path target — `widget/` (code-map)
- [x] Comportamento atteso — 06-implementation-plan.md task 8.5
- [x] Vincoli — Glance+Hilt via EntryPoint; azioni 1-tap Room-first (M5.6); nessuna nuova dipendenza
- [x] Dipendenze — Glance 1.2.0 (già aggiunta in 8.1)
0 non spuntati → procedo.

## Approaches Considered
- A: logica nelle `ActionCallback` direttamente. Poco testabile.
- B: logica in `WidgetActionHandler`/`NextDoseCalculator` puri e iniettabili, callback sottili. **Scelta** (testabile in JVM).

## Selected Approach & Risks
- B · costo low-med · rischio: nessun device per test end-to-end → copertura via unit test sulla logica + build/manifest merge.

## Pre-mortem
1. Azione eseguita senza utente loggato → handler restituisce failure, feedback "Errore, riprova".
2. Stato widget non configurato → UI "Tocca per configurare" che apre la config activity.

## Devil's Advocate
Nuovo repository dedicato ai widget: non necessario, i Use Case esistenti bastano.

## Verification Plan
- unit test + assembleDebug + manifest merge (vedi 04_verify.md).
