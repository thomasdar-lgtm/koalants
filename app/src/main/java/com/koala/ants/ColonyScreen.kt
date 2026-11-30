package com.koala.ants

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ColonyScreen(app: AppState, db: Db, id: String) {
    val c = db.colonies.find { it.id == id } ?: run { app.screen = Screen.Home; return }
    val entries = db.entries.filter { it.colonyId == id }.sortedByDescending { it.date }
    val counts = app.store.latest(id)
    val now = System.currentTimeMillis()
    var menu by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        TopBar(c.name, "${c.speciesLabel}  ·  ${age(c.start, now)}", onBack = { app.back() }) {
            IconBtn(G.More) { menu = true }
        }
        val cover = app.store.coverOf(c)
        val photos = app.store.photosOf(id)
        LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (cover != null) item {
                PhotoImage(app, cover, 1200, Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(20.dp)).clickable { app.openPhoto(cover, id) })
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CountTile("Œufs", counts.eggs, Modifier.weight(1f))
                    CountTile("Larves", counts.larvae, Modifier.weight(1f))
                    CountTile("Nymphes", counts.pupae, Modifier.weight(1f))
                    CountTile("Ouvrières", counts.workers, Modifier.weight(1f), hi = true)
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActionTile(G.Note, "Observer", Yellow, Modifier.weight(1f)) { app.editEntry = EntryEdit(id, Kind.Obs, null) }
                    ActionTile(G.Seed, "Nourrir", Orange, Modifier.weight(1f)) { app.editEntry = EntryEdit(id, Kind.Food, null) }
                    ActionTile(G.Drop, "Eau", Ice, Modifier.weight(1f)) { app.editEntry = EntryEdit(id, Kind.Water, null) }
                }
            }
            item { CareCard(app, c, now) }
            if (c.notes.isNotBlank()) item {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Card).padding(14.dp)) {
                    Text("Notes", color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(c.notes, color = Soft, fontSize = 15.sp)
                }
            }
            Species.of(c.species)?.let { s ->
                item {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).border(1.dp, Line, RoundedCornerShape(18.dp))
                            .clickable { app.screen = Screen.Sheet(s.key) }.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Glyph(G.Book, Yellow, 22.dp)
                        Spacer(Modifier.width(12.dp))
                        Text("Fiche ", color = Soft, fontWeight = FontWeight.Bold)
                        Text(s.name, color = Soft, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic, modifier = Modifier.weight(1f))
                        Glyph(G.Right, Muted, 18.dp)
                    }
                }
            }
            if (photos.isNotEmpty()) item {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).border(1.dp, Line, RoundedCornerShape(18.dp))
                        .clickable { app.screen = Screen.Gallery(id) }.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Glyph(G.Photo, Yellow, 22.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Photos", color = Soft, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("${photos.size}", color = Muted, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Glyph(G.Right, Muted, 18.dp)
                }
            }
            item {
                Text("Journal", color = Color.White, fontWeight = FontWeight.Black, fontSize = 19.sp, modifier = Modifier.padding(top = 8.dp))
            }
            if (entries.isEmpty()) item {
                Text("Rien pour l'instant. Note ta première observation avec « Observer ».", color = Muted, fontSize = 14.sp)
            }
            entries.groupBy { fmtMonth(it.date) }.forEach { (month, list) ->
                item(key = "m-$month") {
                    Text(month, color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 4.dp))
                }
                items(list, key = { it.id }) { e -> EntryRow(app, e) }
            }
        }
    }

    if (menu) ActionSheet(c.name, listOf(
        SheetItem(G.Edit, "Modifier la colonie") { app.editColony = c },
        SheetItem(G.Trash, "Supprimer la colonie", danger = true) { confirmDelete = true },
    )) { menu = false }

    if (confirmDelete) KDialog("Supprimer « ${c.name} » ?", { confirmDelete = false }, buttons = {
        Pill("Annuler") { confirmDelete = false }
        Pill("Supprimer", primary = true, danger = true) {
            confirmDelete = false; app.screen = Screen.Home; app.store.deleteColony(id)
        }
    }) {
        Text("Le journal et les ${plural(entries.size, "entrée")} de cette colonie seront supprimés, photos comprises.", color = Soft)
    }
}

@Composable
private fun CountTile(label: String, v: Int?, modifier: Modifier, hi: Boolean = false) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(if (hi) CardHi else Card).padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AnimatedCount(v, if (hi) Yellow else Color.White, 22.sp)
        Text(label, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun ActionTile(g: G, label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(color.copy(alpha = 0.12f)).border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .pressable(onClick).padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Glyph(g, color, 24.dp)
        Spacer(Modifier.height(4.dp))
        Text(label, color = color, fontWeight = FontWeight.Black, fontSize = 14.sp)
    }
}

