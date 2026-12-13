package io.github.chindeaone.collectiontracker.utils.world

import io.github.chindeaone.collectiontracker.ModLoader
import io.github.chindeaone.collectiontracker.commands.CollectionTracker
import io.github.chindeaone.collectiontracker.config.blockEfficiencyCollectionTrackingOnly
import io.github.chindeaone.collectiontracker.config.blockEfficiencyCustomBlocks
import io.github.chindeaone.collectiontracker.config.blockEfficiencyIdleTimeThreshold
import io.github.chindeaone.collectiontracker.config.blockTypes
import io.github.chindeaone.collectiontracker.config.categories.mining.BlockEfficiencyConfig.BlockType
import io.github.chindeaone.collectiontracker.config.enableBlockEfficiency
import io.github.chindeaone.collectiontracker.utils.MinecraftUtils
import io.github.chindeaone.collectiontracker.utils.ability.Ability
import io.github.chindeaone.collectiontracker.utils.ability.AbilityUtils
import io.github.chindeaone.collectiontracker.utils.hotx.HotmData
import io.github.chindeaone.collectiontracker.utils.inventory.ItemUtils
import io.github.chindeaone.collectiontracker.utils.parser.AbilityItemParser
import io.github.chindeaone.collectiontracker.utils.parser.MiningStatsParser
import net.minecraft.core.BlockPos
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Block Efficiency design made from combining both POM's and Surveyor's ideas.
 */
object BlockEfficiencyUtils {

    private const val MIN_TICKS = 4
    private const val LATE_TICKS = 10

    private var idealTicks = 0L
    private var actualTicks = 0L
    private var blocksMined = 0
    private var carry = 0.0
    private var lastBreakTick = 0L

    private var targetPos: BlockPos? = null
    private var targetTicks = 0
    private var carryIn = 0.0
    private var progress = 0.0
    private var lastHitTick = 0L
    private var startSpeed = 0
    private var idleTicks = 0L

    private var eventTick = 0L
    private var lastHandItem: Item? = null
    private var lastAbilityActive = false

    val currentEfficiency: Double
        get() {
            val total = actualTicks + idleTicks
            return if (total <= 0L) 1.0 else (idealTicks.toDouble() / total).coerceIn(0.0, 1.0)
        }

    fun onClientTick(tick: Long) {
        if (!enableBlockEfficiency) return

        val player = MinecraftUtils.player
        if (player != null) {
            val handItem = player.mainHandItem.item
            val last = lastHandItem
            if (last == null) lastHandItem = handItem
            else if (handItem != last) {
                lastHandItem = handItem
                eventTick = tick
            }
        }

        val isMSB = HotmData.currentPickaxeAbility == Ability.MINING_SPEED_BOOST
        val abilityActive = AbilityUtils.pickaxeState.isActive
        if (abilityActive != lastAbilityActive && isMSB) {
            lastAbilityActive = abilityActive
            eventTick = tick
        }

        val threshold = (blockEfficiencyIdleTimeThreshold * 20).roundToInt().toLong()

        if (blocksMined > 0 && tick - lastBreakTick > threshold) {
            reset()
            return
        }

        if (blocksMined > 0 && targetPos == null) idleTicks++

        if (targetPos == null) return
        if (MinecraftUtils.gameMode?.isDestroying == true) {
            lastHitTick = tick
            progress += 1.0
        } else if (tick - lastHitTick > LATE_TICKS) {
            clearTarget()
        }
    }

    @JvmStatic
    fun onStartMining(pos: BlockPos, state: BlockState) {
        if (!enableBlockEfficiency) return
        if (targetPos == pos) return

        val stack = MinecraftUtils.player?.mainHandItem ?: return
        if (stack.isEmpty) return

        val tooltips = ItemUtils.getTooltipLines(stack, true)
        val snap = AbilityItemParser.parse(tooltips) ?: return
        if (!snap.isPickaxe) return

        val block = state.block

        if (!shouldTrackBlock(block)) {
            clearTarget()
            return
        }

        if (blockEfficiencyCollectionTrackingOnly && isTrackingAnything() && !isTrackedCollection(block)) {
            clearTarget()
            return
        }

        val hardness = MiningMapping.blockStrength[block] ?: return
        val speed = MiningStatsParser.currentMiningSpeed
        if (speed <= 0) return
        startSpeed = speed
        targetTicks = max(MIN_TICKS, hardness * 30 / speed)

        targetPos = pos
        carryIn = carry
        progress = carry
        lastHitTick = ModLoader.clientTicks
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

    private fun isTrackedCollection(block: Block): Boolean {
        val coll = resolveCollection(block) ?: return false
        if (CollectionTracker.collection == coll) return true

        return CollectionTracker.collectionList.any {
            it == coll || (it == "gemstone" && coll in MiningMapping.gemstoneCollections)
        }
    }

    @JvmStatic
    fun onBlockBreak(pos: BlockPos) {
        if (targetPos != pos) return
        if (!enableBlockEfficiency) {
            clearTarget()
            return
        }

        val destroyed = progress - carryIn
        if (destroyed < MIN_TICKS) {
            clearTarget()
            return
        }

        if (eventTick > MiningStatsParser.miningSpeedUpdatedTick && targetTicks > MIN_TICKS) {
            clearTarget()
            return
        }

        if (targetTicks > MIN_TICKS && MiningStatsParser.currentMiningSpeed != startSpeed) {
            clearTarget()
            return
        }

        val charged = max(MIN_TICKS, ceil(targetTicks - carryIn).toInt())
        idealTicks += charged
        actualTicks += ceil(destroyed).toLong()
        blocksMined++
        carry = (progress - targetTicks).coerceAtLeast(0.0)
        lastBreakTick = ModLoader.clientTicks

        clearTarget()
    }

    fun reset() {
        targetPos = null
        targetTicks = 0
        carryIn = 0.0
        progress = 0.0
        carry = 0.0
        idealTicks = 0
        actualTicks = 0
        blocksMined = 0
        eventTick = 0
        lastHandItem = null
        lastAbilityActive = false
        lastBreakTick = 0
        startSpeed = 0
        idleTicks = 0
    }

    private fun clearTarget() {
        targetPos = null
        targetTicks = 0
        carryIn = 0.0
        startSpeed = 0
    }
}