package app.komet.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.awaitCancellation
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.komet.domain.LetterCase
import app.komet.domain.Maalform
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.komet.BuildConfig
import app.komet.ui.components.BigButton
import app.komet.ui.components.GameText
import app.komet.ui.components.KometDialog
import app.komet.ui.components.KometIcons
import app.komet.ui.components.LocalFeedback
import app.komet.ui.components.SpaceBackground
import app.komet.ui.components.str
import app.komet.ui.screens.CollectionScreen
import app.komet.ui.screens.ClockWorkshopScreen
import app.komet.ui.screens.DiscoveryScreen
import app.komet.ui.screens.ExploreScreen
import app.komet.ui.screens.TopicScreen
import app.komet.ui.screens.OnboardingScreen
import app.komet.ui.screens.ParentGateScreen
import app.komet.ui.screens.ParentScreen
import app.komet.ui.screens.PlayScreen
import app.komet.ui.screens.RaceMenuScreen
import app.komet.ui.screens.RaceScreen
import app.komet.ui.screens.ResultScreen
import app.komet.ui.scene.HeroEditorScreen
import app.komet.ui.scene.PlanetScreen
import app.komet.ui.scene.AdventureScreen
import app.komet.ui.scene.SignalBookScreen
import app.komet.ui.scene.LanternBookScreen
import app.komet.ui.scene.ShopScreen
import app.komet.ui.scene.StarMapScreen
import app.komet.ui.scene.SolarOverviewScreen
import app.komet.ui.scene.SolarWorldScreen
import app.komet.ui.theme.K
import app.komet.ui.theme.LocalReading
import app.komet.ui.theme.ReadingPrefs
import app.komet.ui.theme.LocalMotion

@Composable
fun KometApp(vm: KometViewModel) {
    val profile = vm.profile
    LaunchedEffect(profile?.id, vm.state.profiles.isEmpty()) {
        if (profile == null) vm.restoreProfileIfMissing()
    }
    LaunchedEffect(vm.settings) { vm.applySettings() }
    val prefs = ReadingPrefs(profile?.maalform ?: Maalform.NYNORSK, profile?.letterCase ?: LetterCase.UPPER)
    var confirmQuit by remember { mutableStateOf(false) }

    if (!BuildConfig.PLAY_STORE) {
        // Look for a new version whenever the app comes to the front; the updater rate-limits itself.
        val lifecycle = LocalLifecycleOwner.current
        LaunchedEffect(lifecycle) {
            lifecycle.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.updater.checkIfDue()
                awaitCancellation()
            }
        }
    }

    CompositionLocalProvider(LocalReading provides prefs, LocalFeedback provides vm.feedback) {
        val screen = vm.stack.lastOrNull() ?: Screen.Home
        val motion = LocalMotion.current
        LaunchedEffect(screen) { vm.onScreenShown(screen) }

        BackHandler(enabled = vm.stack.size > 1) {
            when (screen) {
                Screen.Play -> confirmQuit = true
                Screen.Result -> vm.leaveResult()
                else -> vm.back()
            }
        }

        SpaceBackground(
            modifier = Modifier.fillMaxSize(),
            twinkle = screen != Screen.Home && screen !is Screen.World && screen != Screen.Play,
        ) {
            AnimatedContent(
                targetState = screen,
                transitionSpec = {
                    if (motion) {
                        (fadeIn(tween(280)) + scaleIn(tween(320), initialScale = 0.955f)) togetherWith fadeOut(tween(170))
                    } else {
                        EnterTransition.None togetherWith ExitTransition.None
                    }
                },
                label = "screen",
            ) { target ->
                // Scenes fill the whole screen and keep their own controls clear of the system bars.
                val scene = target == Screen.Home || target is Screen.World || target is Screen.Adventure || target == Screen.Play || target == Screen.Result
                Box(
                    Modifier
                        .fillMaxSize()
                        .then(if (scene) Modifier else Modifier.safeDrawingPadding()),
                ) {
                    when (target) {
                        Screen.Onboarding -> OnboardingScreen(vm, adding = false)
                        Screen.AddProfile -> OnboardingScreen(vm, adding = true)
                        Screen.Home -> StarMapScreen(vm)
                        Screen.SolarOverview -> SolarOverviewScreen(vm)
                        is Screen.SolarWorld -> SolarWorldScreen(vm, target.destination)
                        is Screen.World -> PlanetScreen(vm, target.subject)
                        is Screen.Adventure -> AdventureScreen(vm, target)
                        is Screen.SignalBook -> SignalBookScreen(vm, target)
                        Screen.LanternBook -> LanternBookScreen(vm)
                        Screen.Play -> PlayScreen(vm, onQuit = { confirmQuit = true })
                        Screen.Result -> ResultScreen(vm)
                        Screen.Collection -> CollectionScreen(vm)
                        Screen.Explore -> ExploreScreen(vm)
                        Screen.ClockWorkshop -> ClockWorkshopScreen(vm)
                        is Screen.Workshop -> DiscoveryScreen(vm, target.kind)
                        is Screen.Topic -> TopicScreen(vm, target.topic)
                        Screen.RaceMenu -> RaceMenuScreen(vm)
                        Screen.Race -> RaceScreen(vm)
                        Screen.ParentGate -> ParentGateScreen(vm)
                        Screen.Parent -> ParentScreen(vm)
                        Screen.HeroEditor -> HeroEditorScreen(vm)
                        Screen.Shop -> ShopScreen(vm)
                    }
                }
            }
        }

        if (confirmQuit) {
            // Carrying on is the big gold choice; leaving is the quieter one, and the X just closes the question.
            KometDialog(onClose = { confirmQuit = false }) {
                GameText(S.quitTitle.str(), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(end = 24.dp))
                val leaving = vm.round
                val quitMessage = when {
                    leaving?.completedResult != null -> app.komet.domain.txt("Runden er lagra.", "Runden er lagret.")
                    leaving?.isReview == true -> app.komet.domain.txt("Svara dine er lagra.", "Svarene dine er lagret.")
                    else -> S.quitBody
                }
                Text(quitMessage.str(), style = MaterialTheme.typography.bodyLarge, color = K.Muted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                BigButton(S.keepGoing.str(), onClick = { confirmQuit = false }, icon = KometIcons.Play, modifier = Modifier.fillMaxWidth())
                BigButton(
                    S.quit.str(),
                    onClick = {
                        confirmQuit = false
                        vm.quitRound()
                    },
                    face = K.SurfaceHigh,
                    edge = K.SurfaceLow,
                    textColor = K.Text,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
