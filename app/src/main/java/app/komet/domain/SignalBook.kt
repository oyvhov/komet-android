package app.komet.domain

enum class LetterStamp { STAR, HEART }

/** Bolt's story uses the repairs the child already made on the four planets. */
object SignalBook {
    val title = txt("Signalboka", "Signalboken")
    val letter = txt(
        "Det var ein liten postrakett! Ut av luka kjem eit brev. «Eg flyg så langt åleine. Vil de vere brevvennene mine?»",
        "Det var en liten postrakett! Ut av luka kommer et brev. «Jeg flyr så langt alene. Vil dere være brevvennene mine?»",
    )

    private val signals = mapOf(
        Subject.MATH to listOf(
            txt("Bolt ser tre svake blink langt ute i mørkret. Kan Pip svare frå Krystallfyret?",
                "Bolt ser tre svake blink langt ute i mørket. Kan Pip svare fra Krystallfyret?"),
            txt("Den første krystallen lyser. Langt der ute svarar eit lite lys med eitt blink!",
                "Den første krystallen lyser. Langt der ute svarer et lite lys med ett blink!"),
            txt("Pip sender to blink. Lyset blinkar to gonger tilbake. Nokon ser oss!",
                "Pip sender to blink. Lyset blinker to ganger tilbake. Noen ser oss!"),
            txt("Med heile fyret tent kan Pip lyse opp vegen heim for den vesle avsendaren.",
                "Med hele fyret tent kan Pip lyse opp veien hjem for den lille avsenderen."),
        ),
        Subject.READING to listOf(
            txt("Ved signalbrua høyrer Mira ei knitring. Er det ei melding inni lyden?",
                "Ved signalbroen hører Mira en knitring. Er det en melding inni lyden?"),
            txt("Eit teikn kjem over den første delen av brua. Det liknar ein bokstav.",
                "Et tegn kommer over den første delen av broen. Det ligner en bokstav."),
            txt("Mira finn ein H og ein E i knitringa. Berre den siste bokstaven manglar.",
                "Mira finner en H og en E i knitringen. Bare den siste bokstaven mangler."),
            txt("Mira les dei tre bokstavane som kom over brua. H, E, I. Nokon seier hei!",
                "Mira leser de tre bokstavene som kom over broen. H, E, I. Noen sier hei!"),
        ),
        Subject.ENGLISH to listOf(
            txt("Rio legg øyret mot ein knopp. Stjerneblomane kan høyre ting som er langt borte.",
                "Rio legger øret mot en knopp. Stjerneblomstene kan høre ting som er langt borte."),
            txt("Den første blomen fangar ein pipetone. Rio svarar med eit forsiktig «hello».",
                "Den første blomsten fanger en pipetone. Rio svarer med et forsiktig «hello»."),
            txt("Smådyra lyttar. Frå himmelen kjem det eit «hello» tilbake!",
                "Smådyrene lytter. Fra himmelen kommer det et «hello» tilbake!"),
            txt("Alle blomane bøyer seg mot den same stjerna. Rio har funne retninga til den som helsar.",
                "Alle blomstene bøyer seg mot den samme stjernen. Rio har funnet retningen til den som hilser."),
        ),
        Subject.SPACE to listOf(
            txt("Vega vil sjå kven som sender helsinga. Bolt hjelper til ved teleskopet.",
                "Vega vil se hvem som sender hilsenen. Bolt hjelper til ved teleskopet."),
            txt("Teleskopet vaknar. Eit lite punkt flyttar seg mellom stjernene!",
                "Teleskopet våkner. Et lite punkt flytter seg mellom stjernene!"),
            txt("Gjennom linsa ser Vega to små vengjer og ei rund luke.",
                "Gjennom linsen ser Vega to små vinger og en rund luke."),
            txt("Vega ser ein konvolutt på luka. Det vesle fartøyet har post til oss!",
                "Vega ser en konvolutt på luka. Det lille fartøyet har post til oss!"),
        ),
    )

    fun clue(profile: Profile, subject: Subject): Txt =
        signals.getValue(subject)[Adventures.completed(profile, subject)]

    fun activeStop(profile: Profile): Subject? {
        val active = Progression.resumable(profile)?.second ?: return null
        val quest = Adventures.quest(active.adventureId) ?: return null
        return quest.subject.takeIf { quest.accepts(active.skillId) && Adventures.next(profile, it) == quest }
    }

    /** Pick up an interrupted trip first, otherwise call at each station once per act. */
    fun nextStop(profile: Profile): Subject? = activeStop(profile) ?:
        Adventures.all.filter { Adventures.next(profile, it.subject) != null }
            .minByOrNull { Adventures.completed(profile, it.subject) }?.subject

    fun reply(profile: Profile, stamp: LetterStamp): Profile =
        if (profile.signalReply == null && nextStop(profile) == null) profile.copy(signalReply = stamp) else profile

    fun replyText(stamp: LetterStamp) = when (stamp) {
        LetterStamp.STAR -> txt("Bolt sender stjernebrevet. Ei gyllen stjerne blinkar på raketten. «Ein brevvenn! Eg kjem snart att!»",
            "Bolt sender stjernebrevet. En gyllen stjerne blinker på raketten. «En brevvenn! Jeg kommer snart igjen!»")
        LetterStamp.HEART -> txt("Bolt sender hjartebrevet. Eit rosa hjarte blinkar på raketten. «Ein brevvenn! Eg kjem snart att!»",
            "Bolt sender hjertebrevet. Et rosa hjerte blinker på raketten. «En brevvenn! Jeg kommer snart igjen!»")
    }
}
