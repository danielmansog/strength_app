package com.strength.app.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.strength.app.data.local.entity.WorkoutSetEntity
import com.strength.app.data.local.relation.WorkoutSessionWithSets
import com.strength.app.data.repository.WorkoutRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SessionDetailViewModel(
    private val sessionId: Long,
    private val workoutRepository: WorkoutRepository
) : ViewModel() {

    val sessionWithSets: StateFlow<WorkoutSessionWithSets?> =
        workoutRepository.getSessionWithSetsByIdFlow(sessionId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val hasActiveSession: StateFlow<Boolean> = workoutRepository.getActiveSessionWithSetsFlow()
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    private var notesJob: Job? = null

    fun updateSet(set: WorkoutSetEntity) {
        viewModelScope.launch {
            workoutRepository.updateSet(set)
        }
    }

    fun deleteSet(setId: Long) {
        viewModelScope.launch {
            workoutRepository.deleteSet(setId)
        }
    }

    fun restoreSet(set: WorkoutSetEntity) {
        viewModelScope.launch {
            workoutRepository.restoreSet(set)
        }
    }

    /** Guarda las notas con un pequeño retardo para no escribir en cada pulsación. */
    fun updateNotes(notes: String) {
        notesJob?.cancel()
        notesJob = viewModelScope.launch {
            delay(400L)
            workoutRepository.updateSessionNotes(sessionId, notes)
        }
    }

    fun repeatSession(onStarted: (Long) -> Unit) {
        viewModelScope.launch {
            val id = workoutRepository.startSessionFromPrevious(sessionId)
            if (id > 0) onStarted(id)
        }
    }

    fun saveAsTemplate(name: String, onSaved: () -> Unit) {
        viewModelScope.launch {
            workoutRepository.createTemplateFromSession(sessionId, name)
            onSaved()
        }
    }

    fun deleteSession(onDeleted: () -> Unit) {
        viewModelScope.launch {
            workoutRepository.deleteSession(sessionId)
            onDeleted()
        }
    }
}
