package io.github.chindeaone.collectiontracker.config.categories

import com.google.gson.annotations.Expose
import io.github.chindeaone.collectiontracker.config.categories.riftweight.RiftweightConfig
import io.github.notenoughupdates.moulconfig.annotations.Accordion
import io.github.notenoughupdates.moulconfig.annotations.ConfigOption

class Rift {

    @Expose
    @ConfigOption(name = "Rift Weight", desc = "")
    @Accordion
    var riftweightConfig: RiftweightConfig = RiftweightConfig()
}