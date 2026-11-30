# Gjennomgang av Komet · 30. november 2026

**Status etter retting.** Arbeidsversjonen lagrar resultatet når siste svar i ei vanleg runde er levert. Tastaturet kan brukast på 800 × 360, profilar er unnatekne Android-backup, og rakettløpet pausar i bakgrunnen. Verkstadframgang blir nullstilt saman med resten. Vindauge deler skrivekø og har kvart sitt profilval. Automatisk opplesing følgjer foreldrevalet i klokkeøvinga og rakettløpet, og scrcpy krev at utviklaren vel telefonen. Dei 155 einings- og isolerte Android-kontrollane bestod etter endringane, inkludert rakettferda til Venus. Funna nedanfor dokumenterer utgangspunktet.

I kalenderen vel barnet no ein dato direkte. [Kalender på nettbrett](images/landingsdato-nettbrett.png) · [Kalender på mobil](images/landingsdato-mobil.png) · [Tastaturet etter rettinga](images/taltastatur-liggjande.png)

Eg ville retta tre ting før neste utgåve. Barn må kunne sende inn eit svar på ein låg skjerm, ei ferdig løyst runde må gi utteljing når appen blir lukka, og foreldre må få presis informasjon om kvar profilen til barnet kan bli lagra.

Gjennomgangen gjeld arbeidskopien på `0bdaca8`, med lokale endringar. Eg samanlikna han med utgåvetaggen `v2.3.0`. Kalenderkapittelet, Signalboka, *Lyset i sivet* og oppsettet med fleire scrcpy-vindauge ligg i arbeidskopien. Skjermtestane brukte isolerte Android-miljø og syntetiske profilar.

## Funn før neste utgåve

### 1. Høg prioritet · «Ferdig» forsvinn i liggjande format

Opne **Matte → Pluss → Pluss i hovudet** med 800 × 360 dp tilgjengeleg. Trykk eit siffer. Dei tre første radene på tastaturet er synlege. «Slett», «0» og den no aktive «Ferdig» måler alle null pikslar i høgda. Barnet kan skrive eit svar, men får ikkje sendt det inn med fingeren. Eg gjenskapte dette med standard skriftstorleik.

