package io.github.chindeaone.collectiontracker.config.categories.riftweight

import com.google.gson.annotations.Expose
import io.github.notenoughupdates.moulconfig.annotations.Accordion
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorBoolean
import io.github.notenoughupdates.moulconfig.annotations.ConfigOption

class RiftweightConfig {

    @Expose
    @ConfigOption(
        name = "Chat Riftweight Ranks",
        desc = "Enable Riftweight ranks in chat.\n§eNote: If you use Skyhanni's chat formatting, make sure you have at least §bPlayer Name §evisible!"
    )
    @ConfigEditorBoolean
    var riftweightRankingInChat: Boolean = false

    @Expose
    @ConfigOption(
        name = "Nametag Riftweight Ranks",
        desc = "Display Riftweight ranks in the player names."
    )
    @ConfigEditorBoolean
    var riftweightRankInNameTag: Boolean = false

    @Expose
    @ConfigOption(
        name = "Rift Island Only",
        desc = "Show Riftweight ranks in chat only in The Rift."
    )
    @ConfigEditorBoolean
    var onlyInTheRift: Boolean = false

    @Expose
    @ConfigOption(name = "Custom Riftweight Rank Color", desc = "")
    @Accordion
    var riftweightColorConfig: RiftweightColorConfig = RiftweightColorConfig()
}