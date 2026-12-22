package io.github.chindeaone.collectiontracker.coleweight

import io.github.chindeaone.collectiontracker.utils.JsonUtils.jsonInstance
import kotlinx.serialization.Serializable

object ColeweightManager {

    @Volatile
    var storage: ColeweightStorage = ColeweightStorage()

    @Volatile
    var loadedPlayer: String? = null

    @Serializable
    data class ColeweightData(
        val coleweight: Double? = null,
        val rank: Int? = null,
        val percentile: Double? = null,
        val experience: Map<String, Double>? = null,
        val powder: Map<String, Double>? = null,
        val collection: Map<String, Double>? = null,
        val miscellaneous: Map<String, Double>? = null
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

    fun updateColeweight(data: String, playerName: String) {
        (val coleweight, val rank, val percentile, val experience, val powder, val collection, val miscellaneous) = jsonInstance.decodeFromString<ColeweightData>(data)

        storage = storage.copy(
            coleweight =  coleweight ?: 0.0,
            rank =  rank ?: 0,
            percentage = percentile ?: 0.0,
            experience = experience.orEmpty(),
            powder = powder.orEmpty(),
            collection = collection.orEmpty(),
            miscellaneous = miscellaneous.orEmpty()
        )

        loadedPlayer = playerName
    }

    fun updateColeweightLb(data: String, isTop: Boolean) {
        val list = jsonInstance.decodeFromString<LeaderboardData>(data).entries.map { (val username, val weight) ->
            ColeweightPlayer(username, weight)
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

    fun updateColeweightTopColors(data: String) {
        val colorMap = jsonInstance.decodeFromString<Map<String, String>>(data).mapKeys { it.key.lowercase() }

        storage = storage.copy(topColors = colorMap)
    }
}