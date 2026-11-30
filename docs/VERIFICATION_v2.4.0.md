# Verifikasjon av Komet 2.4.0

30. november 2026. Produksjonspakken er `app.komet`, versjonskoden er 10 og minste Android API er 26. Release-commiten er `54b9c059c6b2b8628b23ea25b4b910a75de9f92f`.

## Signert bygg og offentleg APK

- Alle 155 testane bestod på releasekjelda. R8, signering, debug- og release-lint fullførte. APK-en er eit produksjonsbygg med Komet-sertifikatet `e914f8b6b01f9b7105104b1f1c0dde9f554043fef81a44444dd963ee6859195b`.
- GitHub viste 2.4.0 som nyaste stabile utgåve med éin APK på 2 600 230 byte. SHA-256 var `ad9220fb810e6819ffd9235f93552afd3f9fe8a4078289fe1f558711e73ca31e` for det lokale bygget, den direkte offentlege nedlastinga og nedlastinga frå API-endepunktet som Komet brukar. Appen sine oppdateringsreglar valde 2.4.0 for ei installert 2.3.0-utgåve. [Offentleg utgåve](https://github.com/oyvhov/komet-android/releases/tag/v2.4.0)

## Oppdatering frå 2.3.0

GitHub Actions fullførte einingstestar, lint og byggkontroll på både [hovudgreina](https://github.com/oyvhov/komet-android/actions/runs/46489268689) og [releasetaggen](https://github.com/oyvhov/komet-android/actions/runs/46489270021).

Ein isolert Android 36-emulator starta med den offentlege 2.3.0-APK-en (kode 9). Prøveprofilen Atlas hadde seks stjerner, eit nivåresultat og ein favoritt. I foreldremenyen fann **Sjekk no** oppdateringa. **Last ned oppdatering** henta APK-en, og **Installer oppdatering** opna Android si stadfesting. Etter installasjon viste Android 2.4.0 med kode 10. Heimeskjermen viste Atlas og seks stjerner. Den lagra profilfila hadde same JSON-innhald som før, og den installerte APK-en hadde same SHA-256 som den publiserte fila. Testemulatoren vart lukka.
