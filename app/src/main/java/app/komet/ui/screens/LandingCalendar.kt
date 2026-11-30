package app.komet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontFamily
import app.komet.domain.SolarDestination
import app.komet.ui.scene.SolarGlobe
import app.komet.ui.theme.LocalMotion
import kotlinx.coroutines.delay
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.komet.domain.LandingTrip
import app.komet.domain.Txt
import app.komet.domain.Visual
import app.komet.ui.Phase
import app.komet.ui.RoundState
import app.komet.ui.components.KometIcons
import app.komet.ui.components.str
import app.komet.ui.theme.K

/** The departure and the next four dates form one continuous, tappable calendar. */
@Composable
internal fun LandingCalendar(
    trip: LandingTrip, round: RoundState, choose: (Int) -> Unit,
    feedback: @Composable ColumnScope.() -> Unit,
) = key(round.index) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val horizontal = maxWidth >= 450.dp && (LocalDensity.current.fontScale < 1.6f || maxWidth >= 760.dp)
        val finished = round.phase != Phase.ANSWERING
        val motion = LocalMotion.current
        var flightDay by remember(trip) { mutableIntStateOf(0) }
        LaunchedEffect(finished, motion) {
            if (finished && motion) for (step in 1..trip.days) {
                delay(200)
                flightDay = step
            } else flightDay = if (finished) trip.days else 0
        }
        val heading = trip.month(0).replaceFirstChar(Char::uppercaseChar)
        val monthTitle = if (trip.departure.month == trip.dateAfter(4).month) heading
            else "$heading — " + trip.month(4)
        Column(Modifier.widthIn(max = 950.dp).fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = if (horizontal) 28.dp else 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)) {
            val years = if (trip.departure.year == trip.dateAfter(4).year) trip.departure.year.toString()
                else "${trip.departure.year} – ${trip.dateAfter(4).year}"
            val days = trip.days
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("$years  /  " + Txt("Landingsdatoen").str(), color = K.GoldTop,
                        style = MaterialTheme.typography.labelLarge)
                    Text(monthTitle, Modifier.semantics { heading() }, color = K.Paper,
                        style = if (horizontal) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineLarge,
                        fontFamily = FontFamily.Serif)
                }
                if (horizontal) SolarGlobe(SolarDestination.SATURN, Modifier.size(108.dp))
            }
            Text(Txt("Bolt lettar ${trip.label(0)} og flyg i $days dagar. Vel landingsdatoen.",
                "Bolt letter ${trip.label(0)} og flyr i $days dager. Vel landingsdatoen.").str(),
                color = K.Text, style = MaterialTheme.typography.titleMedium)
            HorizontalDivider(color = K.GoldTop.copy(alpha = .55f))
            val date: @Composable (Int, Modifier) -> Unit = { offset, modifier ->
                val here = offset == flightDay
                val missed = offset - 1 in round.disabled
                val label = trip.label(offset)
                val day = trip.dateAfter(offset)
                val ink = when {
                    here -> K.GoldTop
                    missed -> K.Faint
                    else -> K.Text
                }
                val action = if (offset == 0) Modifier else Modifier.clickable(
                    enabled = !finished && !missed, role = Role.Button) { choose(offset - 1) }
                val accessible = when {
                    offset == 0 -> Txt("Avreise $label").str()
                    finished && offset == days -> Txt("Landing $label").str()
                    else -> label
                }
                val cell = modifier.then(action).semantics(mergeDescendants = true) { contentDescription = accessible }
                val number: @Composable () -> Unit = {
                    Box(Modifier.sizeIn(minWidth = 64.dp, minHeight = 64.dp)
                        .background(if (here) K.GoldTop else Color.Transparent, CircleShape),
                        contentAlignment = Alignment.Center) {
                        Text(day.dayOfMonth.toString(), color = if (here) K.Ink else ink,
                            style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (horizontal) {
                    Column(cell.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(trip.weekday(offset).str(), color = ink, style = MaterialTheme.typography.labelLarge)
                        number()
                        Text(trip.month(offset), color = K.Muted, style = MaterialTheme.typography.bodySmall)
                        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                            if (here) Icon(KometIcons.Rocket, null, tint = K.GoldTop)
                        }
                    }
                } else {
                    Row(cell.heightIn(min = 64.dp), horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        number()
                        Column(Modifier.weight(1f)) {
                            Text(trip.weekday(offset).str(), color = ink, style = MaterialTheme.typography.titleMedium)
                            Text(trip.month(offset), color = K.Muted, style = MaterialTheme.typography.bodySmall)
                        }
                        if (here) Icon(KometIcons.Rocket, null, tint = K.GoldTop, modifier = Modifier.size(24.dp))
                    }
                }
            }
            if (horizontal) {
                Row(Modifier.fillMaxWidth()) { for (offset in 0..4) date(offset, Modifier.weight(1f)) }
            } else {
                Column { for (offset in 0..4) {
                    date(offset, Modifier.fillMaxWidth())
                    HorizontalDivider(color = K.Text.copy(alpha = .16f))
                } }
            }
            if (round.hintShown && !finished) (round.question.hint as? Visual.Story)?.let {
                Text(it.text.str(), color = K.GoldTop, style = MaterialTheme.typography.bodyLarge)
            }
            if (round.misses > 0 && !finished) {
                Text(Txt("Prøv igjen. Tel frå dagen etter avreise.", "Prøv igjen. Tell fra dagen etter avreise.").str(),
                    color = K.Paper, style = MaterialTheme.typography.bodyLarge)
            }
            feedback()
        }
    }
}
