package io.github.chindeaone.collectiontracker.config.categories.overlay

import com.google.gson.annotations.Expose
import io.github.chindeaone.collectiontracker.config.categories.mining.KeybindConfig
import io.github.chindeaone.collectiontracker.config.core.Position
import io.github.notenoughupdates.moulconfig.annotations.Accordion
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorBoolean
import io.github.notenoughupdates.moulconfig.annotations.ConfigLink
import io.github.notenoughupdates.moulconfig.annotations.ConfigOption

class CommissionsConfig {
    @Expose
    @ConfigOption(
        name = "Commissions Display",
        desc = "Enable the commissions overlay."
    )
    @ConfigEditorBoolean
    var enableCommissionsOverlay: Boolean = false

    @Expose
    @ConfigOption(
        name = "New Commission Title",
        desc = "Display a title when a new commission is received."
    )
    @ConfigEditorBoolean
    var newCommissionTitle: Boolean = false

    @Expose
    @ConfigOption(
        name = "Completion Notification Title",
        desc = "Display a title when a commission is completed."
    )
    @ConfigEditorBoolean
    var completionTitle: Boolean = false

    @Expose
    @ConfigOption(
        name = "Mineshaft Commission Alert",
        desc = "Show a title when entering a Mineshaft while having an active §eManiac Slayer§f or §eCorpse Looter§f commission."
    )
    @ConfigEditorBoolean
    var mineshaftCommissionAlert: Boolean = false

    @Expose
    @ConfigOption(
        name = "Commissions Tracking",
        desc = "Enable commission tracking."
    )
    @ConfigEditorBoolean
    var enableCommissionsTracking: Boolean = false

    @Expose
    @ConfigOption(name = "Commissions Keybinds", desc = "")
    @Accordion
    var keybindConfig: KeybindConfig = KeybindConfig()

    @Expose
    @ConfigLink(owner = CommissionsConfig::class, field = "enableCommissionsOverlay")
    var commissionsOverlayPosition: Position = Position(50, 50)
}
