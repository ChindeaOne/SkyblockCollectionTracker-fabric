package io.github.chindeaone.collectiontracker.utils.ability

import io.github.chindeaone.collectiontracker.config.attributeLevel
import io.github.chindeaone.collectiontracker.config.cotfLevel
import io.github.chindeaone.collectiontracker.config.cotmLevel
import io.github.chindeaone.collectiontracker.config.showPickaxeExpiredAbilityTitle
import io.github.chindeaone.collectiontracker.config.showPickaxeReadyAbilityTitle
import io.github.chindeaone.collectiontracker.config.abilityConfirmWindow
import io.github.chindeaone.collectiontracker.utils.EpochMark
import io.github.chindeaone.collectiontracker.utils.MinecraftUtils
import io.github.chindeaone.collectiontracker.utils.TpsUtils
import io.github.chindeaone.collectiontracker.utils.hotx.HotfData
import io.github.chindeaone.collectiontracker.utils.hotx.HotmData
import io.github.chindeaone.collectiontracker.utils.inventory.ItemUtils
import io.github.chindeaone.collectiontracker.utils.parser.AbilityItemParser
import io.github.chindeaone.collectiontracker.utils.render.RenderUtils
import io.github.chindeaone.collectiontracker.utils.world.IslandTracker
import io.github.chindeaone.collectiontracker.utils.world.MiningMapping
import net.minecraft.network.chat.Component
import kotlin.collections.contains
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

object AbilityUtils {

    enum class AbilityType {
        PICKAXE,
        AXE
    }

    data class AbilitySnapshot (
        val abilityType: AbilityType,
        val fuelTank: FuelTank?,
        val hasBlueCheesePart: Boolean,
    ) {
        val isPickaxe: Boolean get() = abilityType == AbilityType.PICKAXE
        val isAxe: Boolean get() = abilityType == AbilityType.AXE
    }

    enum class FallbackType {
        READY,
        EXPIRED,
        COOLDOWN,
        USED,
        CHANGED
    }

    enum class FuelTank(val cooldownReduction: Double) {
        MITHRIL(0.02),
        TITANIUM(0.04),
        GEMSTONE(0.06),
        PERFECTLY_CUT(0.10)
    }

    private class PendingConfirmation(
        val useTime: EpochMark,
        val confirmUntil: EpochMark,
        val snap: AbilitySnapshot? = null,
        var rolledBack: Boolean = false
    )

    private var pendingPickaxeConfirmation: PendingConfirmation? = null
    private var pendingAxeConfirmation: PendingConfirmation? = null
    private var lastPickaxeUseTime: EpochMark? = null
    private var lastAxeUseTime: EpochMark? = null

    val pickaxeState = AbilityState()
    val axeState = AbilityState()

    val finalPickaxeCooldown: Double get() = pickaxeState.cooldownSeconds
    val finalPickaxeDuration: Double get() = pickaxeState.durationSeconds
    val finalAxeCooldown: Double get() = axeState.cooldownSeconds
    val finalAxeDuration: Double get() = axeState.durationSeconds
    val maxPickaxeCooldown: Duration get() = pickaxeState.maxCooldown
    val maxPickaxeDuration: Duration get() = pickaxeState.maxDuration
    val maxAxeCooldown: Duration get() = axeState.maxCooldown
    val maxAxeDuration: Duration get() = axeState.maxDuration

    private var lastTooltips: List<String> = emptyList()

    private var lastPickaxeSnapshot: AbilitySnapshot? = null

    private var expiredTitleShown = true
    private var readyTitleShown = true

    fun getPickaxeEffectiveLevel(cotmLevel: Int, hasBlegg: Boolean): Int {
        val baseLevel = cotmLevel.coerceIn(1, 2)
        return if (hasBlegg) baseLevel + 1 else baseLevel
    }

    fun getAxeEffectiveLevel(cotfLevel: Int): Int {
        return cotfLevel.coerceIn(1, 2)
    }

    fun calculatePickaxeAbilityReduction(
        baseCooldown: Duration,
        snap: AbilitySnapshot
    ): Duration {
        var multiplier = 1.0

        // Fuel Tank
        if (snap.fuelTank != null) {
            multiplier *= (1.0 - (snap.fuelTank.cooldownReduction))
        }

        if (attributeLevel > 0) {
            multiplier *= (1.0 - attributeLevel / 100f)
        }

        // Sky Mall
        if (HotmData.isSkyMallCooldown && MiningMapping.miningIslands.contains(IslandTracker.currentMiningIsland)) {
            multiplier *= if (HotmData.currentPickaxeAbility == Ability.PICKOBULUS) 0.76 else 0.8 // apparently it's more for pickobulus
        }

        // Mayhem cooldown reduction
        if (IslandTracker.currentMiningIsland == "Mineshaft" && HotmData.isMayhemCooldown) {
            multiplier *= 0.75
        }

        val finalDuration = (baseCooldown.inWholeSeconds.toDouble() * multiplier).coerceAtLeast(0.0)
        return finalDuration.seconds
    }

