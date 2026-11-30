package com.koala.ants

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Captures de contrôle des écrans (téléphone type S25), avec des colonies d'exemple. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w393dp-h852dp-xxhdpi")
class ScreenshotTest {
    private fun seed(): Store {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        ctx.filesDir.deleteRecursively(); ctx.filesDir.mkdirs()
        ctx.getSharedPreferences("koalants", 0).edit().putBoolean("notifAsked", true).commit()
        val st = Store(ctx)
        val now = System.currentTimeMillis()
        val m = Colony(name = "Messor n°1", species = "messor", start = now - 52 * DAY, stage = Stage.Fondation, feedEvery = 14, waterEvery = 14,
            lastFed = now - 15 * DAY, lastWater = now - 3 * DAY, created = 1)
        val l = Colony(name = "Lasius du jardin", species = "lasius", start = now - 160 * DAY, stage = Stage.Colonie, feedEvery = 3, waterEvery = 7,
            lastFed = now - 3 * DAY, lastWater = now - 2 * DAY, hibStart = now - 10 * DAY, hibEnd = now + 90 * DAY, created = 2)
        st.putColony(m); st.putColony(l)
        st.putEntry(Entry(colonyId = m.id, date = now - 40 * DAY, eggs = 8, text = "Premier tas d'œufs", photo = pic(st, 0xFF8D6E4A.toInt())))
        st.putEntry(Entry(colonyId = m.id, date = now - 20 * DAY, eggs = 6, larvae = 9, pupae = 2, photo = pic(st, 0xFF5D7A3A.toInt())))
        st.putEntry(Entry(colonyId = m.id, date = now - 15 * DAY, kind = Kind.Food, text = "Graines"))
        st.putEntry(Entry(colonyId = m.id, date = now - 3 * DAY, kind = Kind.Water, text = "Eau vérifiée"))
        st.putEntry(Entry(colonyId = m.id, date = now - DAY, eggs = 10, larvae = 7, pupae = 4, workers = 3, text = "Les premières nanitiques sont là !", photo = pic(st, 0xFFB5651D.toInt())))
        st.putEntry(Entry(colonyId = l.id, date = now - 12 * DAY, workers = 45))
        return st
    }

    /** Ouvre directement une colonie au lancement (comme depuis une notification). */
    private fun open(id: String) = android.content.Intent(ApplicationProvider.getApplicationContext(), MainActivity::class.java).putExtra("colony", id)

    /** Fausse photo (dégradé + taches) pour vérifier l'affichage. */
    private fun pic(st: Store, color: Int): String {
        val b = Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        val p = android.graphics.Paint()
        p.shader = android.graphics.LinearGradient(0f, 0f, 800f, 600f, color, 0xFF1B1208.toInt(), android.graphics.Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, 800f, 600f, p)
        p.shader = null; p.color = 0xFF1A0E05.toInt()
        for (i in 0 until 7) c.drawOval(120f + i * 85f, 260f + (i % 3) * 40f, 170f + i * 85f, 290f + (i % 3) * 40f, p)
        val name = "test-$color.jpg"
        File(st.photos, name).outputStream().use { b.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        return name
    }

    private fun shoot(name: String, intent: android.content.Intent? = null, setup: (MainActivity) -> Unit = {}) {
        val sc: ActivityScenario<MainActivity> = if (intent != null) ActivityScenario.launch(intent) else ActivityScenario.launch(MainActivity::class.java)
        sc.onActivity { setup(it) }
        repeat(25) { shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(100)); Thread.sleep(150) }
        sc.onActivity { a ->
            val v = a.window.decorView
            val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            v.draw(Canvas(bmp))
            val dir = File("build/shots").apply { mkdirs() }
            File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        sc.close()
    }

    @Test fun accueil() { seed(); shoot("1-accueil") }

    @Test fun vide() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        ctx.filesDir.deleteRecursively(); ctx.filesDir.mkdirs()
        shoot("2-vide")
    }

    @Test fun colonie() { val st = seed(); shoot("3-colonie", open(st.db.colonies.first().id)) }

    @Test fun fiches() { seed(); shoot("4-fiches") { it.app.tab = Tab.Fiches } }

    @Test fun ficheMessor() { shoot("5-fiche-messor") { it.app.screen = Screen.Sheet("messor") } }

    @Test fun galerie() { val st = seed(); shoot("7-galerie", open(st.db.colonies.first().id).putExtra("gallery", true)) }

    @Test fun etapes() { shoot("6-etapes") { it.app.screen = Screen.Stages } }
}
