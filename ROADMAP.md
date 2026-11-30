# Komet — vegkart

Oppdatert 8. oktober 2026. Publisert release: **2.1.0** (versjonskode 7). Sjå [releaseverifikasjonen](docs/VERIFICATION_v2.1.0.md).
Lokalt er både [Bolt som følgjesven](docs/VERIFICATION_BOLT_2026-10-08.md) og
[fire planet-eventyr med tolv oppdrag](docs/VERIFICATION_ADVENTURE_2026-10-08.md) klare for vidare utprøving.

Retning frå eigaren: appen skal sjå ut som eit skikkeleg kult spel og ikkje som ein barnsleg, fargerik
barneapp. Han skal passe for litt større barn. Barnet skal kunne finne oppgåvetypane han likar, uavhengig
av trinn. Alt skal lagrast etter kvart, og appen kan få fleire modular enn norsk og matte.

Rekkjefølgja under er prioritert. Kryss av når eit punkt er ferdig og testa.

## 1.2.0

- [x] **Barneskrift.** Andika (SIL, OFL) for all lesetekst, med «a» og «g» slik skulen lærer dei.
- [x] **Strekdata for skriving.** Stavskrift-rekkjefølgje for A–Å, a–å og 0–9, med testar og kontrollark.
- [x] **Design som eit kult spel, i same retning som før (IKKJE HUD/sci-fi-grensesnitt).** *Godkjent av eigaren.* Behald romtema,
      planetar, rakett, runde former og 3D-knappar. Byt flate pastellfargar med djupe, metta gradientar
      med lys og skugge, feit kvit tekst med mørk kontur, glans på knappar og stjerner og meir liv i
      løningar (stjerner, romkort). Vis heimeskjermen til eigaren før resten blir endra.
- [x] **Lagring etter kvart svar.** Kvart svar blir lagra med ein gong, og ein avbroten runde kan haldast fram.
- [x] **Utforsk og favorittar.** Bla i oppgåvetypar (pluss, minus, klokka, rim …) på tvers av trinn og
      merk nivå som favorittar.
- [x] **Skriv med kometen.** Spor bokstavar og tal med fingeren: nytt kapittel i lesing og tal i matte.
- [x] **Engelsk.** Ord og fraser med engelsk opplesing: fargar, tal, dyr, mat, kropp, helsingar.
- [x] **Verdsrommet.** Kunnskapsmodul om sola, planetane, månen, romfart og stjernene.
- [x] **Repetisjon.** Ein runde med det barnet har bomma mest på.
- [x] Testar, lint, signert APK, dokumentasjon og verifikasjon. Publisert 14. september 2026 etter ja frå eigaren.

## Milepæl 2.0 · Komet-eventyret

**Mål:** Komet blir eit eventyrspel i same ånd som Mummidalen og Albert Junior. Barnet reiser gjennom
eit levande, illustrert verdsrom saman med ein helt og ein ven, hjelper innbyggjarane på planetane og
lærer undervegs. Alt fyller skjermen på både mobil og nettbrett, med grafikk, animasjon, musikk og lydar.

**Prinsipp**

- Barnet utforskar ei verd, ikkje menyar.
- Kvar oppgåve har ein grunn i historia («Roboten treng fem skruar for å fikse raketten»).
- Heile skjermen blir brukt: scener frå kant til kant i ståande og liggjande format, laga for nettbrett
  og skalerte ned til mobil – ingen smale kolonnar med tomrom på sidene.
- Vakkert og roleg: lag på lag med parallakse, mjukt lys, partiklar og musikk som passar kvar stad.
- Framleis same læringsinnhald, nynorsk og bokmål, ingen reklame, ingen kjøp og fungerer utan nett.

**Fasar**

- [x] **1. Fullskjerm og scenemotor.** Scener i lag med parallakse, animasjon og overgangar. Felles
      oppsett for mobil og nettbrett i ståande og liggjande format.
      *Gjort:* `ui/scene/Scene.kt` – kamera i scene-einingar, drag og kast, parallakse, tolerer stor
      skrift og avslåtte animasjonar.
- [x] **2. Helten og venen.** Hovudfigur og ein følgjesven som guidar, snakkar (opplesing) og reagerer
      på svar, med animasjonar for kvile, gå, hoppe og juble.
      *Gjort:* astronauten (kvile, gå, vinke, juble) med astronautbyggjar i oppstarten og roboten Bolt
      som les nivånamn høgt. Bolt gir no hjelp på trykk og reagerer roleg ved bom og med jubel ved rett
      svar på mobil og nettbrett. Oppgåva ventar medan hjelpa er open. Begge målformer, stor skrift og
      avslåtte animasjonar er kontrollerte; lytting og yting på fysisk nettbrett står att under fase 9.
- [x] **3. Stjernekartet.** Eit stort, levande solsystem å dra rundt i. Raketten flyg mellom planetane,
      og låste område ligg i tåke.
      *Gjort:* sola, fire fag-planetar, rakettbana, romkort og Utforsk; raketten flyg med hale. Ingen
      område er låste i dag (første nivå i kvart kapittel er alltid ope), så tåka ventar til historia.
- [x] **4. Planetane som stader.** Kvar fag-planet får ein illustrert overflate med landemerke,
      innbyggjarar med oppdrag og nivå som ting i verda (steinar, dører, skilt).
      *Gjort:* fire landskap (Talplaneten, Bokstavplaneten, Engelskplaneten, Rombasen) med sti, skilt for
      kapittel, øvingsverkstad, landingsplass, mål og innbyggjarar. Pip, Mira, Rio og Vega har no tre
      oppdrag kvar. Krystallfyret, signalbrua, stjernehagen og teleskopet endrar seg varig etter
      fullførte oppdrag. Mobil, nettbrett, begge målformer og stor skrift er kontrollerte lokalt.
