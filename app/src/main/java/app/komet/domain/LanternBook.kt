package app.komet.domain

enum class LanternPage { BOAT, LEAF, BRANCH }
enum class LanternStage { READING, TRY_AGAIN, FOUND, FINISHED }

data class LanternBookmark(
    val page: LanternPage = LanternPage.BOAT,
    val stage: LanternStage = LanternStage.READING,
) {
    fun choose(index: Int): LanternBookmark {
        val spread = LanternBook.spreads.getValue(page)
        if (stage !in listOf(LanternStage.READING, LanternStage.TRY_AGAIN) || index !in spread.choices.indices) return this
        val found = index == spread.answer || stage == LanternStage.TRY_AGAIN
        return copy(stage = if (found) LanternStage.FOUND else LanternStage.TRY_AGAIN)
    }

    fun turn(): LanternBookmark {
        if (stage != LanternStage.FOUND) return this
        return when (page) {
            LanternPage.BOAT -> LanternBookmark(LanternPage.LEAF)
            LanternPage.LEAF -> LanternBookmark(LanternPage.BRANCH)
            LanternPage.BRANCH -> copy(stage = LanternStage.FINISHED)
        }
    }
}

data class LanternSpread(
    val title: Txt,
    val opening: Txt,
    val clue: Txt,
    val question: Txt,
    val choices: List<Txt>,
    val answer: Int,
    val outcome: Txt,
) {
    val passage: Txt get() = opening + txt(" ") + clue
    val narration: Txt get() = passage + txt(" ") + question + txt(" ") + choices.joinAsSpeech()

    private fun List<Txt>.joinAsSpeech() = Txt(
        spokenList(map { it.nn.removeSuffix(".") }) + "?",
        spokenList(map { it.nb.removeSuffix(".") }) + "?",
    )
}

object LanternBook {
    val title = txt("Lyset i sivet")
    val endingTitle = txt("Lys over brua")
    val ending = txt(
        "Mira heng lykta på brua. Eit gult lys dansar i bekken. No ser Bolt kvar han skal setje føtene på vegen heim.",
        "Mira henger lykta på brua. Et gult lys danser i bekken. Nå ser Bolt hvor han skal sette føttene på veien hjem.",
    )

    val spreads = mapOf(
        LanternPage.BOAT to LanternSpread(
            title = txt("Ut på bekken"),
            opening = txt("Mira skal lyse opp brua. Lykta står i ein liten båt. Tauet losnar!",
                "Mira skal lyse opp brua. Lykta står i en liten båt. Tauet løsner!"),
            clue = txt("Vatnet renn frå brua og inn i sivet.", "Vannet renner fra brua og inn i sivet."),
            question = txt("Kvar driv båten?", "Hvor driver båten?"),
            choices = listOf(txt("Tilbake til brua."), txt("Inn mellom stråa.", "Inn mellom stråene.")),
            answer = 1,
            outcome = txt("Båten følgjer straumen. Mellom sivstråa stansar han.",
                "Båten følger strømmen. Mellom sivstråene stanser den."),
        ),
        LanternPage.LEAF to LanternSpread(
            title = txt("Under bladet"),
            opening = txt("Eit stort blad har lagt seg over lykta. Mira ser ikkje lyset.",
                "Et stort blad har lagt seg over lykta. Mira ser ikke lyset."),
            clue = txt("Bolt løftar bladet med ein pinne.", "Bolt løfter bladet med en pinne."),
            question = txt("Kva ser Mira no?", "Hva ser Mira nå?"),
            choices = listOf(txt("Lykta som skin.", "Lykta som skinner."), txt("Berre eit mørkt blad.", "Bare et mørkt blad.")),
            answer = 0,
            outcome = txt("Lyset slepp fram att. No ser Mira akkurat kvar båten ligg.",
                "Lyset slipper fram igjen. Nå ser Mira akkurat hvor båten ligger."),
        ),
        LanternPage.BRANCH to LanternSpread(
            title = txt("Akkurat for langt"),
            opening = txt("Bolt prøver å ta tak i tauet. Armen hans er for kort."),
            clue = txt("Mira finn ei lang grein med ein krok ytst.", "Mira finner en lang grein med en krok ytterst."),
            question = txt("Korleis får dei tak i tauet?", "Hvordan får de tak i tauet?"),
            choices = listOf(txt("Bolt tek tauet med fingrane.", "Bolt tar tauet med fingrene."),
                txt("Mira brukar kroken på greina.", "Mira bruker kroken på greina.")),
            answer = 1,
            outcome = txt("Kroken får tak i tauet. Saman dreg dei båten heilt inn til land.",
                "Kroken får tak i tauet. Sammen drar de båten helt inn til land."),
        ),
    )
}
