package io.github.chindeaone.collectiontracker.config.categories.riftweight

import com.google.gson.annotations.Expose
import io.github.notenoughupdates.moulconfig.ChromaColour
import io.github.notenoughupdates.moulconfig.ChromaColour.Companion.fromStaticRGB
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorBoolean
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorColour
import io.github.notenoughupdates.moulconfig.annotations.ConfigOption

class RiftweightColorConfig {

    @Expose
    @ConfigOption(
        name = "Enable Custom Color",
        desc = "Use a custom color for your Riftweight rank."
    )
    @ConfigEditorBoolean
    var enableCustomColor: Boolean = false

    @Expose
    @ConfigOption(
        name = "Set Custom Color",
        desc = "§eNote: If both Coleweight, Farming Weight and Riftweight use animated chroma, Coleweight takes animation speed priority."
    )
    @ConfigEditorColour
    var customColor: ChromaColour = fromStaticRGB(0, 0, 0, 0)

    @Expose
    var customColors: MutableMap<String, String> = mutableMapOf()
}