package io.github.chindeaone.collectiontracker.config

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import io.github.chindeaone.collectiontracker.SkyblockCollectionTracker
import io.github.chindeaone.collectiontracker.config.categories.*
import io.github.chindeaone.collectiontracker.utils.Colors
import io.github.chindeaone.collectiontracker.utils.render.ChromaText
import io.github.notenoughupdates.moulconfig.Config
import io.github.notenoughupdates.moulconfig.Social
import io.github.notenoughupdates.moulconfig.annotations.Accordion
import io.github.notenoughupdates.moulconfig.annotations.Category
import io.github.notenoughupdates.moulconfig.common.MyResourceLocation
import io.github.notenoughupdates.moulconfig.common.text.StructuredText

class ModConfig : Config() {

    @Expose
    @Category(name = "About", desc = "")
    @SerializedName("about")
    val about: About = About()

    @Expose
    @Category(name = "GUI", desc = "GUI config")
    val gui: GUIConfig = GUIConfig()

    @Expose
    @Category(name = "Tracking", desc = "Tracking config")
    @SerializedName("tracking")
    val tracking: Tracking = Tracking()

    @Expose
    @Category(name = "Bazaar", desc = "Bazaar config")
    @SerializedName("bazaar")
    val bazaar: Bazaar = Bazaar()

    @Expose
    @Category(name = "Mining", desc = "Mining config")
    @SerializedName("mining")
    @Accordion
    val mining: Mining = Mining()

    @Expose
    @Category(name = "Foraging", desc = "Foraging config")
    @SerializedName("foraging")
    @Accordion
    val foraging: Foraging = Foraging()

    @Expose
    @Category(name = "Farming", desc = "Farming config")
    @SerializedName("farming")
    @Accordion
    val farming: Farming = Farming()

    @Expose
    @Category(name = "Rift", desc = "Rift config")
    @SerializedName("rift")
    @Accordion
    val rift: Rift = Rift()

    @Expose
    @Category(name = "Misc", desc = "Misc config")
    @SerializedName("misc")
    @Accordion
    val misc: Misc = Misc()

    @Expose
    @SerializedName("internal")
    val internal: Internal = Internal()

    override fun getTitle() : StructuredText {
        val modName = "SkyblockCollectionTracker"
        return StructuredText.empty()
            .append(StructuredText.of(modName).withColour(ChromaText.PREFIX_TEXT.value))
            .append(StructuredText.of(" by §3Chindea_YTB§r, config by §5Moulberry §rand §5nea89"))
    }

    override fun saveNow() {
        SkyblockCollectionTracker.configManager.save()
    }

    private val github = MyResourceLocation("skyblockcollectiontracker", "social/github.png")
    private val modrinth = MyResourceLocation("skyblockcollectiontracker", "social/modrinth.png")

    override fun getSocials(): List<Social> {
        return listOf(
            Social.forLink(StructuredText.of("GitHub").withColour(Colors.GRAY.color), github, "https://github.com/ChindeaOne/SkyblockCollectionTracker-fabric"),
            Social.forLink(StructuredText.of("Modrinth").withColour(Colors.GREEN.color), modrinth, "https://modrinth.com/mod/sct")
        )
    }
}
