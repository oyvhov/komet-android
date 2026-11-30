package app.komet.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.komet.domain.Answer
import app.komet.domain.GlyphKind
import app.komet.domain.Option
import app.komet.domain.inCase
import app.komet.ui.S
import app.komet.ui.theme.K
import app.komet.ui.theme.LocalMotion
import app.komet.ui.theme.LocalReading
import app.komet.ui.theme.ReadingFont
import app.komet.ui.theme.fontFamily

enum class OptionLook { NORMAL, WRONG, CORRECT, FADED }

private fun Option.isCompact(): Boolean = when (this) {
    is Option.Label -> kind == GlyphKind.NUMBER || kind == GlyphKind.LETTER || kind == GlyphKind.EXACT ||
        (kind == GlyphKind.PLAIN && text.nn.length <= 7 && text.nb.length <= 7)
    is Option.Flag, is Option.Shape, is Option.Verdict, is Option.Claps, is Option.Clock, is Option.Picture, is Option.Color, is Option.Art -> true
}

/** Grid of large answer buttons. Long words get one full-width row each on a phone. */
@Composable
fun ChoiceGrid(
    answer: Answer.Choice,
    looks: List<OptionLook>,
    shakeTarget: Int,
    shakeCount: Int,
    onChoose: (Int) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val count = answer.options.size
        val compact = answer.options.all { it.isCompact() }
        val columns = when {
            !compact && maxWidth < 560.dp -> 1
            !compact -> minOf(count, 2)
            count == 4 && maxWidth < 560.dp -> 2
            answer.options.first() is Option.Picture && count == 4 -> 2
            else -> count
        }
        val spacing = 12.dp
        Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
            answer.options.indices.chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
                    row.forEach { index ->
                        OptionButton(
                            option = answer.options[index],
                            look = looks[index],
                            onClick = { onChoose(index) },
                            enabled = enabled && looks[index] == OptionLook.NORMAL,
                            modifier = Modifier
                                .weight(1f)
                                .shake(if (shakeTarget == index) shakeCount else 0, shakeTarget == index),
                        )
                    }
                    repeat(columns - row.size) { Box(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
fun OptionButton(option: Option, look: OptionLook, onClick: () -> Unit, enabled: Boolean, modifier: Modifier = Modifier) {
    val ink = when (look) {
        OptionLook.NORMAL -> K.Text
        OptionLook.CORRECT -> K.GoodTop
        OptionLook.WRONG -> K.RaceTop
        OptionLook.FADED -> K.Faint
    }
    Column(modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(horizontal = 8.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center) {
            OptionContent(option, ink)
        }
        HorizontalDivider(color = ink.copy(alpha = if (look == OptionLook.NORMAL) .34f else .8f),
            thickness = if (look == OptionLook.CORRECT) 3.dp else 1.dp)
    }
}

@Composable
fun OptionContent(option: Option, ink: Color) {
    when (option) {
        is Option.Flag -> AtlasFlag(option.country, Modifier.widthIn(max = 102.dp).fillMaxWidth().height(62.dp))
        is Option.Label -> {
            val text = readingString(option.text, option.kind)
            val size: Dp = when (option.kind) {
                GlyphKind.NUMBER -> if (text.length > 3) 34.dp else 50.dp
                GlyphKind.LETTER, GlyphKind.EXACT -> 56.dp
                GlyphKind.WORD -> 32.dp
                GlyphKind.SENTENCE_WORD, GlyphKind.SENTENCE -> 26.dp
                GlyphKind.PLAIN -> 26.dp
            }
            Text(
                text,
                color = ink,
                fontSize = if (option.kind == GlyphKind.NUMBER || option.kind == GlyphKind.LETTER || option.kind == GlyphKind.EXACT) fixedSp(size) else MaterialTheme.typography.headlineMedium.fontSize,
                fontFamily = option.kind.fontFamily(),
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
        }
        is Option.Picture -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(option.emoji, fontSize = fixedSp(if (option.caption == null) 62.dp else 50.dp))
            option.caption?.let {
                Text(
                    it.inCase(LocalReading.current.letterCase),
                    color = ink,
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = ReadingFont),
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
            }
        }
        is Option.Shape -> ShapeView(option.item, Modifier.size(72.dp))
        is Option.Clock -> ClockFace(option.hour, option.minute, Modifier.size(104.dp), numerals = false)
        is Option.Verdict -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            VerdictIcon(option.truth)
            Text(
                (if (option.truth) S.trueLabel else S.falseLabel).str(),
                color = ink,
                style = MaterialTheme.typography.headlineMedium,
            )
        }
        is Option.Claps -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(option.count.toString(), color = ink, fontSize = fixedSp(38.dp), fontWeight = FontWeight.Black)
            Text("👏".repeat(option.count), fontSize = fixedSp(18.dp))
        }
        is Option.Color -> PaintBlob(option.color, Modifier.size(76.dp))
        is Option.Art -> Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            SpaceCardArt(option.art, Modifier.size(82.dp), emojiSize = 54.dp)
            option.caption?.let {
                Text(it.str(), color = ink, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, maxLines = 1)
            }
        }
    }
}

