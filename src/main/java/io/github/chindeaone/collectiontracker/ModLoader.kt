/*
* This kotlin class is derived from the SkyHanni mod.
*/
package io.github.chindeaone.collectiontracker

import com.mojang.blaze3d.systems.RenderSystem
import io.github.chindeaone.collectiontracker.gui.OverlayManager
import io.github.chindeaone.collectiontracker.utils.CommissionUtils
import io.github.chindeaone.collectiontracker.utils.ConfigStateUtils
import io.github.chindeaone.collectiontracker.utils.Hypixel
import io.github.chindeaone.collectiontracker.utils.HypixelUtils
import io.github.chindeaone.collectiontracker.utils.ScoreboardUtils
import io.github.chindeaone.collectiontracker.utils.ability.AbilityUtils
import io.github.chindeaone.collectiontracker.utils.chat.TimeNotifierUtils
import io.github.chindeaone.collectiontracker.utils.chat.ChatListener
import io.github.chindeaone.collectiontracker.utils.hotx.HotmData
import io.github.chindeaone.collectiontracker.utils.hotx.RotatingPerk
import io.github.chindeaone.collectiontracker.utils.inventory.ItemUseUtils
import io.github.chindeaone.collectiontracker.utils.inventory.InventoryListener
import io.github.chindeaone.collectiontracker.utils.parser.ContainerParser
import io.github.chindeaone.collectiontracker.utils.world.deployable.DeployableTracker
import io.github.chindeaone.collectiontracker.utils.parser.ForagingStatsParser
import io.github.chindeaone.collectiontracker.utils.parser.MiningStatsParser
import io.github.chindeaone.collectiontracker.utils.tab.TabData
import io.github.chindeaone.collectiontracker.utils.world.BlockOutline
import io.github.chindeaone.collectiontracker.utils.world.BlockWatcher
import io.github.chindeaone.collectiontracker.utils.render.CustomPipelines
import io.github.chindeaone.collectiontracker.utils.world.DwarvenHeatmap
import io.github.chindeaone.collectiontracker.utils.world.PrecisionMining
import io.github.chindeaone.collectiontracker.utils.render.WorldRenderer
import io.github.chindeaone.collectiontracker.utils.world.BlockEfficiencyUtils
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents
import net.fabricmc.fabric.api.event.player.UseItemCallback
import net.minecraft.client.gui.screens.ChatScreen
import net.minecraft.resources.Identifier
import net.minecraft.world.InteractionResult

object ModLoader: ModInitializer {

    override fun onInitialize() {
        eventRegistration()
        CustomPipelines.register()

        SkyblockCollectionTracker.init()

        OverlayManager.overlayRegistration()

        CommissionUtils.initKeyGuards()
    }

    private fun eventRegistration() {
        ClientTickEvents.END_CLIENT_TICK.register { client ->
            if (client.player == null || client.level == null) return@register

            Hypixel.onClientTick()

            if (!HypixelUtils.isInSkyblock) return@register
            TickDispatcher.onEndClientTick()
        }

        ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> Hypixel.onDisconnect() }

        ClientReceiveMessageEvents.GAME.register { message, actionBar ->
            if (actionBar) return@register

            val text = message.string
            if ("You are AFK. Move around to return from AFK." in text || "You were spawned in Limbo." in text) {
                Hypixel.onSkyblockLeave()
                return@register
            }

            if (!HypixelUtils.isInSkyblock) return@register

            ChatListener.onChatMessage(message)
        }

        ClientReceiveMessageEvents.ALLOW_GAME.register { component, actionBar ->
            if (!HypixelUtils.isInSkyblock) return@register true
            if (actionBar) return@register true

            RotatingPerk.formatRotatingBuffs(component) && HotmData.updateMayhemFromChat(component)
        }

        ClientReceiveMessageEvents.MODIFY_GAME.register { message, actionBar ->
            if (!HypixelUtils.isInSkyblock) return@register message
            if (actionBar) return@register message

            ChatListener.farmingweightHandle(
                ChatListener.coleweightHandle(
                    ChatListener.riftweightHandle(message)
                )
            )
        }

        ClientReceiveMessageEvents.GAME_CANCELED.register { message, actionBar ->
            if (!HypixelUtils.isInSkyblock) return@register
            if (actionBar) return@register

            ChatListener.sacksListener(message)
        }

        UseItemCallback.EVENT.register { player, _, hand ->
            if (!HypixelUtils.isInSkyblock) return@register InteractionResult.PASS

            ItemUseUtils.checkHandItemInteraction(player, hand)
        }

        LevelRenderEvents.END_MAIN.register { context ->
            if (!HypixelUtils.isInSkyblock) return@register
            if (!RenderSystem.isOnRenderThread()) return@register

            try {
                WorldRenderer.prepare()
                BlockOutline.renderWaypoint(context)
                DwarvenHeatmap.render(context)
                PrecisionMining.render(context)
            } finally {
                WorldRenderer.executeDraws()
            }
        }

        val overlayId = Identifier.fromNamespaceAndPath(SkyblockCollectionTracker.MODID, "overlay")
        HudElementRegistry.attachElementBefore(VanillaHudElements.SLEEP, overlayId) { context, _ ->
            // Avoid rendering in editor mode
            if (OverlayManager.isInEditorMode() || !HypixelUtils.isInSkyblock) return@attachElementBefore

            for (overlay in OverlayManager.all()) {
                if (overlay.shouldRender()) {
                    overlay.render(context)
                }
            }
        }

        ScreenEvents.BEFORE_INIT.register { _, screen, _, _ ->
            if (!HypixelUtils.isInSkyblock) return@register

            ContainerParser.onScreenChanged(screen)

            if (screen is ChatScreen) {
                ScreenMouseEvents.allowMouseClick(screen).register { _, event ->
                    for (overlay in OverlayManager.all()) {
                        if (OverlayManager.isCollectionOverlay(overlay))
                            if (overlay.shouldRender() && overlay.handleMouseClick(event.x, event.y))
                                return@register false // consume event
                    }
                    true
                }
            }
        }
    }

    var clientTicks = 0L

    private object TickDispatcher {
        fun onEndClientTick() {
            clientTicks++

            // Call every onTick here
            SkyblockCollectionTracker.onClientTick()
            CommissionUtils.onClientTick()
            TabData.onClientTick()
            BlockWatcher.onClientTick()
            DwarvenHeatmap.onClientTick()
            ScoreboardUtils.onClientTick()
            DeployableTracker.onClientTick()
            InventoryListener.onClientTick()
            ConfigStateUtils.onClientTick()
            ContainerParser.onClientTick()
            MiningStatsParser.onClientTick()
            ForagingStatsParser.onClientTick()
            TimeNotifierUtils.onClientTick()
            AbilityUtils.onClientTick()
            BlockEfficiencyUtils.onClientTick(clientTicks)
        }
    }
}