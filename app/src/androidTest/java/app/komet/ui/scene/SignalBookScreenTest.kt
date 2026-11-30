package app.komet.ui.scene

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import app.komet.domain.*
import app.komet.ui.theme.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class SignalBookScreenTest {
    @get:Rule val compose = createComposeRule()
    private val pilot = Profile("p", "Pilot", 0, 1)

    @Test fun browsingOnlyStartsTheQuestWhenTheChildPressesItsButton() {
        var trip: Subject? = null
        compose.setContent {
            KometTheme {
                CompositionLocalProvider(LocalMotion provides false, LocalReading provides ReadingPrefs(Maalform.NYNORSK, LetterCase.LOWER)) {
                    SignalBookPages(pilot, null, {}, { trip = it }, {}, null)
                }
            }
        }
        compose.onNodeWithContentDescription("Mira, Jorda", substring = true).performClick()
        compose.runOnIdle { assertNull(trip) }
        compose.onNodeWithText("Finn signala").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(Subject.READING, trip) }
    }

    @Test fun aFinishedProfileCanReplyInBokmaalWithoutPlayingAgain() {
        val old = pilot.copy(adventures = Adventures.all.flatMap { it.quests }.map { it.id }.toSet())
        compose.setContent {
            var profile by remember { mutableStateOf(old) }
            KometTheme {
                CompositionLocalProvider(LocalMotion provides false, LocalReading provides ReadingPrefs(Maalform.BOKMAAL, LetterCase.LOWER)) {
                    SignalBookPages(profile, null, {}, { error("All missions are complete") },
                        { profile = SignalBook.reply(profile, it) }, null)
                }
            }
        }
        compose.onNodeWithText("Send et hjerte").performScrollTo().performClick()
        compose.onNodeWithText(SignalBook.replyText(LetterStamp.HEART).nb).assertExists()
        compose.onNodeWithText("Send et hjerte").assertDoesNotExist()
    }
}
