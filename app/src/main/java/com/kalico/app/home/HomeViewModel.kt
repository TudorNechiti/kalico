package com.kalico.app.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kalico.app.care.CareEngine
import com.kalico.app.care.CareRepository
import com.kalico.app.care.CareState
import com.kalico.app.cats.CatId
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = CareRepository(app)
    private val _state = MutableStateFlow<CareState?>(null)

    /** Null until the saved game has loaded. */
    val state: StateFlow<CareState?> = _state.asStateFlow()

    private var saveJob: Job? = null

    init {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val loaded = repo.load()?.let { CareEngine.advance(it, now) } ?: CareEngine.newGame(now)
            _state.value = loaded
            repo.save(loaded)
            // Let time pass gently while the app is open.
            while (isActive) {
                delay(60_000)
                update { it }
            }
        }
    }

    /** Call when the app comes back to the foreground. */
    fun refresh() = update { it }

    fun feed(cat: CatId) = update { CareEngine.feed(it, cat) }
    fun brush(cat: CatId) = update { CareEngine.brush(it, cat) }
    fun play(cat: CatId) = update { CareEngine.play(it, cat) }
    fun pet(cat: CatId) = update { CareEngine.pet(it, cat) }
    fun cleanLitter() = update { CareEngine.cleanLitter(it) }
    fun toggleLamp() = update { CareEngine.toggleLamp(it) }

    private fun update(action: (CareState) -> CareState) {
        val current = _state.value ?: return
        val next = action(CareEngine.advance(current, System.currentTimeMillis()))
        _state.value = next
        // Many small actions in a row (brushing) only need the last one saved.
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(400)
            repo.save(next)
        }
    }

    /** Save right away; call when the app goes to the background. */
    fun flush() {
        val last = _state.value ?: return
        saveJob?.cancel()
        saveJob = viewModelScope.launch { repo.save(last) }
    }
}
