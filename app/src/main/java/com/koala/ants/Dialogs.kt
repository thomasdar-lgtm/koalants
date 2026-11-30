package com.koala.ants

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import java.util.TimeZone

/** Le sélecteur de date travaille en minuit UTC : on convertit vers midi heure locale (et retour). */
fun utcToLocal(utc: Long): Long {
    val u = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utc }
    return Calendar.getInstance().apply { clear(); set(u.get(Calendar.YEAR), u.get(Calendar.MONTH), u.get(Calendar.DAY_OF_MONTH), 12, 0) }.timeInMillis
}

fun localToUtc(local: Long): Long {
    val l = Calendar.getInstance().apply { timeInMillis = local }
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { clear(); set(l.get(Calendar.YEAR), l.get(Calendar.MONTH), l.get(Calendar.DAY_OF_MONTH)) }.timeInMillis
}

/** Garde l'heure d'origine si on ne change pas de jour (pour l'ordre du journal). */
fun keepTime(picked: Long, original: Long): Long = if (dayStart(picked) == dayStart(original)) original else picked

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateField(label: String, value: Long, modifier: Modifier = Modifier.fillMaxWidth(), onChange: (Long) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Row(
        modifier.clip(RoundedCornerShape(14.dp)).border(1.dp, Line, RoundedCornerShape(14.dp)).clickable { open = true }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Glyph(G.Calendar, Yellow, 20.dp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(fmtDate(value), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
    if (open) {
        val st = rememberDatePickerState(initialSelectedDateMillis = localToUtc(value))
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = { TextButton({ st.selectedDateMillis?.let { onChange(utcToLocal(it)) }; open = false }) { Text("OK", color = Yellow, fontWeight = FontWeight.Bold) } },
            dismissButton = { TextButton({ open = false }) { Text("Annuler", color = Soft) } },
            colors = DatePickerDefaults.colors(containerColor = Card),
        ) {
            DatePicker(
                st, showModeToggle = false,
                colors = DatePickerDefaults.colors(
                    containerColor = Card, selectedDayContainerColor = Yellow, selectedDayContentColor = Navy,
                    todayDateBorderColor = Yellow, todayContentColor = Yellow,
                ),
            )
        }
    }
}

/** Compteur avec − / + et saisie directe. Vide = non compté. */
@Composable
fun Counter(label: String, value: Int?, onChange: (Int?) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Soft, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
        IconBtn(G.Minus, Soft, 40, bg = CardHi) { onChange(((value ?: 0) - 1).coerceAtLeast(0)) }
        OutlinedTextField(
            value = value?.toString() ?: "",
            onValueChange = { t -> val d = t.filter { it.isDigit() }.take(6); onChange(d.toIntOrNull()) },
            modifier = Modifier.width(84.dp).padding(horizontal = 6.dp),
            singleLine = true,
            placeholder = { Text("—", color = Muted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
            textStyle = androidx.compose.ui.text.TextStyle(fontFamily = Raleway, fontWeight = FontWeight.Black, fontSize = 17.sp, color = Color.White, textAlign = TextAlign.Center, fontFeatureSettings = "lnum"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Yellow, unfocusedBorderColor = Line, cursorColor = Yellow),
        )
        IconBtn(G.Plus, Navy, 40, bg = Yellow) { onChange((value ?: 0) + 1) }
    }
}

/** Intervalle de rappel en jours (0 = désactivé). */
@Composable
fun Interval(g: G, label: String, value: Int, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Glyph(g, Yellow, 20.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = Soft, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(if (value <= 0) "Pas de rappel" else "Tous les $value j", color = if (value <= 0) Muted else Yellow, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        IconBtn(G.Minus, Soft, 40, bg = CardHi, enabled = value > 0) { onChange((value - 1).coerceAtLeast(0)) }
        Spacer(Modifier.width(8.dp))
        IconBtn(G.Plus, Navy, 40, bg = Yellow) { onChange((value + 1).coerceAtMost(60)) }
    }
}

@Composable
private fun SectionLabel(t: String) {
    Text(t, color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 14.dp, bottom = 8.dp))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColonyDialog(app: AppState) {
    val orig = app.editColony
    val now = System.currentTimeMillis()
    var name by remember { mutableStateOf(orig?.name ?: "") }
    var species by remember { mutableStateOf(orig?.species ?: "messor") }
    var speciesName by remember { mutableStateOf(orig?.speciesName ?: "") }
    var start by remember { mutableStateOf(orig?.start ?: now) }
    var stage by remember { mutableStateOf(orig?.stage ?: Stage.Fondation) }
    var feed by remember { mutableStateOf(orig?.feedEvery ?: Species.defaultFeed("messor", Stage.Fondation)) }
    var water by remember { mutableStateOf(orig?.waterEvery ?: Species.defaultWater("messor", Stage.Fondation)) }
    var hib by remember { mutableStateOf(orig?.hibStart != null) }
    var hibStart by remember { mutableStateOf(orig?.hibStart ?: Species.nextHibernation("messor")?.first ?: now) }
    var hibEnd by remember { mutableStateOf(orig?.hibEnd ?: Species.nextHibernation("messor")?.second ?: (now + 90 * DAY)) }
    var notes by remember { mutableStateOf(orig?.notes ?: "") }
    var cover by remember { mutableStateOf(orig?.cover) }
    val pickedCovers = remember { mutableListOf<String>() }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val pickCover = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            val n = withContext(Dispatchers.IO) { runCatching { Photos.add(ctx, app.store, uri) }.getOrNull() }
            if (n == null) app.msg("Photo illisible") else { pickedCovers += n; cover = n }
        }
    }

    fun defaults() {
        feed = Species.defaultFeed(species, stage); water = Species.defaultWater(species, stage)
        Species.nextHibernation(species)?.let { if (orig?.hibStart == null) { hibStart = it.first; hibEnd = it.second } }
    }
    fun close(saved: Boolean = false) {
        pickedCovers.filter { !saved || it != cover }.forEach { File(app.store.photos, it).delete() }
        app.editColony = null; app.newColony = false
    }

    KDialog(if (orig == null) "Nouvelle colonie" else "Modifier la colonie", { close() }, buttons = {
        Pill("Annuler") { close() }
        Pill("Enregistrer", primary = true, enabled = name.isNotBlank()) {
            val base = orig ?: Colony(name = "", species = species, start = start)
            val c = base.copy(
                name = name.trim(), species = species, speciesName = if (species == "autre") speciesName.trim() else "",
                start = start, stage = stage, feedEvery = feed, waterEvery = water,
                hibStart = if (hib) hibStart else null, hibEnd = if (hib) maxOf(hibEnd, hibStart) else null, notes = notes.trim(),
                cover = cover,
            )
            app.store.putColony(c)
            close(saved = true)
            if (orig == null) app.screen = Screen.Colony(c.id)
        }
    }) {
        Field(name, { name = it }, "Nom de la colonie", placeholder = "Ex. Reine n°1")
        SectionLabel("Espèce")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Species.all.forEach { s -> Chip(s.name, species == s.key) { species = s.key; defaults() } }
            Chip("Autre", species == "autre") { species = "autre"; defaults() }
        }
        if (species == "autre") { Spacer(Modifier.height(10.dp)); Field(speciesName, { speciesName = it }, "Nom de l'espèce") }
        SectionLabel("Stade")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Stage.entries.forEach { s -> Chip(s.label, stage == s) { stage = s; defaults() } }
        }
        Spacer(Modifier.height(12.dp))
        DateField(if (stage == Stage.Fondation) "Reine reçue / capturée le" else "Colonie reçue le", start) { start = it }
        SectionLabel("Rappels")
        Interval(G.Seed, "Nourrissage", feed) { feed = it }
        Interval(G.Drop, "Eau / humidité", water) { water = it }
        val sh = Species.of(species)
        if (sh != null && sh.feedFondation == 0 && stage == Stage.Fondation && feed > 0)
            Text("${sh.name} ne se nourrit pas en fondation claustrale.", color = Orange, fontSize = 13.sp, fontStyle = FontStyle.Italic)
        SectionLabel("Hivernage")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip("Pas prévu", !hib) { hib = false }
            Chip("Prévu", hib, glyph = G.Snow) { hib = true }
        }
        if (hib) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DateField("Début", hibStart, Modifier.weight(1f)) { hibStart = it }
                DateField("Fin", hibEnd, Modifier.weight(1f)) { hibEnd = it }
            }
            Species.nextHibernation(species)?.let { (a, b) ->
                Text(
                    "Dates conseillées : ${fmtDate(a)} → ${fmtDate(b)}", color = Yellow, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp).clickable { hibStart = a; hibEnd = b },
                )
            }
        }
        SectionLabel("Photo de couverture")
        val shown = cover ?: orig?.let { app.store.photosOf(it.id).firstOrNull()?.photo }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (shown != null) { PhotoThumb(app, shown, 72) { }; Spacer(Modifier.width(12.dp)) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(if (shown == null) "Choisir une photo" else "Changer", glyph = G.Photo) {
                    pickCover.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
                if (cover != null) Text(
                    "Revenir à la dernière photo du journal", color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { cover = null },
                )
            }
        }
        if (shown == null) Text("Sinon, la dernière photo du journal sera utilisée.", color = Muted, fontSize = 12.sp, fontStyle = FontStyle.Italic, modifier = Modifier.padding(top = 6.dp))
        SectionLabel("Notes")
        Field(notes, { notes = it }, "Origine, installation…", singleLine = false)
    }
}

