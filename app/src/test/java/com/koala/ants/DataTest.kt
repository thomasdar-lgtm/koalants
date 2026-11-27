package com.koala.ants

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DataTest {
    private lateinit var ctx: Context

    @Before
    fun clean() {
        ctx = ApplicationProvider.getApplicationContext()
        ctx.filesDir.deleteRecursively(); ctx.filesDir.mkdirs()
    }

    private fun at(y: Int, m: Int, d: Int, h: Int = 12) = Calendar.getInstance().apply { clear(); set(y, m - 1, d, h, 0) }.timeInMillis

    @Test
    fun rappels() {
        val now = at(2026, 11, 27)
        val c = Colony(name = "A", species = "messor", start = at(2026, 11, 20), feedEvery = 7, waterEvery = 5, lastWater = at(2026, 11, 25))
        assertEquals(0, Care.feedDue(c, now))
        assertEquals(3, Care.waterDue(c, now))
        assertEquals(listOf("nourrir"), Care.todo(c, now))
        val off = c.copy(feedEvery = 0)
        assertNull(Care.feedDue(off, now))
        // En hivernage : pas de rappel de nourrissage
        val h = c.copy(hibStart = at(2026, 11, 20), hibEnd = at(2027, 2, 15))
        assertTrue(Care.inHibernation(h, now))
        assertNull(Care.feedDue(h, now))
        assertFalse(Care.inHibernation(h, at(2027, 2, 16)))
    }

    @Test
    fun hivernageConseille() {
        val (s, e) = Species.nextHibernation("lasius", at(2026, 11, 27))!!
        assertEquals(at(2026, 11, 15), s)
        assertEquals(at(2027, 3, 1), e)
        val (s2, _) = Species.nextHibernation("messor", at(2026, 6, 1))!!
        assertEquals(at(2026, 12, 1), s2)
    }

    @Test
    fun stockageEtJournal() {
        val st = Store(ctx)
        val c = Colony(name = "Reine 1", species = "lasius", start = at(2026, 11, 1), feedEvery = 3)
        st.putColony(c)
        st.putEntry(Entry(colonyId = c.id, date = at(2026, 11, 10), eggs = 12, workers = 0))
        st.putEntry(Entry(colonyId = c.id, date = at(2026, 11, 20), larvae = 5))
        val food = Entry(colonyId = c.id, date = at(2026, 11, 25), kind = Kind.Food, text = "Miel dilué")
        st.putEntry(food)
        assertEquals(at(2026, 11, 25), st.colony(c.id)!!.lastFed)
        // Les compteurs les plus récents de chaque type
        assertEquals(Counts(12, 5, null, 0), st.latest(c.id))
        // Relecture depuis le disque
        val st2 = Store(ctx)
        assertEquals(st.db, st2.db)
        st2.deleteEntry(food.id)
        assertNull(st2.colony(c.id)!!.lastFed)
        st2.deleteColony(c.id)
        assertTrue(st2.db.entries.isEmpty())
    }

    @Test
    fun ages() {
        val now = at(2026, 11, 27)
        assertEquals("aujourd'hui", ago(now, now))
        assertEquals("il y a 3 j", ago(at(2026, 11, 24), now))
        assertEquals("12 jours", age(at(2026, 11, 15), now))
        assertEquals("1 an et 2 mois", age(at(2025, 9, 20), now))
    }
}
