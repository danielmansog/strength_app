package com.strength.app.data.local.model

enum class MuscleGroup(val displayName: String) {
    CHEST("Pecho"),
    BACK("Espalda"),
    QUADS("Cuádriceps"),
    HAMSTRINGS("Isquiosurales"),
    GLUTES("Glúteos"),
    SHOULDERS("Hombros"),
    BICEPS("Bíceps"),
    TRICEPS("Tríceps"),
    CALVES("Gemelos"),
    CORE("Core / Abdomen"),
    FULL_BODY("Cuerpo completo"),
    OTHER("Otro");

    companion object {
        fun fromString(value: String): MuscleGroup {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: OTHER
        }
    }
}
