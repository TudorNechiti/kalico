package com.kalico.app.care

import com.kalico.app.cats.CatId

/**
 * The gentle rules of the care game. Pure functions with no Android code, so they are easy to test.
 *
 * Needs drop slowly while time passes but never go below [FLOOR]: a forgotten cat just
 * gets a bit sleepy or hungry-looking, it never gets sick.
 */
object CareEngine {
    const val FLOOR = 20f
    const val MAX = 100f
    const val LITTER_MAX = 100f

    // Changes per hour.
    const val FOOD_DECAY = 4f
    const val CLEAN_DECAY = 2f
    const val PLAY_DECAY = 3f
    const val ENERGY_DECAY = 2.5f
    const val ENERGY_SLEEP_GAIN = 12f
    const val LITTER_GAIN = 2.5f

    // Effect of one action.
    const val FEED_AMOUNT = 35f
    const val BRUSH_AMOUNT = 8f
    const val PLAY_AMOUNT = 10f
    const val PLAY_ENERGY_COST = 3f
    const val PET_AMOUNT = 3f
    const val FEED_LITTER = 6f

    /** Below this a need shows up as a little thought bubble. */
    const val WANT_THRESHOLD = 45f
    const val SLEEPY_THRESHOLD = 30f

    /**
     * From here up a need counts as full, so topping it up gives no heart. It has to sit below [MAX]:
     * time passes before every action, so a full need is already a hair under 100 by the next one.
     */
    private const val FULL = MAX - 5f

    private const val HOUR_MS = 3_600_000.0

    fun newGame(now: Long) = CareState(lastUpdated = now)

    /** Let time pass from [CareState.lastUpdated] to [now]. */
    fun advance(state: CareState, now: Long): CareState {
        if (now <= state.lastUpdated) return state.copy(lastUpdated = now) // clock moved back
        val hours = ((now - state.lastUpdated) / HOUR_MS).toFloat()
        val sleeping = !state.lampOn
        val needs = state.needs.mapValues { (_, n) ->
            CatNeeds(
                // Sleeping cats get hungry more slowly.
                food = decay(n.food, FOOD_DECAY * hours * if (sleeping) 0.5f else 1f),
                clean = decay(n.clean, CLEAN_DECAY * hours),
                play = decay(n.play, PLAY_DECAY * hours * if (sleeping) 0.3f else 1f),
                energy = if (sleeping) gain(n.energy, ENERGY_SLEEP_GAIN * hours)
                else decay(n.energy, ENERGY_DECAY * hours),
            )
        }
        return state.copy(
            needs = needs,
            litter = (state.litter + LITTER_GAIN * hours).coerceAtMost(LITTER_MAX),
            lastUpdated = now,
        )
    }

    fun feed(state: CareState, cat: CatId): CareState {
        val n = state.needsOf(cat)
        val helped = n.food < FULL
        return state
            .withNeeds(cat, n.copy(food = gain(n.food, FEED_AMOUNT)))
            .copy(
                litter = (state.litter + FEED_LITTER).coerceAtMost(LITTER_MAX),
                hearts = state.hearts + if (helped) 1 else 0,
            )
    }

    /** One stroke of the cleaning sponge. A heart when the cat becomes spotless. */
    fun brush(state: CareState, cat: CatId): CareState {
        val n = state.needsOf(cat)
        val brushed = gain(n.clean, BRUSH_AMOUNT)
        // The stroke that reaches "full" finishes the job, so every cleaning ends in exactly one heart.
        val after = if (brushed >= FULL) MAX else brushed
        val becameSpotless = n.clean < FULL && after >= FULL
        return state.withNeeds(cat, n.copy(clean = after))
            .copy(hearts = state.hearts + if (becameSpotless) 1 else 0)
    }

    /** The cat caught the yarn. */
    fun play(state: CareState, cat: CatId): CareState {
        val n = state.needsOf(cat)
        val helped = n.play < FULL
        return state.withNeeds(
            cat,
            n.copy(play = gain(n.play, PLAY_AMOUNT), energy = decay(n.energy, PLAY_ENERGY_COST)),
        ).copy(hearts = state.hearts + if (helped) 1 else 0)
    }

    /** Petting always earns a heart; the UI limits how fast. */
    fun pet(state: CareState, cat: CatId): CareState {
        val n = state.needsOf(cat)
        return state.withNeeds(cat, n.copy(play = gain(n.play, PET_AMOUNT)))
            .copy(hearts = state.hearts + 1)
    }

    fun cleanLitter(state: CareState): CareState {
        val worthIt = state.litter >= 10f
        return state.copy(litter = 0f, hearts = state.hearts + if (worthIt) 2 else 0)
    }

    fun toggleLamp(state: CareState): CareState = state.copy(lampOn = !state.lampOn)

    fun isSleeping(state: CareState, cat: CatId): Boolean =
        !state.lampOn || state.needsOf(cat).energy <= SLEEPY_THRESHOLD

    fun mood(needs: CatNeeds): Mood {
        if (needs.energy <= SLEEPY_THRESHOLD) return Mood.SLEEPY
        val lowest = needs.lowest
        if (lowest >= 70f) return Mood.HAPPY
        if (lowest >= WANT_THRESHOLD) return Mood.CONTENT
        return when (lowest) {
            needs.food -> Mood.WANTS_FOOD
            needs.clean -> Mood.WANTS_CLEAN
            needs.play -> Mood.WANTS_PLAY
            else -> Mood.SLEEPY
        }
    }

    private fun CareState.withNeeds(cat: CatId, n: CatNeeds) = copy(needs = needs + (cat to n))

    private fun decay(value: Float, amount: Float) =
        if (value <= FLOOR) value else (value - amount).coerceAtLeast(FLOOR)

    private fun gain(value: Float, amount: Float) = (value + amount).coerceAtMost(MAX)
}
