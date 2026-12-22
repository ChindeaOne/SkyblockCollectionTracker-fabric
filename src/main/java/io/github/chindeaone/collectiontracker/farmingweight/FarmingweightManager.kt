package io.github.chindeaone.collectiontracker.farmingweight

import io.github.chindeaone.collectiontracker.utils.JsonUtils.jsonInstance
import kotlinx.serialization.Serializable

object FarmingweightManager {

    @Volatile
    var storage: FarmingweightStorage = FarmingweightStorage()

    @Volatile
    var loadedPlayer: String? = null

    @Serializable
    private data class FarmingweightData(
        val weight: Double? = null,
        val rank: Int? = null,
        val cropWeight: Map<String, Double>? = null,
        val bonusWeight: Map<String, Double>? = null
    )
    @Serializable
    private data class LeaderboardEntryData(
        val username: String = "",
        val weight: Double = 0.0
    )
    @Serializable
    private data class LeaderboardData(
        val entries: List<LeaderboardEntryData> = emptyList()
    )

    fun updateFarmingweightRank(data: String) {
        (val weight, val rank) = jsonInstance.decodeFromString<FarmingweightData>(data)

        storage = storage.copy(
            weight = weight ?: 0.0,
            rank = rank ?: 0
        )
    }

    fun updateFarmingweightData(data: String, playerName: String) {
        (val weight, val rank, val cropWeight, val bonusWeight) = jsonInstance.decodeFromString<FarmingweightData>(data)

        storage = storage.copy(
            weight = weight ?: 0.0,
            rank = rank ?: 0,
            cropWeight = cropWeight.orEmpty(),
            bonusWeight = bonusWeight.orEmpty()
        )

        loadedPlayer = playerName
    }

    fun updateFarmingweightLb(data: String, isTop: Boolean) {
        val list = jsonInstance.decodeFromString<LeaderboardData>(data).entries.map { (val username, val weight) ->
            FarmingweightPlayer(username, weight)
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

    fun updateFarmingweightTopColors(data: String) {
        val colorMap = jsonInstance.decodeFromString<Map<String, String>>(data).mapKeys { it.key.lowercase() }

        storage = storage.copy(
            topColors = colorMap
        )
    }
}