private fun foodIdeas(species: String) = when (species) {
    "messor" -> listOf("Graines", "Insecte", "Pain de graines")
    "lasius" -> listOf("Miel dilué", "Eau sucrée", "Insecte", "Fruit")
    else -> listOf("Insecte", "Miel dilué", "Graines")
}

private val waterIdeas = listOf("Eau vérifiée", "Nid humidifié", "Coton changé", "Nouveau tube")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EntryDialog(app: AppState, edit: EntryEdit) {
    val e = edit.entry
    val colony = app.store.colony(edit.colonyId) ?: run { app.editEntry = null; return }
    val last = remember { app.store.latest(edit.colonyId) }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var date by remember { mutableStateOf(e?.date ?: System.currentTimeMillis()) }
    var eggs by remember { mutableStateOf(e?.eggs ?: if (e == null) last.eggs else null) }
    var larvae by remember { mutableStateOf(e?.larvae ?: if (e == null) last.larvae else null) }
    var pupae by remember { mutableStateOf(e?.pupae ?: if (e == null) last.pupae else null) }
    var workers by remember { mutableStateOf(e?.workers ?: if (e == null) last.workers else null) }
    var text by remember { mutableStateOf(e?.text ?: "") }
    var photo by remember { mutableStateOf(e?.photo) }
    var confirmDelete by remember { mutableStateOf(false) }
    val picked = remember { mutableListOf<String>() }

    val pick = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            val n = withContext(Dispatchers.IO) { runCatching { Photos.add(ctx, app.store, uri) }.getOrNull() }
            if (n == null) app.msg("Photo illisible") else { picked += n; photo = n }
        }
    }

    fun close(saved: Boolean) {
        // Supprime les photos choisies mais non gardées
        picked.filter { !saved || it != photo }.forEach { File(app.store.photos, it).delete() }
        app.editEntry = null
    }

    val title = when (edit.kind) {
        Kind.Obs -> if (e == null) "Nouvelle observation" else "Observation"
        Kind.Food -> "Nourrissage"
        Kind.Water -> "Eau / humidité"
    }
    KDialog(title, { close(false) }, buttons = {
        if (e != null) IconBtn(G.Trash, Red) { confirmDelete = true }
        Spacer(Modifier.weight(1f))
        Pill("Annuler") { close(false) }
        Pill("Enregistrer", primary = true) {
            val base = e ?: Entry(colonyId = edit.colonyId, date = date, kind = edit.kind)
            val obs = edit.kind == Kind.Obs
            app.store.putEntry(
                base.copy(
                    date = if (e != null) keepTime(date, e.date) else keepTime(date, System.currentTimeMillis()),
                    eggs = if (obs) eggs else null, larvae = if (obs) larvae else null,
                    pupae = if (obs) pupae else null, workers = if (obs) workers else null,
                    text = text.trim(), photo = photo,
                )
            )
            close(true)
        }
    }) {
        Text(colony.name, color = Muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        DateField("Date", date) { date = it }
        if (edit.kind == Kind.Obs) {
            SectionLabel(if (e == null && !last.empty) "Effectifs (repris de la dernière fois)" else "Effectifs")
            Counter("Œufs", eggs) { eggs = it }
            Counter("Larves", larvae) { larvae = it }
            Counter("Nymphes", pupae) { pupae = it }
            Counter("Ouvrières", workers) { workers = it }
            Text("Une estimation suffit. Laisse vide ce que tu n'as pas compté.", color = Muted, fontSize = 12.sp, fontStyle = FontStyle.Italic, modifier = Modifier.padding(top = 4.dp))
        } else {
            SectionLabel(if (edit.kind == Kind.Food) "Ce que tu as donné" else "Ce que tu as fait")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                (if (edit.kind == Kind.Food) foodIdeas(colony.species) else waterIdeas).forEach { idea ->
                    val on = text.split(", ").contains(idea)
                    Chip(idea, on) {
                        val parts = text.split(", ").filter { it.isNotBlank() }.toMutableList()
                        if (on) parts.remove(idea) else parts += idea
                        text = parts.joinToString(", ")
                    }
                }
            }
        }
        SectionLabel("Note")
        Field(text, { text = it }, if (edit.kind == Kind.Obs) "Comportement, ponte, déménagement…" else "Détails", singleLine = false)
        SectionLabel("Photo")
        val p = photo
        if (p == null) Pill("Ajouter une photo", glyph = G.Photo) { pick.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
        else Row(verticalAlignment = Alignment.CenterVertically) {
            PhotoThumb(app, p, 84) { app.photo = p }
            Spacer(Modifier.width(12.dp))
            Pill("Retirer", danger = true) { photo = null }
        }
    }

    if (confirmDelete && e != null) KDialog("Supprimer cette entrée ?", { confirmDelete = false }, buttons = {
        Pill("Annuler") { confirmDelete = false }
        Pill("Supprimer", primary = true, danger = true) { confirmDelete = false; app.store.deleteEntry(e.id); close(false) }
    }) { Text("Elle disparaîtra du journal" + if (e.photo != null) ", avec sa photo." else ".", color = Soft) }
}

