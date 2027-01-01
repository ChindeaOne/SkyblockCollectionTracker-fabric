package io.github.chindeaone.collectiontracker.tracker.collection

import io.github.chindeaone.collectiontracker.commands.CollectionTracker
import io.github.chindeaone.collectiontracker.config.includeWipedProfiles
import io.github.chindeaone.collectiontracker.config.leaderboardPosition
import io.github.chindeaone.collectiontracker.config.leaderboardPositions
import io.github.chindeaone.collectiontracker.tracker.collection.multi_tracking.MultiTrackingHandler
import io.github.chindeaone.collectiontracker.utils.JsonUtils.jsonInstance
import io.github.chindeaone.collectiontracker.utils.PlayerData
import kotlinx.serialization.Serializable
import java.util.concurrent.ConcurrentHashMap

object LeaderboardManager {
    private val collectionLeaderboards = ConcurrentHashMap<String, List<LeaderboardEntry>>()
    private val currentLeaderboard: List<LeaderboardEntry>
        get() = collectionLeaderboards[currentCollection].orEmpty()
    private val currentCollection: String
        get() = if (MultiTrackingHandler.isMultiTracking) CollectionTracker.leaderboardCollection ?: "" else CollectionTracker.collection
    @Volatile
    private var skillLeaderboards = mutableMapOf<String, List<LeaderboardEntry>>()

    @Serializable
    data class LeaderboardResponse(
        val entries: List<LeaderboardEntryData> = emptyList()
    )

    @Serializable
    data class LeaderboardEntryData(
        val username: String,
        val rank: Int,
        val amount: Long,
        val wiped: Boolean = false
    )

    fun set(collection: String, entries: List<LeaderboardEntry>) {
        collectionLeaderboards[collection] = entries
    }

    fun setSkillLeaderboard(skill: String, entries: List<LeaderboardEntry>) {
        skillLeaderboards[skill.lowercase()] = entries
    }

    private fun getPlayerEntryRaw(amount: Long): LeaderboardEntry? {
        val lb = currentLeaderboard
        if (lb.isEmpty()) {
            return null
        }

        val index = findBinaryIndex(lb, amount)
        if (index < lb.size) {
            return lb[index]
        }

        return null
    }

    fun getPlayerRank(amount: Long): Int {
        val lb = currentLeaderboard
        if (lb.isEmpty()) {
            return -1
        }

        return findBinaryIndex(lb, amount) + 1
    }

    fun getPlayerEntry(skill: String, amount: Long): LeaderboardEntry? {
        val lb = skillLeaderboards.getOrDefault(skill.lowercase(), listOf())
        if (lb.isEmpty()) return null

        val index = findBinaryIndex(lb, amount)
        return if (index < lb.size) lb[index] else null
    }

    fun getPlayerRank(skill: String, amount: Long): Int {
        val lb = skillLeaderboards.getOrDefault(skill.lowercase(), listOf())
        if (lb.isEmpty()) {
            return -1
        }

        return findBinaryIndex(lb, amount) + 1
    }

    private fun getNextRankEntryRaw(amount: Long): LeaderboardEntry? {
        val lb = currentLeaderboard
        if (lb.isEmpty()) {
            return null
        }

        val index = findBinaryIndex(lb, amount)
        if (index > 0) {
            return lb[index - 1]
        }

        return null
    }

    private fun getPreviousRankEntryRaw(amount: Long): LeaderboardEntry? {
        val lb = currentLeaderboard
        if (lb.isEmpty()) {
            return null
        }

        val index = findBinaryIndex(lb, amount)
        if (index < lb.size - 1) {
            return lb[index]
        }

        return null
    }

    private fun getNextRankEntryRaw(skill: String, amount: Long): LeaderboardEntry? {
        val lb = skillLeaderboards.getOrDefault(skill.lowercase(), listOf())
        if (lb.isEmpty()) {
            return null
        }

        val index = findBinaryIndex(lb, amount)
        if (index > 0) {
            return lb[index - 1]
        }

        return null
    }

    private fun  getPreviousRankEntryRaw(skill: String, amount: Long): LeaderboardEntry? {
        val lb = skillLeaderboards.getOrDefault(skill.lowercase(), listOf())
        if (lb.isEmpty()) {
            return null
        }

        val index = findBinaryIndex(lb, amount)
        if (index < lb.size - 1) {
            return lb[index]
        }

        return null
    }

