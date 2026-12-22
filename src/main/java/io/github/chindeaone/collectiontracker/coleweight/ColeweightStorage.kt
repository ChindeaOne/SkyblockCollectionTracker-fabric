package io.github.chindeaone.collectiontracker.coleweight

data class ColeweightStorage(
    val coleweight: Double = 0.0,
    val rank: Int = 0,
    val percentage: Double = 0.0,

    val experience: Map<String, Double> = emptyMap(),
    val powder: Map<String, Double> = emptyMap(),
    val collection: Map<String, Double> = emptyMap(),
    val miscellaneous: Map<String, Double> = emptyMap(),

    val leaderboard: List<ColeweightPlayer> = emptyList(),
    val leaderboardRanks: Map<String, Int> = emptyMap(),
    val tempLeaderboard: List<ColeweightPlayer> = emptyList(),

    val topColors: Map<String, String> = emptyMap()
)

data class ColeweightPlayer(
    val name: String,
    val coleweight: Double
)