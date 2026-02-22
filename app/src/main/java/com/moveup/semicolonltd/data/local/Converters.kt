package com.moveup.semicolonltd.data.local

import androidx.room.TypeConverter
import com.moveup.semicolonltd.domain.model.Organizer
import com.moveup.semicolonltd.domain.model.Player
import com.moveup.semicolonltd.domain.model.Playground
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromPlayground(playground: Playground): String {
        return gson.toJson(playground)
    }

    @TypeConverter
    fun toPlayground(playgroundString: String): Playground {
        return gson.fromJson(playgroundString, Playground::class.java)
    }

    @TypeConverter
    fun fromOrganizer(organizer: Organizer): String {
        return gson.toJson(organizer)
    }

    @TypeConverter
    fun toOrganizer(organizerString: String): Organizer {
        return gson.fromJson(organizerString, Organizer::class.java)
    }

    @TypeConverter
    fun fromPlayerList(players: List<Player>): String {
        return gson.toJson(players)
    }

    @TypeConverter
    fun toPlayerList(playersString: String): List<Player> {
        val type = object : TypeToken<List<Player>>() {}.type
        return gson.fromJson(playersString, type)
    }

    @TypeConverter
    fun fromStringList(list: List<String>): String {
        return gson.toJson(list)
    }

    @TypeConverter
    fun toStringList(listString: String): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(listString, type)
    }
}
