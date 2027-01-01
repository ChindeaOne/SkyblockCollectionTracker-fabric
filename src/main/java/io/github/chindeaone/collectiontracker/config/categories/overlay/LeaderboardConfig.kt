package io.github.chindeaone.collectiontracker.config.categories.overlay

import com.google.gson.annotations.Expose
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorBoolean
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorInfoText
import io.github.notenoughupdates.moulconfig.annotations.ConfigOption

class LeaderboardConfig {
    @ConfigOption(
        name = "§eLeaderboard Info",
        desc = "Show your collection or skill rank §7(if eligible)§f, next player and their collection/skill xp, eta until you pass them and progress to the next rank.\n§eNote: Use `/sct leaderboard` to open the leaderboard menu."
    )
    @ConfigEditorInfoText
    var info: Boolean = true

    @Expose
    @ConfigOption(
        name = "Collection Leaderboard",
        desc = "Enable collection tracking leaderboard."
    )
    @ConfigEditorBoolean
    var collectionLeaderboard: Boolean = false

    @Expose
    @ConfigOption(
        name = "Skill Leaderboard",
        desc = "Enable skill tracking leaderboard."
    )
    @ConfigEditorBoolean
    var skillLeaderboard: Boolean = false

    @Expose
    @ConfigOption(
        name = "Previous Position",
        desc = "Show details about the previous position on the leaderboard."
    )
    @ConfigEditorBoolean
    var previousPosition: Boolean = false

    @Expose
    @ConfigOption(
        name = "Include Wiped Profiles",
        desc = "Leaderboards will include wiped players.\n§eNote: This feature is temporary, until admins will remove wiped players from the API."
    )
    @ConfigEditorBoolean
    var includeWipedProfiles: Boolean = false

    @Expose
    @ConfigOption(
        name = "Custom Leaderboard Positions",
        desc = "Show your progress towards the custom position instead of the next player on the leaderboard.\n§eNote: If no custom position is set, it will show the next player on the leaderboard."
    )
    @ConfigEditorBoolean
    var leaderboardPosition: Boolean = false

    @Expose
    var leaderboardPositions: Map<String, Int> = emptyMap()

    @Expose
    var multiLeaderboardCollection: String = ""
}
