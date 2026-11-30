package app.komet.domain

import app.komet.data.StateStore
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class LanternBookTest {
    @Test fun theContinuationFollowsThePrintedClueInBothLanguages() {
        for (language in Maalform.entries) {
            val nn = language == Maalform.NYNORSK
            for ((page, story) in LanternBook.spreads) {
                val clue = story.clue.get(language)
                val opening = story.opening.get(language)
                val proof = when (page) {
                    LanternPage.BOAT -> {
                        assertTrue(clue.contains(if (nn) "frå brua og inn i sivet" else "fra brua og inn i sivet"))
                        if (nn) "Inn mellom stråa." else "Inn mellom stråene."
                    }
                    LanternPage.LEAF -> {
                        assertTrue(opening.contains("over lykta"))
                        assertTrue(clue.contains(if (nn) "løftar bladet" else "løfter bladet"))
                        if (nn) "Lykta som skin." else "Lykta som skinner."
                    }
                    LanternPage.BRANCH -> {
                        assertTrue(opening.contains("Armen hans er for kort"))
                        assertTrue(clue.contains(if (nn) "lang grein med ein krok" else "lang grein med en krok"))
                        if (nn) "Mira brukar kroken på greina." else "Mira bruker kroken på greina."
                    }
                }
                val options = story.choices.map { it.get(language) }
                assertEquals(2, options.distinct().size)
                assertEquals(proof, options[story.answer])
                assertTrue(story.passage.get(language).contains(clue))
                val spoken = story.narration.get(language)
                for (part in listOf(opening, clue, story.question.get(language)) + options.map { it.dropLast(1) }) {
                    assertTrue(spoken.contains(part))
                }
                assertTrue(story.outcome.get(language).isNotBlank())
            }
        }
    }

    @Test fun everyCombinationOfFirstAndSecondAttemptsReachesTheLightWithoutSkippingASpread() {
        // 0 = right immediately, 1 = right after a hint, 2 = both attempts need help.
        for (first in 0..2) for (second in 0..2) for (third in 0..2) {
            var mark = LanternBookmark()
            val plans = listOf(first, second, third)
            for (page in LanternPage.entries) {
                assertEquals(LanternBookmark(page), mark)
                assertSame(mark, mark.turn())
                assertSame(mark, mark.choose(-1))
                assertSame(mark, mark.choose(2))
                val right = if (page == LanternPage.LEAF) 0 else 1
                val wrong = 1 - right
                val plan = plans[page.ordinal]
                if (plan > 0) {
                    mark = mark.choose(wrong)
                    assertEquals(LanternStage.TRY_AGAIN, mark.stage)
                    assertSame(mark, mark.turn())
                }
                mark = mark.choose(if (plan == 2) wrong else right)
                assertEquals(LanternBookmark(page, LanternStage.FOUND), mark)
                assertSame(mark, mark.choose(wrong))
                mark = mark.turn()
            }
            assertEquals(LanternStage.FINISHED, mark.stage)
            assertSame(mark, mark.turn())
            assertSame(mark, mark.choose(0))
        }
    }

    @Test fun eachSavedMomentAndTwoOlderIndependentProfilesSurviveARoundTrip() {
        val older = JSONObject().put("profiles", JSONArray()
            .put(JSONObject().put("id","a").put("totalStars", 8).put("signalReply","HEART"))
            .put(JSONObject().put("id","b").put("totalStars", 12))).put("activeProfileId","a")
        val initial = StateStore.decode(older)
        val a = requireNotNull(initial.activeProfile)
        val b = initial.profiles.last()
        assertEquals(LanternBookmark(), a.lanternBookmark)
        assertEquals(LanternBookmark(), b.lanternBookmark)
        for (page in LanternPage.entries) for (stage in LanternStage.entries) {
            if (stage == LanternStage.FINISHED && page != LanternPage.BRANCH) continue
            val reading = a.copy(lanternBookmark = LanternBookmark(page, stage))
            val reloaded = StateStore.decode(JSONObject(StateStore.encode(initial.withProfile(reading)).toString()))
            assertEquals(reading, reloaded.activeProfile)
            assertEquals(LetterStamp.HEART, reloaded.activeProfile?.signalReply)
            assertEquals(b, reloaded.profiles.last())
        }
        val saved = older.getJSONArray("profiles").getJSONObject(0)
        saved.put("lanternBook", JSONObject().put("page","UNKNOWN").put("stage","FOUND"))
        assertEquals(a, StateStore.decode(older).activeProfile)
        saved.put("lanternBook", JSONObject().put("page","LEAF").put("stage","FINISHED"))
        assertEquals(a.copy(lanternBookmark = LanternBookmark(LanternPage.LEAF)), StateStore.decode(older).activeProfile)
    }
}
