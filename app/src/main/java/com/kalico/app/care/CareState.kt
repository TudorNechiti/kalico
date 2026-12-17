package com.kalico.app.care

import com.kalico.app.cats.CatId

/** All needs go from [CareEngine.FLOOR] to [CareEngine.MAX]; higher is happier. */
data class CatNeeds(
    val food: Float = 85f,
    val clean: Float = 85f,
    val play: Float = 85f,
    val energy: Float = 85f,
) {
    val lowest: Float get() = minOf(food, clean, play, energy)
}

enum class Need { FOOD, CLEAN, PLAY, ENERGY }

enum class Mood { HAPPY, CONTENT, WANTS_FOOD, WANTS_CLEAN, WANTS_PLAY, SLEEPY }

data class CareState(
    val needs: Map<CatId, CatNeeds> = CatId.entries.associateWith { CatNeeds() },
    /** Litter box mess, 0 = spotless, 100 = really needs cleaning. */
    val litter: Float = 0f,
    val lampOn: Boolean = true,
    val hearts: Int = 0,
    val lastUpdated: Long = 0L,
) {
    fun needsOf(cat: CatId): CatNeeds = needs[cat] ?: CatNeeds()
}
