package io.github.chindeaone.collectiontracker.commands

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import io.github.chindeaone.collectiontracker.config.ConfigHelper
import io.github.chindeaone.collectiontracker.utils.chat.ChatUtils
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource

object ConfigCommandRegistry {

    fun register(dispatcher: CommandDispatcher<FabricClientCommandSource>, sct: LiteralArgumentBuilder<FabricClientCommandSource>) {
        sct.then(
            ClientCommands.literal("toggle")
                .then(
                    ClientCommands.literal("miningStats")
                        .executes {
                            val enabled = ConfigHelper.toggleMiningStats()
                            ChatUtils.sendMessage("§eMining stats overlay " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("miningStatsOnlyOnMiningIslands")
                        .executes {
                            val enabled = ConfigHelper.toggleMiningStatsOnlyOnMiningIslands()
                            ChatUtils.sendMessage("§eMining stats overlay in mining islands only " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("pickaxeAbility")
                        .executes {
                            val enabled = ConfigHelper.togglePickaxeAbility()
                            ChatUtils.sendMessage("§ePickaxe ability display " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("pickaxeAbilityOnlyOnMiningIslands")
                        .executes {
                            val enabled = ConfigHelper.togglePickaxeAbilityOnlyOnMiningIslands()
                            ChatUtils.sendMessage("§ePickaxe ability display in mining islands only " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("pickaxeAbilityReadyTitle")
                        .executes {
                            val enabled = ConfigHelper.togglePickaxeAbilityReadyTitle()
                            ChatUtils.sendMessage("§ePickaxe ability ready title "+ if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("pickaxeAbilityExpiredTitle")
                        .executes {
                            val enabled = ConfigHelper.togglePickaxeAbilityExpiredTitle()
                            ChatUtils.sendMessage("§ePickaxe ability expired title "+ if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("skyMall")
                        .executes {
                            val enabled = ConfigHelper.toggleSkyMall()
                            ChatUtils.sendMessage("§eSky Mall " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("skyMallOnlyOnMiningIslands")
                        .executes {
                            val enabled = ConfigHelper.toggleSkyMallOnlyOnMiningIslands()
                            ChatUtils.sendMessage("§eSky Mall in mining islands only " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("skyMallChatMessages")
                        .executes {
                            val enabled = ConfigHelper.toggleSkyMallChatMessages()
                            ChatUtils.sendMessage("§eSky Mall chat messages " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("skyMallTimeLeft")
                        .executes {
                            val enabled = ConfigHelper.toggleSkyMallTimeLeft()
                            ChatUtils.sendMessage("§eSky Mall time left display " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("commissionsOverlay")
                        .executes {
                            val enabled = ConfigHelper.toggleCommissionsOverlay()
                            ChatUtils.sendMessage("§eCommissions overlay " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("commissionsTracking")
                        .executes {
                            val enabled = ConfigHelper.toggleCommissionsTracking()
                            ChatUtils.sendMessage("§eCommissions tracking sub-overlay " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("commissionsKeybinds")
                        .executes {
                            val enabled = ConfigHelper.toggleCommissionsKeybinds()
                            ChatUtils.sendMessage("§eCommissions keybinds " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("consumableTracker")
                        .executes {
                            val enabled = ConfigHelper.toggleConsumableTracker()
                            ChatUtils.sendMessage("§eConsumable tracker " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("consumableExpiredTitle")
                        .executes {
                            val enabled = ConfigHelper.toggleConsumableExpiredTitle()
                            ChatUtils.sendMessage("§eConsumable expired title " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("consumableChatNotification")
                        .executes {
                            val enabled = ConfigHelper.toggleConsumableChatNotification()
                            ChatUtils.sendMessage("§eConsumable chat notification " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )

                // Foraging commands
                .then(
                    ClientCommands.literal("foragingStats")
                        .executes {
                            val enabled = ConfigHelper.toggleForagingStats()
                            ChatUtils.sendMessage("§eForaging stats overlay " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("foragingStatsOnlyOnForagingIslands")
                        .executes {
                            val enabled = ConfigHelper.toggleForagingStatsOnlyOnForagingIslands()
                            ChatUtils.sendMessage("§eForaging stats overlay in foraging islands only " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("axeAbility")
                        .executes {
                            val enabled = ConfigHelper.toggleAxeAbility()
                            ChatUtils.sendMessage("§eAxe ability display " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("axeAbilityOnlyOnForagingIslands")
                        .executes {
                            val enabled = ConfigHelper.toggleAxeAbilityOnlyOnForagingIslands()
                            ChatUtils.sendMessage("§eAxe ability display in foraging islands only " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("axeAbilityReadyTitle")
                        .executes {
                            val enabled = ConfigHelper.toggleAxeAbilityReadyTitle()
                            ChatUtils.sendMessage("§eAxe ability ready title " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("axeAbilityExpiredTitle")
                        .executes {
                            val enabled = ConfigHelper.toggleAxeAbilityExpiredTitle()
                            ChatUtils.sendMessage("§eAxe ability expired title " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("lottery")
                        .executes {
                            val enabled = ConfigHelper.toggleLottery()
                            ChatUtils.sendMessage("§eLottery " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("lotteryOnlyOnForagingIslands")
                        .executes {
                            val enabled = ConfigHelper.toggleLotteryOnlyOnForagingIslands()
                            ChatUtils.sendMessage("§eLottery in foraging islands only " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("lotteryChatMessages")
                        .executes {
                            val enabled = ConfigHelper.toggleLotteryChatMessages()
                            ChatUtils.sendMessage("§eLottery chat messages " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("lotteryTimeLeft")
                        .executes {
                            val enabled = ConfigHelper.toggleLotteryTimeLeft()
                            ChatUtils.sendMessage("§eLottery time left display " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("beekeeper")
                        .executes {
                            val enabled = ConfigHelper.toggleBeekeeper()
                            ChatUtils.sendMessage("§eBeekeeper " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("beekeeperOnlyOnForagingIslands")
                        .executes {
                            val enabled = ConfigHelper.toggleBeekeeperOnlyOnForagingIslands()
                            ChatUtils.sendMessage("§eBeekeeper in foraging islands only " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("beekeeperChatMessages")
                        .executes {
                            val enabled = ConfigHelper.toggleBeekeeperChatMessages()
                            ChatUtils.sendMessage("§eBeekeeper chat messages " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("beekeeperTimeLeft")
                        .executes {
                            val enabled = ConfigHelper.toggleBeekeeperTimeLeft()
                            ChatUtils.sendMessage("§eBeekeeper time left display " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("coleweightRankingInChat")
                        .executes {
                            val enabled = ConfigHelper.toggleColeweightRankingInChat()
                            ChatUtils.sendMessage("§eColeweight ranking in chat " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("coleweightRankInNameTag")
                        .executes {
                            val enabled = ConfigHelper.toggleColeweightRankInNameTag()
                            ChatUtils.sendMessage("§eColeweight rank in name tag " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("coleweightOnlyOnMiningIslands")
                        .executes {
                            val enabled = ConfigHelper.toggleColeweightOnlyOnMiningIslands()
                            ChatUtils.sendMessage("§eColeweight rank in name tag in mining islands only " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("farmingweightRankingInChat")
                        .executes {
                            val enabled = ConfigHelper.toggleFarmingweightRankingInChat()
                            ChatUtils.sendMessage("§eFarmingweight ranking in chat " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("farmingweightRankInNameTag")
                        .executes {
                            val enabled = ConfigHelper.toggleFarmingweightRankInNameTag()
                            ChatUtils.sendMessage("§eFarmingweight rank in name tag " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("farmingweightOnlyOnFarmingIslands")
                        .executes {
                            val enabled = ConfigHelper.toggleFarmingweightOnlyOnFarmingIslands()
                            ChatUtils.sendMessage("§eFarmingweight rank in name tag in farming islands only " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("heatmap")
                        .executes {
                            val enabled = ConfigHelper.toggleHeatmap()
                            ChatUtils.sendMessage("§eHeatmap " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("collectionLeaderboard")
                        .executes {
                            val enabled = ConfigHelper.toggleCollectionLeaderboard()
                            ChatUtils.sendMessage("§eCollection leaderboard " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("skillLeaderboard")
                        .executes {
                            val enabled = ConfigHelper.toggleSkillLeaderboard()
                            ChatUtils.sendMessage("§eSkill leaderboard " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("collectionMilestones")
                        .executes {
                            val enabled = ConfigHelper.toggleCollectionMilestones()
                            ChatUtils.sendMessage("§eCollection milestones " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("collectionMilestonesTitleNotification")
                        .executes {
                            val enabled = ConfigHelper.toggleCollectionMilestonesTitleNotification()
                            ChatUtils.sendMessage("§eCollection milestones title notification " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("collectionMilestonesSoundNotification")
                        .executes {
                            val enabled = ConfigHelper.toggleCollectionMilestonesSoundNotification()
                            ChatUtils.sendMessage("§eCollection milestones sound notification " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("skillMilestones")
                        .executes {
                            val enabled = ConfigHelper.toggleSkillMilestones()
                            ChatUtils.sendMessage("§eSkill milestones " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("skillMilestonesTitleNotification")
                        .executes {
                            val enabled = ConfigHelper.toggleSkillMilestonesTitleNotification()
                            ChatUtils.sendMessage("§eSkill milestones title notification " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("skillMilestonesSoundNotification")
                        .executes {
                            val enabled = ConfigHelper.toggleSkillMilestonesSoundNotification()
                            ChatUtils.sendMessage("§eSkill milestones sound notification " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("timerNotifier")
                        .executes {
                            val enabled = ConfigHelper.toggleTimerNotifier()
                            ChatUtils.sendMessage("§eTimer notifier " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("stopwatchNotifier")
                        .executes {
                            val enabled = ConfigHelper.toggleStopwatchNotifier()
                            ChatUtils.sendMessage("§eStopwatch notifier " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("lanternDeployable")
                        .executes {
                            val enabled = ConfigHelper.toggleLanternDeployable()
                            ChatUtils.sendMessage("§eLantern deployable " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("lanternDeployableTitle")
                        .executes {
                            val enabled = ConfigHelper.toggleLanternDeployableTitle()
                            ChatUtils.sendMessage("§eLantern deployable title notification " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("lanternDeployableOutOfRangeWarning")
                        .executes {
                            val enabled = ConfigHelper.toggleLanternDeployableOutOfRangeWarning()
                            ChatUtils.sendMessage("§eLantern deployable out of range warning " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("blockEfficiency")
                        .executes {
                            val enabled = ConfigHelper.toggleBlockEfficiency()
                            ChatUtils.sendMessage("§eBlock efficiency overlay " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("blockEfficiencyOnlyOnMiningIslands")
                        .executes {
                            val enabled = ConfigHelper.toggleBlockEfficiencyOnlyOnMiningIslands()
                            ChatUtils.sendMessage("§eBlock efficiency overlay in mining islands only " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("blockEfficiencyCollectionTrackingOnly")
                        .executes {
                            val enabled = ConfigHelper.toggleBlockEfficiencyCollectionTrackingOnly()
                            ChatUtils.sendMessage("§eBlock efficiency collection tracking only " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("blockEfficiencyCustomBlocks")
                        .executes {
                            val enabled = ConfigHelper.toggleBlockEfficiencyCustomBlocks()
                            ChatUtils.sendMessage("§eBlock efficiency custom tracked blocks " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("blockEfficiencyShowUptime")
                        .executes {
                            val enabled = ConfigHelper.toggleBlockEfficiencyShowUptime()
                            ChatUtils.sendMessage("§eBlock efficiency uptime display " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("blockEfficiencyShowTotalBlocks")
                        .executes {
                            val enabled = ConfigHelper.toggleBlockEfficiencyShowTotalBlocks()
                            ChatUtils.sendMessage("§eBlock efficiency total blocks display " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
                .then(
                    ClientCommands.literal("mineshaftCommissionAlert")
                        .executes {
                            val enabled = ConfigHelper.toggleMineshaftCommissionAlert()
                            ChatUtils.sendMessage("§eMineshaft commission alert " + if (enabled) "§aenabled." else "§cdisabled.")
                            1
                        }
                )
        )

        dispatcher.register(sct)
    }
}
