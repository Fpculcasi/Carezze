# THINK — Task 8.1: Setup Glance + configurazione AppWidget provider

## Context
- Aggiungere Glance al progetto e registrare un primo `GlanceAppWidget` + `GlanceAppWidgetReceiver` minimale (placeholder "Carezze") così che il widget compaia nel picker di Android. Fondamenta per 8.2–8.5: l'accesso ai dati (Hilt `EntryPoint`) viene predisposto qui.
- Sizing: **Heavy** (nuova dipendenza + 4+ file: libs.versions.toml, build.gradle.kts, manifest, xml provider, Kotlin).

### Context Saturation Check
- [x] **File/path target** — `app/src/main/java/com/carezze/widget/` (package previsto in 01-overview); manifest e `res/xml/` esistono. Verificato: la cartella `widget/` non esiste ancora.
- [x] **Comportamento atteso** — 06-plan 8.1 + Glossario "Widget". Nessuna spec dedicata (assunzione: bastano i task del piano).
- [x] **Vincoli** — D/Learning "Glance + Hilt → `EntryPointAccessors.fromApplication()`"; `GlanceWidget.update()` < 500ms (03 Hot Paths); minSdk 26.
- [x] **Dipendenze** — Glance `1.2.0` stabile (Google Maven, verificato). Non presente in cache Gradle locale → serve download.
0 non spuntati → procedo. Assunzione: `glance-material3` incluso per theming coerente col brand (M5.7).

## Approaches Considered
- A: solo `glance-appwidget` + colori Glance manuali. Meno dipendenze; theming duplicato a mano.
- B: `glance-appwidget` + `glance-material3` (`GlanceTheme`). Un artefatto in più; theming allineato al tema Compose. **Scelta.**
- C: `RemoteViews` classici. Nessuna dipendenza nuova ma API legacy, contraria alla scelta stack (D-?, tech-stack).
> Non scartati per sempre: se Glance 1.2.0 non compila con Kotlin 2.4.20/AGP 9.4.1, rivalutare 1.1.x.

## Selected Approach & Risks
- B. Costo: low-med.
- Rischio: incompatibilità versione Glance ↔ Compose BOM 2026.09 / Kotlin 2.4. Mitigazione: build subito dopo l'aggiunta della dipendenza, prima di scrivere codice.
- Rischio: `@AndroidEntryPoint` non utilizzabile su `GlanceAppWidgetReceiver` con Hilt → usare `EntryPoint` (già deciso).

## Pre-mortem
1. Build rotta per conflitto versioni → build isolata subito dopo la modifica Gradle (Pivot trigger).
2. Widget non appare nel picker → manifest `receiver` con `android.appwidget.action.APPWIDGET_UPDATE` + `meta-data` `android.appwidget.provider` corretti; verifica via `aapt`/manifest merge output.
3. Crash a runtime nell'EntryPoint → `@InstallIn(SingletonComponent::class)` + accessor testato con smoke manuale.

## Devil's Advocate
Saltare 8.1 e creare direttamente il widget Terapia (8.2): evita un widget placeholder. Non superiore: il placeholder isola il rischio di setup/dipendenza e permette di validare il provider prima della logica.

## Verification Plan
- `./gradlew :app:compileDebugKotlin :app:ktlintCheck detekt :app:testDebugUnitTest` verde.
- `assembleDebug` e merged manifest contiene il receiver `CarezzeWidgetReceiver` + provider xml.
