package com.koala.ants

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar
import java.util.UUID

const val DAY = 24L * 3600 * 1000

enum class Stage(val label: String) {
    Fondation("Fondation"),
    Colonie("Colonie"),
}

/** Type d'entrée du journal. */
enum class Kind { Obs, Food, Water }

data class Colony(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    /** Clé de fiche espèce (messor, lasius) ou "autre". */
    val species: String,
    /** Nom libre quand l'espèce est "autre". */
    val speciesName: String = "",
    val start: Long,
    val stage: Stage = Stage.Fondation,
    /** Nourrissage tous les N jours (0 = pas de rappel). */
    val feedEvery: Int = 0,
    /** Contrôle eau / humidité tous les N jours (0 = pas de rappel). */
    val waterEvery: Int = 0,
    val lastFed: Long? = null,
    val lastWater: Long? = null,
    val hibStart: Long? = null,
    val hibEnd: Long? = null,
    val notes: String = "",
    val created: Long = System.currentTimeMillis(),
    /** Photo de couverture choisie (nom dans photos/) ; sinon la dernière photo du journal. */
    val cover: String? = null,
) {
    val speciesLabel get() = Species.of(species)?.name ?: speciesName.ifBlank { "Espèce non précisée" }
}

data class Entry(
    val id: String = UUID.randomUUID().toString(),
    val colonyId: String,
    val date: Long,
    val kind: Kind = Kind.Obs,
    val eggs: Int? = null,
    val larvae: Int? = null,
    val pupae: Int? = null,
    val workers: Int? = null,
    val text: String = "",
    /** Nom du fichier photo dans photos/. */
    val photo: String? = null,
)

data class Counts(val eggs: Int?, val larvae: Int?, val pupae: Int?, val workers: Int?) {
    val empty get() = eggs == null && larvae == null && pupae == null && workers == null
}

data class Db(val colonies: List<Colony> = emptyList(), val entries: List<Entry> = emptyList())

