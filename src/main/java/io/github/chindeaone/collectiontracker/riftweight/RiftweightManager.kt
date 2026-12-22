package io.github.chindeaone.collectiontracker.riftweight

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser

object RiftweightManager {

    @Volatile
    var storage: RiftweightStorage = RiftweightStorage()

    @Volatile
    var loadedPlayer: String? = null

    fun updateRiftweight(data: String, playerName: String) {
        val root = JsonParser.parseString(data).asJsonObject

        storage = storage.copy(
            riftweight = root.get("weight")?.asFloat ?: 0f,
            rank = root.get("rank")?.asInt ?: 0,

            breakdown = parseBreakdown(root)
        )

        loadedPlayer = playerName
    }

    private fun parseBreakdown(root: JsonObject): List<RiftweightEntry> {
        if (!root.has("breakdown")) return emptyList()

        val entries = root.getAsJsonArray("breakdown").map {
            val obj = it.asJsonObject

            RiftweightEntry(
                name = obj.get("name").asString,
                weight = obj.get("weight").asFloat,
                percent = obj.get("percent").asFloat
            )
        }

        return entries
    }

    fun updateRiftweightLb(data: String, isTop: Boolean) {
        val rootElem = JsonParser.parseString(data)
        val entries = rootElem.asJsonObject.getAsJsonArray("entries") ?: JsonArray()

        val list = entries.map { el ->
            val obj = el.asJsonObject
            val name = obj.get("username")?.asString ?: ""
            RiftweightPlayer(name)
        }

        storage = if (isTop) {
            storage.copy(
                leaderboard = list,
                leaderboardRanks = list.withIndex().associate { (val index, val value) ->
                    value.name.lowercase() to (index + 1)
                }
            )
        } else {
            storage.copy(tempLeaderboard = list)
        }
    }

    fun updateRiftweightTopColors(data: String) {
        val obj = JsonParser.parseString(data).asJsonObject
        val colorMap = mutableMapOf<String, String>()

        for ([name, color] in obj.entrySet()) {
            colorMap[name.lowercase()] = color.asString
        }

        storage = storage.copy(
            topColors = colorMap
        )
    }
}