    fun getNextRankEntry(amount: Long): LeaderboardEntry? {
        val lb = currentLeaderboard
        if (lb.isEmpty()) {
            return null
        }

        // Custom position
        if (leaderboardPosition && leaderboardPositions.isNotEmpty()) {
            val position = leaderboardPositions[currentCollection]

            if (position != null) {
                val playerEntry = getPlayerEntryRaw(amount)
                // default if player already passed the goal position
                if (playerEntry != null && playerEntry.rank < position) {
                    return getNextRankEntryRaw(amount)
                }
                return getEntryAtPosition(position)
            }
        }

        // Default
        return getNextRankEntryRaw(amount)
    }

    fun getNextRankEntry(skill: String, amount: Long): LeaderboardEntry? {
        val lb = skillLeaderboards.getOrDefault(skill.lowercase(), listOf())
        if (lb.isEmpty()) {
            return null
        }

        // Custom position
        if (leaderboardPosition && leaderboardPositions.isNotEmpty()) {
            val position = leaderboardPositions[skill.lowercase()]

            if (position != null) {
                val playerEntry = getPlayerEntry(skill, amount)
                // default if player already passed the goal position
                if (playerEntry != null && playerEntry.rank < position) {
                    return getNextRankEntryRaw(skill, amount)
                }
                return getSkillEntryAtPosition(skill, position)
            }
        }

        // Default
        return getNextRankEntryRaw(skill, amount)
    }

    fun getPreviousRankEntry(skill: String, amount: Long): LeaderboardEntry? {
        val lb = skillLeaderboards.getOrDefault(skill.lowercase(), listOf())
        if (lb.isEmpty()) {
            return null
        }

        return getPreviousRankEntryRaw(skill, amount)
    }

    fun getPreviousRankEntry(amount: Long): LeaderboardEntry? {
        val lb = currentLeaderboard
        if (lb.isEmpty()) {
            return null
        }

        return getPreviousRankEntryRaw(amount)
    }

    fun getPlayerRank(): Int {
        return getPlayerRank(TrackingRates.collectionAmount)
    }

    fun getNextRankEntry(): LeaderboardEntry? {
        // Custom position
        if (leaderboardPosition && leaderboardPositions.isNotEmpty()) {
            val position = leaderboardPositions[CollectionTracker.collection]

            if (position != null) {
                val playerEntry = getPlayerEntryRaw(TrackingRates.collectionAmount)
                // default if player already passed the goal position
                if (playerEntry != null && playerEntry.rank < position) {
                    return getNextRankEntryRaw(TrackingRates.collectionAmount)
                }
                return getEntryAtPosition(position)
            }
        }

        // Default
        return getNextRankEntryRaw(TrackingRates.collectionAmount)
    }

    fun getPreviousRankEntry(): LeaderboardEntry? {
        return getPreviousRankEntryRaw(TrackingRates.collectionAmount)
    }

    fun getEntryAtPosition(position: Int): LeaderboardEntry? {
        val lb = currentLeaderboard

        if (lb.isEmpty() || position < 1 || position > lb.size) {
            return null
        }
        return lb[position - 1]
    }

    fun getNextRankEntryForSkill(skill: String, skillXp: Long): LeaderboardEntry? {
        return getNextRankEntry(skill, skillXp)
    }

    fun getPreviousRankEntryForSkill(skill: String, skillXp: Long): LeaderboardEntry? {
        return getPreviousRankEntry(skill, skillXp)
    }

    fun getSkillEntryAtPosition(skill: String, position: Int): LeaderboardEntry? {
        val lb = skillLeaderboards.getOrDefault(skill.lowercase(), listOf())
        if (lb.isEmpty() || position < 1 || position > lb.size) {
            return null
        }
        return lb[position - 1]
    }

    fun findBinaryIndex(lb: List<LeaderboardEntry>, targetAmount: Long): Int {
        var index = lb.binarySearch(
            LeaderboardEntry("", 0, targetAmount, includeWipedProfiles),
            { a, b -> b.amount.compareTo(a.amount) })

        if (index < 0) {
            index = -index - 1
        }
        return index
    }

    fun parseLeaderboard(json: String): List<LeaderboardEntry> =
        jsonInstance.decodeFromString<LeaderboardResponse>(json).entries
            .filterNot { it.username.equals(PlayerData.playerName, ignoreCase = true) }
            .map { (val username, val rank, val amount, val wiped) ->
                LeaderboardEntry(
                    username = username,
                    rank = rank,
                    amount = amount,
                    wiped = includeWipedProfiles && wiped
                )
            }

    fun clear() {
        collectionLeaderboards.clear()
        skillLeaderboards.clear()
    }

    fun isEmpty(): Boolean = currentLeaderboard.isEmpty()
}

data class LeaderboardEntry(
    var username: String,
    var rank: Int,
    var amount: Long,
    var wiped: Boolean
)