package com.kalico.app.care

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kalico.app.cats.CatId
import kotlinx.coroutines.flow.first

private val Context.careStore by preferencesDataStore(name = "care")

/** Saves the care game on the phone. */
class CareRepository(private val context: Context) {

    private object Keys {
        val litter = floatPreferencesKey("litter")
        val lampOn = booleanPreferencesKey("lamp_on")
        val hearts = intPreferencesKey("hearts")
        val lastUpdated = longPreferencesKey("last_updated")
        fun need(cat: CatId, need: Need) = floatPreferencesKey("${cat.key}_${need.name.lowercase()}")
    }

    /** Returns null on first launch. */
    suspend fun load(): CareState? {
        val p = context.careStore.data.first()
        val last = p[Keys.lastUpdated] ?: return null
        val defaults = CatNeeds()
        return CareState(
            needs = CatId.entries.associateWith { cat ->
                CatNeeds(
                    food = p[Keys.need(cat, Need.FOOD)] ?: defaults.food,
                    clean = p[Keys.need(cat, Need.CLEAN)] ?: defaults.clean,
                    play = p[Keys.need(cat, Need.PLAY)] ?: defaults.play,
                    energy = p[Keys.need(cat, Need.ENERGY)] ?: defaults.energy,
                )
            },
            litter = p[Keys.litter] ?: 0f,
            lampOn = p[Keys.lampOn] ?: true,
            hearts = p[Keys.hearts] ?: 0,
            lastUpdated = last,
        )
    }

    suspend fun save(state: CareState) {
        context.careStore.edit { p ->
            state.needs.forEach { (cat, n) ->
                p[Keys.need(cat, Need.FOOD)] = n.food
                p[Keys.need(cat, Need.CLEAN)] = n.clean
                p[Keys.need(cat, Need.PLAY)] = n.play
                p[Keys.need(cat, Need.ENERGY)] = n.energy
            }
            p[Keys.litter] = state.litter
            p[Keys.lampOn] = state.lampOn
            p[Keys.hearts] = state.hearts
            p[Keys.lastUpdated] = state.lastUpdated
        }
    }
}
