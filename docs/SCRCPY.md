# Komet med scrcpy over Wi-Fi

Utvikle på den fysiske telefonen med **scrcpy 3.0+**, Android 11+ og `adb` / `scrcpy` i PATH. Ingen emulator trengst.

På telefonen: **Utviklaralternativ → Trådløs feilsøking → Par eining med paringskode**. PC og telefon må vere på same Wi-Fi.

```powershell
adb pair 192.168.1.20:PARINGSPORT
# Tast koden i ADB. Tilkoplingsporten står på hovudsida, ikkje i paringsruta.
adb connect 192.168.1.20:TILKOPLINGSPORT
adb devices -l
.\scripts\run-scrcpy.ps1 -Serial 192.168.1.20:TILKOPLINGSPORT
.\scripts\run-scrcpy.ps1 -Serial 192.168.1.20:TILKOPLINGSPORT -SkipBuild
.\scripts\run-scrcpy.ps1 -Serial 192.168.1.20:TILKOPLINGSPORT -Profile tablet -SkipBuild
.\scripts\run-scrcpy.ps1 -Serial 192.168.1.20:TILKOPLINGSPORT -Profile multi -SkipBuild
```

Paring er normalt éin gong per PC. Bruk `adb connect` med gjeldande tilkoplingsport seinare; porten kan endrast. Paringskoden skal ikkje lagrast i skript eller Git. Vel den para telefonen med eit uttrykkeleg `-Serial`; emulatorar blir aldri valde.

| Profil | Virtuell skjerm |
| --- | --- |
| phone (standard) | 1080x1920/420 |
| tablet | 1920x1200/240 |
| landscape / tv | 1920x1080/240 |
| multi | phone og tablet i kvar sitt vindauge |

`tv` er skjermformat på telefonen, ikkje eit eige Android TV-system. TV-funksjonar som avheng av Leanback, fjernkontroll eller TV-maskinvare må framleis prøvast på TV.

Standard byggjer og installerer `:app:installDebug` på vald eining før vindauget opnar. Gradle brukar prosjektet sin wrapper. Skriptet les bygd app-ID frå APK-metadata, og frå Gradle ved `-SkipBuild`. Debug-ID er **app.komet.debug**. Debug er ei eiga installasjon med eigne data; release og kontoane der blir verande.

For å opne ei anna allereie installert utgåve utan å byggje: `-SkipBuild -ApplicationId app.komet`. Dette oppdaterer ikkje manifestet i den installerte APK-en.

Hovudaktiviteten er `resizeableActivity=true`. Debug brukar `standard` og `documentLaunchMode=always` for eigne oppgåver på kvar virtuell skjerm. Bygg og installer debug minst éin gong før `multi`; eldre APK-ar kan flytte same aktivitet mellom vindauga. Vindauga har kvar si navigering og sitt eige profilval. Dei deler oppdatert framgang og skriv til den same lagringskøen.

Ved signerings- eller versjonskonflikt stoppar bygg/installasjon. Skriptet lagar ingen ny signeringsnøkkel, avinstallerer ingenting og tømmer ikkje data. Vindauga køyrer uavhengig av terminalen; loggstien blir skriven ut.

Sjå [scrcpy: virtuelle skjermar](https://github.com/Genymobile/scrcpy/blob/master/doc/virtual-display.md) og [Android: trådlaus feilsøking](https://developer.android.com/tools/adb#connect-to-a-device-over-wi-fi).
