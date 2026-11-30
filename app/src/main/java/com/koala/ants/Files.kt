package com.koala.ants

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import org.json.JSONObject
import java.io.File
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object Photos {
    /** Copie une photo choisie dans l'appli, réduite (1600 px max) et bien orientée. Renvoie son nom. */
    fun add(ctx: Context, store: Store, uri: Uri): String {
        val cr = ctx.contentResolver
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        cr.openInputStream(uri)!!.use { BitmapFactory.decodeStream(it, null, o) }
        var sample = 1
        while (maxOf(o.outWidth, o.outHeight) / (sample * 2) >= 1600) sample *= 2
        var bmp = cr.openInputStream(uri)!!.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }
            ?: throw IllegalStateException("Image illisible")
        val rot = runCatching {
            cr.openInputStream(uri)!!.use {
                when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            }
        }.getOrDefault(0f)
        val m = maxOf(bmp.width, bmp.height)
        if (m > 1600 || rot != 0f) {
            val s = minOf(1f, 1600f / m)
            val mx = Matrix().apply { postScale(s, s); postRotate(rot) }
            bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, mx, true)
        }
        val name = UUID.randomUUID().toString() + ".jpg"
        File(store.photos, name).outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        return name
    }

    fun load(store: Store, name: String, maxSide: Int): Bitmap? {
        val f = File(store.photos, name)
        if (!f.exists()) return null
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(f.path, o)
        var sample = 1
        while (maxOf(o.outWidth, o.outHeight) / (sample * 2) >= maxSide) sample *= 2
        return BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = sample })
    }
}

/** Sauvegarde complète (données + photos) dans un fichier .zip choisi par l'utilisateur. */
object Backup {
    fun export(ctx: Context, store: Store, uri: Uri) {
        ctx.contentResolver.openOutputStream(uri, "wt")!!.use { os ->
            ZipOutputStream(os).use { z ->
                z.putNextEntry(ZipEntry("koalants.json"))
                z.write(Store.toJson(store.db).toString().toByteArray())
                z.closeEntry()
                (store.db.entries.mapNotNull { it.photo } + store.db.colonies.mapNotNull { it.cover }).distinct().forEach { p ->
                    val f = File(store.photos, p)
                    if (f.exists()) {
                        z.putNextEntry(ZipEntry("photos/$p"))
                        f.inputStream().use { it.copyTo(z) }
                        z.closeEntry()
                    }
                }
            }
        }
    }

    /** Restaure et fusionne avec l'existant. Renvoie le nombre de colonies restaurées, null si fichier invalide. */
    fun restore(ctx: Context, store: Store, uri: Uri): Int? {
        var json: String? = null
        val tmp = File(ctx.cacheDir, "restore").apply { deleteRecursively(); mkdirs() }
        ctx.contentResolver.openInputStream(uri)!!.use { input ->
            ZipInputStream(input).use { z ->
                while (true) {
                    val e = z.nextEntry ?: break
                    val n = e.name
                    if (n == "koalants.json") json = z.readBytes().toString(Charsets.UTF_8)
                    else if (n.startsWith("photos/") && !n.contains("..") && !e.isDirectory) {
                        File(tmp, n.removePrefix("photos/")).outputStream().use { z.copyTo(it) }
                    }
                }
            }
        }
        val db = runCatching { Store.fromJson(JSONObject(json ?: return null)) }.getOrNull() ?: return null
        tmp.listFiles()?.forEach { f -> val d = File(store.photos, f.name); if (!d.exists()) f.copyTo(d) }
        tmp.deleteRecursively()
        val cur = store.db
        val ids = cur.colonies.map { it.id }.toSet()
        val eids = cur.entries.map { it.id }.toSet()
        val newCols = db.colonies.filterNot { it.id in ids }
        store.replaceAll(cur.copy(colonies = cur.colonies + newCols, entries = cur.entries + db.entries.filterNot { it.id in eids }))
        return newCols.size
    }
}