Under 450 dp høgd brukar øvinga éin kolonne. Fire tasterader, overskrift, framdriftslinje og sjølve oppgåva konkurrerer om den same høgda. Legg oppgåva og tastaturet ved sida av kvarandre når det er rom i breidda, eller la innhaldet rulle. Testen bør trykkje på eit siffer og deretter treffe «Ferdig» på skjermen. Ei sjekking av at knappen finst i grensesnittet, fangar ikkje dette. Feilen finst òg i 2.3.0. [Oppgåveskjermen](../app/src/main/java/app/komet/ui/screens/PlayScreen.kt#L217) · [Tastaturet](../app/src/main/java/app/komet/ui/components/Answers.kt#L237)

![Isolert skjermtest på 800 × 360. Tastaturet viser 1 til 9. Den nedste rada er klipt bort.](images/gjennomgang-2026-11-30-taltastatur.png)

### 2. Høg prioritet · Barnet kan miste stjernene etter siste rette svar

Svar rett på alle oppgåvene på Merkur og avslutt på tilbakemeldinga etter siste svar. I prøveprofilen låg alle svara i statistikken. Profilen hadde null stjerner for nivået, null fullførte rundar og ingen runde å halde fram med. Avsluttingsdialogen lovar at barnet kan halde fram frå heimeskjermen.

Vanlege rundar slettar den lagra runden ved siste svar. Stjernene blir først delte ut når barnet går vidare. Dette er særleg synleg i planetoppdrag og atlas, der barnet styrer overgangen sjølv. Lagre at siste svar er levert, og sørg for at resultatet blir godskrive nøyaktig éin gong, også etter omstart. Eventyrkapitla har allereie støtte for dette mellomsteget. Feilen finst òg i 2.3.0. [Lagring av svar](../app/src/main/java/app/komet/domain/Progression.kt#L149) · [Innlesing av lagra rundar](../app/src/main/java/app/komet/data/StateStore.kt#L195) · [Avsluttingsdialog](../app/src/main/java/app/komet/ui/Strings.kt#L145)

### 3. Høg prioritet · Foreldre får feil opplysning om lokal lagring

Foreldresida seier «All framgang blir lagra berre på denne eininga». Begge setta med Android-reglar inkluderer heile den private filmappa i tryggleikskopien. Der ligg `komet.json` med mellom anna profilnamn, klassesteg og svarstatistikk. Med skybackup aktivert kan Android kopiere fila ut av eininga. Gjennomgangen stadfestar konfigurasjonen. Han seier ingen ting om backupstatusen til ein konkret familie.

Avgjer kva familien skal kunne rekne med. Dersom lagring berre på eininga er produktvalet, må backupreglane gjennomføre det på støtta Android-versjonar. Dersom gjenoppretting ved byte av nettbrett er tilsikta, må foreldresida forklare det. Avviket finst òg i 2.3.0. [Foreldreteksten](../app/src/main/java/app/komet/ui/Strings.kt#L269) · [Nyare Android](../app/src/main/res/xml/data_extraction_rules.xml#L4) · [Eldre Android](../app/src/main/res/xml/backup_rules.xml#L3) · [Android si dokumentasjon om Auto Backup](https://developer.android.com/identity/data/autobackup)

## Andre feil med konkrete følgjer

| Prioritet og område | Utslag | Retting og kontroll |
| --- | --- | --- |
| Høg i utviklingsbygget · To vindauge | To aktivitetsinstansar les kvar sin kopi av alle profilane. Eg lagra ein favoritt i A, venta til lagringa var ferdig og endra stjerner i B. På disk var stjernene oppdaterte og favoritten borte. Det kravde ingen samtidige skrivingar. Det nye debugoppsettet opnar nettopp separate aktivitetar. | La vindauga dele ei oppdatert datakjelde og ei skrivekø. Test uavhengige endringar i begge vindauga og les fila på nytt. [Debugmanifest](../app/src/debug/AndroidManifest.xml#L5) · [Lagring frå vindauget](../app/src/main/java/app/komet/ui/KometViewModel.kt#L105) |
| Middels · Rakettløp | Eg starta eit løp med dagsmål éin, sende appen i bakgrunnen og lét testklokka gå. Profilen nådde dagsmålet med null svar og éi fullført runde. Foreldrestatistikken viser aktivitet barnet aldri gjennomførte. | Pause løpet når appen går i bakgrunnen. Gje berre utteljing for dagsmålet når barnet har delteke. [Bakgrunnshandtering](../app/src/main/java/app/komet/ui/KometViewModel.kt#L158) · [Utrekning av dagsmålet](../app/src/main/java/app/komet/domain/Progression.kt#L265) |
| Middels · Nullstilling | Eg sette prøveprofilen på fjerde pizzaoppdrag og valde nullstilling. Ved ny innlesing stod han framleis på fjerde oppdrag. Marsruta og Stjerneposten brukar same lagra felt. | Tøm verkstadframgangen saman med nivå og stjerner. Opne kvar verkstad etter nullstilling og kontroller at første oppdrag kjem opp. [Nullstilling](../app/src/main/java/app/komet/ui/KometViewModel.kt#L300) · [Opning av verkstad](../app/src/main/java/app/komet/ui/screens/DiscoveryScreen.kt#L64) |
| Middels · Automatisk opplesing | Med tale på og automatisk opplesing av kallar klokkeøvinga likevel på opplesing ved kvar ny oppgåve. Rakettløpet gjer det same ved første spørsmål. Foreldre kan dermed ikkje bruke høgtalarknappen på førespurnad utan også å få ubeden tale her. | Bruk innstillinga ved automatisk start, og test med tale på og autoopplesing av. Funne i koden. [Klokkeøving](../app/src/main/java/app/komet/ui/screens/ClockPractice.kt#L174) · [Rakettløp](../app/src/main/java/app/komet/ui/KometViewModel.kt#L601) |
| Middels · Val av testeining | Dersom Shield er einaste tilkopla fysiske eining, vel det nye scrcpy-skriptet Shield automatisk. Filteret skil fysisk eining frå emulator, men stadfestar ingen telefonidentitet. | Vel automatisk berre når identiteten samsvarar med den para telefonen. Elles krev uttrykkeleg val før installasjon. Funne i koden. [Val av eining](../scripts/run-scrcpy.ps1#L32) |

## Læringsinnhald og utsjånad

**Atlaset gir ein god modell for resten av spelet.** På det liggjande nettbrettet ligg eit stort verdskart og tre korte svar side om side. Markøren er synleg medan barnet les alternativa. I kaioppdraget peikar barnet direkte på kartet. Her tener både skjermplassen og handlinga eit fagleg formål. Geografien dekkjer alle dei fire trinna Komet tilbyr, frå førskule til 3. klasse. Dei elleve nivåa omfattar mellom anna flagg, verdshav, hovudstader, retning og målestokk. Testane kontrollerer kartpunkt og reknar ut retning og avstand frå rutene som faktisk blir viste. [Geografitestar](../app/src/test/java/app/komet/domain/GeographyTest.kt)

**Behald både planetreisa og kartoversikta.** Reisa gir barnet ei kjensle av avstand. Oversikta viser alle åtte planetane og kva stempel som manglar. I skjermtesten kunne alle åtte veljast på eit smalt kart med dobbel skriftstorleik. Det er ei betre utnytting av nettbrettet å vise kart og reisepass samtidig enn å gjere kvar planet større. [Planetkartet](../app/src/main/java/app/komet/ui/scene/StarMapScreen.kt) · [Test av dei åtte reisemåla](../app/src/androidTest/java/app/komet/ui/scene/SolarBoardTest.kt)

**Kalenderen ville eg ha arbeidd vidare med visuelt.** I dømet med avreise 31. august står datoane i ein tekstboks, medan tre store, lyse svarknappar og astronauten tek mykje av breidda. Eit utsnitt av august og september der barnet flyttar Bolt to dagar fram, ville både synleggjort månadsskiftet og brukt færre knappar. Den underliggjande utrekninga har eigne testar for februar, skotår og nyttår. [Kalenderinnhaldet](INNHALD.md#kalenderen) · [Kalendertestar](../app/src/test/java/app/komet/domain/MathContentTest.kt#L142)

**Klokka og leseboka har to gode grep å byggje på.** Barnet kan både dra visarar og finjustere dei med knappar medan det ser digital tid. I *Lyset i sivet* kan barnet få ei bestemt setning understreka og prøve å tolke henne på nytt. Skjermtestane gjekk gjennom lytting, hint, to forsøk, sideskift og omlesing på bokmål med store bokstavar. I atlaset har flagga forklarande tekst for skjermlesar. For førskuleoppgåva «land eller hav» får skjermlesaren berre breidde- og lengdegrad. Eit alderspassande lyd- eller tekstspor om kva som omgir punktet, ville gjort den oppgåva lettare å delta i. [Klokkeverkstaden](../app/src/main/java/app/komet/ui/screens/ClockWorkshopScreen.kt#L157) · [Leseboktestar](../app/src/androidTest/java/app/komet/ui/scene/LanternBookScreenTest.kt) · [Verdskartet](../app/src/main/java/app/komet/ui/components/AtlasArt.kt#L89)

## Verifikasjon

- Debug-APK og instrumenteringstest-APK bygde. Alle dei 129 ordinære einingstestane bestod. Dei omfattar matematikk, lesing, engelsk, geografi, kalender, progresjon, profillagring, lydgenerering og reglane for oppdatering.
- I den samla køyringa med isolerte Android 34-testar bestod 150 av 151 kontrollar. Her inngår dei 129 ordinære testane, skjermflytane og fem eigne kontrollar av observert åtferd. Dei fem gjenskapte dagens feil. Ei grøn kontroll i den gruppa tyder at feilen vart påvist.
- Den opphavlege tidsprøva for rakettferda til Venus feila i det isolerte miljøet. Etter 450 + 650 ms hadde testen enno ikkje fått melding om framkomst. I ein eigen kontroll med testklokka køyrd vidare i mindre steg kom raketten til Venus og heldt på det første reisemålet. Direkte val av alle åtte planetane i kartoversikta bestod. Den eksakte framkomsttida på fysisk maskinvare står open.
- Kotlin-koden for produksjonsvarianten kompilerte. Lint rapporterte null feil, 24 åtvaringar i debug og 23 i release, med eitt hint i kvar variant. Skjermtestane brukte vanleg og dobbel skriftstorleik, ståande og liggjande format. Lydkvalitet frå høgtalar, TalkBack og biletflyt på fysisk maskinvare låg utanfor den isolerte prøva.
- For distribusjon kontrollerte eg versjonsoppsettet og koden som sjekkar APK-en. Den tidlegare oppdateringa frå 2.2.0 til 2.3.0 gjennom foreldremenyen har eigen dokumentasjon. Ingen installasjon eller publisering vart gjort i denne gjennomgangen. [Verifikasjon av 2.3.0](VERIFICATION_v2.3.0.md) · [Kontroll av APK](../app/src/main/java/app/komet/update/AppUpdater.kt#L222)
