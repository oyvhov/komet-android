package app.komet.ui.scene

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import app.komet.domain.*
import app.komet.ui.KometViewModel
import app.komet.ui.Screen
import app.komet.ui.components.*
import app.komet.ui.theme.K
import app.komet.ui.theme.ReadingFont

@Composable
internal fun LanternBookButton(vm: KometViewModel) {
    val mark = vm.profile?.lanternBookmark ?: return
    val detail = when {
        mark.stage == LanternStage.FINISHED -> txt("Les boka om att", "Les boka om igjen")
        mark == LanternBookmark() -> txt("Les og berg lyktbåten", "Les og redd lyktbåten")
        else -> txt("Hald fram på side ${mark.page.ordinal + 1}", "Fortsett på side ${mark.page.ordinal + 1}")
    }
    PressSurface({ vm.open(Screen.LanternBook) }, Modifier.fillMaxWidth().heightIn(min = 80.dp),
        face = K.ReadingDeep, edge = K.SurfaceLow, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(15.dp)) {
            Icon(KometIcons.Book, null, Modifier.size(40.dp), tint = K.GoldTop)
            Column(Modifier.weight(1f)) {
                GameText(LanternBook.title.str(), style = MaterialTheme.typography.titleLarge)
                Text(detail.str(), color = K.Text, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
internal fun LanternBookScreen(vm: KometViewModel) {
    val reader = vm.profile ?: return
    LanternPages(reader, { vm.back() }, { from, to -> vm.saveLanternBookmark(reader.id, from, to) },
        if (vm.speechAvailable) vm::say else null, vm.settings.autoRead)
}

@Composable
internal fun LanternPages(
    reader: Profile,
    onClose: () -> Unit,
    onBookmark: (LanternBookmark, LanternBookmark) -> Unit,
    onRead: ((Txt) -> Unit)?,
    autoRead: Boolean,
) {
    // A reread is a fresh play-through. The child's saved last page stays available.
    var replayPage by rememberSaveable(reader.id) { mutableStateOf<LanternPage?>(null) }
    var replayStage by rememberSaveable(reader.id) { mutableStateOf(LanternStage.READING) }
    val mark = replayPage?.let { LanternBookmark(it, replayStage) } ?: reader.lanternBookmark
    fun move(next: LanternBookmark) {
        if (replayPage == null) onBookmark(mark, next) else {
            replayPage = if (next.stage == LanternStage.FINISHED) null else next.page
            replayStage = next.stage
        }
    }
    val spread = LanternBook.spreads.getValue(mark.page)
    val finished = mark.stage == LanternStage.FINISHED
    val found = mark.stage == LanternStage.FOUND
    val retry = mark.stage == LanternStage.TRY_AGAIN
    var requestedHint by rememberSaveable(reader.id, mark.page, mark.stage) { mutableStateOf(false) }
    val hint = requestedHint || retry
    val sound = when {
        finished -> LanternBook.ending
        found -> spread.choices[spread.answer] + txt(" ") + spread.outcome
        retry -> txt("Prøv igjen. ") + spread.clue + txt(" ") + spread.question
        else -> spread.narration
    }
    val canRead = onRead != null
    LaunchedEffect(reader.id, mark, autoRead, canRead) { if (autoRead) onRead?.invoke(sound) }
    val scroll = rememberScrollState()
    LaunchedEffect(mark.page, mark.stage) { scroll.scrollTo(0) }

    val content: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val paper = RoundedCornerShape(18.dp)
            Column(Modifier.fillMaxWidth().background(K.Paper, paper).padding(horizontal = 18.dp, vertical = 13.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        val n = mark.page.ordinal + 1
                        Text(if (finished) txt("Siste side").str() else txt("Side $n av 3").str(),
                            color = K.InkMuted, style = MaterialTheme.typography.labelLarge)
                        Text(readingString(if (finished) LanternBook.endingTitle else spread.title, GlyphKind.SENTENCE),
                            Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall,
                            fontFamily = ReadingFont, fontWeight = FontWeight.Bold, color = K.Ink)
                    }
                    if (onRead != null) RoundIconButton(KometIcons.Speaker, txt("Les sida høgt", "Les siden høyt").str(),
                        { onRead(sound) }, size = 64.dp, face = K.ReadingDeep)
                }
                if (finished || found) {
                    if (found) Text(readingString(spread.choices[spread.answer], GlyphKind.SENTENCE),
                        style = MaterialTheme.typography.titleLarge, fontFamily = ReadingFont,
                        fontWeight = FontWeight.Bold, color = K.Ink)
                    val story = if (finished) LanternBook.ending else spread.outcome
                    Text(readingString(story, GlyphKind.SENTENCE), style = MaterialTheme.typography.titleLarge,
                        fontFamily = ReadingFont, color = K.Ink)
                } else {
                    val opening = readingString(spread.opening, GlyphKind.SENTENCE)
                    val clue = readingString(spread.clue, GlyphKind.SENTENCE)
                    val words = buildAnnotatedString {
                        append(opening)
                        append(" ")
                        if (hint) withStyle(SpanStyle(background = Color(0xFFFFDE91),
                            textDecoration = TextDecoration.Underline)) { append(clue) } else append(clue)
                    }
                    Text(words, style = MaterialTheme.typography.titleLarge, fontFamily = ReadingFont, color = K.Ink)
                }
            }
            when {
                finished -> BigButton(txt("Les om att", "Les om igjen").str(), {
                    replayStage = LanternStage.READING
                    replayPage = LanternPage.BOAT
                }, Modifier.fillMaxWidth(), icon = KometIcons.Book)
                found -> BigButton((if (mark.page == LanternPage.BRANCH) txt("Heng opp lykta") else txt("Bla vidare", "Bla videre")).str(),
                    { move(mark.turn()) }, Modifier.fillMaxWidth(), icon = KometIcons.Play)
                else -> {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(readingString(spread.question, GlyphKind.SENTENCE), Modifier.weight(1f),
                            color = K.Text, style = MaterialTheme.typography.titleLarge, fontFamily = ReadingFont,
                            fontWeight = FontWeight.Bold)
                        RoundIconButton(KometIcons.Bulb, txt("Vis sporet i teksten").str(), {
                            requestedHint = true
                            onRead?.invoke(spread.clue)
                        }, size = 64.dp, tint = K.GoldTop)
                    }
                    if (hint) {
                        val prompt = if (retry) txt("Prøv igjen. Les setninga med strek under.", "Prøv igjen. Les setningen med strek under.")
                            else txt("Sporet er streka under.", "Sporet er streket under.")
                        Text(prompt.str(), Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            color = K.GoldTop, style = MaterialTheme.typography.bodyLarge)
                    }
                    spread.choices.forEachIndexed { i, choice ->
                        PressSurface({ move(mark.choose(i)) }, Modifier.fillMaxWidth().heightIn(min = 64.dp),
                            face = K.ReadingDeep, edge = K.SurfaceLow, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp)) {
                            Text(readingString(choice, GlyphKind.SENTENCE), style = MaterialTheme.typography.titleLarge,
                                color = K.Text, fontFamily = ReadingFont)
                        }
                    }
                }
            }
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val wide = maxWidth >= 720.dp && maxWidth > maxHeight
        Column(Modifier.widthIn(max = if (wide) 1250.dp else 700.dp).fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ScreenTopBar(LanternBook.title.str(), onClose)
            if (wide) {
                Row(Modifier.fillMaxSize().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    LanternArtwork(mark, reader.equipped[ShopSlot.BOLT], Modifier.weight(1.08f).aspectRatio(1.65f))
                    Column(Modifier.weight(1f).verticalScroll(scroll)) { content() }
                }
            } else {
                Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LanternArtwork(mark, reader.equipped[ShopSlot.BOLT], Modifier.fillMaxWidth().aspectRatio(2f))
                    content()
                }
            }
        }
    }
}
