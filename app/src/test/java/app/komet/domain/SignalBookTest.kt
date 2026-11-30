package app.komet.domain

import app.komet.data.StateStore
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class SignalBookTest {
    private val child = Profile("pilot", "Pilot", 0, 1)

    @Test fun twelveDeliveriesTravelBetweenPlanetsAndRevealDifferentBilingualClues() {
        var profile = child
        val stops = Adventures.all.map { it.subject }
        repeat(3) {
            for (subject in stops) {
                assertEquals(subject, SignalBook.nextStop(profile))
                assertSame(profile, SignalBook.reply(profile, LetterStamp.STAR))
                val before = SignalBook.clue(profile, subject)
                val quest = requireNotNull(Adventures.next(profile, subject))
                profile = Adventures.complete(profile, quest.id, quest.skill(profile.grade).id)
                val after = SignalBook.clue(profile, subject)
                for (language in Maalform.entries) {
                    assertTrue(after.get(language).isNotBlank())
                    assertNotEquals(before.get(language), after.get(language))
                }
            }
        }
        assertEquals(12, profile.adventures.size)
        assertNull(SignalBook.nextStop(profile))
        for (stamp in LetterStamp.entries) {
            val sent = SignalBook.reply(profile, stamp)
            assertEquals(profile.copy(signalReply = stamp), sent)
            assertSame(sent, SignalBook.reply(sent, LetterStamp.HEART))
        }
    }

    @Test fun anInterruptedAdventureWinsOverTheItineraryEvenAfterAnsweringItsLastQuestion() {
        val quest = Adventures.of(Subject.SPACE).quests.first()
        for (done in listOf(0, 2, 5)) {
            val saved = ActiveRound(quest.skill(1).id, done, done, 5, 100, quest.id)
            val profile = child.copy(activeRound = saved)
            assertEquals(Subject.SPACE, SignalBook.nextStop(profile))
            assertEquals(Subject.MATH, SignalBook.nextStop(profile.copy(adventures = setOf(quest.id))))
            assertNull(SignalBook.activeStop(profile.copy(activeRound = saved.copy(skillId = "m_add10"))))
        }
    }

    @Test fun olderProfilesKeepCompletedQuestsAndTheChosenReplySurvivesReopening() {
        val questIds = Adventures.all.flatMap { story -> story.quests.map { it.id } }
        fun legacy(id: String, quests: List<String>) = JSONObject().put("id", id)
            .put("adventures", JSONArray(quests))
        val old = JSONObject().put("version", 1).put("activeProfileId", "all").put("profiles", JSONArray()
            .put(legacy("all", questIds)).put(legacy("some", questIds.drop(3))))
        val loaded = StateStore.decode(old)
        val finished = requireNotNull(loaded.activeProfile)
        val other = loaded.profiles.last()
        assertNull(finished.signalReply)
        assertNull(SignalBook.nextStop(finished))
        assertEquals(Subject.MATH, SignalBook.nextStop(other))
        val sent = loaded.withProfile(SignalBook.reply(finished, LetterStamp.HEART))
        val reopened = StateStore.decode(JSONObject(StateStore.encode(sent).toString()))
        assertEquals(LetterStamp.HEART, reopened.activeProfile?.signalReply)
        assertEquals(questIds.toSet(), reopened.activeProfile?.adventures)
        assertEquals(other, reopened.profiles.last())
    }
}
