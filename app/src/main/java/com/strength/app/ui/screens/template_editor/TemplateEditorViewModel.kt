package com.strength.app.ui.screens.template_editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.strength.app.data.local.entity.ExerciseEntity
import com.strength.app.data.local.entity.TemplateEntity
import com.strength.app.data.local.entity.TemplateExerciseEntity
import com.strength.app.data.repository.ExerciseRepository
import com.strength.app.data.repository.TemplateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TemplateExerciseItem(
    val exercise: ExerciseEntity,
    val targetSets: Int = 3,
    val targetRepsMin: Int = 8,
    val targetRepsMax: Int = 12,
    val restSeconds: Int = 120
)

class TemplateEditorViewModel(
    private val templateId: Long,
    private val templateRepository: TemplateRepository,
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _templateName = MutableStateFlow("")
    val templateName: StateFlow<String> = _templateName.asStateFlow()

    private val _exerciseItems = MutableStateFlow<List<TemplateExerciseItem>>(emptyList())
    val exerciseItems: StateFlow<List<TemplateExerciseItem>> = _exerciseItems.asStateFlow()

    // Estado inicial para detectar cambios sin guardar
    private var initialName = ""
    private var initialItems: List<TemplateExerciseItem> = emptyList()

    val isNew: Boolean get() = templateId <= 0

    fun hasUnsavedChanges(): Boolean =
        _templateName.value != initialName || _exerciseItems.value != initialItems

    init {
        if (templateId > 0) {
            loadTemplate(templateId)
        }
    }

    private fun loadTemplate(id: Long) {
        viewModelScope.launch {
            val templateWithEx = templateRepository.getWithExercisesById(id) ?: return@launch
            _templateName.value = templateWithEx.template.name
            initialName = templateWithEx.template.name
            _exerciseItems.value = templateWithEx.exercises
                .sortedBy { it.templateExercise.orderIndex }
                .map { item ->
                    TemplateExerciseItem(
                        exercise = item.exercise,
                        targetSets = item.templateExercise.targetSets,
                        targetRepsMin = item.templateExercise.targetRepsMin,
                        targetRepsMax = item.templateExercise.targetRepsMax,
                        restSeconds = item.templateExercise.restSeconds
                    )
                }
            initialItems = _exerciseItems.value
        }
    }

    fun updateTemplateName(name: String) {
        _templateName.value = name
    }

    fun addExercise(exercise: ExerciseEntity) {
        _exerciseItems.value = _exerciseItems.value + TemplateExerciseItem(exercise = exercise)
    }

    fun removeExercise(index: Int) {
        val current = _exerciseItems.value.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            _exerciseItems.value = current
        }
    }

    fun moveUp(index: Int) {
        if (index <= 0) return
        val current = _exerciseItems.value.toMutableList()
        val item = current.removeAt(index)
        current.add(index - 1, item)
        _exerciseItems.value = current
    }

    fun moveDown(index: Int) {
        val current = _exerciseItems.value.toMutableList()
        if (index >= current.lastIndex) return
        val item = current.removeAt(index)
        current.add(index + 1, item)
        _exerciseItems.value = current
    }

    fun updateSets(index: Int, sets: Int) {
        val current = _exerciseItems.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(targetSets = sets.coerceIn(1, 20))
            _exerciseItems.value = current
        }
    }

    fun updateRepsMin(index: Int, min: Int) {
        val current = _exerciseItems.value.toMutableList()
        if (index in current.indices) {
            val safeMin = min.coerceIn(1, 100)
            val currentMax = current[index].targetRepsMax
            current[index] = current[index].copy(
                targetRepsMin = safeMin,
                targetRepsMax = maxOf(safeMin, currentMax)
            )
            _exerciseItems.value = current
        }
    }

    fun updateRepsMax(index: Int, max: Int) {
        val current = _exerciseItems.value.toMutableList()
        if (index in current.indices) {
            val safeMax = max.coerceIn(1, 100)
            val currentMin = current[index].targetRepsMin
            current[index] = current[index].copy(
                targetRepsMin = minOf(currentMin, safeMax),
                targetRepsMax = safeMax
            )
            _exerciseItems.value = current
        }
    }

    fun updateRestSeconds(index: Int, sec: Int) {
        val current = _exerciseItems.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(restSeconds = sec.coerceIn(15, 600))
            _exerciseItems.value = current
        }
    }

    fun save(onSaved: () -> Unit) {
        val name = _templateName.value.trim().ifEmpty { "Nueva Plantilla" }
        val items = _exerciseItems.value

        viewModelScope.launch {
            val templateEntity = TemplateEntity(
                id = templateId,
                name = name,
                sortOrder = 0
            )

            val exerciseEntities = items.mapIndexed { index, item ->
                TemplateExerciseEntity(
                    templateId = templateId,
                    exerciseId = item.exercise.id,
                    orderIndex = index,
                    targetSets = item.targetSets,
                    targetRepsMin = item.targetRepsMin,
                    targetRepsMax = item.targetRepsMax,
                    restSeconds = item.restSeconds
                )
            }

            templateRepository.saveTemplate(templateEntity, exerciseEntities)
            onSaved()
        }
    }
}
