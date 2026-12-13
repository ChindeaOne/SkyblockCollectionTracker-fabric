package io.github.chindeaone.collectiontracker.config.categories

import com.google.gson.annotations.Expose
import io.github.chindeaone.collectiontracker.config.categories.coleweight.ColeweightConfig
import io.github.chindeaone.collectiontracker.config.categories.mining.BlockEfficiencyConfig
import io.github.chindeaone.collectiontracker.config.categories.mining.hotm.HotmConfig
import io.github.chindeaone.collectiontracker.config.categories.mining.LanternDeployableConfig
import io.github.chindeaone.collectiontracker.config.categories.mining.ConsumableConfig
import io.github.chindeaone.collectiontracker.config.categories.mining.routes.MiningRoutesConfig
import io.github.chindeaone.collectiontracker.config.categories.overlay.CommissionsConfig
import io.github.chindeaone.collectiontracker.config.categories.overlay.MiningStatsConfig
import io.github.notenoughupdates.moulconfig.annotations.Accordion
import io.github.notenoughupdates.moulconfig.annotations.Category
import io.github.notenoughupdates.moulconfig.annotations.ConfigOption

class Mining {
    @Expose
    @ConfigOption(name = "Coleweight", desc = "")
    @Accordion
    var coleweightConfig: ColeweightConfig = ColeweightConfig()

    @Expose
    @ConfigOption(name = "Commissions", desc = "")
    @Accordion
    var commissionsConfig: CommissionsConfig = CommissionsConfig()

    @Expose
    @ConfigOption(name = "Mining Stats Overlay", desc = "")
    @Accordion
    var miningStatsConfig: MiningStatsConfig = MiningStatsConfig()

    @Expose
    @ConfigOption(name = "HotM Perks", desc = "")
    @Accordion
    var hotmConfig: HotmConfig = HotmConfig()

    @Expose
    @Category(name = "Mining Routes", desc = "")
    var miningRoutesConfig: MiningRoutesConfig = MiningRoutesConfig()

    @Expose
    @ConfigOption(name = "Lantern Deployable", desc = "")
    @Accordion
    var lanternDeployableConfig: LanternDeployableConfig = LanternDeployableConfig()

    @Expose
    @ConfigOption(name = "Mining Consumable", desc = "")
    @Accordion
    var consumableConfig: ConsumableConfig = ConsumableConfig()

    @Expose
    @ConfigOption(name = "Block Efficiency", desc = "")
    @Accordion
    var blockEfficiencyConfig: BlockEfficiencyConfig = BlockEfficiencyConfig()
}