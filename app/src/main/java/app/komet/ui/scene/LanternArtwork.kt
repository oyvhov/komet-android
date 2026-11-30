package app.komet.ui.scene

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import app.komet.domain.LanternBookmark
import app.komet.domain.LanternPage
import app.komet.domain.LanternStage
import app.komet.domain.Subject
import app.komet.ui.theme.LocalMotion

private val honey = Color(0xFFFFCA73)
private val wood = Color(0xFF603E46)

@Composable
internal fun LanternArtwork(bookmark: LanternBookmark, paint: String?, modifier: Modifier = Modifier) {
    val found = bookmark.stage == LanternStage.FOUND
    val finished = bookmark.stage == LanternStage.FINISHED
    val boatX = when {
        finished -> 107f
        bookmark.page == LanternPage.BOAT && !found -> 118f
        bookmark.page == LanternPage.BRANCH && found -> 151f
        else -> 271f
    }
    val boat = animateFloatAsState(boatX, if (LocalMotion.current) tween(700) else snap(), label = "boat")
    val time = rememberSceneTime()
    BoxWithConstraints(modifier.clip(RoundedCornerShape(20.dp))) {
        Canvas(Modifier.fillMaxSize()) {
            scale(size.width / 360f, size.height / 180f, pivot = Offset.Zero) {
                brook()
                bridge()
                val hidden = bookmark.page == LanternPage.LEAF && !found
                val x = boat.value
                val y = 133f + (271f - x) * .067f
                if (finished) {
                    drawLine(wood, Offset(56f, 72f), Offset(56f, 82f), 2f)
                    lantern(56f, 85f)
                }
                if (!finished && !hidden) reflection(x, y + 5f)
                if (finished) reflection(55f, 135f)
                translate(x, y) {
                    val hull = Path().apply {
                        moveTo(-25f, -2f); quadraticTo(0f, 4f, 24f, -5f)
                        quadraticTo(15f, 9f, -13f, 7f); close()
                    }
                    drawPath(hull, Color(0xFFC57953))
                    drawPath(hull, wood, style = Stroke(1.6f))
                    drawLine(Color(0xFFFFCC8C), Offset(-24f,-2f), Offset(0f,0f), 1.6f)
                    val rope = Path().apply {
                        moveTo(-23f, -2f); quadraticTo(-29f, 7f, -37f, 2f); quadraticTo(-40f, 0f, -43f, 3f)
                    }
                    drawPath(rope, Color(0xFFE1CA9B), style = Stroke(1.5f))
                    if (!finished && !hidden) lantern(3f, -11f)
                    if (bookmark.page == LanternPage.LEAF) {
                        translate(if (hidden) 4f else 24f, if (hidden) -9f else -34f) {
                            val leaf = Path().apply {
                                moveTo(-14f, 5f); quadraticTo(-17f,-12f,3f,-11f)
                                quadraticTo(12f,-11f,17f,-15f); quadraticTo(13f,7f,-14f,5f)
                            }
                            drawPath(leaf, Color(0xFF79AD88))
                            drawLine(Color(0xFF365F60), Offset(-16f,8f), Offset(12f,-9f), 1.5f)
                        }
                    }
                }
                if (bookmark.page == LanternPage.BRANCH && !finished) {
                    val to = if (found) Offset(x - 40f, y + 4f) else Offset(178f, 128f)
                    val branch = Path().apply {
                        moveTo(77f, 161f); quadraticTo(118f, 151f, to.x, to.y)
                        relativeQuadraticTo(7f, -6f, 2f, -9f)
                    }
                    drawPath(branch, Color(0xFFBD956D), style = Stroke(width = 2.8f, cap = StrokeCap.Round))
                }
                reeds(327f,155f, 1f)
                reeds(352f,164f, 1.3f)
                val bank = Path().apply {
                    moveTo(0f,150f); cubicTo(37f,144f,59f,158f,90f,159f)
                    cubicTo(129f,163f,136f,171f,160f,180f); lineTo(0f,182f); close()
                }
                drawPath(bank, Color(0xFF254A48))
            }
        }
        val figure = minOf(maxWidth * .13f, maxHeight * .29f)
        AdventureResident(Subject.READING, Modifier.offset(maxWidth * .06f, maxHeight * .85f - figure).size(figure))
        Bolt(time, Modifier.offset(maxWidth * .185f, maxHeight * .89f - figure).size(figure),
            mood = { if (found || finished) BoltMood.HAPPY else BoltMood.IDLE }, paint = paint)
    }
}

