package com.abdoxm.mygympal.data.local

import androidx.room.TypeConverter
import com.abdoxm.mygympal.data.model.BodyPart
import com.abdoxm.mygympal.data.model.Day
import com.abdoxm.mygympal.data.model.RoutineExercise
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromDaySet(value: Set<Day>): String {
        return value.joinToString(",") { it.name }
    }

    @TypeConverter
    fun toDaySet(value: String): Set<Day> {
        if (value.isEmpty()) return emptySet()
        return value.split(",").map { Day.valueOf(it) }.toSet()
    }

    @TypeConverter
    fun fromBodyPartSet(value: Set<BodyPart>): String {
        return value.joinToString(",") { it.name }
    }

    @TypeConverter
    fun toBodyPartSet(value: String): Set<BodyPart> {
        if (value.isEmpty()) return emptySet()
        return value.split(",").map { BodyPart.valueOf(it) }.toSet()
    }

    @TypeConverter
    fun fromRoutineExerciseList(value: List<RoutineExercise>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toRoutineExerciseList(value: String): List<RoutineExercise> {
        val listType = object : TypeToken<List<RoutineExercise>>() {}.type
        return gson.fromJson(value, listType)
    }
}
