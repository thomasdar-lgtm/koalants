package com.koala.ants

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(app: AppState, db: Db, menu: MenuActions) {
    var sheet by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 10.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Logo()
            Spacer(Modifier.weight(1f))
            IconBtn(G.More) { sheet = true }
        }
        Box(Modifier.weight(1f)) {
            when (app.tab) {
                Tab.Colonies -> ColoniesTab(app, db)
                Tab.Fiches -> FichesTab(app)
            }
        }
        BottomBar(app)
    }
    if (sheet) ActionSheet(
        "Koalants ${BuildConfig.VERSION_NAME}",
        listOf(
            SheetItem(G.Bell, "Rappels de soins", onClick = menu.notifs),
            SheetItem(G.Backup, "Sauvegarder mes colonies", onClick = menu.backup),
            SheetItem(G.Restore, "Restaurer une sauvegarde", onClick = menu.restore),
            SheetItem(G.Update, "Vérifier les mises à jour", onClick = menu.checkUpdate),
        ),
    ) { sheet = false }
}

@Composable
private fun BottomBar(app: AppState) {
    Row(
        Modifier.fillMaxWidth().background(Navy).padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        listOf(Triple(Tab.Colonies, G.Ant, "Colonies"), Triple(Tab.Fiches, G.Book, "Fiches")).forEach { (t, g, label) ->
            val sel = app.tab == t
            Row(
                Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(24.dp)).background(if (sel) CardHi else Color.Transparent)
                    .clickable { app.tab = t },
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
            ) {
                Glyph(g, if (sel) Yellow else Muted, 22.dp)
                Spacer(Modifier.width(8.dp))
                Text(label, color = if (sel) Color.White else Muted, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun ColoniesTab(app: AppState, db: Db) {
    if (db.colonies.isEmpty()) {
        Empty("Aucune colonie", "Ajoute ta première reine pour suivre sa fondation, ses soins et l'évolution du couvain.") {
            Pill("Nouvelle colonie", primary = true, glyph = G.Plus) { app.newColony = true }
        }
        return
    }
    val now = System.currentTimeMillis()
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { TodayBanner(app, db, now) }
        items(db.colonies.sortedBy { it.created }, key = { it.id }) { c -> ColonyCard(app, c, now) }
        item {
            Box(Modifier.fillMaxWidth().padding(top = 6.dp), contentAlignment = Alignment.Center) {
                Pill("Nouvelle colonie", glyph = G.Plus) { app.newColony = true }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColonyCard(app: AppState, c: Colony, now: Long) {
    val counts = app.store.latest(c.id)
    val cover = app.store.coverOf(c)
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Card).border(1.dp, Line, RoundedCornerShape(20.dp))
            .pressable { app.screen = Screen.Colony(c.id) }
    ) {
        if (cover != null) Box(Modifier.fillMaxWidth().height(132.dp)) {
            PhotoImage(app, cover, 900, Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Card.copy(alpha = 0.9f)), startY = 120f)))
        }
        Column(Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(CircleShape).background(CardHi), contentAlignment = Alignment.Center) { Glyph(G.Ant, Yellow, 28.dp) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(c.name, fontWeight = FontWeight.Black, fontSize = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(c.speciesLabel, color = Muted, fontSize = 14.sp, fontStyle = FontStyle.Italic, maxLines = 1)
            }
            StageTag(c.stage)
        }
        Spacer(Modifier.height(12.dp))
        Row {
            Text(age(c.start, now), color = Soft, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            counts.workers?.let { Text("  ·  ${plural(it, "ouvrière")}", color = Soft, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
        }
        val chips = careChips(c, now)
        if (chips.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                chips.forEach { CareChip(it) }
            }
        }
        }
    }
}

fun plural(n: Int, word: String) = "$n $word${if (n > 1) "s" else ""}"

@Composable
fun StageTag(s: Stage) {
    val col = if (s == Stage.Fondation) Orange else Green
    Text(
        s.label, color = col, fontSize = 12.sp, fontWeight = FontWeight.Black,
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(col.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

class CareInfo(val g: G, val text: String, val color: Color, val urgent: Boolean = false)

/** Pastilles d'état des soins : nourrissage, eau, hivernage. */
fun careChips(c: Colony, now: Long): List<CareInfo> {
    val out = mutableListOf<CareInfo>()
    if (Care.inHibernation(c, now)) {
        out += CareInfo(G.Snow, c.hibEnd?.let { "Hivernage jusqu'au ${fmtDate(it)}" } ?: "En hivernage", Ice)
    } else c.hibStart?.let { s ->
        val d = daysBetween(now, s)
        if (d in 1..30) out += CareInfo(G.Snow, "Hivernage dans $d j", Ice)
    }
    Care.feedDue(c, now)?.let { out += CareInfo(G.Seed, dueText("Nourrir", it), dueColor(it), it <= 0) }
    Care.waterDue(c, now)?.let { out += CareInfo(G.Drop, dueText("Eau", it), dueColor(it), it <= 0) }
    return out
}

fun dueText(what: String, d: Int) = when {
    d < 0 -> "$what : retard de ${-d} j"
    d == 0 -> "$what aujourd'hui"
    d == 1 -> "$what demain"
    else -> "$what dans $d j"
}

fun nextText(d: Int) = when {
    d < 0 -> "en retard de ${-d} j"
    d == 0 -> "aujourd'hui"
    d == 1 -> "demain"
    else -> "dans $d j"
}

fun dueColor(d: Int) = when {
    d < 0 -> Red
    d == 0 -> Yellow
    else -> Muted
}

@Composable
fun CareChip(i: CareInfo) {
    Row(
        Modifier.clip(RoundedCornerShape(14.dp)).background(i.color.copy(alpha = 0.13f)).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Glyph(i.g, i.color.copy(alpha = pulseAlpha(i.urgent)), 16.dp)
        Spacer(Modifier.width(6.dp))
        Text(i.text, color = if (i.color == Muted) Soft else i.color, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
