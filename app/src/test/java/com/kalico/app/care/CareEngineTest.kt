package com.kalico.app.care

import com.kalico.app.cats.CatId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CareEngineTest {
    private val hour = 3_600_000L
    private val start = 1_000_000_000L

    @Test
    fun needsDropSlowlyOverTime() {
        val s = CareEngine.advance(CareEngine.newGame(start), start + 2 * hour)
        val n = s.needsOf(CatId.KALI)
        assertEquals(85f - 2 * CareEngine.FOOD_DECAY, n.food, 0.01f)
        assertEquals(85f - 2 * CareEngine.CLEAN_DECAY, n.clean, 0.01f)
        assertEquals(85f - 2 * CareEngine.PLAY_DECAY, n.play, 0.01f)
        assertEquals(85f - 2 * CareEngine.ENERGY_DECAY, n.energy, 0.01f)
    }

    @Test
    fun neglectNeverGoesBelowTheFloor() {
        val s = CareEngine.advance(CareEngine.newGame(start), start + 30 * 24 * hour)
        CatId.entries.forEach { cat ->
            val n = s.needsOf(cat)
            assertEquals(CareEngine.FLOOR, n.food, 0.01f)
            assertEquals(CareEngine.FLOOR, n.clean, 0.01f)
            assertEquals(CareEngine.FLOOR, n.play, 0.01f)
            assertEquals(CareEngine.FLOOR, n.energy, 0.01f)
        }
        assertEquals(CareEngine.LITTER_MAX, s.litter, 0.01f)
    }

    @Test
    fun clockGoingBackwardsChangesNothing() {
        val s0 = CareEngine.newGame(start)
        val s = CareEngine.advance(s0, start - 5 * hour)
        assertEquals(s0.needs, s.needs)
        assertEquals(start - 5 * hour, s.lastUpdated)
    }

    @Test
    fun sleepingRestoresEnergy() {
        val tired = CareEngine.advance(CareEngine.newGame(start), start + 20 * hour)
        val asleep = CareEngine.toggleLamp(tired)
        val rested = CareEngine.advance(asleep, start + 26 * hour)
        assertTrue(rested.needsOf(CatId.MITURA).energy > tired.needsOf(CatId.MITURA).energy)
        assertTrue(CareEngine.isSleeping(asleep, CatId.MITURA))
    }

    @Test
    fun feedingFillsFoodGivesAHeartAndMessesTheLitter() {
        val hungry = CareEngine.advance(CareEngine.newGame(start), start + 10 * hour)
        val fed = CareEngine.feed(hungry, CatId.KALI)
        assertEquals(hungry.needsOf(CatId.KALI).food + CareEngine.FEED_AMOUNT, fed.needsOf(CatId.KALI).food, 0.01f)
        assertEquals(hungry.hearts + 1, fed.hearts)
        assertTrue(fed.litter > hungry.litter)
        // The other cat is untouched.
        assertEquals(hungry.needsOf(CatId.MITURA), fed.needsOf(CatId.MITURA))
    }

    @Test
    fun feedingAFullCatGivesNoHeart() {
        var s = CareEngine.newGame(start)
        s = CareEngine.feed(s, CatId.KALI)
        val again = CareEngine.feed(s, CatId.KALI)
        assertEquals(CareEngine.MAX, again.needsOf(CatId.KALI).food, 0.01f)
        assertEquals(s.hearts, again.hearts)
    }

    @Test
    fun brushingToSpotlessGivesOneHeart() {
        var s = CareEngine.newGame(start)
        val before = s.hearts
        repeat(10) { s = CareEngine.brush(s, CatId.MITURA) }
        assertEquals(CareEngine.MAX, s.needsOf(CatId.MITURA).clean, 0.01f)
        assertEquals(before + 1, s.hearts)
    }

    /** Like the app does it: a little time passes before every single action. */
    private fun repeatWithTime(
        from: CareState,
        times: Int,
        stepMs: Long = 700,
        action: (CareState) -> CareState,
    ): CareState {
        var s = from
        repeat(times) { s = action(CareEngine.advance(s, s.lastUpdated + stepMs)) }
        return s
    }

    private fun withNeeds(needs: CatNeeds) =
        CareState(needs = CatId.entries.associateWith { needs }, lastUpdated = start)

    @Test
    fun brushingOnAndOnGivesOnlyOneHeart() {
        val s = repeatWithTime(CareEngine.newGame(start), 50) { CareEngine.brush(it, CatId.KALI) }
        assertEquals(1, s.hearts)
    }

    @Test
    fun brushingWithPausesGivesOnlyOneHeart() {
        // Half a minute between strokes, for ten minutes.
        val s = repeatWithTime(CareEngine.newGame(start), 20, stepMs = 30_000) { CareEngine.brush(it, CatId.KALI) }
        assertEquals(1, s.hearts)
    }

    @Test
    fun brushingGivesOneHeartFromAnyStartingPoint() {
        // Whatever the strokes add up to, a cat that needed cleaning always earns its heart, and only one.
        for (clean in 20..94) {
            val s = repeatWithTime(withNeeds(CatNeeds(clean = clean.toFloat())), 30) { CareEngine.brush(it, CatId.KALI) }
            assertEquals("starting at $clean", 1, s.hearts)
        }
    }

    @Test
    fun playingWithAHappyCatGivesNoMoreHearts() {
        val full = withNeeds(CatNeeds(play = CareEngine.MAX))
        val s = repeatWithTime(full, 20, stepMs = 1_400) { CareEngine.play(it, CatId.KALI) }
        assertEquals(0, s.hearts)
    }

    @Test
    fun feedingAFullCatGivesNoHeartEvenAsTimePasses() {
        val full = withNeeds(CatNeeds(food = CareEngine.MAX))
        val s = repeatWithTime(full, 20, stepMs = 2_600) { CareEngine.feed(it, CatId.KALI) }
        assertEquals(0, s.hearts)
    }

    @Test
    fun heartsCanBeEarnedAgainAfterAFewHours() {
        val full = withNeeds(CatNeeds(food = 100f, clean = 100f, play = 100f))
        val later = CareEngine.advance(full, start + 3 * hour)
        assertEquals(1, CareEngine.feed(later, CatId.KALI).hearts)
        assertEquals(1, CareEngine.brush(later, CatId.KALI).hearts)
        assertEquals(1, CareEngine.play(later, CatId.KALI).hearts)
    }

    @Test
    fun playingRaisesFunButCostsEnergy() {
        val s0 = CareEngine.newGame(start)
        val s = CareEngine.play(s0, CatId.KALI)
        assertTrue(s.needsOf(CatId.KALI).play > s0.needsOf(CatId.KALI).play)
        assertTrue(s.needsOf(CatId.KALI).energy < s0.needsOf(CatId.KALI).energy)
    }

    @Test
    fun cleaningTheLitterBox() {
        val dirty = CareEngine.advance(CareEngine.newGame(start), start + 10 * hour)
        val clean = CareEngine.cleanLitter(dirty)
        assertEquals(0f, clean.litter, 0.01f)
        assertEquals(dirty.hearts + 2, clean.hearts)
        // Cleaning an already clean box gives nothing.
        assertEquals(clean.hearts, CareEngine.cleanLitter(clean).hearts)
    }

    @Test
    fun moodFollowsTheLowestNeed() {
        assertEquals(Mood.HAPPY, CareEngine.mood(CatNeeds(90f, 90f, 90f, 90f)))
        assertEquals(Mood.CONTENT, CareEngine.mood(CatNeeds(60f, 90f, 90f, 90f)))
        assertEquals(Mood.WANTS_FOOD, CareEngine.mood(CatNeeds(30f, 90f, 90f, 90f)))
        assertEquals(Mood.WANTS_PLAY, CareEngine.mood(CatNeeds(90f, 90f, 25f, 90f)))
        assertEquals(Mood.SLEEPY, CareEngine.mood(CatNeeds(90f, 90f, 90f, 25f)))
        assertFalse(CareEngine.isSleeping(CareEngine.newGame(start), CatId.KALI))
    }
}
