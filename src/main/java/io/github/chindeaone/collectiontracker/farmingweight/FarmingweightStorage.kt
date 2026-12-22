package io.github.chindeaone.collectiontracker.farmingweight

data class FarmingweightStorage(
    val weight: Double = 0.0,
    val rank: Int = 0,

    val cropWeight: Map<String, Double> = emptyMap(),
    val bonusWeight: Map<String, Double> = emptyMap(),

    val leaderboard: List<FarmingweightPlayer> = emptyList(),
    val leaderboardRanks: Map<String, Int> = emptyMap(),
    val tempLeaderboard: List<FarmingweightPlayer> = emptyList(),

    val topColors: Map<String, String> = emptyMap()
)

data class FarmingweightPlayer(
    val name: String,
    val weight: Double
)

