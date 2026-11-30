package app.komet.ui.scene

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.komet.domain.Adventures
import app.komet.domain.LetterStamp
import app.komet.domain.Profile
import app.komet.domain.ShopSlot
import app.komet.domain.SignalBook
import app.komet.domain.SolarDestination
import app.komet.domain.Subject
import app.komet.domain.Txt
import app.komet.domain.txt
import app.komet.ui.KometViewModel
import app.komet.ui.S
import app.komet.ui.Screen
import app.komet.ui.components.*
import app.komet.ui.theme.K
import app.komet.ui.theme.LocalMotion
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun SignalBookScreen(vm: KometViewModel, screen: Screen.SignalBook) {
    val profile = vm.profile ?: return
    SignalBookPages(profile, screen.lastSignal, { vm.back() }, vm::startAdventure, vm::sendSignalReply,
        if (vm.speechAvailable) vm::say else null)
}

@Composable
internal fun SignalBookPages(
    profile: Profile,
    lastSignal: Subject?,
    onClose: () -> Unit,
    onTravel: (Subject) -> Unit,
    onReply: (LetterStamp) -> Unit,
    onRead: ((Txt) -> Unit)?,
) {
    val next = SignalBook.nextStop(profile)
    var choice by rememberSaveable(profile.id, lastSignal) { mutableStateOf<Subject?>(null) }
    var sending by remember(profile.id) { mutableStateOf(false) }
    val page = choice ?: if (next != null) lastSignal ?: next else null
    val story = page?.let(Adventures::of)
    val reply = profile.signalReply
    val text = if (page != null) SignalBook.clue(profile, page) else reply?.let(SignalBook::replyText) ?: SignalBook.letter
    val activeTrip = SignalBook.activeStop(profile) != null
    val target = if (!activeTrip && choice != null && page != null && Adventures.next(profile, page) != null) page else next

    val art: @Composable (Modifier) -> Unit = { modifier ->
        Box(modifier.clip(RoundedCornerShape(24.dp))) {
            if (page != null) {
                AdventureArtwork(page, Adventures.completed(profile, page), Modifier.fillMaxSize(), reveal = page == lastSignal)
                AdventureResident(page, Modifier.align(Alignment.BottomStart).padding(12.dp).fillMaxHeight(.42f).aspectRatio(1f))
            } else LetterFlight(reply, sending, profile.equipped[ShopSlot.BOLT])
        }
    }
    val storyAndAction: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GameText(story?.title?.str() ?: txt("Brevet frå mørkret", "Brevet fra mørket").str(),
                style = MaterialTheme.typography.headlineMedium)
            Text(text.str(), style = MaterialTheme.typography.titleMedium, color = K.Text)
            if (target != null) {
                val nextStory = Adventures.of(target)
                val nextQuest = requireNotNull(Adventures.next(profile, target))
                val planetName = SolarDestination.entries.first { it.trail == target }.planet.name
                Text("${nextStory.resident} · ${planetName.str()}", style = MaterialTheme.typography.labelLarge, color = K.GoldTop)
                val label = if (activeTrip) txt("Hald fram", "Fortsett") else nextQuest.title
                BigButton(label.str(), { onTravel(target) }, Modifier.fillMaxWidth(), icon = KometIcons.Rocket)
            } else if (page != null) {
                BigButton(txt("Opne brevet", "Åpne brevet").str(), { choice = null }, Modifier.fillMaxWidth(), icon = KometIcons.Book)
            } else if (reply == null) {
                for (stamp in LetterStamp.entries) {
                    val star = stamp == LetterStamp.STAR
                    val label = if (star) txt("Send ei stjerne", "Send en stjerne") else txt("Send eit hjarte", "Send et hjerte")
                    BigButton(label.str(), { sending = true; onReply(stamp) }, Modifier.fillMaxWidth(),
                        face = if (star) K.Gold else Color(0xFFCA536E), edge = if (star) K.GoldDeep else Color(0xFF85324E),
                        icon = if (star) KometIcons.Star else KometIcons.Heart)
                }
            }
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val wide = maxWidth >= 800.dp && maxWidth > maxHeight
        Column(Modifier.widthIn(max = 1180.dp).fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ScreenTopBar(SignalBook.title.str(), onClose) {
                if (onRead != null) RoundIconButton(KometIcons.Speaker, S.readAloud.str(), { onRead(text) }, size = 64.dp)
            }
            SignalStops(profile, page) { choice = it }
            key(page) {
                if (wide) {
                    Row(Modifier.fillMaxSize().padding(bottom = 16.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                        art(Modifier.weight(1.2f).heightIn(max = 450.dp).fillMaxHeight())
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) { storyAndAction() }
                    }
                } else {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        art(Modifier.fillMaxWidth().aspectRatio(1.9f))
                        storyAndAction()
                    }
                }
            }
        }
    }
}