    fun onClientTick() {
        updateAbilityTitles()
        sweepPendingConfirmations()

        // only for MSB
        if (!pickaxeState.isActive || HotmData.currentPickaxeAbility != Ability.MINING_SPEED_BOOST) return

        val player = MinecraftUtils.player ?: return
        val stack = player.mainHandItem

        val tooltips = if (stack.isEmpty) emptyList() else ItemUtils.getTooltipLines(stack, true)

        if (tooltips != lastTooltips) {
            lastTooltips = tooltips
            handleItemChange(tooltips)
        }
    }

    private fun handleItemChange(tooltips: List<String>) {
        val parsedSnap = AbilityItemParser.parse(tooltips)
        if (parsedSnap?.isPickaxe == true) lastPickaxeSnapshot = parsedSnap

        if (pickaxeState.isActive) {
            val hasBlegg = parsedSnap?.hasBlueCheesePart ?: false
            val effectiveLevel = getPickaxeEffectiveLevel(cotmLevel, hasBlegg)

            val newDuration = Ability.MINING_SPEED_BOOST.getDuration(effectiveLevel)

            pickaxeState.updateDuration(newDuration)
        }
    }

    private fun updateAbilityTitles() {
        val abilityName = HotmData.currentPickaxeAbility.abilityName
        val cooldown = finalPickaxeCooldown
        val duration = finalPickaxeDuration

        if (duration > 0) {
            expiredTitleShown = false
            readyTitleShown = false
        }

        if (duration == 0.0) {
            if (showPickaxeExpiredAbilityTitle && !expiredTitleShown && cooldown > 0 && (abilityName != "Pickobulus")) {
                val titleExpired = "§6[§3§kd§6] §b§l$abilityName §cExpired! §6[§3§kd§6]"
                RenderUtils.showTitle(Component.literal(titleExpired))
                expiredTitleShown = true
            }

            if (cooldown <= 0) {
                if (showPickaxeReadyAbilityTitle && !readyTitleShown) {
                    val titleReady = "§6[§3§kd§6] §b§l$abilityName §6[§3§kd§6]"
                    RenderUtils.showTitle(Component.literal(titleReady))
                    readyTitleShown = true
                }
            } else {
                readyTitleShown = false
            }
        }
    }

    fun onItemUse(snap: AbilitySnapshot?) {
        if (snap == null) return

        val now = EpochMark.now()
        if (snap.isPickaxe && pickaxeState.isReady) {
            lastPickaxeSnapshot = snap
            triggerPickaxeAbility(snap)
            pendingPickaxeConfirmation = PendingConfirmation(now, now + confirmWindow(), snap)
        } else if (snap.isAxe && axeState.isReady) {
            triggerAxeAbility()
            pendingAxeConfirmation = PendingConfirmation(now, now + confirmWindow())
        }
    }

    fun onChatFallback(
        name: String? = null,
        type: String? = null,
        time: Int? = null,
        fallbackType: FallbackType
    ) {
        when (fallbackType) {
            FallbackType.COOLDOWN -> {
                val abilityType = type ?: return
                val ability = if (abilityType == "Axe") {
                    HotfData.currentAxeAbility
                } else {
                    HotmData.currentPickaxeAbility
                }

                syncCooldown(type, ability, time!!)
            }

            else -> {
                val abilityName = name ?: return
                val ability = Ability.fromName(abilityName) ?: return

                if (ability.pickaxeAbility) {
                    if (HotmData.currentPickaxeAbility != ability) {
                        HotmData.currentPickaxeAbility = ability
                    }

                    when (fallbackType) {
                        FallbackType.READY -> {
                            val lastUse = lastPickaxeUseTime
                            if (lastUse != null && lastUse.timePassedSince() <= confirmWindow()) return

                            val pending = pendingPickaxeConfirmation
                            if (pending != null && !pending.rolledBack) return

                            if (pickaxeState.isActive) return
                            if (!pickaxeState.isReady) pickaxeState.reset()
                        }

                        FallbackType.EXPIRED -> {
                            if (pickaxeState.isActive) {
                                pickaxeState.syncCooldownOnExpired()
                            }
                        }

                        FallbackType.USED -> {
                            val now = EpochMark.now()

                            val pending = pendingPickaxeConfirmation
                            if (pending != null) {
                                pendingPickaxeConfirmation = null
                                if (!pending.rolledBack) {
                                    lastPickaxeUseTime = now
                                } else {
                                    val snap = pending.snap ?: return
                                    triggerPickaxeAbility(snap, start = pending.useTime)
                                    lastPickaxeUseTime = pending.useTime
                                }
                            } else if (!pickaxeState.isActive) {
                                val snap = parseCurrentPickaxeSnapshot() ?: lastPickaxeSnapshot ?: return
                                triggerPickaxeAbility(snap, forced = true)
                                lastPickaxeUseTime = now
                            }
                        }

                        FallbackType.CHANGED -> {
                            HotmData.currentPickaxeAbility = ability // why not
                        }
                    }
                } else if (ability.axeAbility) {
                    if (HotfData.currentAxeAbility != ability) {
                        HotfData.currentAxeAbility = ability
                    }

                    when (fallbackType) {
                        FallbackType.READY -> {
                            val lastUse = lastAxeUseTime
                            if (lastUse != null && lastUse.timePassedSince() <= confirmWindow()) return

                            val pending = pendingAxeConfirmation
                            if (pending != null && !pending.rolledBack) return

                            if (axeState.isActive) return
                            if (!axeState.isReady) axeState.reset()
                        }

                        FallbackType.EXPIRED -> {
                            if (axeState.isActive) {
                                axeState.syncCooldownOnExpired()
                            }
                        }

                        FallbackType.USED -> {
                            val now = EpochMark.now()

                            val pending = pendingAxeConfirmation
                            if (pending != null) {
                                pendingAxeConfirmation = null
                                if (!pending.rolledBack) {
                                    lastAxeUseTime = now
                                } else {
                                    triggerAxeAbility(forced = true, start = pending.useTime)
                                    lastAxeUseTime = pending.useTime
                                }
                            } else if (!axeState.isActive) {
                                triggerAxeAbility(forced = true)
                                lastAxeUseTime = now
                            }
                        }

                        FallbackType.CHANGED -> {
                            HotfData.currentAxeAbility = ability
                        }
                    }
                }
            }
        }
    }

