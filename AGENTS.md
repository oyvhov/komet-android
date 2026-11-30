# Komet: lokal arbeidsrettleiing

## Trådlaus utvikling – 20. november 2026

Eigaren vil bruke den fysiske telefonen over trådlaus ADB og scrcpy 3.0+ virtuelle skjermar under vanleg utvikling. Følg `docs/SCRCPY.md` og bruk `scripts/run-scrcpy.ps1`. Dette valet går framfor eldre emulatorstandardar nedanfor for denne arbeidsflyten. Vel eininga uttrykkeleg med `-Serial` når fleire er tilkopla; ikkje vel Shield eller ein annan telefon automatisk. Bevar eksisterande signeringsnøklar og data. Isolerte instrumenteringstestar og faktisk TV-maskinvare er eigne kontrollar, ikkje noko som skal køyrast på telefonen med ekte data.


Komet er ein læringsapp for barn (5–9 år) med matte, norsk, engelsk og verdsrommet, laga for Android med Kotlin og Jetpack Compose.
Les `docs/AI_INSTRUCTIONS.md` før arbeid i prosjektet. Innhaldslista med alle nivå ligg i
`docs/INNHALD.md`.

- Bygg og test: `powershell -NoProfile -ExecutionPolicy Bypass -File C:\LeseApp\scripts\Build-Komet.ps1` (legg til `-Release` for signert APK).
- Emulator: `powershell -NoProfile -ExecutionPolicy Bypass -File C:\LeseApp\scripts\Start-KometEmulator.ps1`. Komet nyttar den
  felles AVD-en (`C:\Android\avd\Tunet_Ascii`) eller koplar seg automatisk til ein allereie køyrende emulator.
- Signeringsnøkkelen ligg i `.signing/komet-release.jks` med passord i `signing.properties`. Begge er
  Git-ignorerte. **Lag aldri ein ny nøkkel** – då kan appen ikkje lenger oppdaterast på nettbrettet.
- Ny APK-release som appen kan oppdatere frå: følg `docs/RELEASE_WORKFLOW.md`. Same nøkkel, høgare
  versjonskode og éin universal APK i ein publisert GitHub Release på `oyvhov/komet-android`;
  verifiser digest og oppdateringsflyten.
- Alt barnet ser, skal finnast på både nynorsk og bokmål (`Txt(nn, nb)`).
- Nytt innhald skal ha einingstest som viser at rett svar faktisk er rett.
- Design: same retning som appen har (romtema, planetar, blanke 3D-knappar, `GameText`). Ikkje HUD/sci-fi-grensesnitt.
- Eventyret (stjernekart, planetar, astronaut og Bolt) ligg i `ui/scene/`. Grafikk og musikk er laga i kode,
  og scenene skal fylle skjermen på mobil og nettbrett, ståande og liggjande.
- Prioriteringar og status ligg i `ROADMAP.md`.

## Lukk emulatorar etter bruk

Alle prosjekt har ansvar for å lukke emulatorane dei sjølve har starta når arbeidet ikkje lenger treng dei, for å frigjere minne. Noter serial/PID og kontroller eigarskap før lukking; ikkje stopp ein emulator som eit anna pågåande prosjekt brukar. Bruk normal avslutting (`adb -s <emulator-serial> emu kill`) og bevar AVD og appdata. Ikkje bruk `-wipe-data`, slett AVD-filer eller stopp den delte ADB-tenaren som opprydding.
