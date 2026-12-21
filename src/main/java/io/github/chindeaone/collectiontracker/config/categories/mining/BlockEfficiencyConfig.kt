package io.github.chindeaone.collectiontracker.config.categories.mining

import com.google.gson.annotations.Expose
import io.github.chindeaone.collectiontracker.config.core.Position
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorBoolean
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorDraggableList
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorSlider
import io.github.notenoughupdates.moulconfig.annotations.ConfigLink
import io.github.notenoughupdates.moulconfig.annotations.ConfigOption

class BlockEfficiencyConfig {
    @Expose
    @ConfigOption(
        name = "Block Efficiency Display",
        desc = "Toggles an overlay to show your block efficiency while mining."
    )
    @ConfigEditorBoolean
    var enableBlockEfficiency: Boolean = false

    @Expose
    @ConfigOption(
        name = "Mining Islands Only",
        desc = "Show the block efficiency overlay only on Mining Islands."
    )
    @ConfigEditorBoolean
    var blockEfficiencyInMiningIslandsOnly: Boolean = false

    @Expose
    @ConfigOption(
        name = "Adapt to Collection Tracking",
        desc = "When tracking one or more collections, track block efficiency only for blocks that contribute to those collections.\n§eNote: This takes priority over the block types below."
    )
    @ConfigEditorBoolean
    var blockEfficiencyCollectionTrackingOnly: Boolean = false

    @Expose
    @ConfigOption(
        name = "Set Block Types",
        desc = "Allows you to customize which block types are tracked for efficiency.\n§eNote: Disabled = all types."
    )
    @ConfigEditorBoolean
    var blockEfficiencyCustomBlocks: Boolean = true

    enum class BlockType(private val text: String) {
        BLOCKS("§9Blocks"),
        DWARVEN_METALS("§aDwarven Metals"),
        ORES("§6Ores"),
        GEMSTONES("§dGemstones");

        override fun toString(): String = text
    }

    @Expose
    @ConfigOption(name = "Block Type", desc = "Select what block types are accounted for efficiency tracking by adding/removing from the list below.")
    @ConfigEditorDraggableList
    val blockTypes = mutableListOf(
        BlockType.BLOCKS,
        BlockType.DWARVEN_METALS,
        BlockType.ORES,
        BlockType.GEMSTONES
    )

    @Expose
    @ConfigOption(
        name = "Show Uptime",
        desc = "Shows how long you've been mining since the last reset."
    )
    @ConfigEditorBoolean
    var blockEfficiencyShowUptime: Boolean = true

    @Expose
    @ConfigOption(
        name = "Show Total Blocks",
        desc = "Shows how many blocks you've mined since the last reset.\n§eNote: Doesn't count blocks affected by Mining Spread."
    )
    @ConfigEditorBoolean
    var blockEfficiencyShowTotalBlocks: Boolean = true

    @Expose
    @ConfigOption(
        name = "Decimal Precision",
        desc = "Adjust the number of decimal places shown in the overlay."
    )
    @ConfigEditorSlider(minValue = 0f, maxValue = 3f, minStep = 1f)
    var blockEfficiencyPrecision: Float = 1f

    @Expose
    @ConfigOption(
        name = "Idle Time Threshold",
        desc = "How much time (in seconds) of inactivity before the overlay resets the efficiency calculation."
    )
    @ConfigEditorSlider(minValue = 0f, maxValue = 300f, minStep = 1f)
    var blockEfficiencyIdleTimeThreshold: Float = 60f

    @Expose
    @ConfigOption(
        name = "Update Interval",
        desc = "How often (in ticks) the overlay updates the efficiency calculation.\n§eNote: 20 ticks = 1 second."
    )
    @ConfigEditorSlider(minValue = 1f, maxValue = 100f, minStep = 1f)
    var blockEfficiencyUpdateInterval: Float = 20f

    @Expose
    @ConfigLink(owner = BlockEfficiencyConfig::class, field = "enableBlockEfficiency")
    var blockEfficiencyPosition: Position = Position(400, 150)
}