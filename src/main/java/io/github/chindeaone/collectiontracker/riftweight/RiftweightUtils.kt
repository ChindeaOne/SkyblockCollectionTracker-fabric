package io.github.chindeaone.collectiontracker.riftweight

import io.github.chindeaone.collectiontracker.api.riftweight.RiftweightFetcher
import io.github.chindeaone.collectiontracker.config.ConfigHelper
import io.github.chindeaone.collectiontracker.gui.GuiManager
import io.github.chindeaone.collectiontracker.utils.ColorUtils
import io.github.chindeaone.collectiontracker.utils.EpochMark
import io.github.chindeaone.collectiontracker.utils.PlayerData
import io.github.chindeaone.collectiontracker.utils.chat.ChatUtils
import io.github.chindeaone.collectiontracker.utils.toRWRankComponent
import net.minecraft.network.chat.Component
import kotlin.time.Duration.Companion.minutes

object RiftweightUtils {

    private val playerCooldowns = mutableMapOf<String, EpochMark>()
    private var lastPlayer: String? = null
    private val COOLDOWN_DURATION = 5.minutes

    fun getRiftweight(playerName: String = PlayerData.playerName, sendInChat: Boolean = true) {
        if (sendInChat) {
            ChatUtils.sendMessage("§aFetching Riftweight for $playerName ...")

            if (isPlayerCached(playerName)) {
                displayRiftweight(playerName, RiftweightManager.storage)
                return
            }
        }

        RiftweightFetcher.fetchRiftweightData(playerName, PlayerData.playerUUID)
            .thenAccept { body ->
                if (body == null) return@thenAccept

                RiftweightManager.updateRiftweight(body, playerName)

                playerCooldowns[playerName] = EpochMark.now()
                lastPlayer = playerName

                if (sendInChat) {
                    displayRiftweight(playerName, RiftweightManager.storage)
                }
            }
    }

    fun getRiftweightProfile(playerName: String) {
        RiftweightFetcher.fetchRiftweightProfile(playerName, PlayerData.playerUUID).thenAccept { body ->
            if (body == null) return@thenAccept

            RiftweightManager.updateRiftweight(body, playerName)

            playerCooldowns[playerName] = EpochMark.now()
            lastPlayer = playerName
        }
    }

    fun showRiftweightProfile(playerName: String = PlayerData.playerName) {
        getRiftweightProfile(playerName)

        GuiManager.openRiftweightScreen(playerName)
    }

    private fun isPlayerCached(name: String): Boolean {
        val lastFetch = playerCooldowns[name] ?: return false
        return lastPlayer == name && lastFetch.timePassedSince() < COOLDOWN_DURATION
    }

    fun getRiftweightLeaderboard(position: Int) {
        if (position > 1_000) {
            ChatUtils.sendMessage("§cRequested leaderboard length exceeds the maximum limit of 1000.")
            return
        }

        ChatUtils.sendMessage("§aFetching Top $position in Riftweight...")
        RiftweightFetcher.fetchRiftweightLeaderboard()
            .thenAccept { body ->
                if (body == null) return@thenAccept
                RiftweightManager.updateRiftweightLb(body, false)

                displayRiftweightLeaderboard(position)
            }
    }

    private fun displayRiftweight(playerName: String, storage: RiftweightStorage) {
        val isMe = playerName.equals(PlayerData.playerName, ignoreCase = true)
        val rankComponent = getRankComponent(storage.rank, isMe, playerName)

        val fullMessage = Component.empty().append(rankComponent).append(" §b$playerName's Riftweight: ${storage.riftweight}")

        ChatUtils.sendComponent(fullMessage)
    }

    private fun displayRiftweightLeaderboard(position: Int) {
        val leaderboard = RiftweightManager.storage.tempLeaderboard
        val (start, end) = if (position <= 100) {
            0 to minOf(position, leaderboard.size)
        } else {
            val startIndex = minOf(position - 15, leaderboard.size)
            val endIndex = minOf(position + 16, leaderboard.size)
            startIndex to endIndex
        }
        val subList = leaderboard.subList(start, end)

        subList.forEachIndexed { index, entry ->
            val rank = start + index + 1
            val isMe = entry.name.equals(PlayerData.playerName, ignoreCase = true)
            val message = Component.empty()
                .append(getRankComponent(rank, isMe, entry.name))
                .append(" §a${entry.name}")
            ChatUtils.sendComponent(message)
        }
    }

    @JvmStatic
    fun getRankComponent(playerName: String): Component? {
        val leaderboardRank = RiftweightManager.storage.leaderboardRanks[playerName.lowercase()] ?: return null

        return getRankComponent(
            leaderboardRank,
            playerName.equals(PlayerData.playerName, ignoreCase = true),
            playerName
        )
    }

    fun getRankComponent(rank: Int, isMe: Boolean, playerName: String): Component = rank.toRWRankComponent(isMe, playerName)

    fun setPlayerCustomColor(playerName: String, hexColor: String) {
        if (playerName.equals(PlayerData.playerName, ignoreCase = true)) {
            ChatUtils.sendMessage("§cYou cannot set a custom color for yourself like this. Use the feature in `/sct`.")
            return
        }
        ConfigHelper.setRiftweightCustomColor(playerName, hexColor)
        val color: Component = ColorUtils.coloredText(hexColor)
        ChatUtils.sendComponent(Component.empty().append("§aCustom color for ").append(playerName).append("§a set to ").append(color).append("§a."))
    }

    fun removePlayerCustomColor(playerName: String) {
        if (playerName.equals(PlayerData.playerName, ignoreCase = true)) {
            ChatUtils.sendMessage("§cYou cannot remove a custom color for yourself like this. Use the feature in `/sct`.")
            return
        }
        ConfigHelper.removeRiftweightCustomColor(playerName)
        ChatUtils.sendMessage("§aCustom color for $playerName removed.")
    }

    fun setGlobalColor(color: String) {
        val playerName = PlayerData.playerName
        val uuid = PlayerData.playerUUID

        val top10Cw = RiftweightManager.storage.leaderboard.take(10)
        if (top10Cw.none { it.name.equals(playerName, ignoreCase = true) }) {
            ChatUtils.sendMessage("§cYou must be in the top 10 of the Riftweight leaderboard to set a global color.")
            return
        }

        RiftweightFetcher.setGlobalColor(playerName,uuid, color)
            .thenAccept { success ->
                if (success) {
                    ChatUtils.sendComponent(Component.empty().append("§aGlobal color set to ").append(ColorUtils.coloredText(color)).append("."))
                } else {
                    ChatUtils.sendMessage("§cFailed to set global Riftweight color.")
                }
            }
    }
}