    fun triggerPickaxeAbility(snap: AbilitySnapshot, forced: Boolean = false, start: EpochMark? = null) {
        if (!forced && !pickaxeState.isReady) return

        val ability = HotmData.currentPickaxeAbility
        if (ability == Ability.UNKNOWN || !ability.pickaxeAbility) return

        val effectiveLevel = getPickaxeEffectiveLevel(cotmLevel, snap.hasBlueCheesePart)
        val baseCooldown = ability.getCooldown(effectiveLevel)
        val finalCooldown = calculatePickaxeAbilityReduction(baseCooldown, snap)
        val duration = ability.getDuration(effectiveLevel)

        if (start != null) pickaxeState.start(duration, finalCooldown, start)
        else pickaxeState.start(duration, finalCooldown)
    }

    fun triggerAxeAbility(forced: Boolean = false, start: EpochMark? = null) {
        if (!forced && !axeState.isReady) return

        val ability = HotfData.currentAxeAbility
        if (ability == Ability.UNKNOWN || !ability.axeAbility) return

        val effectiveLevel = getAxeEffectiveLevel(cotfLevel)
        val cooldown = ability.getCooldown(effectiveLevel)
        val duration = ability.getDuration(effectiveLevel)

        if (start != null) axeState.start(duration, cooldown, start)
        else axeState.start(duration, cooldown)
    }

    fun syncCooldown(type: String, ability: Ability, timeSeconds: Int) {
        when (type) {
            "Pickaxe" -> if (ability != Ability.PICKOBULUS) pickaxeState.syncCooldown(timeSeconds)
            "Axe" -> axeState.syncCooldown(timeSeconds)
        }
    }

    private fun confirmWindow(): Duration {
        val base = abilityConfirmWindow.toDouble()
        if (TpsUtils.isStalled) return base.seconds

        val factor = TpsUtils.lagFactor.coerceIn(1.0, 5.0)
        return (base * factor).seconds
    }

    private fun parseCurrentPickaxeSnapshot(): AbilitySnapshot? {
        val stack = MinecraftUtils.player?.mainHandItem ?: return null
        if (stack.isEmpty) return null

        val snap = AbilityItemParser.parse(ItemUtils.getTooltipLines(stack, true)) ?: return null
        return snap.takeIf { it.isPickaxe }?.also { lastPickaxeSnapshot = it }
    }

    private fun sweepPendingConfirmations() {
        val now = EpochMark.now()

        pendingPickaxeConfirmation?.let { p ->
            when {
                !p.rolledBack && now > p.confirmUntil -> { pickaxeState.rollback(); p.rolledBack = true }
                p.rolledBack && now > p.confirmUntil + 2.seconds -> pendingPickaxeConfirmation = null
            }
        }

        pendingAxeConfirmation?.let { p ->
            when {
                !p.rolledBack && now > p.confirmUntil -> { axeState.rollback(); p.rolledBack = true }
                p.rolledBack && now > p.confirmUntil + 2.seconds -> pendingAxeConfirmation = null
            }
        }
    }

    fun resetPickaxeAbilities() {
        pickaxeState.reset()
    }
}