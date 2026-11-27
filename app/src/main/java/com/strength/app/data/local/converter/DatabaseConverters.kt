package com.strength.app.data.local.converter

import androidx.room.TypeConverter
import com.strength.app.data.local.model.MuscleGroup

class DatabaseConverters {
    @TypeConverter
    fun fromMuscleGroup(value: MuscleGroup?): String {
        return value?.name ?: MuscleGroup.OTHER.name
    }

    @TypeConverter
    fun toMuscleGroup(value: String?): MuscleGroup {
        return if (value.isNullOrBlank()) MuscleGroup.OTHER else MuscleGroup.fromString(value)
    }
}
