package com.mindmatrix.kreedaprerana.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.kreedaprerana.data.AthleteEntity
import com.mindmatrix.kreedaprerana.data.AthleticEvent
import com.mindmatrix.kreedaprerana.data.BadgeEntity
import com.mindmatrix.kreedaprerana.data.KreedaDatabase
import com.mindmatrix.kreedaprerana.data.KreedaRepository
import com.mindmatrix.kreedaprerana.data.LeaderboardRow
import com.mindmatrix.kreedaprerana.data.TrialEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TimerState(
    val running: Boolean = false,
    val elapsedSeconds: Double = 0.0,
    val laps: List<Double> = emptyList()
)

data class UiMessage(val text: String, val time: Long = System.currentTimeMillis())

@OptIn(ExperimentalCoroutinesApi::class)
class KreedaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = KreedaRepository(KreedaDatabase.get(application).dao())
    private var timerJob: Job? = null
    private var startedAtNanos = 0L
    private var storedNanos = 0L

    val athletes: StateFlow<List<AthleteEntity>> = repository.athletes.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val selectedAthleteId = MutableStateFlow<String?>(null)
    val selectedEvent = MutableStateFlow(AthleticEvent.Sprint100m)
    val classFilter = MutableStateFlow("All")
    val sportFilter = MutableStateFlow("All")
    val timerState = MutableStateFlow(TimerState())
    val message = MutableStateFlow<UiMessage?>(null)

    val selectedHistory: StateFlow<List<TrialEntity>> = selectedAthleteId
        .flatMapLatest { id ->
            id?.let { repository.observeHistory(it) } ?: flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val selectedEventTrials: StateFlow<List<TrialEntity>> = combine(selectedAthleteId, selectedEvent) { id, event ->
        id to event
    }.flatMapLatest { (id, event) ->
        id?.let { repository.observeTrials(it, event) } ?: flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val selectedBadges: StateFlow<List<BadgeEntity>> = selectedAthleteId
        .flatMapLatest { id ->
            id?.let { repository.observeBadges(it) } ?: flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val leaderboard: StateFlow<List<LeaderboardRow>> = combine(selectedEvent, classFilter, sportFilter) { event, cls, sport ->
        Triple(event, cls, sport)
    }.flatMapLatest { (event, cls, sport) ->
        repository.leaderboard(event, cls, sport)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val trend: StateFlow<String> = selectedEventTrials.map { trials ->
        if (trials.size < 2) "Needs more trials"
        else {
            val first = trials.first().performanceValue
            val last = trials.last().performanceValue
            val event = trials.last().event
            val delta = if (event.lowerIsBetter) first - last else last - first
            when {
                delta > 0.05 -> "Improving"
                delta < -0.05 -> "Declining"
                else -> "Plateauing"
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "Needs more trials")

    fun selectAthlete(id: String) {
        selectedAthleteId.value = id
    }

    fun saveAthlete(id: String?, name: String, age: String, classSection: String, sports: String) {
        viewModelScope.launch {
            runCatching {
                repository.saveAthlete(id, name, age.toIntOrNull() ?: 0, classSection, sports, null)
            }.onSuccess {
                message.value = UiMessage("Athlete saved")
            }.onFailure {
                message.value = UiMessage(it.message ?: "Could not save athlete")
            }
        }
    }

    fun deleteAthlete(id: String) {
        viewModelScope.launch {
            repository.deleteAthlete(id)
            if (selectedAthleteId.value == id) selectedAthleteId.value = null
            message.value = UiMessage("Athlete deleted")
        }
    }

    fun startTimer() {
        if (timerState.value.running) return
        startedAtNanos = SystemClock.elapsedRealtimeNanos()
        timerState.value = timerState.value.copy(running = true)
        timerJob = viewModelScope.launch {
            while (true) {
                val elapsed = storedNanos + (SystemClock.elapsedRealtimeNanos() - startedAtNanos)
                timerState.value = timerState.value.copy(elapsedSeconds = elapsed / 1_000_000_000.0)
                delay(10)
            }
        }
    }

    fun stopTimer() {
        if (!timerState.value.running) return
        storedNanos += SystemClock.elapsedRealtimeNanos() - startedAtNanos
        timerJob?.cancel()
        timerState.value = timerState.value.copy(running = false, elapsedSeconds = storedNanos / 1_000_000_000.0)
    }

    fun lapTimer() {
        val current = timerState.value.elapsedSeconds
        timerState.value = timerState.value.copy(laps = timerState.value.laps + current)
    }

    fun resetTimer() {
        timerJob?.cancel()
        startedAtNanos = 0L
        storedNanos = 0L
        timerState.value = TimerState()
    }

    fun saveTimedTrial() {
        val id = selectedAthleteId.value
        if (id == null) {
            message.value = UiMessage("Select an athlete first")
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.saveTrial(id, selectedEvent.value, timerState.value.elapsedSeconds)
                resetTimer()
            }.onSuccess {
                message.value = UiMessage("Trial saved and badges checked")
            }.onFailure {
                message.value = UiMessage(it.message ?: "Could not save trial")
            }
        }
    }

    fun saveDistanceTrial(value: String) {
        val id = selectedAthleteId.value
        if (id == null) {
            message.value = UiMessage("Select an athlete first")
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.saveTrial(id, selectedEvent.value, value.toDoubleOrNull() ?: 0.0)
            }.onSuccess {
                message.value = UiMessage("Distance trial saved")
            }.onFailure {
                message.value = UiMessage(it.message ?: "Could not save trial")
            }
        }
    }

    fun saveBatch(results: Map<String, String>) {
        val parsed = results.mapNotNull { (athleteId, value) ->
            value.toDoubleOrNull()?.takeIf { it > 0.0 }?.let { athleteId to it }
        }.toMap()
        viewModelScope.launch {
            runCatching {
                repository.saveBatch(selectedEvent.value, "demo-teacher", "demo-school", parsed)
            }.onSuccess {
                message.value = UiMessage("Saved ${parsed.size} batch results")
            }.onFailure {
                message.value = UiMessage(it.message ?: "Could not save batch")
            }
        }
    }
}