@Composable
private fun SignalStops(profile: Profile, page: Subject?, onSelect: (Subject) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (story in Adventures.all) {
            val planet = SolarDestination.entries.first { it.trail == story.subject }
            val done = Adventures.completed(profile, story.subject)
            val active = page == story.subject
            val shape = RoundedCornerShape(16.dp)
            val description = "${story.resident}, ${planet.planet.name.str()}. ${S.adventureProgress(done, story.quests.size).str()}."
            Column(Modifier.weight(1f).clip(shape).background(if (active) K.SurfaceHigh else K.SpaceTop)
                .border(if (active) 2.dp else 1.dp, if (active) adventureColor(story.subject) else K.Line, shape)
                .clickable(role = Role.Tab) { onSelect(story.subject) }
                .semantics { contentDescription = description; selected = active }
                .padding(horizontal = 3.dp, vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                SolarGlobe(planet, Modifier.size(32.dp))
                GameText(story.resident, style = MaterialTheme.typography.labelLarge, maxLines = 1, autoFit = true)
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(story.quests.size) { StarGlyph(it < done, Modifier.size(11.dp)) }
                }
            }
        }
    }
}

@Composable
private fun LetterFlight(reply: LetterStamp?, sending: Boolean, paint: String?) {
    val motion = LocalMotion.current
    val flight = remember { Animatable(if (reply == null) 0f else 1f) }
    LaunchedEffect(reply, motion) {
        if (reply != null && sending && motion) flight.animateTo(1f, tween(1400))
        else flight.snapTo(if (reply == null) 0f else 1f)
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF122341), Color(0xFF293766), Color(0xFF564270))))
            repeat(55) { i ->
                val pos = Offset(size.width * ((i * 31 + 3) % 97) / 97f, size.height * ((i * 47 + 9) % 101) / 101f)
                drawCircle(Color.White.copy(alpha = .28f + (i % 4) * .12f), (1f + i % 2).dp.toPx(), pos)
            }
            val trail = Path().apply {
                moveTo(size.width * .28f, size.height * .59f)
                quadraticTo(size.width * .5f, -size.height * .1f, size.width * .75f, size.height * .42f)
            }
            drawPath(trail, K.GoldTop.copy(alpha = .65f), style = Stroke(2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 5.dp.toPx()))))
        }
        Bolt(rememberSceneTime(), Modifier.align(Alignment.BottomStart).padding(14.dp).size(minOf(w * .22f, h * .47f)),
            mood = { if (reply == null) BoltMood.SURPRISED else BoltMood.HAPPY }, paint = paint)
        RocketArt(Modifier.offset(w * .66f, h * .11f).size(w * .20f, h * .62f).rotate(26f),
            body = Color(0xFFFFE7A5), accent = Color(0xFFCE596E), stripes = true)
        val p = flight.value
        val envelope = minOf(w * .25f, h * .43f)
        Box(Modifier.offset(w * (.28f + .47f * p) - envelope / 2,
                h * (.59f - .17f * p - .27f * sin(PI.toFloat() * p)) - envelope * .32f)
            .size(envelope, envelope * .65f).rotate(-7f + 17f * p), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val gold = Color(0xFFBB894F)
                drawRoundRect(Color(0xFFFFEBC4), size = size, cornerRadius = CornerRadius(6.dp.toPx()))
                val flap = Path().apply { moveTo(0f, 0f); lineTo(size.width * .5f, size.height * .62f); lineTo(size.width, 0f) }
                drawPath(flap, gold, style = Stroke(2.dp.toPx()))
                drawRoundRect(gold, size = Size(size.width, size.height), cornerRadius = CornerRadius(6.dp.toPx()), style = Stroke(2.dp.toPx()))
            }
            if (reply != null) Icon(if (reply == LetterStamp.HEART) KometIcons.Heart else KometIcons.Star,
                null, Modifier.fillMaxHeight(.50f), tint = if (reply == LetterStamp.HEART) Color(0xFFD74C70) else Color(0xFFD99A23))
        }
    }
}