private fun DrawScope.brook() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF17284A), Color(0xFF636394), Color(0xFFF0AC92)), 0f, 104f),
        size = Size(360f,107f))
    repeat(34) { i ->
        val at = Offset((i * 47 + 11) % 357f, 5f + (i * 19 % 53))
        drawCircle(Color(0xFFFFE7BB).copy(alpha = .45f + (i % 4) * .13f), .5f + i % 3 * .25f, at)
    }
    val moon = Offset(234f, 32f)
    drawCircle(Brush.radialGradient(listOf(honey.copy(alpha = .33f), Color.Transparent), moon, 29f), 29f, moon)
    drawCircle(Color(0xFFFFE0A2), 10f, moon)
    val far = Path().apply {
        moveTo(-2f,90f); cubicTo(39f,80f,53f,54f,82f,66f); cubicTo(120f,89f,137f,46f,173f,69f)
        cubicTo(203f,89f,221f,57f,247f,76f); cubicTo(285f,100f,318f,52f,362f,73f)
        lineTo(362f,104f); lineTo(-2f,104f); close()
    }
    drawPath(far, Color(0xFF615D82))
    val near = Path().apply {
        moveTo(0f,96f); cubicTo(46f,66f,76f,97f,106f,87f); cubicTo(146f,68f,178f,98f,216f,91f)
        cubicTo(265f,85f,294f,101f,331f,77f); lineTo(360f,70f); lineTo(360f,109f); lineTo(0f,109f); close()
    }
    drawPath(near, Color(0xFF344B65))
    drawRect(Brush.verticalGradient(listOf(Color(0xFF739094), Color(0xFF467D85), Color(0xFF224856)), 101f,180f),
        Offset(0f,101f), Size(360f,80f))
    repeat(47) { i ->
        val x = (i * 67 + 4) % 360f
        val y = 104f + (i * 11 % 74)
        drawLine(Color(0xFFBED9CC).copy(alpha = .11f + (i % 3) * .08f), Offset(x,y), Offset(x + 3f + i % 10,y), .9f)
    }
    reeds(302f,112f,.62f)
    reeds(329f,114f,.75f)
}

private fun DrawScope.bridge() {
    val arch = Path().apply {
        moveTo(-3f,98f); quadraticTo(48f,78f,113f,105f); lineTo(113f,125f); lineTo(96f,125f)
        cubicTo(89f,95f,27f,90f,18f,122f); lineTo(-3f,122f); close()
    }
    drawPath(arch, Color(0xFF645460))
    drawPath(arch, Color(0xFF3C4058), style = Stroke(1.8f))
    val rail = Path().apply { moveTo(-2f,82f); quadraticTo(48f,64f,113f,90f) }
    drawPath(rail, wood, style = Stroke(3.5f))
    for ((x,y) in listOf(10f to 78f,34f to 73f,57f to 73f,82f to 78f,105f to 85f)) {
        drawLine(wood,Offset(x,y),Offset(x,y+17f),3f)
        drawLine(Color(0xFFB38D83),Offset(x-1f,y),Offset(x-1f,y+15f),.8f)
    }
    val rim = Path().apply { moveTo(0f,97f); quadraticTo(49f,80f,113f,104f) }
    drawPath(rim, Color(0xFFD3A398), style = Stroke(2f))
}

private fun DrawScope.reeds(x: Float, y: Float, scale: Float) {
    repeat(9) { i ->
        val foot = Offset(x + (i-4)*2.7f*scale, y + (i%3)*scale)
        val tip = Offset(foot.x + (i-4)*2.4f*scale, foot.y - (13+i*17%27)*scale)
        val stroke = Path().apply {
            moveTo(foot.x,foot.y); quadraticTo(foot.x + 1f,foot.y - 13f*scale,tip.x,tip.y)
        }
        drawPath(stroke, if (i%2==0) Color(0xFF38685C) else Color(0xFF476F63), style = Stroke(1.7f*scale))
        if (i%3!=1) drawLine(Color(0xFF80694D), tip, tip - Offset(.7f*scale,4.2f*scale), 2.4f*scale, StrokeCap.Round)
    }
}

private fun DrawScope.lantern(x: Float, y: Float) {
    translate(x,y) {
        val at = Offset.Zero
        drawCircle(Brush.radialGradient(listOf(honey.copy(alpha = .88f), honey.copy(alpha = .21f), Color.Transparent), at, 24f),24f,at)
        drawRoundRect(Color(0xFFFFD271),Offset(-4.4f,-5.4f),Size(8.8f,11.2f),CornerRadius(2f))
        drawRoundRect(Color(0xFFFFF3C3),Offset(-2f,-3f),Size(4f,7f),CornerRadius(1f))
        drawLine(wood,Offset(-5.3f,-6f),Offset(5.3f,-6f),2.3f,StrokeCap.Round)
        drawLine(wood,Offset(-4f,5.8f),Offset(4f,5.8f),2f,StrokeCap.Round)
        drawArc(wood,180f,180f,false,Offset(-3f,-11f),Size(6f,8f),style=Stroke(1f))
    }
}

private fun DrawScope.reflection(x: Float, y: Float) {
    repeat(7) { i ->
        val half = 9f - i * .8f
        val at = Offset(x + (i % 3 - 1) * 2f, y + 3f * i)
        drawLine(honey.copy(alpha = .67f - .076f*i),at-Offset(half,0f),at+Offset(half,0f),1.5f,StrokeCap.Round)
    }
}
