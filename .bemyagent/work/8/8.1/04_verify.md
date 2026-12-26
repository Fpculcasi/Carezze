# VERIFY — 8.1
Verdetto: **PASS**

| Criterio CDM | Evidenza (comandi eseguiti in VERIFY) |
|---|---|
| Build debug OK | `./gradlew :app:assembleDebug` → BUILD SUCCESSFUL |
| Unit test verdi | `testDebugUnitTest` → 149 test, 0 failure, 0 error (23 nuovi in widget/) |
| Merged manifest con receiver + provider | grep merged manifest → 3 `WidgetReceiver`, `android.appwidget.provider` → `@xml/{therapy,diaper,meal}_widget_info` |
| `@EntryPoint`/`EntryPointAccessors` in widget/ | grep → `WidgetEntryPoint.kt:10 @EntryPoint`, `:19 EntryPointAccessors.fromApplication` |
| detekt/ktlint sui file widget | detekt: nessuna violazione su widget/; ktlintCheck: nessuna violazione su widget/ (violazioni solo in file preesistenti) |
Caveat: non verificato su dispositivo/emulatore (nessun device collegato) — il picker del widget va provato a mano.
