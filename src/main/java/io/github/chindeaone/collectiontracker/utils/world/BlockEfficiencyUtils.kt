package io.github.chindeaone.collectiontracker.utils.world

import io.github.chindeaone.collectiontracker.ModLoader
import io.github.chindeaone.collectiontracker.commands.CollectionTracker
import io.github.chindeaone.collectiontracker.config.blockEfficiencyCollectionTrackingOnly
import io.github.chindeaone.collectiontracker.config.blockEfficiencyCustomBlocks
import io.github.chindeaone.collectiontracker.config.blockEfficiencyIdleTimeThreshold
import io.github.chindeaone.collectiontracker.config.blockTypes
import io.github.chindeaone.collectiontracker.config.categories.mining.BlockEfficiencyConfig.BlockType
import io.github.chindeaone.collectiontracker.config.enableBlockEfficiency
import io.github.chindeaone.collectiontracker.utils.EpochMark
import io.github.chindeaone.collectiontracker.utils.MinecraftUtils
import io.github.chindeaone.collectiontracker.utils.chat.ChatUtils
import io.github.chindeaone.collectiontracker.utils.inventory.ItemUtils
import io.github.chindeaone.collectiontracker.utils.parser.AbilityItemParser
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import kotlin.time.Duration

object BlockEfficiencyUtils {

    private const val TIMEOUT_TICKS = 60L // 3s, about how long progress is kept on blocks

    private var productiveTicks = 0L
    private var lastProductiveTick = 0L
    private var idleTicks = 0L
    private var wastedTicks = 0L
    private var blocksMined = 0
    private var lastBreakTick = 0L
    private var firstBreakTick: EpochMark? = null

    private val targets = ArrayList<Target>(3)

    val currentEfficiency: Double
        get() {
            val total = productiveTicks + idleTicks + wastedTicks
            return if (total <= 0L) 1.0 else (productiveTicks.toDouble() / total).coerceIn(0.0, 1.0)
        }

    val totalBlocks: Int get() = blocksMined

    val uptime: Duration get() = firstBreakTick?.timePassedSince() ?: Duration.ZERO

    fun onClientTick(tick: Long) {
        if (!enableBlockEfficiency) return

        val threshold = (blockEfficiencyIdleTimeThreshold * 20).toLong()
        if (blocksMined > 0 && tick - lastBreakTick > threshold) {
            ChatUtils.sendMessage("§eBlock Efficiency resetting due to inactivity.")
            reset()
            return
        }

        var i = 0
        while (i < targets.size) {
            val target = targets[i]
            if (tick - target.lastHitTick > TIMEOUT_TICKS) {
                forgetTarget(target)
                targets.removeAt(i)
            } else i++
        }

        val current = targets.lastOrNull()
        if (current != null && MinecraftUtils.gameMode?.isDestroying == true) {
            productiveTicks++
            lastProductiveTick = tick
            current.progress += 1.0
            current.lastHitTick = tick
        } else if (blocksMined > 0) {
            val recentlyProductive = tick - lastProductiveTick <= 10L // 5 ticks from break delay, another 5 for reaction time
            if (!MinecraftUtils.options.keyAttack.isDown || !recentlyProductive) {
                idleTicks++
            }
        }
    }

    @JvmStatic
    fun onStartMining(pos: BlockPos, state: BlockState) {
        if (!enableBlockEfficiency) return
        if (targets.any { it.pos == pos }) return

        val stack = MinecraftUtils.player?.mainHandItem ?: return
        if (stack.isEmpty) return

        val tooltips = ItemUtils.getTooltipLines(stack, true)
        val snap = AbilityItemParser.parse(tooltips) ?: return
        if (!snap.isPickaxe) return

        val block = state.block

        if (blockEfficiencyCollectionTrackingOnly && isTrackingAnything()) { // tracking takes priority over block types
            if (!isTrackedCollection(block)) {
                clearTargets()
                return
            }
        } else if (!shouldTrackBlock(block)) {
            clearTargets()
            return
        }

        while (targets.size > 3) {
            forgetTarget(targets.removeFirst())
        }

        targets.add(Target(pos, lastHitTick = ModLoader.clientTicks))
    }

    private fun shouldTrackBlock(block: Block): Boolean {
        if (!blockEfficiencyCustomBlocks) return true

        val blockType = MiningMapping.miningBlockTypePerBlock[block] ?: return false
        val type = when (blockType) {
            "blocks" -> BlockType.BLOCKS
            "ores" -> BlockType.ORES
            "dwarven_metals" -> BlockType.DWARVEN_METALS
            "gemstones" -> BlockType.GEMSTONES
            else -> return false
        }

        return type in blockTypes
    }

    private fun isTrackingAnything() = CollectionTracker.collection.isNotEmpty() || CollectionTracker.collectionList.isNotEmpty()

    private fun resolveCollection(block: Block): String? {
        if (block == Blocks.STONE) {
            return when (IslandTracker.currentMiningIsland) {
                "Crystal Hollows", "Mineshaft" -> "hard stone"
                "Dwarven Mines", "Golemforge", "Deep Caverns", "Hub" -> "cobblestone"
                else -> null
            }
        }

        if (IslandTracker.currentMiningIsland == "Mineshaft" && block in MiningMapping.mineshaftTungstenBlocks) return "tungsten"

        return MiningMapping.collectionPerBlock[block]
    }

    private fun isTrackedCollection(block: Block) =
        CollectionTracker.collection == resolveCollection(block) || isCollectionBlock(block, CollectionTracker.collectionList)

    fun isCollectionBlock(block: Block, collections: List<String>): Boolean {
        val coll = resolveCollection(block) ?: return false

        return collections.any {
            it == coll || (it == "gemstone" && coll in MiningMapping.gemstoneCollections)
        }
    }

    @JvmStatic
    fun onBlockBreak(pos: BlockPos) {
        if (!enableBlockEfficiency) {
            targets.clear()
            return
        }

        val target = targets.firstOrNull { it.pos == pos } ?: return

        if (target.progress >= 1) {
            blocksMined++
            if (blocksMined == 1) firstBreakTick = EpochMark.now()
            lastBreakTick = ModLoader.clientTicks
        }

        targets.remove(target)
    }

    private class Target(val pos: BlockPos, var progress: Double = 0.0, var lastHitTick: Long = 0L)

    private fun clearTargets() {
        for (target in targets) forgetTarget(target)
        targets.clear()
    }

    private fun forgetTarget(target: Target) {
        if (target.progress < 1) return

        val ticks = target.progress.toLong()
        wastedTicks += ticks
    }

    fun reset() {
        targets.clear()
        productiveTicks = 0
        lastProductiveTick = 0
        idleTicks = 0
        wastedTicks = 0
        blocksMined = 0
        lastBreakTick = 0
        firstBreakTick = null
    }
}