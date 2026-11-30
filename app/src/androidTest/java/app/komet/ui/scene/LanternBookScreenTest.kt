package app.komet.ui.scene

import androidx.compose.runtime.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import app.komet.domain.*
import app.komet.ui.theme.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class LanternBookScreenTest {
    @get:Rule val compose = createComposeRule()
    private val pilot = Profile("reader", "Lesar", 0, 1)

    @Test fun theChildCanListenFindTheClueAndTurnThePageAfterTwoAttempts() {
        val speech = mutableListOf<Txt>()
        compose.setContent {
            var reader by remember { mutableStateOf(pilot) }
            KometTheme {
                CompositionLocalProvider(LocalMotion provides false, LocalReading provides ReadingPrefs(Maalform.NYNORSK, LetterCase.LOWER)) {
                    LanternPages(reader, {}, { from, to ->
                        assertEquals(reader.lanternBookmark, from)
                        reader = reader.copy(lanternBookmark = to)
                    }, speech::add, false)
                }
            }
        }
        compose.onNodeWithContentDescription("Les sida høgt").performScrollTo().performClick()
        compose.runOnIdle { assertTrue(speech.single().nn.contains("Kvar driv båten?")) }
        compose.onNodeWithContentDescription("Vis sporet i teksten").performScrollTo().performClick()
        compose.onNodeWithText("Sporet er streka under.").assertExists()
        compose.runOnIdle { assertEquals("Vatnet renn frå brua og inn i sivet.", speech.last().nn) }
        repeat(2) { compose.onNodeWithText("Tilbake til brua.").performScrollTo().performClick() }
        compose.onNodeWithText("Båten følgjer straumen.", substring = true).assertExists()
        compose.onNodeWithText("Bla vidare").performScrollTo().performClick()
        compose.onNodeWithText("Under bladet").assertExists()
    }

    @Test fun aFinishedBokmaalReaderCanReplayInCapitalsAndKeepTheEnding() {
        val done = pilot.copy(lanternBookmark = LanternBookmark(LanternPage.BRANCH, LanternStage.FINISHED))
        compose.setContent {
            KometTheme {
                CompositionLocalProvider(LocalMotion provides false, LocalReading provides ReadingPrefs(Maalform.BOKMAAL, LetterCase.UPPER)) {
                    LanternPages(done, {}, { _, _ -> error("A reread must preserve the child's saved ending") }, null, false)
                }
            }
        }
        compose.onNodeWithText("LYS OVER BRUA").assertExists()
        compose.onNodeWithText("Les om igjen").performScrollTo().performClick()
        compose.onNodeWithText("INN MELLOM STRÅENE.").performScrollTo().performClick()
        compose.onNodeWithText("Bla videre").performScrollTo().performClick()
        compose.onNodeWithText("LYKTA SOM SKINNER.").performScrollTo().performClick()
        compose.onNodeWithText("Bla videre").performScrollTo().performClick()
        compose.onNodeWithText("MIRA BRUKER KROKEN PÅ GREINA.").performScrollTo().performClick()
        compose.onNodeWithText("Heng opp lykta").performScrollTo().performClick()
        compose.onNodeWithText("LYS OVER BRUA").assertExists()
        compose.onNodeWithContentDescription("Les siden høyt").assertDoesNotExist()
    }
}
