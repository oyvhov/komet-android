package app.komet.ui

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import app.komet.GameStorage
import app.komet.data.StateStore
import app.komet.domain.*
import app.komet.ui.screens.PlayScreen
import app.komet.ui.theme.KometTheme
import app.komet.ui.theme.LocalMotion
import org.junit.Assert.*
import org.junit.After
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class PlayRegressionTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val files = TemporaryFolder()
    private val writer = Executors.newSingleThreadExecutor()
    @After fun finishWrites() {
        writer.shutdown()
        assertTrue(writer.awaitTermination(5, TimeUnit.SECONDS))
    }
    private val store by lazy { StateStore(File(files.root, "game.json")) }
    private val game by lazy {
        val player = Profile("pilot", "Pilot", 0, 3)
        store.save(AppState(listOf(player, player.copy(id = "nova")), player.id,
            Settings(music = false, speech = false, sound = false)))
        GameStorage(store, writer)
    }
    private fun model() = KometViewModel(ApplicationProvider.getApplicationContext<Application>(), game)

    @Test fun shortLandscapeKeypadSubmitsATouchAnswer() {
        val vm = model()
        vm.startSkill(requireNotNull(Curriculum.skill("m_add10_keys")))
        val round = requireNotNull(vm.round)
        val answer = (round.question.answer as Answer.NumberInput).correct
        compose.setContent {
            KometTheme { CompositionLocalProvider(LocalMotion provides false) {
                Box(Modifier.size(800.dp, 360.dp)) { PlayScreen(vm, {}) }
            } }
        }
        compose.mainClock.autoAdvance = false
        for (digit in answer.toString()) {
            compose.onNode(hasText(digit.toString()) and hasClickAction()).performScrollTo().performTouchInput { click() }
            compose.mainClock.advanceTimeByFrame()
        }
        val submit = compose.onNodeWithContentDescription("Ferdig").performScrollTo().assertIsDisplayed().assertIsEnabled()
        assertTrue(submit.fetchSemanticsNode().boundsInRoot.height > 0f)
        submit.performTouchInput { click() }
        compose.runOnIdle { assertEquals(Phase.CORRECT, round.phase) }
    }

    @Test fun progressSurvivesExitAndSeparateWindows() {
        val first = model()
        val other = model()
        val skill = requireNotNull(Curriculum.skill("s_visit_merkur"))
        first.startSkill(skill)
        other.switchProfile("nova")
        other.toggleFavorite("m_count5")
        val round = requireNotNull(first.round)
        repeat(round.questions.size) {
            first.choose((round.question.answer as Answer.Choice).correct)
            if (!round.isLast) first.next()
        }
        first.quitRound()
        writer.submit {}.get(5, TimeUnit.SECONDS)
        val saved = store.load()
        assertEquals(3, saved.profiles.first().stars(skill.id))
        assertEquals(1, saved.profiles.first().today(first.today).rounds)
        assertEquals(listOf("m_count5"), saved.profiles.last().favorites)
        assertEquals(0, saved.profiles.last().totalStars)
        assertEquals("nova", saved.activeProfileId)
    }

    @Test fun touchingALandingDateUsesTheOrdinaryScoringAndFeedback() {
        val vm = model()
        vm.startSkill(requireNotNull(Curriculum.skill("m_landing_date")))
        val round = requireNotNull(vm.round)
        val trip = requireNotNull(round.question.landingTrip)
        compose.setContent { KometTheme { CompositionLocalProvider(LocalMotion provides false) { PlayScreen(vm, {}) } } }
        compose.onNodeWithContentDescription(trip.label(1)).performScrollTo().performTouchInput { click() }
        compose.runOnIdle { assertEquals(1, round.misses) }
        compose.onNodeWithContentDescription(trip.label(trip.days)).performScrollTo().performTouchInput { click() }
        compose.runOnIdle {
            assertEquals(Phase.CORRECT, round.phase)
            assertEquals(0, round.firstTry)
        }
    }
}
