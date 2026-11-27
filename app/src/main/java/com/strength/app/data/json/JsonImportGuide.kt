package com.strength.app.data.json

/**
 * Guía para crear archivos JSON importables (p. ej. generados por una IA).
 *
 * Debe mantenerse alineada con [JsonModel.kt] (campos y valores por defecto) y con
 * [JsonBackupManager] (validación e importación). Si cambian esos archivos, actualiza también este.
 */
object JsonImportGuide {

    /** Reglas clave que se muestran en pantalla. */
    val KEY_RULES: List<String> = listOf(
        "Para cargar solo plantillas usa \"type\": \"template\" y omite \"sessions\". Es el formato que genera \"Exportar Plantillas\".",
        "\"schemaVersion\" debe ser 1 y \"type\" debe ser \"template\" o \"full_backup\".",
        "Números sin comillas. Los kilos usan punto decimal: 60.0.",
        "Fechas de sesiones y series: milisegundos desde 1970 en UTC, como número entero (no texto).",
        "\"muscleGroup\" en mayúsculas: CHEST, BACK, QUADS, HAMSTRINGS, GLUTES, SHOULDERS, BICEPS, TRICEPS, CALVES, CORE, FULL_BODY, OTHER. Cualquier otro valor se guarda como OTHER.",
        "El \"templateName\" de una sesión debe coincidir exactamente con el \"name\" de una plantilla del mismo archivo.",
        "No incluyas sesiones sin \"finishedAt\": la app las trataría como entrenamiento activo.",
        "Guarda el resultado como archivo .json (UTF-8) e impórtalo con \"Importar archivo JSON...\".",
        "\"Reemplazar todo\" borra todas las sesiones, plantillas y series actuales. Los ejercicios se conservan."
    )

    /** Ejemplo válido de solo plantillas (type "template"), el formato que genera "Exportar Plantillas". */
    val EXAMPLE_TEMPLATE_JSON: String = """
        {
          "schemaVersion": 1,
          "type": "template",
          "exportedAt": "2026-11-21T10:00:00Z",
          "exercises": [
            { "name": "Press Banca", "muscleGroup": "CHEST", "isArchived": false },
            { "name": "Remo con Barra", "muscleGroup": "BACK", "isArchived": false },
            { "name": "Press Militar", "muscleGroup": "SHOULDERS", "isArchived": false },
            { "name": "Sentadilla con Barra", "muscleGroup": "QUADS", "isArchived": false }
          ],
          "templates": [
            {
              "name": "Torso A",
              "sortOrder": 0,
              "exercises": [
                { "name": "Press Banca", "muscleGroup": "CHEST", "restSeconds": 150, "targetSets": 4, "targetRepsMin": 6, "targetRepsMax": 8 },
                { "name": "Remo con Barra", "muscleGroup": "BACK", "restSeconds": 120, "targetSets": 4, "targetRepsMin": 8, "targetRepsMax": 10 },
                { "name": "Press Militar", "muscleGroup": "SHOULDERS", "restSeconds": 120, "targetSets": 3, "targetRepsMin": 8, "targetRepsMax": 12 }
              ]
            },
            {
              "name": "Pierna A",
              "sortOrder": 1,
              "exercises": [
                { "name": "Sentadilla con Barra", "muscleGroup": "QUADS", "restSeconds": 180, "targetSets": 4, "targetRepsMin": 5, "targetRepsMax": 8 }
              ]
            }
          ]
        }
    """.trimIndent()

    /** Ejemplo válido de copia completa (type "full_backup"): plantillas, ejercicios y sesiones. */
    val EXAMPLE_JSON: String = """
        {
          "schemaVersion": 1,
          "type": "full_backup",
          "exportedAt": "2026-11-21T10:00:00Z",
          "exercises": [
            { "name": "Press Banca", "muscleGroup": "CHEST", "isArchived": false },
            { "name": "Sentadilla con Barra", "muscleGroup": "QUADS", "isArchived": false }
          ],
          "templates": [
            {
              "name": "Torso Fuerza",
              "sortOrder": 0,
              "exercises": [
                { "name": "Press Banca", "muscleGroup": "CHEST", "restSeconds": 180, "targetSets": 4, "targetRepsMin": 5, "targetRepsMax": 6 }
              ]
            }
          ],
          "sessions": [
            {
              "name": "Torso Fuerza",
              "templateName": "Torso Fuerza",
              "startedAt": 1795024800000,
              "finishedAt": 1795028700000,
              "notes": "Buena sesión",
              "sets": [
                { "exerciseName": "Press Banca", "muscleGroup": "CHEST", "exerciseOrder": 0, "setOrder": 1, "weightKg": 60.0, "reps": 10, "isWarmup": true, "isCompleted": true, "completedAt": 1795025520000, "rpe": null },
                { "exerciseName": "Press Banca", "muscleGroup": "CHEST", "exerciseOrder": 0, "setOrder": 2, "weightKg": 80.0, "reps": 6, "isWarmup": false, "isCompleted": true, "completedAt": 1795025700000, "rpe": 7.5 },
                { "exerciseName": "Press Banca", "muscleGroup": "CHEST", "exerciseOrder": 0, "setOrder": 3, "weightKg": 82.5, "reps": 5, "isWarmup": false, "isCompleted": true, "completedAt": 1795026240000, "rpe": 8.0 }
              ]
            }
          ]
        }
    """.trimIndent()

