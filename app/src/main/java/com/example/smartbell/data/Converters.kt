package com.example.smartbell.data

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import androidx.room.TypeConverter

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: List<String>): String = gson.toJson(value)

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromPairList(value: List<Pair<String, Boolean>>): String = gson.toJson(value)

    @TypeConverter
    fun toPairList(value: String): List<Pair<String, Boolean>> {
        val type = object : TypeToken<List<Pair<String, Boolean>>>() {}.type
        return gson.fromJson(value, type)
    }
}
