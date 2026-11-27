package com.strength.app.data.json

import com.strength.app.data.local.entity.ExerciseEntity
import com.strength.app.data.local.entity.TemplateEntity
import com.strength.app.data.local.entity.TemplateExerciseEntity
import com.strength.app.data.local.entity.WorkoutSessionEntity
import com.strength.app.data.local.entity.WorkoutSetEntity
import com.strength.app.data.local.model.MuscleGroup
import com.strength.app.data.local.relation.TemplateExerciseDetail
import com.strength.app.data.local.relation.TemplateWithExercises
import com.strength.app.data.local.relation.WorkoutSessionWithSets
import com.strength.app.data.local.relation.WorkoutSetWithExercise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JsonImportExportTest {

    private val manager = JsonBackupManager()

    @Test
    fun roundTrip_templateExportAndParse_succeeds() {
        val exercise = ExerciseEntity(id = 1, name = "Press Banca", muscleGroup = MuscleGroup.CHEST)
        val template = TemplateEntity(id = 10, name = "Torso Fuerza", sortOrder = 0)
        val templateExercise = TemplateExerciseEntity(
            id = 100, templateId = 10, exerciseId = 1,
            orderIndex = 0, targetSets = 4, targetRepsMin = 5, targetRepsMax = 6, restSeconds = 180
        )
        val templateWithEx = TemplateWithExercises(
            template = template,
            exercises = listOf(TemplateExerciseDetail(templateExercise = templateExercise, exercise = exercise))
        )

        val exportedJson = manager.exportTemplatesJson(listOf(templateWithEx), listOf(exercise))
        assertTrue(exportedJson.contains("\"type\": \"template\""))
        assertTrue(exportedJson.contains("Torso Fuerza"))
        assertTrue(exportedJson.contains("Press Banca"))

        val parseResult = manager.parseAndValidate(exportedJson)
        assertTrue(parseResult.isSuccess)
        val payload = parseResult.getOrNull()!!

        assertEquals(1, payload.schemaVersion)
        assertEquals("template", payload.type)
        assertEquals(1, payload.templates.size)
        assertEquals("Torso Fuerza", payload.templates[0].name)
        assertEquals(1, payload.templates[0].exercises.size)
        assertEquals("Press Banca", payload.templates[0].exercises[0].name)
        assertEquals(180, payload.templates[0].exercises[0].restSeconds)
    }

    @Test
    fun roundTrip_fullBackupExportAndParse_succeeds() {
        val exercise = ExerciseEntity(id = 1, name = "Sentadilla con Barra", muscleGroup = MuscleGroup.QUADS)
        val template = TemplateEntity(id = 5, name = "Pierna Fuerza", sortOrder = 1)
        val templateExercise = TemplateExerciseEntity(
            id = 50, templateId = 5, exerciseId = 1,
            orderIndex = 0, targetSets = 3, targetRepsMin = 5, targetRepsMax = 5, restSeconds = 180
        )
        val templateWithEx = TemplateWithExercises(
            template = template,
            exercises = listOf(TemplateExerciseDetail(templateExercise = templateExercise, exercise = exercise))
        )

        val session = WorkoutSessionEntity(id = 20, templateId = 5, name = "Pierna Fuerza", startedAt = 1000L, finishedAt = 4000L, notes = "Excelente sesión")
        val set = WorkoutSetEntity(id = 200, sessionId = 20, exerciseId = 1, exerciseOrder = 0, setOrder = 1, weightKg = 120.0, reps = 5, isWarmup = false, isCompleted = true)
        val sessionWithSets = WorkoutSessionWithSets(
            session = session,
            setsWithExercise = listOf(WorkoutSetWithExercise(set = set, exercise = exercise))
        )

        val exportedJson = manager.exportFullBackupJson(
            exercises = listOf(exercise),
            templates = listOf(templateWithEx),
            sessions = listOf(sessionWithSets)
        )

        val parseResult = manager.parseAndValidate(exportedJson)
        assertTrue(parseResult.isSuccess)
        val payload = parseResult.getOrNull()!!

        assertEquals(1, payload.schemaVersion)
        assertEquals("full_backup", payload.type)
        assertEquals(1, payload.exercises.size)
        assertEquals(1, payload.templates.size)
        assertEquals(1, payload.sessions.size)
        assertEquals("Excelente sesión", payload.sessions[0].notes)
        assertEquals(120.0, payload.sessions[0].sets[0].weightKg, 0.001)
        assertEquals(5, payload.sessions[0].sets[0].reps)
    }

    @Test
    fun parseAndValidate_handlesUnknownJsonKeysGracefully() {
        val jsonWithUnknownFields = """
            {
              "schemaVersion": 1,
              "type": "template",
              "exportedAt": "2026-11-20T19:00:00Z",
              "unknownGlobalField": "shouldBeIgnored",
              "exercises": [
                {
                  "name": "Press Militar",
                  "muscleGroup": "SHOULDERS",
                  "isArchived": false,
                  "extraField": 12345
                }
              ],
              "templates": []
            }
        """.trimIndent()

        val parseResult = manager.parseAndValidate(jsonWithUnknownFields)
        assertTrue(parseResult.isSuccess)
        val payload = parseResult.getOrNull()!!
        assertEquals(1, payload.exercises.size)
        assertEquals("Press Militar", payload.exercises[0].name)
    }

    @Test
    fun exerciseNormalization_normalizesProperly() {
        assertEquals("press de banca", ExerciseEntity.normalize("   Press de Banca   "))
        assertEquals("sentadilla hack", ExerciseEntity.normalize("SENTADILLA HACK"))
        assertEquals("curl femoral", ExerciseEntity.normalize("  curl femoral\n"))
    }

    @Test
    fun importGuideExample_isParsableAndUsesValidMuscleGroups() {
        val parseResult = manager.parseAndValidate(JsonImportGuide.EXAMPLE_JSON)
        assertTrue(parseResult.isSuccess)
        val payload = parseResult.getOrNull()!!

        assertEquals("full_backup", payload.type)
        assertEquals(1, payload.templates.size)
        assertEquals(1, payload.sessions.size)
        assertEquals(3, payload.sessions[0].sets.size)

        val validGroups = MuscleGroup.entries.map { it.name }.toSet()
        val usedGroups = payload.exercises.map { it.muscleGroup } +
            payload.templates.flatMap { t -> t.exercises.map { it.muscleGroup } } +
            payload.sessions.flatMap { s -> s.sets.map { it.muscleGroup } }
        assertTrue(usedGroups.all { it in validGroups })
    }

    @Test
    fun importGuideTemplateExample_isParsableAndContainsOnlyTemplates() {
        val parseResult = manager.parseAndValidate(JsonImportGuide.EXAMPLE_TEMPLATE_JSON)
        assertTrue(parseResult.isSuccess)
        val payload = parseResult.getOrNull()!!

        assertEquals("template", payload.type)
        assertEquals(2, payload.templates.size)
        assertTrue(payload.sessions.isEmpty())

        val validGroups = MuscleGroup.entries.map { it.name }.toSet()
        val usedGroups = payload.exercises.map { it.muscleGroup } +
            payload.templates.flatMap { t -> t.exercises.map { it.muscleGroup } }
        assertTrue(usedGroups.all { it in validGroups })
    }

    @Test
    fun parseAndValidate_failsOnUnsupportedSchemaVersionOrMalformedJson() {
        // Unsupported schema version
        val badVersionJson = """
            {
              "schemaVersion": 2,
              "type": "template",
              "exportedAt": "2026-11-20T19:00:00Z"
            }
        """.trimIndent()
        val versionResult = manager.parseAndValidate(badVersionJson)
        assertFalse(versionResult.isSuccess)
        assertTrue(versionResult.exceptionOrNull()!!.message!!.contains("Versión de esquema no soportada"))

        // Invalid type
        val badTypeJson = """
            {
              "schemaVersion": 1,
              "type": "invalid_type",
              "exportedAt": "2026-11-20T19:00:00Z"
            }
        """.trimIndent()
        val typeResult = manager.parseAndValidate(badTypeJson)
        assertFalse(typeResult.isSuccess)
        assertTrue(typeResult.exceptionOrNull()!!.message!!.contains("Tipo de archivo inválido"))

        // Malformed JSON syntax
        val malformedJson = "{ schemaVersion: 1, type: "
        val malformedResult = manager.parseAndValidate(malformedJson)
        assertFalse(malformedResult.isSuccess)
    }
}