/** Text of the right answer, for the reveal banner and the blank in an equation. */
@Composable
fun answerText(answer: Answer): String? = when (answer) {
    is Answer.NumberInput -> answer.correct.toString()
    is Answer.Choice -> when (val option = answer.options[answer.correct]) {
        is Option.Flag -> option.country.title.str()
        is Option.Label -> readingString(option.text, option.kind)
        is Option.Picture -> option.caption?.inCase(LocalReading.current.letterCase)
        is Option.Verdict -> (if (option.truth) S.trueLabel else S.falseLabel).str()
        is Option.Claps -> option.count.toString()
        is Option.Shape, is Option.Clock, is Option.Color -> null
        is Option.Art -> option.caption?.str()
    }
    is Answer.Trace -> answer.symbol
    is Answer.Build -> {
        val prefs = LocalReading.current
        if (answer.kind == GlyphKind.LETTER) {
            answer.target.joinToString("").inCase(prefs.letterCase)
        } else {
            answer.target.joinToString(" ") { prefs.render(app.komet.domain.txt(it), answer.kind) }
        }
    }
}

// ── Keypad ─────────────────────────────────────────────────────────────────────────────────────

@Composable
fun AnswerDisplay(value: String, answered: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .widthIn(min = 150.dp)
            .heightIn(min = 72.dp)
            .background(if (answered) K.Good.copy(alpha = 0.2f) else K.Paper, RoundedCornerShape(20.dp))
            .border(3.dp, if (answered) K.Good else K.Race.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(value.ifEmpty { "?" }, color = if (answered) K.GoodDeep else if (value.isEmpty()) K.Race else K.Ink, fontSize = fixedSp(44.dp), fontWeight = FontWeight.Black)
    }
}

