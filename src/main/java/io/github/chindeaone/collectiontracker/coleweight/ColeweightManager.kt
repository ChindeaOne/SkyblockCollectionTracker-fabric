package io.github.chindeaone.collectiontracker.coleweight

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser

object ColeweightManager {

    @Volatile
    var storage: ColeweightStorage = ColeweightStorage()

    @Volatile
    var loadedPlayer: String? = null

    fun updateColeweight(data: String, playerName: String) {
        val root = JsonParser.parseString(data).asJsonObject

        storage = storage.copy(
            coleweight =  root.get("coleweight")?.asFloat ?: 0f,
            rank =  root.get("rank")?.asInt ?: 0,
            percentage = root.get("percentile")?.asFloat ?: 0f,
            experience = parseMap("experience", root),
            powder = parseMap("powder", root),
            collection = parseMap("collection", root),
            miscellaneous = parseMap("miscellaneous", root)
        )

        loadedPlayer = playerName
    }

    fun updateColeweightLb(data: String, isTop: Boolean) {
        val rootElem = JsonParser.parseString(data)
        val entries = rootElem.asJsonObject.getAsJsonArray("entries") ?: JsonArray()

        val list = entries.map { el ->
            val obj = el.asJsonObject
            val name = obj.get("username")?.asString ?: ""
            val cw = obj.get("weight")?.asFloat ?: 0f
            ColeweightPlayer(name, cw)
        }

        storage = if (isTop) {
            storage.copy(
                leaderboard = list,
                leaderboardRanks = list.withIndex().associate {
                    it.value.name.lowercase() to (it.index + 1)
                }
            )
        } else {
            storage.copy(tempLeaderboard = list)
        }
    }

    private fun parseMap(name: String, root: JsonObject): Map<String, Float> {
        if (!root.has(name)) return emptyMap()

        val obj = root.getAsJsonObject(name)
        val entries = mutableMapOf<String, Float>()

        for ((k, v) in obj.entrySet()) {
            entries[k] = v.asFloat
        }
        return entries
    }

    fun updateColeweightTopColors(data: String) {
        val obj = JsonParser.parseString(data).asJsonObject
        val colorMap = mutableMapOf<String, String>()

        for ((name, color) in obj.entrySet()) {
            colorMap[name.lowercase()] = color.asString
        }

        storage = storage.copy(
            topColors = colorMap
        )
    }
}