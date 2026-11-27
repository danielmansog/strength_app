package com.strength.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.strength.app.data.local.entity.ExerciseEntity
import com.strength.app.data.local.model.MuscleGroup
import com.strength.app.data.repository.ExerciseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExerciseCatalogViewModel(
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedMuscleGroup = MutableStateFlow<MuscleGroup?>(null)
    val selectedMuscleGroup: StateFlow<MuscleGroup?> = _selectedMuscleGroup.asStateFlow()

    private val _includeArchived = MutableStateFlow(false)
    val includeArchived: StateFlow<Boolean> = _includeArchived.asStateFlow()

    val exercises: StateFlow<List<ExerciseEntity>> =
        combine(
            exerciseRepository.getAllFlow(),
            _searchQuery,
            _selectedMuscleGroup,
            _includeArchived
        ) { all, query, group, incArchived ->
            val normalizedQuery = query.trim().lowercase()
            all.filter { ex ->
                val matchesQuery = normalizedQuery.isEmpty() || ex.normalizedName.contains(normalizedQuery)
                val matchesGroup = group == null || ex.muscleGroup == group
                val matchesArchived = incArchived || !ex.isArchived
                matchesQuery && matchesGroup && matchesArchived
            }.sortedBy { it.name }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectMuscleGroup(group: MuscleGroup?) {
        _selectedMuscleGroup.value = group
    }

    fun toggleIncludeArchived(include: Boolean) {
        _includeArchived.value = include
    }

    fun createExercise(name: String, muscleGroup: MuscleGroup) {
        viewModelScope.launch {
            exerciseRepository.createExercise(name, muscleGroup)
        }
    }

    fun updateExercise(exercise: ExerciseEntity) {
        viewModelScope.launch {
            exerciseRepository.updateExercise(exercise)
        }
    }

    fun setArchived(exerciseId: Long, isArchived: Boolean) {
        viewModelScope.launch {
            exerciseRepository.setArchived(exerciseId, isArchived)
        }
    }
}