- [x] **5. Historia.** Hovudforteljing i kapittel, oppdragsbok, korte animerte mellomscener med
      opplesing, og løningar som endrar verda.
      *Gjort:* Bolt ønskjer velkomen til kvar planet første gong. Fire lokale forteljingar i tre
      kapittel, takk frå innbyggjarane og lagra endringar i stadene. Signalboka bind dei tolv oppdraga
      saman med spor frå fire stader, illustrerte overleveringar med valfri opplesing og eit brev
      som barnet kan sende tilbake til postraketten. Gamle profilar får med alle fullførte oppdrag.
- [x] **6. Musikk og lydar.** Eigen musikk for kvart område, lydar for det barnet trykkjer på, stemmer til
      figurane og innstilling for musikk av/på.
      *Gjort:* sju melodiar laga i kode, sus, steg, boing, pip og glitter, demping under opplesing og
      brytar på foreldresida.
- [x] **7. Oppgåvene inne i eventyret.** Oppgåveskjermen blir ei scene med figurane til stades og animert
      respons; på nettbrett står scena og oppgåva side om side.
      *Gjort:* planetbakgrunn, astronauten på framdriftslinja, Bolt som hjelpeknapp, astronaut og Bolt
      ved svara i det breie oppsettet, og resultatet som feiring. Rakettløpet og romkorta fekk same
      visuelle retning i 2.1.0 (sjå pussinga frå 26. september under).
- [ ] **8. Heimebasen.** Ein eigen base å pynte med ting barnet vinn.
      *Gjort:* gullklumpar og butikk der astronauten, Bolt og raketten kan pyntast. *Att:* sjølve basen.
- [ ] **9. Pussing og test.** Yting på eldre nettbrett, test på fysisk nettbrett, release 2.0.

Første leveranse er ein heil smakebit: stjernekartet i fullskjerm med rakett, éin planet ferdig
illustrert med figurar og oppdrag, og musikk – på både mobil og nettbrett.

## Lokal visuell pussing · 26. september 2026

- [x] Felles 3D-knappar med mjuk trykkrørsle, lysrespons og ein ny kort trykklyd.
- [x] Dialogar med fjøring og opningslyd; mjuke skjermovergangar og sakte lys i rombakgrunnen.
- [x] Rakettløpet med lysande spor, motorflamme og oppgåveflate med svakt banelys.
- [x] Romkort med metalliske rammer, glød, sveving og stjerneglimt i framvisinga.
- [x] Eigne nettbrettoppsett: eigne svarfelt i rakettløpet og illustrasjon og lesetekst ved sida
      av kvarandre på opne romkort.
- [x] 98 lokale einingstestar grøne og skjermkontroll på mobil og nettbrett, også med skrift 2.0.
      Sjå [verifikasjonen av 2.1.0](docs/VERIFICATION_v2.1.0.md).
- [x] Publisert som 2.1.0 på GitHub etter ønske frå eigaren; ekte oppdatering frå 2.0.0 gjennom appen testa med bevart framgang.
- [ ] Lytte- og ytingskontroll på fysisk nettbrett.

## Seinare

- Rakettverkstad: stjerner låser opp delar og fargar til raketten.
- Meir matte med tallinje, måling og tal til 1000.
- [x] Vekedagar, månader og datoar ved månadsskiftet i Kalenderen.
- Dagleg skjermtidgrense styrt av foreldra.
- Test på fysisk nettbrett: lyd, tale, emoji og skriving med finger.

## Faste reglar

- Ingen reklame, ingen kjøp og inga sporing. Einaste nettkontakt er oppdateringssjekken.
- Ny GitHub-release, push og nedlasting av filer skjer berre etter tydeleg ja frå eigaren.
- Lag aldri ny signeringsnøkkel. Ingen persondata i repoet.

## Lokal innhaldsutviding · 15. september 2026

- [x] Ti nye romoppdrag med Bolt på Talplaneten og i Utforsk: krystallar, lys, drivstoff,
      landingsmønster, frakt, robotreparasjon, deling, måling, proviant og plassverdi til 999.
- [x] Nynorsk og bokmål, opplesing av heile tekstoppgåva, hjelp og forklaringar.
- [x] 10 000 genererte oppgåver kontrollert med uavhengig utrekning frå oppgåveteksten.
      Alle 92 einingstestar grøne og debug-APK bygd.
- [x] Stikkprøver på eigen emulator: mobil, nettbrett liggjande og skriftstorleik 2.0.
- [x] Publisering av utvidinga i 2.0.0, med logo, skjermbilete og signert APK. Oppdatering gjennom appen testa på Komet-emulatoren.
- [ ] Kontroll på fysisk nettbrett.

Dette er nye læringsnivå med romforteljingar. Innbyggjaroppdraga med varige endringar i stadene
vart lagde til lokalt 8. oktober. Signalboka samlar desse oppdraga i éi reise.
- [x] Aktiv utsending etter kvar oppgåve: animert romskip, lyshale, landingsglitter, lyd og lys i
      basen for kvar levering. Barnet styrer tempoet; forklaringar blir også viste ved rett svar.
      Kontrollert med stor skrift, begge målformer og avslåtte animasjonar.

## Nivågjennomgang før 2.0.0

Førskuleoppdraget er avgrensa til 5 og har bilete frå start. Nye mellomnivå er tiarvenner og
tosifra kodar. Oppdragsrundane er korte (5–6). Anbefalingar tek omsyn til valt klassesteg.
Klassesteg er eit startpunkt, ikkje ein påstand om meistring. Fysisk nettbrett og observasjon av
barn som spelar er framleis naudsynt for vidare pedagogisk kalibrering.
