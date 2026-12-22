package io.github.chindeaone.collectiontracker.riftweight

data class RiftweightStorage(
    val riftweight: Double = 0.0,
    val rank: Int = 0,

    val breakdown: List<RiftweightEntry> = emptyList(),

    val leaderboard: List<RiftweightPlayer> = emptyList(),
    val leaderboardRanks: Map<String, Int> = emptyMap(),
    val tempLeaderboard: List<RiftweightPlayer> = emptyList(),

    val topColors: Map<String, String> = emptyMap()
)

data class RiftweightEntry(
    val name: String,
    val weight: Double,
    val percent: Double
)

data class RiftweightPlayer(
    val name: String
)