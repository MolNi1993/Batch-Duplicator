package app.multicopy

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Globaler Zustandsbus zwischen Dienst und Oberfläche. */
object CopyBus {
    private val _state = MutableStateFlow(CopyState())
    val state: StateFlow<CopyState> = _state

    @Volatile
    var cancelRequested: Boolean = false
        private set

    /** Android hat die Vordergrund-Laufzeit (6 Stunden) beendet. */
    @Volatile
    var timedOut: Boolean = false
        private set

    /** Die App wird gerade über „App beenden“ geschlossen. */
    @Volatile
    var closing: Boolean = false

    fun requestCancel() {
        cancelRequested = true
    }

    fun markTimedOut() {
        timedOut = true
        cancelRequested = true
    }

    fun resetForNewRun() {
        cancelRequested = false
        timedOut = false
    }

    fun set(newState: CopyState) {
        _state.value = newState
    }

    fun update(block: (CopyState) -> CopyState) {
        _state.value = block(_state.value)
    }

    /** Fortschrittsanzeige leeren (nur wenn nichts läuft). */
    fun clearIfIdle(): Boolean {
        if (_state.value.running) return false
        _state.value = CopyState()
        return true
    }
}