@Composable
private fun CareCard(app: AppState, c: Colony, now: Long) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Card).clickable { app.editColony = c }.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Soins", color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            StageTag(c.stage)
        }
        CareLine(G.Seed, "Nourrissage", c.feedEvery, c.lastFed, if (Care.inHibernation(c, now)) null else Care.feedDue(c, now), now,
            offText = if (c.stage == Stage.Fondation) "Pas de rappel (fondation)" else "Pas de rappel")
        CareLine(G.Drop, "Eau / humidité", c.waterEvery, c.lastWater, Care.waterDue(c, now), now, offText = "Pas de rappel")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Glyph(G.Snow, Ice, 20.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Hivernage", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                val s = c.hibStart; val e = c.hibEnd
                Text(
                    when {
                        s == null -> "Pas prévu"
                        Care.inHibernation(c, now) -> "En cours" + (e?.let { " jusqu'au ${fmtDate(it)}" } ?: "")
                        e != null && dayStart(e) < dayStart(now) -> "Terminé le ${fmtDate(e)}"
                        else -> "Du ${fmtDate(s)}" + (e?.let { " au ${fmtDate(it)}" } ?: "")
                    },
                    color = Muted, fontSize = 13.sp,
                )
            }
        }
    }
}

@Composable
private fun CareLine(g: G, title: String, every: Int, last: Long?, due: Int?, now: Long, offText: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Glyph(g, (if (due != null) dueColor(due).let { if (it == Muted) Soft else it } else Muted).copy(alpha = pulseAlpha(due != null && due <= 0)), 20.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title + if (every > 0) " · tous les $every j" else "", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(
                if (every <= 0) offText
                else (last?.let { "Dernier : ${ago(it, now)}" } ?: "Jamais noté") + (due?.let { "  ·  Prochain : " + nextText(it) } ?: ""),
                color = Muted, fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun EntryRow(app: AppState, e: Entry) {
    val (g, col, title) = when (e.kind) {
        Kind.Obs -> Triple(G.Note, Yellow, "Observation")
        Kind.Food -> Triple(G.Seed, Orange, "Nourrissage")
        Kind.Water -> Triple(G.Drop, Ice, "Eau / humidité")
    }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card)
            .pressable { app.editEntry = EntryEdit(e.colonyId, e.kind, e) }.padding(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(col.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) { Glyph(g, col, 20.dp) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                Text(fmtDay(e.date), color = Muted, fontSize = 13.sp)
            }
            val parts = listOfNotNull(
                e.eggs?.let { plural(it, "œuf") }, e.larvae?.let { plural(it, "larve") },
                e.pupae?.let { plural(it, "nymphe") }, e.workers?.let { plural(it, "ouvrière") },
            )
            if (parts.isNotEmpty()) Text(parts.joinToString("  ·  "), color = Soft, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            if (e.text.isNotBlank()) Text(e.text, color = Soft, fontSize = 14.sp)
        }
        e.photo?.let { p ->
            Spacer(Modifier.width(10.dp))
            PhotoThumb(app, p, 64) { app.openPhoto(p, e.colonyId) }
        }
    }
}

/** Photo de l'appli chargée en arrière-plan, recadrée pour remplir la zone. */
@Composable
fun PhotoImage(app: AppState, name: String, maxSide: Int, modifier: Modifier) {
    val bmp by produceState<Bitmap?>(null, name) { value = withContext(Dispatchers.IO) { Photos.load(app.store, name, maxSide) } }
    Box(modifier.background(CardHi), contentAlignment = Alignment.Center) {
        bmp?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
    }
}

@Composable
fun PhotoThumb(app: AppState, name: String, size: Int, onClick: () -> Unit) {
    val bmp by produceState<Bitmap?>(null, name) { value = withContext(Dispatchers.IO) { Photos.load(app.store, name, size * 3) } }
    Box(Modifier.size(size.dp).clip(RoundedCornerShape(12.dp)).background(CardHi).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        bmp?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) } ?: Glyph(G.Photo, Muted, 22.dp)
    }
}

@Composable
fun GalleryScreen(app: AppState, db: Db, id: String) {
    val c = db.colonies.find { it.id == id } ?: run { app.screen = Screen.Home; return }
    val photos = db.entries.filter { it.colonyId == id && it.photo != null }.sortedByDescending { it.date }
    val cover = app.store.coverOf(c)
    Column(Modifier.fillMaxSize()) {
        TopBar("Photos", c.name, onBack = { app.back() })
        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
            columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(3),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(photos.size, key = { photos[it].id }) { i ->
                val e = photos[i]
                val p = e.photo!!
                Box(Modifier.aspectRatio(1f).clip(RoundedCornerShape(12.dp)).clickable { app.openPhoto(p, id) }) {
                    PhotoImage(app, p, 400, Modifier.fillMaxSize())
                    Text(
                        fmtShort(e.date), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth()
                            .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))))
                            .padding(start = 8.dp, top = 14.dp, bottom = 5.dp),
                    )
                    if (p == cover) Box(Modifier.align(Alignment.TopEnd).padding(6.dp).size(24.dp).clip(CircleShape).background(Yellow), contentAlignment = Alignment.Center) {
                        Glyph(G.StarFill, Navy, 14.dp)
                    }
                }
            }
        }
    }
}
