# THINK — Task 5.7.6: Design system sulle schermate principali (assorbe 5.7.1/5.7.2)

## Context
- Il design system Brand Gradient esiste (5.7.4/5.7.5) ma solo widget + config lo usano. Il resto dell'app usa `ColorScheme` M3 quasi di default (`Theme.kt` imposta solo primary/secondary/tertiary; `Color.kt` ha nomi `Purple*` con valori navy/sky).
- Leva più economica: completare `ColorScheme` chiaro/scuro con la palette logo (= 5.7.1/5.7.2) → TopAppBar, FilterChip, NavigationBar, Button, dialog, FAB si allineano senza toccare le schermate. Poi si sostituiscono i punti "firma": Dashboard `PersonCard` → `BrandCard` con `PersonAvatar`, `PersonItem` (lista Persone), header Welcome, FAB/pill.
- Schermate: Dashboard (529 righe), PersonList (242), PersonDetail (330), Settings (209), Profile (366), Welcome/Login/Register (≈160–270). Wizard terapia e `QuickLogSheet` sono 5.7.7; passata dark 5.7.8.

### Context Saturation Check
- [x] File/path target — `ui/theme/{Color,Theme}.kt`, `ui/dashboard/DashboardScreen.kt`, `ui/person/*`, `ui/settings/SettingsScreen.kt`, `ui/profile/ProfileScreen.kt`, `ui/auth/WelcomeScreen.kt`
- [x] Comportamento atteso — stile B (gradient navy→indigo, sky, glass, pill, card 28dp) da `work/8/8.7/mockups/index.html`
- [x] Vincoli — nessuna modifica a ViewModel/domain; stringhe italiane già inline nelle schermate (non le migro: fuori scope); test UI esistenti = solo JVM
- [x] Dipendenze — nessuna
0 non spuntati → procedo.

## Approaches Considered
- A: tema M3 completo + sostituzione dei soli componenti "firma" per schermata. **Scelta** (diff piccolo, coerenza ovunque).
- B: riscrivere ogni schermata con componenti Brand custom. Look più fedele ma diff enorme e rischio regressioni.
- C: solo tema M3 senza toccare le schermate. Non dà card gradient/avatar → look ancora "default".

## Selected Approach & Risks
- A · costo medio · rischi: (1) contrasto in dark con `surfaceContainer*` → verifico su device; (2) `BrandCard` non è cliccabile → aggiungere parametro `onClick` opzionale; (3) test/preview che fanno riferimento a `Purple40`… → rinomino token in `Color.kt` e aggiorno i riferimenti (grep).

## Pre-mortem
1. Colori M3 derivati a mano inconsistenti (es. `onPrimaryContainer`): li derivo dai token `BrandColors` già validati, e verifico a schermo chiaro+scuro.
2. Regressioni su schermate non toccate (dialog, Login) per cambio scheme: controllo con screenshot device delle schermate principali + preview.
3. Context overflow (molte schermate): checklist per stadi con log; Welcome/Auth ultimi, tagliabili.

## Devil's Advocate
Lasciare Material You (dynamicColor) e restyle solo componenti custom: scartato, il piano (5.7.2) impone `dynamicColor=false` e identità del logo.

## Verification Plan
- `compileDebugKotlin`, ktlint/detekt puliti sui file toccati (con procedura backup/restore di 05-decisions), `testDebugUnitTest`, install su device e screenshot chiaro/scuro di Dashboard, Persone, Impostazioni.
