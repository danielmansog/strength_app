package com.strength.app.data.json

import androidx.room.withTransaction
import com.strength.app.data.local.AppDatabase
import com.strength.app.data.local.entity.ExerciseEntity
import com.strength.app.data.local.entity.TemplateEntity
import com.strength.app.data.local.entity.TemplateExerciseEntity
import com.strength.app.data.local.entity.WorkoutSessionEntity
import com.strength.app.data.local.entity.WorkoutSetEntity
import com.strength.app.data.local.model.MuscleGroup
import com.strength.app.data.local.relation.TemplateWithExercises
import com.strength.app.data.local.relation.WorkoutSessionWithSets
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class JsonBackupManager(
    private val json: Json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }
) {

    fun formatIsoDate(epochMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date(epochMillis))
    }

    fun exportTemplatesJson(
        templates: List<TemplateWithExercises>,
        allExercises: List<ExerciseEntity>
    ): String {
        val referencedExerciseIds = templates.flatMap { it.exercises.map { te -> te.exercise.id } }.toSet()
        val jsonExercises = allExercises
            .filter { it.id in referencedExerciseIds }
            .map {
                JsonExercise(
                    name = it.name,
                    muscleGroup = it.muscleGroup.name,
                    isArchived = it.isArchived
                )
            }

        val jsonTemplates = templates.map { templateWithEx ->
            JsonTemplate(
                name = templateWithEx.template.name,
                sortOrder = templateWithEx.template.sortOrder,
                exercises = templateWithEx.exercises.sortedBy { it.templateExercise.orderIndex }.map { item ->
                    JsonTemplateExercise(
                        name = item.exercise.name,
                        muscleGroup = item.exercise.muscleGroup.name,
                        restSeconds = item.templateExercise.restSeconds,
                        targetSets = item.templateExercise.targetSets,
                        targetRepsMin = item.templateExercise.targetRepsMin,
                        targetRepsMax = item.templateExercise.targetRepsMax
                    )
                }
            )
        }

        val payload = BackupPayload(
            schemaVersion = 1,
            type = "template",
            exportedAt = formatIsoDate(),
            exercises = jsonExercises,
            templates = jsonTemplates,
            sessions = emptyList()
        )

        return json.encodeToString(BackupPayload.serializer(), payload)
    }

    fun exportFullBackupJson(
        exercises: List<ExerciseEntity>,
        templates: List<TemplateWithExercises>,
        sessions: List<WorkoutSessionWithSets>
    ): String {
        val templateIdToName = templates.associate { it.template.id to it.template.name }

        val jsonExercises = exercises.map {
            JsonExercise(
                name = it.name,
                muscleGroup = it.muscleGroup.name,
                isArchived = it.isArchived
            )
        }

        val jsonTemplates = templates.map { templateWithEx ->
            JsonTemplate(
                name = templateWithEx.template.name,
                sortOrder = templateWithEx.template.sortOrder,
                exercises = templateWithEx.exercises.sortedBy { it.templateExercise.orderIndex }.map { item ->
                    JsonTemplateExercise(
                        name = item.exercise.name,
                        muscleGroup = item.exercise.muscleGroup.name,
                        restSeconds = item.templateExercise.restSeconds,
                        targetSets = item.templateExercise.targetSets,
                        targetRepsMin = item.templateExercise.targetRepsMin,
                        targetRepsMax = item.templateExercise.targetRepsMax
                    )
                }
            )
        }

        val jsonSessions = sessions.map { sessionWithSets ->
            JsonSession(
                name = sessionWithSets.session.name,
                templateName = sessionWithSets.session.templateId?.let { templateIdToName[it] },
                startedAt = sessionWithSets.session.startedAt,
                finishedAt = sessionWithSets.session.finishedAt,
                notes = sessionWithSets.session.notes,
                sets = sessionWithSets.setsWithExercise.sortedWith(
                    compareBy({ it.set.exerciseOrder }, { it.set.setOrder })
                ).map { setWithEx ->
                    JsonWorkoutSet(
                        exerciseName = setWithEx.exercise.name,
                        muscleGroup = setWithEx.exercise.muscleGroup.name,
                        exerciseOrder = setWithEx.set.exerciseOrder,
                        setOrder = setWithEx.set.setOrder,
                        weightKg = setWithEx.set.weightKg,
                        reps = setWithEx.set.reps,
                        isWarmup = setWithEx.set.isWarmup,
                        isCompleted = setWithEx.set.isCompleted,
                        completedAt = setWithEx.set.completedAt,
                        rpe = setWithEx.set.rpe
                    )
                }
            )
        }

        val payload = BackupPayload(
            schemaVersion = 1,
            type = "full_backup",
            exportedAt = formatIsoDate(),
            exercises = jsonExercises,
            templates = jsonTemplates,
            sessions = jsonSessions
        )

        return json.encodeToString(BackupPayload.serializer(), payload)
    }

    fun parseAndValidate(jsonString: String): Result<BackupPayload> {
        return try {
            val payload = json.decodeFromString(BackupPayload.serializer(), jsonString)
            if (payload.schemaVersion != 1) {
                return Result.failure(
                    IllegalArgumentException("Versión de esquema no soportada: ${payload.schemaVersion}. Se requiere versión 1.")
                )
            }
            if (payload.type != "template" && payload.type != "full_backup") {
                return Result.failure(
                    IllegalArgumentException("Tipo de archivo inválido: '${payload.type}'. Se esperaba 'template' o 'full_backup'.")
                )
            }
            Result.success(payload)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Error al procesar el archivo JSON: ${e.localizedMessage}", e))
        }
    }

    suspend fun importPayload(
        database: AppDatabase,
        payload: BackupPayload,
        mode: ImportMode
    ): Result<ImportSummary> {
        return try {
            database.withTransaction {
                val exerciseDao = database.exerciseDao()
                val templateDao = database.templateDao()
                val templateExerciseDao = database.templateExerciseDao()
                val sessionDao = database.workoutSessionDao()
                val setDao = database.workoutSetDao()

                if (mode == ImportMode.REPLACE && payload.type == "full_backup") {
                    setDao.deleteAll()
                    sessionDao.deleteAll()
                    templateDao.deleteAll()
                }

                // 1. Resolve exercises by normalizedName
                val exerciseCache = mutableMapOf<String, Long>()

                suspend fun resolveExerciseId(rawName: String, rawGroup: String, isArchived: Boolean): Long {
                    val normalized = ExerciseEntity.normalize(rawName)
                    exerciseCache[normalized]?.let { return it }

                    val existing = exerciseDao.getByNormalizedName(normalized)
                    if (existing != null) {
                        val incomingGroup = MuscleGroup.fromString(rawGroup)
                        if (existing.muscleGroup == MuscleGroup.OTHER && incomingGroup != MuscleGroup.OTHER) {
                            exerciseDao.update(existing.copy(muscleGroup = incomingGroup))
                        }
                        exerciseCache[normalized] = existing.id
                        return existing.id
                    }

                    val newEntity = ExerciseEntity(
                        name = rawName.trim(),
                        normalizedName = normalized,
                        muscleGroup = MuscleGroup.fromString(rawGroup),
                        isArchived = isArchived
                    )
                    val newId = exerciseDao.insert(newEntity)
                    exerciseCache[normalized] = newId
                    return newId
                }

                // Pre-resolve declared exercises
                for (ex in payload.exercises) {
                    resolveExerciseId(ex.name, ex.muscleGroup, ex.isArchived)
                }

                // 2. Import Templates
                val templateNameToId = mutableMapOf<String, Long>()
                var importedTemplateCount = 0

                for (tmpl in payload.templates) {
                    val existingTmpl = templateDao.getByName(tmpl.name)
                    val finalName = if (existingTmpl != null && mode == ImportMode.MERGE) {
                        "${tmpl.name} (Importada)"
                    } else {
                        tmpl.name
                    }

                    val templateId = templateDao.insert(
                        TemplateEntity(
                            name = finalName,
                            sortOrder = tmpl.sortOrder
                        )
                    )
                    templateNameToId[tmpl.name] = templateId
                    templateNameToId[finalName] = templateId
                    importedTemplateCount++

                    val templateExercises = tmpl.exercises.mapIndexed { index, ex ->
                        val exerciseId = resolveExerciseId(ex.name, ex.muscleGroup, false)
                        TemplateExerciseEntity(
                            templateId = templateId,
                            exerciseId = exerciseId,
                            orderIndex = index,
                            targetSets = ex.targetSets,
                            targetRepsMin = ex.targetRepsMin,
                            targetRepsMax = ex.targetRepsMax,
                            restSeconds = ex.restSeconds
                        )
                    }
                    templateExerciseDao.insertAll(templateExercises)
                }

                // 3. Import Sessions (if full_backup)
                var importedSessionCount = 0
                if (payload.type == "full_backup") {
                    for (session in payload.sessions) {
                        if (mode == ImportMode.MERGE) {
                            val existing = sessionDao.getByNameAndStartedAt(session.name, session.startedAt)
                            if (existing != null) {
                                continue // Avoid duplicates in MERGE mode
                            }
                        }

                        val linkedTemplateId = session.templateName?.let { templateNameToId[it] }

                        val sessionId = sessionDao.insert(
                            WorkoutSessionEntity(
                                templateId = linkedTemplateId,
                                name = session.name,
                                startedAt = session.startedAt,
                                finishedAt = session.finishedAt,
                                notes = session.notes
                            )
                        )
                        importedSessionCount++

                        val setsToInsert = session.sets.map { s ->
                            val exerciseId = resolveExerciseId(s.exerciseName, s.muscleGroup, false)
                            WorkoutSetEntity(
                                sessionId = sessionId,
                                exerciseId = exerciseId,
                                exerciseOrder = s.exerciseOrder,
                                setOrder = s.setOrder,
                                weightKg = s.weightKg,
                                reps = s.reps,
                                isWarmup = s.isWarmup,
                                isCompleted = s.isCompleted,
                                completedAt = s.completedAt,
                                rpe = s.rpe
                            )
                        }
                        setDao.insertAll(setsToInsert)
                    }
                }

                Result.success(
                    ImportSummary(
                        type = payload.type,
                        exerciseCount = exerciseCache.size,
                        templateCount = importedTemplateCount,
                        sessionCount = importedSessionCount
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
