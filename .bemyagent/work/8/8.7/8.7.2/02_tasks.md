# TASK — 8.7.2: Configurazione widget a 2 passi

Delivers: aggiungendo/riconfigurando un widget si sceglie Persona (e Terapia) con la nuova UI a passi e il widget risulta configurato.

## Checklist
- [ ] `WidgetConfigActivity`: schermata a passi (app bar ✕/←, `StepIndicator`, titolo, `SelectableCard`, `PillButton`)
- [ ] avatar Persona col colore di `PersonColorStore`
- [ ] `BackHandler` + `rememberSaveable`
- [ ] nuove stringhe in `strings.xml` (rimuovere `widget_config_pick_*` non più usate)
- [ ] test 149 verdi, assembleDebug, install, screenshot dei 2 passi

## CDM (Heavy)
### 🎯 Drift
Cambiare `confirm()`/`WidgetStateStore`/modello dati; toccare altre schermate.
### ✅ Validation
- build + test verdi; screenshot passo 1 e passo 2; conferma → `RESULT_OK` e widget aggiornato (stato Glance con person_id/therapy_id).
### 🔄 Pivot
Se `PersonColorStore` non è accessibile dall'activity senza refactor → avatar con colore da `personColor(0)`.