@Composable
fun PhotoViewer(app: AppState, name: String) {
    val bmp by produceState<Bitmap?>(null, name) { value = withContext(Dispatchers.IO) { Photos.load(app.store, name, 2000) } }
    val close = { app.photo = null; app.photoColony = null }
    val colony = app.photoColony?.let { app.store.colony(it) }
    Dialog(close, DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black).clickable { close() }, contentAlignment = Alignment.Center) {
            bmp?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
            IconBtn(G.Close, Color.White, bg = Color.Black.copy(alpha = 0.5f), modifier = Modifier.align(Alignment.TopEnd).padding(top = 40.dp, end = 12.dp)) { close() }
            if (colony != null) Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp)) {
                if (app.store.coverOf(colony) == name) {
                    Row(
                        Modifier.clip(RoundedCornerShape(22.dp)).background(Color.Black.copy(alpha = 0.6f)).padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Glyph(G.StarFill, Yellow, 18.dp); Spacer(Modifier.width(8.dp))
                        Text("Photo de couverture", color = Yellow, fontWeight = FontWeight.Bold)
                    }
                } else Pill("Mettre en couverture", primary = true, glyph = G.Star) {
                    app.store.putColony(colony.copy(cover = name)); app.msg("Photo de couverture changée")
                }
            }
        }
    }
}
