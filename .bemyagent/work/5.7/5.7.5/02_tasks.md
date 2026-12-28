# TASK — 5.7.5: Componenti Compose condivisi

Delivers: i mattoncini UI del design system sono disponibili (con @Preview) per qualunque schermata.

## Checklist
- [ ] `ui/components/BrandComponents.kt`: `PersonAvatar`, `StepIndicator`, `SelectableCard`, `BrandCard`, `PillButton`
- [ ] stringa `step_indicator` ("Passo %1$d di %2$d") in `strings.xml`
- [ ] @Preview chiaro/scuro
- [ ] Compila

## CDM (Heavy)
### 🎯 Drift
Toccare schermate esistenti (5.7.6/5.7.7) o aggiungere logica di dominio ai componenti.
### ✅ Validation
- `compileDebugKotlin` OK, ktlint/detekt puliti sui nuovi file, `SelectableCard` espone `selected` + `Role.RadioButton`.
### 🔄 Pivot
Se i componenti richiedono più parametri di ~6 → riconsiderare slot API (stop e rivalutare Approaches).
