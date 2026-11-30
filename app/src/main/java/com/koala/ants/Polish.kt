package com.koala.ants

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.material3.ripple
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Zone cliquable qui s'enfonce légèrement quand on appuie dessus. */
@Composable
fun Modifier.pressable(onClick: () -> Unit): Modifier {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed) 0.97f else 1f, tween(120), label = "press")
    return this.graphicsLayer { scaleX = s; scaleY = s }
        .clickable(interactionSource = src, indication = ripple(), onClick = onClick)
}

/** Pulsation douce (opacité) pour attirer l'œil sur ce qui est à faire. */
@Composable
fun pulseAlpha(active: Boolean): Float {
    if (!active) return 1f
    val t = rememberInfiniteTransition(label = "pulse")
    val a by t.animateFloat(1f, 0.45f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "a")
    return a
}

/** Nombre qui défile jusqu'à sa valeur. */
@Composable
fun AnimatedCount(v: Int?, color: Color, size: TextUnit) {
    if (v == null) { Text("—", color = color, fontWeight = FontWeight.Black, fontSize = size); return }
    val n by animateIntAsState(v, tween(700, easing = FastOutSlowInEasing), label = "count")
    Text("$n", color = color, fontWeight = FontWeight.Black, fontSize = size)
}

fun levelColor(level: String) = when (level) {
    "Débutant" -> Green
    "Facile" -> Yellow
    else -> Orange
}

@Composable
fun LevelBadge(level: String) {
    val c = levelColor(level)
    Text(
        level, color = c, fontSize = 12.sp, fontWeight = FontWeight.Black,
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(c.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

/** Bandeau du jour en haut de l'accueil : ce qu'il reste à faire, ou que tout est à jour. */
@Composable
fun TodayBanner(app: AppState, db: Db, now: Long) {
    val due = db.colonies.flatMap { c ->
        listOfNotNull(
            Care.feedDue(c, now)?.takeIf { it <= 0 }?.let { c to "nourrir" },
            Care.waterDue(c, now)?.takeIf { it <= 0 }?.let { c to "eau" },
        )
    }
    val ok = due.isEmpty()
    val accent = if (ok) Green else Yellow
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.18f), Card)))
            .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
            .then(if (ok) Modifier else Modifier.pressable { app.screen = Screen.Colony(due.first().first.id) })
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(accent.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
        ) { Glyph(if (ok) G.Check else G.Bell, accent.copy(alpha = pulseAlpha(!ok)), 24.dp) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(if (ok) "Tout est à jour" else "Aujourd'hui", fontWeight = FontWeight.Black, fontSize = 17.sp)
            Text(
                if (ok) "Aucun soin à faire, tes fourmis sont tranquilles."
                else due.groupBy({ it.first.name }, { it.second }).entries.joinToString("  ·  ") { (n, w) -> "$n : ${w.joinToString(" + ")}" },
                color = Soft, fontSize = 14.sp,
            )
        }
    }
}
