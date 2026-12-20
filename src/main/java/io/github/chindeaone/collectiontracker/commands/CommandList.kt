package io.github.chindeaone.collectiontracker.commands

import io.github.chindeaone.collectiontracker.utils.Colors
import io.github.chindeaone.collectiontracker.utils.chat.ChatUtils
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.MutableComponent
import kotlin.math.ceil

object CommandList {

    private data class CommandEntry(
        val command: String,
        val description: String
    )

    private data class CommandPage(
        val category: String,
        val color: Int,
        val entries: List<CommandEntry>
    )

    private const val PAGE_SIZE = 10
    private val PAGES = buildPages()

    private fun buildPages(): List<CommandPage> {
        val pages = mutableListOf(
            CommandPage("General", Colors.YELLOW.color, listOf(
                CommandEntry("/sct", "Opens the GUI."),
                CommandEntry("/sct commands", "Shows this message."),
                CommandEntry("/sct commands <page>", "Jumps to a specific commands page."),
                CommandEntry("/sct changelog", "Shows all recent changes to the mod."),
                CommandEntry("/sct faq", "Shows the FAQ."),
                CommandEntry("/sct token", "Requests a new token if one is missing.")
            )),

            CommandPage("Editing", Colors.LIGHT_PURPLE.color, listOf(
                CommandEntry("/sct edit", "Opens the position editor."),
                CommandEntry("/sct edit title", "Opens the title position editor.")
            )),

            CommandPage("Tracking", Colors.DARK_AQUA.color, listOf(
                CommandEntry("/sct track <collection 1> <collection 2> ...", "Tracks one or more collections at once."),
                CommandEntry("/sct track <skill>", "Tracks your skill progress."),
                CommandEntry("/sct stop <collection|skill>", "Stops collection or skill tracking."),
                CommandEntry("/sct pause <collection|skill>", "Pauses collection or skill tracking."),
                CommandEntry("/sct resume <collection|skill>", "Resumes collection or skill tracking."),
                CommandEntry("/sct restart <collection|skill>", "Restarts collection or skill tracking."),
            )),

            CommandPage("Miscellaneous", Colors.BLUE.color, listOf(
                CommandEntry("/sct collections", "Shows all available collections (page 1)."),
                CommandEntry("/sct collections <page | category>", "Jumps to a specific collections page or category."),

                CommandEntry("/sct resetCommissionTracker", "Resets the commissions tracker."),

                CommandEntry("/sct leaderboard", "Opens a custom screen to view the leaderboard for collections and skills."),
                CommandEntry("/sct leaderboard remove <collection|skill>", "Removes a collection or skill from the leaderboard."),
                CommandEntry("/sct milestone", "Opens a custom screen to set your milestones for collections and skills."),
                CommandEntry("/sct milestone remove <collection|skill>", "Removes a collection or skill from the milestones."),
            )),

            CommandPage("Coleweight", Colors.AQUA.color, listOf(
                CommandEntry("/sct cw", "Shows your Coleweight in chat."),
                CommandEntry("/sct cw find [player]", "Shows a player's Coleweight in chat."),
                CommandEntry("/sct cw profile [player]", "Shows a player's Coleweight profile."),
                CommandEntry("/sct cw lb <length>", "Shows the Coleweight leaderboard in chat."),

                CommandEntry("/sct cw track", "Starts Coleweight tracking."),
                CommandEntry("/sct cw pause", "Pauses Coleweight tracking."),
                CommandEntry("/sct cw resume", "Resumes Coleweight tracking."),
                CommandEntry("/sct cw restart", "Restarts Coleweight tracking."),
                CommandEntry("/sct cw stop", "Stops Coleweight tracking."),

                CommandEntry("/sct cw color set <player name> <hex color>", "Sets a custom Coleweight rank color for a player (client side only)."),
                CommandEntry("/sct cw color remove <player name>", "Removes a player's custom Coleweight rank color (client side only)."),
                CommandEntry("/sct cw color set global <hex color>", "Sets your own global Coleweight rank color (available only for the top 10 players in Coleweight)."),

                CommandEntry("/sct timer <set | pause | resume | stop>", "Manages the general timer."),
                CommandEntry("/sct sendTimer", "Sends your current timer in party chat."),
                CommandEntry("/sct stopwatch <start | pause | resume | stop>", "Manages the stopwatch."),
                CommandEntry("/sct sendStopwatch", "Sends your current stopwatch in party chat.")
            )),

            CommandPage("Farming Weight", Colors.GREEN.color, listOf(
                CommandEntry("/sct fw", "Shows your Farming Weight in chat."),
                CommandEntry("/sct fw find [player]", "Shows a player's Farming Weight in chat."),
                CommandEntry("/sct fw profile [player]", "Shows a player's Farming Weight profile."),
                CommandEntry("/sct fw lb <length>", "Shows the Farming Weight leaderboard in chat."),

                CommandEntry("/sct fw color set <player name> <hex color>", "Sets a custom Farming Weight rank color for a player (client side only)."),
                CommandEntry("/sct fw color remove <player name>", "Removes a player's custom Farming Weight rank color (client side only)."),
                CommandEntry("/sct fw color set global <hex color>", "Sets your own global Farming Weight rank color (available only for the top 10 players in Farming Weight).")
            )),

            CommandPage("Rift Weight", Colors.DARK_PURPLE.color, listOf(
                CommandEntry("/sct rw", "Shows your Rift Weight in chat."),
                CommandEntry("/sct rw find [player]", "Shows a player's Rift Weight in chat."),
                CommandEntry("/sct rw profile [player]", "Shows a player's Rift Weight profile."),
                CommandEntry("/sct rw lb <length>", "Shows the Rift Weight leaderboard in chat."),

                CommandEntry("/sct rw color set <player name> <hex color>", "Sets a custom Rift Weight rank color for a player (client side only)."),
                CommandEntry("/sct rw color remove <player name>", "Removes a player's custom Rift Weight rank color (client side only)."),
                CommandEntry("/sct rw color set global <hex color>", "Sets your own global Rift Weight rank color (available only for the top 10 players in Rift Weight).")
            ))
        )

        val configToggleCommands = listOf(
            CommandEntry("/sct toggle miningStats", "Toggles the mining stats overlay."),
            CommandEntry("/sct toggle miningStatsOnlyOnMiningIslands", "Toggles the mining stats overlay in mining islands only."),
            CommandEntry("/sct toggle pickaxeAbility", "Toggles the pickaxe ability display."),
            CommandEntry("/sct toggle pickaxeAbilityOnlyOnMiningIslands", "Toggles the pickaxe ability display in mining islands only."),
            CommandEntry("/sct toggle pickaxeAbilityReadyTitle", "Toggles the pickaxe ability ready title."),
            CommandEntry("/sct toggle pickaxeAbilityExpiredTitle", "Toggles the pickaxe ability expired title."),
            CommandEntry("/sct toggle skyMall", "Toggles Sky Mall overlay."),
            CommandEntry("/sct toggle skyMallOnlyOnMiningIslands", "Toggles Sky Mall overlay in mining islands only."),
            CommandEntry("/sct toggle skyMallChatMessages", "Toggles Sky Mall chat messages."),
            CommandEntry("/sct toggle skyMallTimeLeft", "Toggles Sky Mall time left display."),
            CommandEntry("/sct toggle commissionsOverlay", "Toggles the commissions overlay."),
            CommandEntry("/sct toggle commissionsTracking", "Toggles the commissions tracking sub-overlay."),
            CommandEntry("/sct toggle commissionsKeybinds", "Toggles the commissions keybinds."),
            CommandEntry("/sct toggle consumableTracker", "Toggles the mining consumable tracker."),
            CommandEntry("/sct toggle consumableExpiredTitle", "Toggles the mining consumable expired title."),
            CommandEntry("/sct toggle foragingStats", "Toggles the foraging stats overlay."),
            CommandEntry("/sct toggle foragingStatsOnlyOnForagingIslands", "Toggles the foraging stats overlay in foraging islands only."),
            CommandEntry("/sct toggle axeAbility", "Toggles the axe ability display."),
            CommandEntry("/sct toggle axeAbilityOnlyOnForagingIslands", "Toggles the axe ability display in foraging islands only."),
            CommandEntry("/sct toggle axeAbilityReadyTitle", "Toggles the axe ability ready title."),
            CommandEntry("/sct toggle axeAbilityExpiredTitle", "Toggles the axe ability expired title."),
            CommandEntry("/sct toggle lottery", "Toggles Lottery overlay."),
            CommandEntry("/sct toggle lotteryOnlyOnForagingIslands", "Toggles Lottery overlay in foraging islands only."),
            CommandEntry("/sct toggle lotteryChatMessages", "Toggles Lottery chat messages."),
            CommandEntry("/sct toggle lotteryTimeLeft", "Toggles Lottery time left display."),
            CommandEntry("/sct toggle beekeeper", "Toggles Beekeeper overlay."),
            CommandEntry("/sct toggle beekeeperOnlyOnForagingIslands", "Toggles Beekeeper overlay in foraging islands only."),
            CommandEntry("/sct toggle beekeeperChatMessages", "Toggles Beekeeper chat messages."),
            CommandEntry("/sct toggle beekeeperTimeLeft", "Toggles Beekeeper time left display."),
            CommandEntry("/sct toggle coleweightRankingInChat", "Toggles Coleweight ranking in chat."),
            CommandEntry("/sct toggle coleweightRankInNameTag", "Toggles Coleweight rank in name tag."),
            CommandEntry("/sct toggle coleweightOnlyOnMiningIslands", "Toggles Coleweight rank in name tag in mining islands only."),
            CommandEntry("/sct toggle farmingweightRankingInChat", "Toggles Farmingweight ranking in chat."),
            CommandEntry("/sct toggle farmingweightRankInNameTag", "Toggles Farmingweight rank in name tag."),
            CommandEntry("/sct toggle farmingweightOnlyOnFarmingIslands", "Toggles Farmingweight rank in name tag in farming islands only."),
            CommandEntry("/sct toggle heatmap", "Toggles the heatmap."),
            CommandEntry("/sct toggle collectionLeaderboard", "Toggles the collection leaderboard."),
            CommandEntry("/sct toggle skillLeaderboard", "Toggles the skill leaderboard."),
            CommandEntry("/sct toggle collectionMilestones", "Toggles the collection milestones overlay."),
            CommandEntry("/sct toggle collectionMilestonesTitleNotification", "Toggles the collection milestones title notification."),
            CommandEntry("/sct toggle collectionMilestonesSoundNotification", "Toggles the collection milestones sound notification."),
            CommandEntry("/sct toggle skillMilestones", "Toggles the skill milestones overlay."),
            CommandEntry("/sct toggle skillMilestonesTitleNotification", "Toggles the skill milestones title notification."),
            CommandEntry("/sct toggle skillMilestonesSoundNotification", "Toggles the skill milestones sound notification."),
            CommandEntry("/sct toggle timerNotifier", "Toggles the timer party notifier."),
            CommandEntry("/sct toggle stopwatchNotifier", "Toggles the stopwatch party notifier."),
            CommandEntry("/sct toggle lanternDeployable", "Toggles the lantern deployable overlay."),
            CommandEntry("/sct toggle lanternDeployableTitle", "Toggles the lantern deployable title notification."),
            CommandEntry("/sct toggle lanternDeployableOutOfRangeWarning", "Toggles the lantern deployable out of range warning."),
            CommandEntry("/sct toggle blockEfficiency", "Toggles the block efficiency overlay."),
            CommandEntry("/sct toggle blockEfficiencyCollectionTrackingOnly", "Toggles block efficiency collection tracking only."),
            CommandEntry("/sct toggle blockEfficiencyCustomBlocks", "Toggles the block efficiency custom tracked blocks."),
            CommandEntry("/sct toggle blockEfficiencyShowUptime", "Toggles the block efficiency uptime display."),
            CommandEntry("/sct toggle blockEfficiencyShowTotalBlocks", "Toggles the block efficiency total blocks display."),
            CommandEntry("/sct toggle mineshaftCommissionAlert", "Toggles the mineshaft commission alert for Maniac Slayer and Corpse Looter commissions."),
            CommandEntry("/sct toggle consumableChatNotification", "Toggles the mining consumable chat notification.")
        )

        val totalConfigPages = 1.coerceAtLeast(ceil(configToggleCommands.size / PAGE_SIZE.toDouble()).toInt())
        var pageIndex = 1

        for (i in configToggleCommands.indices step PAGE_SIZE) {
            val end = (i + PAGE_SIZE).coerceAtMost(configToggleCommands.size)
            val sub = configToggleCommands.subList(i, end)
            pages.add(CommandPage("Config Toggles ($pageIndex/$totalConfigPages)", Colors.GRAY.color, sub))
            pageIndex++
        }

        return pages
    }

    fun showCommands(page: Int) {
        val totalPages = PAGES.size
        val page = page.coerceIn(1, totalPages)
        val current = PAGES[page - 1]
        val components = buildComponentsForPage(current)

        ChatUtils.sendCommandPage(current.category, current.color, components, page, totalPages)
    }

    private fun buildComponentsForPage(commandPage: CommandPage): List<MutableComponent> {
        val components: MutableList<MutableComponent> = ArrayList()
        for ((command, description) in commandPage.entries) {
            val comp = Component.literal("◆$command").withColor(commandPage.color)
            comp.withStyle {
                style -> style.withHoverEvent(HoverEvent.ShowText(Component.literal(description).withColor(Colors.YELLOW.color)))

            }
            components.add(comp)
        }
        return components
    }
}
