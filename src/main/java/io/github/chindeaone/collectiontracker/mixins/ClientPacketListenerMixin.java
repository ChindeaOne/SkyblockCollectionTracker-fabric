package io.github.chindeaone.collectiontracker.mixins;

import io.github.chindeaone.collectiontracker.utils.HypixelUtils;
import io.github.chindeaone.collectiontracker.utils.MinecraftUtils;
import io.github.chindeaone.collectiontracker.utils.ServerTickUtils;
import io.github.chindeaone.collectiontracker.utils.chat.ChatListener;
import io.github.chindeaone.collectiontracker.utils.inventory.InventoryListener;
import io.github.chindeaone.collectiontracker.utils.world.BlockEfficiencyUtils;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {

    @Inject(method = "handleSetTime", at = @At("RETURN"))
    private void sct$onServerTick(ClientboundSetTimePacket packet, CallbackInfo ci) {
        if (!HypixelUtils.isInSkyblock()) return;
        ServerTickUtils.onServerTick(packet.gameTime());
    }

    @Inject(method = "handleLogin", at = @At("RETURN"))
    private void sct$onLogin(ClientboundLoginPacket packet, CallbackInfo ci) {
        ServerTickUtils.reset();
    }

    @Inject(method = "handleSystemChat", at = @At("RETURN"))
    private void sct$onSystemChat(ClientboundSystemChatPacket packet, CallbackInfo ci) {
        ChatListener.skillListener(packet.content().toString());
    }

    @Inject(method = "handleTakeItemEntity", at = @At("HEAD"))
    private void sct$onTakeItemEntity(ClientboundTakeItemEntityPacket packet, CallbackInfo ci) {
        if (!HypixelUtils.isInSkyblock()) return;
        if (!MinecraftUtils.INSTANCE.isSameThread()) return;

        InventoryListener.onItemPickup(packet.getItemId(), packet.getPlayerId());
    }

    @Inject(method = "handleBlockUpdate", at = @At("HEAD"))
    private void sct$onBlockUpdate(ClientboundBlockUpdatePacket packet, CallbackInfo ci) {
        if (!HypixelUtils.isInSkyblock()) return;
        if (!MinecraftUtils.INSTANCE.isSameThread()) return;

        BlockState state = packet.getBlockState();
        if (!state.isAir() && !state.is(Blocks.BEDROCK)) return;

        BlockPos pos = packet.getPos();
        BlockEfficiencyUtils.onBlockBreak(pos);
    }
}