@Composable
fun Keypad(
    onDigit: (Int) -> Unit,
    onErase: () -> Unit,
    onSubmit: () -> Unit,
    canSubmit: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    shakeCount: Int = 0,
    compactLandscape: Boolean = false,
) {
    val rows = if (compactLandscape) listOf(listOf(1, 2, 3, -1), listOf(4, 5, 6, 0), listOf(7, 8, 9, -2))
        else listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9), listOf(-1, 0, -2))
    val feedback = LocalFeedback.current
    Column(modifier.shake(shakeCount, true).clip(RoundedCornerShape(24.dp))
        .background(K.SpaceTop.copy(alpha = .75f)).padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { key ->
                    val keyModifier = Modifier
                        .weight(1f)
                        .heightIn(min = 64.dp)
                    when (key) {
                        -1 -> PressSurface(
                            onClick = onErase,
                            modifier = keyModifier,
                            face = K.SurfaceHigh,
                            edge = K.SurfaceLow,
                            enabled = enabled,
                            description = S.erase.str(),
                            contentPadding = PaddingValues(6.dp),
                        ) { Icon(KometIcons.Backspace, contentDescription = null, tint = K.Text, modifier = Modifier.size(30.dp)) }
                        -2 -> PressSurface(
                            onClick = onSubmit,
                            modifier = keyModifier,
                            face = K.Gold,
                            edge = K.GoldDeep,
                            enabled = enabled && canSubmit,
                            tapSound = false,
                            description = S.confirm.str(),
                            contentPadding = PaddingValues(6.dp),
                        ) { Icon(KometIcons.Check, contentDescription = null, tint = K.Ink, modifier = Modifier.size(34.dp)) }
                        else -> Box(keyModifier.clickable(enabled = enabled, role = Role.Button) {
                            feedback.tap()
                            onDigit(key)
                        }, contentAlignment = Alignment.Center) {
                            Text(key.toString(), color = K.Text, fontSize = fixedSp(31.dp), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

// ── Word builder ───────────────────────────────────────────────────────────────────────────────

/** The slots being filled. Drawn on the paper card, under the picture, so the word grows where the child looks. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuildSlots(answer: Answer.Build, placed: List<Int>, revealed: Boolean, modifier: Modifier = Modifier) {
    val letters = answer.kind == GlyphKind.LETTER
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        answer.target.forEachIndexed { position, expected ->
            val filled = when {
                revealed -> expected
                position < placed.size -> answer.tiles[placed[position]]
                else -> null
            }
            val active = !revealed && position == placed.size
            Box(
                modifier = Modifier
                    .widthIn(min = if (letters) 58.dp else 76.dp)
                    .heightIn(min = 68.dp)
                    .background(
                        when {
                            revealed -> K.Reveal.copy(alpha = 0.28f)
                            filled != null -> K.Good.copy(alpha = 0.22f)
                            else -> K.PaperShade
                        },
                        RoundedCornerShape(14.dp),
                    )
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (filled == null) SlotOutline(Modifier.matchParentSize(), active)
                Text(
                    filled?.let { readingString(app.komet.domain.txt(it), answer.kind) } ?: "",
                    color = K.Ink,
                    fontSize = if (letters) fixedSp(42.dp) else MaterialTheme.typography.headlineSmall.fontSize,
                    fontFamily = answer.kind.fontFamily(),
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

/** The tiles to tap. After three misses the next right tile pulses in gold. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuildTiles(
    answer: Answer.Build,
    placed: List<Int>,
    misses: Int,
    shakeTarget: Int,
    shakeCount: Int,
    enabled: Boolean,
    onTile: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val letters = answer.kind == GlyphKind.LETTER
    val nextExpected = answer.target.getOrNull(placed.size)
    val helpTile = if (misses >= 3 && nextExpected != null) {
        answer.tiles.indices.firstOrNull { it !in placed && answer.tiles[it] == nextExpected }
    } else {
        null
    }
    val transition = rememberInfiniteTransition(label = "help")
    val pulse = transition.animateFloat(1f, 1.08f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "helpPulse")
    val motion = LocalMotion.current
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        answer.tiles.forEachIndexed { index, tile ->
            val used = index in placed
            val help = index == helpTile
            PressSurface(
                onClick = { onTile(index) },
                modifier = Modifier
                    .widthIn(min = if (letters) 64.dp else 80.dp)
                    .heightIn(min = 72.dp)
                    .alpha(if (used) 0f else 1f)
                    .scale(if (help && motion) pulse.value else 1f)
                    .shake(if (shakeTarget == index) shakeCount else 0, shakeTarget == index)
                    .then(if (help) Modifier.border(3.dp, K.Gold, RoundedCornerShape(22.dp)) else Modifier),
                face = K.Key,
                edge = K.KeyEdge,
                enabled = enabled && !used,
                tapSound = false,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    readingString(app.komet.domain.txt(tile), answer.kind),
                    color = K.Ink,
                    fontSize = if (letters) fixedSp(38.dp) else MaterialTheme.typography.headlineSmall.fontSize,
                    fontFamily = answer.kind.fontFamily(),
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}