    /** Prompt completo para copiar y pegar en una IA, seguido de los datos del usuario. */
    val AI_PROMPT: String = """
        Eres un generador de archivos JSON para la app de entrenamiento de fuerza StrengthApp.
        Tu salida debe ser un JSON válido que la app pueda importar sin errores. Sigue estas reglas exactamente.

        FORMATO GENERAL
        - Un único objeto JSON en UTF-8, sin comentarios, sin comas finales y sin texto antes ni después.
        - Campos de nivel raíz: "schemaVersion": 1 (obligatorio), "type" (obligatorio) y "exportedAt" (obligatorio).
        - "type" puede ser:
          - "template": solo plantillas y ejercicios. Omite "sessions" o déjalo como [].
          - "full_backup": plantillas, ejercicios y sesiones realizadas.
        - "exportedAt": fecha de creación en formato "yyyy-MM-ddTHH:mm:ssZ" (UTC), por ejemplo "2026-11-21T10:00:00Z".

        TIPOS Y VALORES
        - Los números van sin comillas. Los kilos usan punto decimal (60.0, no 60,0).
        - Los booleanos son true o false, sin comillas.
        - Los timestamps ("startedAt", "finishedAt", "completedAt") son números enteros de milisegundos desde el 1 de enero de 1970 en UTC (13 cifras, por ejemplo 1795024800000). Nunca texto con fecha.
        - "finishedAt", "completedAt" y "rpe" pueden ser null. "templateName" puede ser null.
        - "muscleGroup" debe ser exactamente uno de: CHEST, BACK, QUADS, HAMSTRINGS, GLUTES, SHOULDERS, BICEPS, TRICEPS, CALVES, CORE, FULL_BODY, OTHER. Cualquier otro valor (por ejemplo "Pecho") se convierte en OTHER sin avisar.

        EJERCICIOS ("exercises")
        - Cada ejercicio se identifica por su nombre. La app ignora mayúsculas y espacios sobrantes al comparar, así que usa siempre el mismo nombre para el mismo ejercicio.
        - Los campos son "name" (obligatorio), "muscleGroup" (por defecto OTHER) e "isArchived" (por defecto false).
        - Cualquier ejercicio usado en plantillas o series se crea automáticamente si no existe, así que declararlo en "exercises" es opcional.

        PLANTILLAS ("templates")
        - Cada plantilla tiene "name" (obligatorio), "sortOrder" (0, 1, 2...) y "exercises".
        - Cada ejercicio de plantilla tiene "name" (obligatorio), "muscleGroup", "restSeconds" (segundos de descanso, por defecto 120), "targetSets" (series objetivo, por defecto 3), "targetRepsMin" (por defecto 8) y "targetRepsMax" (por defecto 12).
        - El orden de la lista "exercises" es el orden dentro de la plantilla.
        - No repitas nombres de plantilla dentro del mismo archivo.

        SESIONES ("sessions", solo en full_backup)
        - Cada sesión tiene "name" (obligatorio), "templateName" (debe coincidir EXACTAMENTE con el "name" de una plantilla del mismo archivo, o null), "startedAt" (obligatorio), "finishedAt", "notes" (texto, "" si no hay) y "sets".
        - No incluyas sesiones sin "finishedAt": la app las trataría como entrenamiento activo en curso.
        - Si ya existe una sesión con el mismo "name" y "startedAt", el modo Combinar la omite.
        - Cada serie tiene "exerciseName" (obligatorio), "muscleGroup", "exerciseOrder" (orden del ejercicio dentro de la sesión: 0, 1, 2...), "setOrder" (número de serie dentro del ejercicio: 1, 2, 3...), "weightKg" (obligatorio, número), "reps" (obligatorio, entero), "isWarmup" (true si es calentamiento), "isCompleted" (true si se completó), "completedAt" y "rpe" (escala 1 a 10, o null).
        - Las series de calentamiento (isWarmup true) y las no completadas (isCompleted false) no cuentan en las estadísticas. Márcalas correctamente.

        MODOS DE IMPORTACIÓN
        - Combinar: añade datos sin borrar lo existente. Si una plantilla ya existe, se importa como "<nombre> (Importada)".
        - Reemplazar todo (solo full_backup): borra todas las sesiones, plantillas y series actuales. Los ejercicios se conservan.

        ANTES DE RESPONDER, COMPRUEBA
        - El JSON es válido: comillas dobles, sin comas finales, sin comentarios.
        - Cada "templateName" de sesión coincide con un "name" de plantilla del archivo.
        - Cada "muscleGroup" es uno de los valores permitidos.
        - Todos los timestamps son números enteros en milisegundos.

        Devuélveme solo el JSON, dentro de un bloque de código. Si no tengo sesiones, usa "type": "template".

        EJEMPLO SOLO PLANTILLAS (type "template")
    """.trimIndent() + "\n" + EXAMPLE_TEMPLATE_JSON + "\n\nEJEMPLO COPIA COMPLETA (type \"full_backup\")\n" + EXAMPLE_JSON
}
