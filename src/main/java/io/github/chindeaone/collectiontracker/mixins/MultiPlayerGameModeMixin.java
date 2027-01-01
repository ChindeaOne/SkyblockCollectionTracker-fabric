package io.github.chindeaone.collectiontracker.mixins;

import io.github.chindeaone.collectiontracker.tracker.collection.AutoTracker;
import io.github.chindeaone.collectiontracker.utils.HypixelUtils;
import io.github.chindeaone.collectiontracker.utils.MinecraftUtils;
import io.github.chindeaone.collectiontracker.utils.world.BlockEfficiencyUtils;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {

    @Inject(method = "startDestroyBlock", at = @At("HEAD"))
    private void startDestroyBlock(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (MinecraftUtils.INSTANCE.getPlayer() == null) return;
        if (!HypixelUtils.isInSkyblock()) return;

        Level level = MinecraftUtils.INSTANCE.getLevel();
        if (level == null) return;

        BlockState state = level.getBlockState(pos);
        BlockEfficiencyUtils.onStartMining(pos, state);
        AutoTracker.onStartMining(state.getBlock());
    }
}
