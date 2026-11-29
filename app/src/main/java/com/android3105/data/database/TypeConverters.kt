package com.android3105.data.database

import androidx.room.TypeConverter

class Converters {
    companion object {
        @JvmStatic
        @TypeConverter
        fun fromStringList(value: String?): List<String> {
            return value?.let {
                it.substring(1, it.length - 1).split(",").map { it.trim().trim('"') }
            } ?: emptyList()
        }

        @JvmStatic
        @TypeConverter
        fun toStringList(list: List<String>?): String {
            return list?.joinToString(",", "[", "]") { "\"$it\"" } ?: "[]"
        }
    }
}