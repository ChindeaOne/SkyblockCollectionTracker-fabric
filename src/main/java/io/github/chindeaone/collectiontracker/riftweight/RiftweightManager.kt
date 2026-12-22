package io.github.chindeaone.collectiontracker.riftweight

import io.github.chindeaone.collectiontracker.utils.JsonUtils.jsonInstance
import kotlinx.serialization.Serializable

object RiftweightManager {

    @Volatile
    var storage: RiftweightStorage = RiftweightStorage()

    @Volatile
    var loadedPlayer: String? = null

    @Serializable
    private data class RiftweightData(
        val weight: Double? = null,
        val rank: Int? = null,
        val breakdown: List<BreakdownData>? = null
    )
    @Serializable
    private data class BreakdownData(
        val name: String,
        val weight: Double,
        val percent: Double
    )
    @Serializable
    private data class LeaderboardEntryData(
        val username: String = ""
    )
    @Serializable
    private data class LeaderboardData(
        val entries: List<LeaderboardEntryData> = emptyList()
    )

    fun updateRiftweight(data: String, playerName: String) {
        (val weight1 = weight, val rank, val breakdown) = jsonInstance.decodeFromString<RiftweightData>(data)

        storage = storage.copy(
            riftweight = weight1 ?: 0.0,
            rank = rank ?: 0,
            breakdown = breakdown.orEmpty().map { (val name, val weight, val percent) ->
                RiftweightEntry(
                    name = name,
                    weight = weight,
                    percent = percent
                )
            }
        )

        loadedPlayer = playerName
    }

    fun updateRiftweightLb(data: String, isTop: Boolean) {
        val list = jsonInstance.decodeFromString<LeaderboardData>(data).entries.map { (val username) ->
            RiftweightPlayer(username)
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
        val colorMap = jsonInstance.decodeFromString<Map<String, String>>(data).mapKeys { it.key.lowercase() }

        storage = storage.copy(
            topColors = colorMap
        )
    }
}