/** Début de la journée (minuit local) contenant t. */
fun dayStart(t: Long): Long = Calendar.getInstance().apply {
    timeInMillis = t; set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis

/** Nombre de jours calendaires entre a et b (b après a). */
fun daysBetween(a: Long, b: Long): Int = Math.round((dayStart(b) - dayStart(a)).toDouble() / DAY).toInt()

object Care {
    fun inHibernation(c: Colony, now: Long = System.currentTimeMillis()): Boolean {
        val s = c.hibStart ?: return false
        val e = c.hibEnd ?: return dayStart(now) >= dayStart(s)
        return dayStart(now) in dayStart(s)..dayStart(e)
    }

    /** Jours restants avant la prochaine tâche (négatif = en retard), null si pas de rappel. */
    fun dueIn(every: Int, last: Long?, start: Long, now: Long = System.currentTimeMillis()): Int? {
        if (every <= 0) return null
        val ref = last ?: start
        return every - daysBetween(ref, now)
    }

    fun feedDue(c: Colony, now: Long = System.currentTimeMillis()): Int? =
        if (inHibernation(c, now)) null else dueIn(c.feedEvery, c.lastFed, c.start, now)

    fun waterDue(c: Colony, now: Long = System.currentTimeMillis()): Int? = dueIn(c.waterEvery, c.lastWater, c.start, now)

    /** Ce qui est à faire aujourd'hui (pour la notification). */
    fun todo(c: Colony, now: Long = System.currentTimeMillis()): List<String> {
        val out = mutableListOf<String>()
        feedDue(c, now)?.let { if (it <= 0) out += "nourrir" }
        waterDue(c, now)?.let { if (it <= 0) out += "vérifier l'eau" }
        c.hibStart?.let { if (daysBetween(now, it) == 0) out += "début de l'hivernage aujourd'hui" }
        c.hibEnd?.let { if (daysBetween(now, it) == 0) out += "fin de l'hivernage aujourd'hui" }
        return out
    }
}

/** Stockage local : un fichier JSON dans la mémoire de l'appli + dossier des photos. */
class Store(private val ctx: Context) {
    private val file = File(ctx.filesDir, "koalants.json")
    val photos = File(ctx.filesDir, "photos").apply { mkdirs() }
    private val _state = MutableStateFlow(load())
    val state: StateFlow<Db> = _state
    val db get() = _state.value

    private fun load(): Db {
        if (!file.exists()) return Db()
        return runCatching { fromJson(JSONObject(file.readText())) }.getOrElse {
            // Fichier abîmé : on le garde de côté au lieu de l'écraser
            file.copyTo(File(ctx.filesDir, "koalants-abime-${System.currentTimeMillis()}.json"), overwrite = true)
            Db()
        }
    }

    @Synchronized
    fun save(db: Db) {
        val tmp = File(ctx.filesDir, "koalants.json.tmp")
        tmp.writeText(toJson(db).toString())
        if (!tmp.renameTo(file)) { file.delete(); tmp.renameTo(file) }
        _state.value = db
    }

    private fun edit(f: (Db) -> Db) = save(f(db))

    fun colony(id: String) = db.colonies.find { it.id == id }
    fun entries(colonyId: String) = db.entries.filter { it.colonyId == colonyId }.sortedByDescending { it.date }

    /** Derniers effectifs connus (chaque compteur pris dans la dernière observation qui le renseigne). */
    fun latest(colonyId: String): Counts {
        val e = entries(colonyId).filter { it.kind == Kind.Obs }
        return Counts(
            e.firstNotNullOfOrNull { it.eggs }, e.firstNotNullOfOrNull { it.larvae },
            e.firstNotNullOfOrNull { it.pupae }, e.firstNotNullOfOrNull { it.workers },
        )
    }

    /** Photos du journal d'une colonie, de la plus récente à la plus ancienne. */
    fun photosOf(colonyId: String) = entries(colonyId).filter { it.photo != null }

    fun coverOf(c: Colony): String? = c.cover ?: photosOf(c.id).firstOrNull()?.photo

    private fun usedByEntries(name: String) = db.entries.any { it.photo == name }

    fun putColony(c: Colony) {
        val old = colony(c.id)?.cover
        if (old != null && old != c.cover && !usedByEntries(old)) File(photos, old).delete()
        putColonyRaw(c)
    }

    private fun putColonyRaw(c: Colony) = edit { d ->
        if (d.colonies.any { it.id == c.id }) d.copy(colonies = d.colonies.map { if (it.id == c.id) c else it })
        else d.copy(colonies = d.colonies + c)
    }

    fun deleteColony(id: String) {
        entries(id).mapNotNull { it.photo }.forEach { File(photos, it).delete() }
        colony(id)?.cover?.let { File(photos, it).delete() }
        edit { d -> d.copy(colonies = d.colonies.filterNot { it.id == id }, entries = d.entries.filterNot { it.colonyId == id }) }
    }

    fun putEntry(e: Entry) = edit { d ->
        val old = d.entries.find { it.id == e.id }
        if (old?.photo != null && old.photo != e.photo && d.colonies.none { it.cover == old.photo }) File(photos, old.photo).delete()
        var cols = d.colonies
        // Un nourrissage / une eau enregistré repousse le rappel correspondant
        if (e.kind != Kind.Obs) cols = cols.map { c ->
            if (c.id != e.colonyId) c
            else if (e.kind == Kind.Food) c.copy(lastFed = maxOf(c.lastFed ?: 0, e.date))
            else c.copy(lastWater = maxOf(c.lastWater ?: 0, e.date))
        }
        val list = if (old != null) d.entries.map { if (it.id == e.id) e else it } else d.entries + e
        d.copy(colonies = cols, entries = list)
    }

    fun deleteEntry(id: String) = edit { d ->
        val e = d.entries.find { it.id == id } ?: return@edit d
        e.photo?.let { p -> if (d.colonies.none { it.cover == p }) File(photos, p).delete() }
        val rest = d.entries.filterNot { it.id == id }
        // Recalcule les derniers soins à partir de ce qui reste dans le journal
        val cols = d.colonies.map { c ->
            if (c.id != e.colonyId || e.kind == Kind.Obs) c
            else {
                val last = rest.filter { it.colonyId == c.id && it.kind == e.kind }.maxOfOrNull { it.date }
                if (e.kind == Kind.Food) c.copy(lastFed = last) else c.copy(lastWater = last)
            }
        }
        d.copy(colonies = cols, entries = rest)
    }

    /** Remplace tout (restauration). */
    fun replaceAll(db: Db) = save(db)

    companion object {
        private fun JSONObject.optLongOrNull(k: String) = if (has(k) && !isNull(k)) getLong(k) else null
        private fun JSONObject.optIntOrNull(k: String) = if (has(k) && !isNull(k)) getInt(k) else null
        private fun JSONObject.optStrOrNull(k: String) = if (has(k) && !isNull(k)) getString(k) else null

        fun toJson(db: Db) = JSONObject().apply {
            put("version", 1)
            put("colonies", JSONArray().apply {
                db.colonies.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id); put("name", c.name); put("species", c.species); put("speciesName", c.speciesName)
                        put("start", c.start); put("stage", c.stage.name); put("feedEvery", c.feedEvery); put("waterEvery", c.waterEvery)
                        put("lastFed", c.lastFed ?: JSONObject.NULL); put("lastWater", c.lastWater ?: JSONObject.NULL)
                        put("hibStart", c.hibStart ?: JSONObject.NULL); put("hibEnd", c.hibEnd ?: JSONObject.NULL)
                        put("notes", c.notes); put("created", c.created); put("cover", c.cover ?: JSONObject.NULL)
                    })
                }
            })
            put("entries", JSONArray().apply {
                db.entries.forEach { e ->
                    put(JSONObject().apply {
                        put("id", e.id); put("colonyId", e.colonyId); put("date", e.date); put("kind", e.kind.name)
                        put("eggs", e.eggs ?: JSONObject.NULL); put("larvae", e.larvae ?: JSONObject.NULL)
                        put("pupae", e.pupae ?: JSONObject.NULL); put("workers", e.workers ?: JSONObject.NULL)
                        put("text", e.text); put("photo", e.photo ?: JSONObject.NULL)
                    })
                }
            })
        }

        fun fromJson(o: JSONObject): Db {
            val cols = o.optJSONArray("colonies") ?: JSONArray()
            val ents = o.optJSONArray("entries") ?: JSONArray()
            return Db(
                (0 until cols.length()).map { i ->
                    val c = cols.getJSONObject(i)
                    Colony(
                        id = c.getString("id"), name = c.getString("name"), species = c.optString("species", "autre"),
                        speciesName = c.optString("speciesName", ""), start = c.getLong("start"),
                        stage = runCatching { Stage.valueOf(c.optString("stage")) }.getOrDefault(Stage.Colonie),
                        feedEvery = c.optInt("feedEvery", 0), waterEvery = c.optInt("waterEvery", 0),
                        lastFed = c.optLongOrNull("lastFed"), lastWater = c.optLongOrNull("lastWater"),
                        hibStart = c.optLongOrNull("hibStart"), hibEnd = c.optLongOrNull("hibEnd"),
                        notes = c.optString("notes", ""), created = c.optLong("created", 0), cover = c.optStrOrNull("cover"),
                    )
                },
                (0 until ents.length()).map { i ->
                    val e = ents.getJSONObject(i)
                    Entry(
                        id = e.getString("id"), colonyId = e.getString("colonyId"), date = e.getLong("date"),
                        kind = runCatching { Kind.valueOf(e.optString("kind")) }.getOrDefault(Kind.Obs),
                        eggs = e.optIntOrNull("eggs"), larvae = e.optIntOrNull("larvae"),
                        pupae = e.optIntOrNull("pupae"), workers = e.optIntOrNull("workers"),
                        text = e.optString("text", ""), photo = e.optStrOrNull("photo"),
                    )
                },
            )
        }
    }
}
