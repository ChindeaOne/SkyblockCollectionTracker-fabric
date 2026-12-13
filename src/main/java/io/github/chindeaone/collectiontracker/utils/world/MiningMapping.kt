package io.github.chindeaone.collectiontracker.utils.world

import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks

object MiningMapping {

    // Areas where you can mine
    val miningAreas = setOf(
        // actual mining ares
        "Dwarven Mines",
        "Crystal Hollows",
        "Mineshaft",
        "Golemforge",
        "Deep Caverns",
        // other areas where you can mine
        "Hub",
        "The End",
        "Crimson Isle",
        "Spider's Den",
        "The Farming Islands",
        "Jerry's Workshop",
        "Torrhus Canyon", // i guess for anthills
    )

    // Mining specific islands
    val miningIslands = setOf(
        "Dwarven Mines",
        "Crystal Hollows",
        "Mineshaft",
        "Golemforge",
        "Deep Caverns"
    )

    val miningStats = setOf(
        "Mining Speed",
        "Mining Fortune",
        "Dwarven Metal Fortune",
        "Gemstone Fortune",
        "Ore Fortune",
        "Block Fortune",
        "Mining Wisdom",
        "Mining Spread",
        "Gemstone Spread",
        "Pristine",
        // Location specific stats
        "Cold Resistance",
        "Heat Resistance",
        // why not
        "Breaking Power"
    )

    val miningBlocksPerArea: Map<String, Set<String>> = mapOf(
        "ores" to setOf(
            "Dwarven Mines",
            "Crystal Hollows",
            "Mineshaft",
            "Golemforge",
            "Deep Caverns",
            "Crimson Isle", // for quartz and sulphur
            "Hub"
        ),
        "blocks" to setOf(
            "Dwarven Mines", // stone, cobblestone
            "Crystal Hollows", // hard stone
            "Mineshaft", // hard stone
            "Golemforge", // stone, cobblestone
            "Deep Caverns", // stone, cobblestone
            "The End", // for end stone and obsidian
            "Crimson Isle", // for red sand, mycelium, netherrack, glowstone
            "Spider's Den", // for gravel
            "Jerry's Workshop", // for ice
            "The Farming Islands", // for sand
            "Hub",
            "Torrhus Canyon" // for anthills
        ),
        "dwarven_metals" to setOf(
            "Dwarven Mines",
            "Crystal Hollows",
            "Mineshaft"
        ),
        "gemstones" to setOf(
            "Dwarven Mines",
            "Crystal Hollows",
            "Mineshaft",
            "Crimson Isle" // for opal
        ),
        "miscellaneous" to setOf(
            "Torrhus Canyon" // for anthills
        )
    )

    val miningBlockTypePerBlock = mapOf(
        Blocks.EMERALD_ORE to "ores",
        Blocks.DIAMOND_ORE to "ores",
        Blocks.GOLD_ORE to "ores",
        Blocks.IRON_ORE to "ores",
        Blocks.COAL_ORE to "ores",
        Blocks.REDSTONE_ORE to "ores",
        Blocks.LAPIS_ORE to "ores",
        Blocks.NETHER_QUARTZ_ORE to "ores",
        Blocks.SPONGE to "ores", // sulphur
        Blocks.COPPER_ORE to "ores",
        Blocks.EMERALD_BLOCK to "ores",
        Blocks.DIAMOND_BLOCK to "ores",
        Blocks.GOLD_BLOCK to "ores",
        Blocks.IRON_BLOCK to "ores",
        Blocks.COAL_BLOCK to "ores",
        Blocks.REDSTONE_BLOCK to "ores",
        Blocks.LAPIS_BLOCK to "ores",
        Blocks.QUARTZ_BLOCK to "ores",
        Blocks.RAW_COPPER_BLOCK to "ores",
        Blocks.RAW_IRON_BLOCK to "ores",
        Blocks.RAW_GOLD_BLOCK to "ores",

        Blocks.STONE to "blocks", // stone and hard stone
        Blocks.COBBLESTONE to "blocks",
        Blocks.END_STONE to "blocks",
        Blocks.OBSIDIAN to "blocks",
        Blocks.NETHERRACK to "blocks",
        Blocks.GLOWSTONE to "blocks",
        Blocks.RED_SAND to "blocks",
        Blocks.MYCELIUM to "blocks",
        Blocks.GRAVEL to "blocks",
        Blocks.SAND to "blocks",
        Blocks.ICE to "blocks",

        Blocks.PRISMARINE to "dwarven_metals", // mithril
        Blocks.DYED_TERRACOTTA.cyan to "dwarven_metals", // mithril
        Blocks.PRISMARINE_BRICKS to "dwarven_metals", // mithril
        Blocks.DARK_PRISMARINE to "dwarven_metals", // mithril
        Blocks.WOOL.lightBlue to "dwarven_metals", // mithril
        Blocks.WOOL.gray to "dwarven_metals", // mithril
        Blocks.POLISHED_DIORITE to "dwarven_metals", // titanium
        Blocks.PACKED_ICE to "dwarven_metals", // glacite
        Blocks.DYED_TERRACOTTA.brown to "dwarven_metals", // umber
        Blocks.SMOOTH_RED_SANDSTONE to "dwarven_metals", // umber
        Blocks.TERRACOTTA to "dwarven_metals", // umber
        Blocks.INFESTED_COBBLESTONE to "dwarven_metals", // tungsten
        Blocks.CLAY to "dwarven_metals", // tungsten
        Blocks.COBBLESTONE_STAIRS to "dwarven_metals", // tungsten
        Blocks.COBBLESTONE_SLAB to "dwarven_metals", // tungsten

        Blocks.STAINED_GLASS.orange to "gemstones", // amber
        Blocks.STAINED_GLASS_PANE.orange to "gemstones", // amber
        Blocks.STAINED_GLASS.lightBlue to "gemstones", // sapphire
        Blocks.STAINED_GLASS_PANE.lightBlue to "gemstones", // sapphire
        Blocks.STAINED_GLASS.purple to "gemstones", // amethyst
        Blocks.STAINED_GLASS_PANE.purple to "gemstones", // amethyst
        Blocks.STAINED_GLASS.red to "gemstones", // ruby
        Blocks.STAINED_GLASS_PANE.red to "gemstones", // ruby
        Blocks.STAINED_GLASS.lime to "gemstones", // jade
        Blocks.STAINED_GLASS_PANE.lime to "gemstones", // jade
        Blocks.STAINED_GLASS.yellow to "gemstones", // topaz
        Blocks.STAINED_GLASS_PANE.yellow to "gemstones", // topaz
        Blocks.STAINED_GLASS.white to "gemstones", // opal
        Blocks.STAINED_GLASS_PANE.white to "gemstones", // opal
        Blocks.STAINED_GLASS.magenta to "gemstones", // jasper
        Blocks.STAINED_GLASS_PANE.magenta to "gemstones", // jasper
        Blocks.STAINED_GLASS.blue to "gemstones", // aquamarine
        Blocks.STAINED_GLASS_PANE.blue to "gemstones", // aquamarine
        Blocks.STAINED_GLASS.green to "gemstones", // peridot
        Blocks.STAINED_GLASS_PANE.green to "gemstones", // peridot
        Blocks.STAINED_GLASS.black to "gemstones", // onyx
        Blocks.STAINED_GLASS_PANE.black to "gemstones", // onyx
        Blocks.STAINED_GLASS.brown to "gemstones", // citrine
        Blocks.STAINED_GLASS_PANE.brown to "gemstones", // citrine

        Blocks.POINTED_DRIPSTONE to "miscellaneous" // anthills
    )

    // In mineshafts, they are changed from infested cobble to regular cobble
    val mineshaftTungstenBlocks = setOf(
        Blocks.COBBLESTONE,
        Blocks.COBBLESTONE_SLAB,
        Blocks.COBBLESTONE_STAIRS
    )

    val precisionMiningBlockTypes = setOf(
        "ores",
        "dwarven_metals"
    )

    val blockStrength: Map<Block, Int> = mapOf(
        // Ores
        Blocks.COAL_ORE to 30,
        Blocks.IRON_ORE to 30,
        Blocks.GOLD_ORE to 30,
        Blocks.DIAMOND_ORE to 30,
        Blocks.EMERALD_ORE to 30,
        Blocks.LAPIS_ORE to 30,
        Blocks.REDSTONE_ORE to 30,
        Blocks.NETHER_QUARTZ_ORE to 30,
        Blocks.COPPER_ORE to 30,
        Blocks.COAL_BLOCK to 600,
        Blocks.IRON_BLOCK to 600,
        Blocks.GOLD_BLOCK to 600,
        Blocks.DIAMOND_BLOCK to 600,
        Blocks.EMERALD_BLOCK to 600,
        Blocks.LAPIS_BLOCK to 600,
        Blocks.REDSTONE_BLOCK to 600,
        Blocks.SPONGE to 500, // sulphur
        Blocks.QUARTZ_BLOCK to 600,
        Blocks.RAW_COPPER_BLOCK to 300,
        Blocks.RAW_IRON_BLOCK to 600,
        Blocks.RAW_GOLD_BLOCK to 600,

        // Blocks
        Blocks.STONE to 50, // hard stone
        Blocks.COBBLESTONE to 20,
        Blocks.END_STONE to 30,
        Blocks.OBSIDIAN to 500,
        Blocks.NETHERRACK to 4,

        // Dwarven Metals
        Blocks.WOOL.gray to 500, // Gray Mithril
        Blocks.DYED_TERRACOTTA.cyan to 500, // Gray Mithril
        Blocks.PRISMARINE to 800, // Green Mithril
        Blocks.PRISMARINE_BRICKS to 800, // Green Mithril
        Blocks.DARK_PRISMARINE to 800, // Green Mithril
        Blocks.WOOL.lightBlue to 1500, // Blue Mithril
        Blocks.POLISHED_DIORITE to 2000, // Titanium
        Blocks.CLAY to 5600, // Tungsten
        Blocks.INFESTED_COBBLESTONE to 5600, // Tungsten
        Blocks.COBBLESTONE_STAIRS to 5600, // Tungsten
        Blocks.COBBLESTONE_SLAB to 5600, // Tungsten
        Blocks.DYED_TERRACOTTA.brown to 5600, // Umber
        Blocks.TERRACOTTA to 5600, // Umber
        Blocks.SMOOTH_RED_SANDSTONE to 5600, // Umber
        Blocks.PACKED_ICE to 6000, // Glacite

        // Gemstones
        Blocks.STAINED_GLASS.red to 2500, // Ruby
        Blocks.STAINED_GLASS_PANE.red to 2500,
        Blocks.STAINED_GLASS.orange to 3000, // Amber
        Blocks.STAINED_GLASS_PANE.orange to 3000,
        Blocks.STAINED_GLASS.lightBlue to 3000, // Sapphire
        Blocks.STAINED_GLASS_PANE.lightBlue to 3000,
        Blocks.STAINED_GLASS.lime to 3000, // Jade
        Blocks.STAINED_GLASS_PANE.lime to 3000,
        Blocks.STAINED_GLASS.purple to 3000, // Amethyst
        Blocks.STAINED_GLASS_PANE.purple to 3000,
        Blocks.STAINED_GLASS.white to 3000, // Opal
        Blocks.STAINED_GLASS_PANE.white to 3000,
        Blocks.STAINED_GLASS.yellow to 3500, // Topaz
        Blocks.STAINED_GLASS_PANE.yellow to 3500,
        Blocks.STAINED_GLASS.magenta to 4000, // Jasper
        Blocks.STAINED_GLASS_PANE.magenta to 4000,
        Blocks.STAINED_GLASS.black to 4000, // Onyx
        Blocks.STAINED_GLASS_PANE.black to 4000,
        Blocks.STAINED_GLASS.blue to 4000, // Aquamarine
        Blocks.STAINED_GLASS_PANE.blue to 4000,
        Blocks.STAINED_GLASS.brown to 4000, // Citrine
        Blocks.STAINED_GLASS_PANE.brown to 4000,
        Blocks.STAINED_GLASS.green to 4000, // Peridot
        Blocks.STAINED_GLASS_PANE.green to 4000,

        // Miscellaneous
        Blocks.POINTED_DRIPSTONE to 3500 // Anthills
    )

    val collectionPerBlock: Map<Block, String> = mapOf(
        // Ores
        Blocks.COAL_ORE to "coal",
        Blocks.IRON_ORE to "iron ingot",
        Blocks.GOLD_ORE to "gold ingot",
        Blocks.DIAMOND_ORE to "diamond",
        Blocks.EMERALD_ORE to "emerald",
        Blocks.LAPIS_ORE to "lapis lazuli",
        Blocks.REDSTONE_ORE to "redstone dust",
        Blocks.NETHER_QUARTZ_ORE to "nether quartz",
        Blocks.COPPER_ORE to "copper ingot",
        Blocks.COAL_BLOCK to "coal",
        Blocks.IRON_BLOCK to "iron ingot",
        Blocks.RAW_IRON_BLOCK to "iron ingot",
        Blocks.GOLD_BLOCK to "gold ingot",
        Blocks.RAW_GOLD_BLOCK to "gold ingot",
        Blocks.DIAMOND_BLOCK to "diamond",
        Blocks.EMERALD_BLOCK to "emerald",
        Blocks.LAPIS_BLOCK to "lapis lazuli",
        Blocks.REDSTONE_BLOCK to "redstone dust",
        Blocks.QUARTZ_BLOCK to "nether quartz",
        Blocks.RAW_COPPER_BLOCK to "copper ingot",
        Blocks.SPONGE to "sulphur",

        // Blocks
        Blocks.COBBLESTONE to "cobblestone",
        Blocks.END_STONE to "end stone",
        Blocks.OBSIDIAN to "obsidian",
        Blocks.NETHERRACK to "netherrack",
        Blocks.GRAVEL to "flint",

        // Dwarven metals
        Blocks.PRISMARINE to "mithril",
        Blocks.PRISMARINE_BRICKS to "mithril",
        Blocks.DARK_PRISMARINE to "mithril",
        Blocks.WOOL.lightBlue to "mithril",
        Blocks.WOOL.gray to "mithril",
        Blocks.DYED_TERRACOTTA.cyan to "mithril",
        Blocks.POLISHED_DIORITE to "titanium",
        Blocks.PACKED_ICE to "glacite",
        Blocks.DYED_TERRACOTTA.brown to "umber",
        Blocks.TERRACOTTA to "umber",
        Blocks.SMOOTH_RED_SANDSTONE to "umber",
        Blocks.CLAY to "tungsten",
        Blocks.INFESTED_COBBLESTONE to "tungsten",
        Blocks.COBBLESTONE_STAIRS to "tungsten",
        Blocks.COBBLESTONE_SLAB to "tungsten",

        // Gemstones
        Blocks.STAINED_GLASS.red to "ruby",
        Blocks.STAINED_GLASS_PANE.red to "ruby",
        Blocks.STAINED_GLASS.orange to "amber",
        Blocks.STAINED_GLASS_PANE.orange to "amber",
        Blocks.STAINED_GLASS.lightBlue to "sapphire",
        Blocks.STAINED_GLASS_PANE.lightBlue to "sapphire",
        Blocks.STAINED_GLASS.lime to "jade",
        Blocks.STAINED_GLASS_PANE.lime to "jade",
        Blocks.STAINED_GLASS.purple to "amethyst",
        Blocks.STAINED_GLASS_PANE.purple to "amethyst",
        Blocks.STAINED_GLASS.white to "opal",
        Blocks.STAINED_GLASS_PANE.white to "opal",
        Blocks.STAINED_GLASS.yellow to "topaz",
        Blocks.STAINED_GLASS_PANE.yellow to "topaz",
        Blocks.STAINED_GLASS.magenta to "jasper",
        Blocks.STAINED_GLASS_PANE.magenta to "jasper",
        Blocks.STAINED_GLASS.blue to "aquamarine",
        Blocks.STAINED_GLASS_PANE.blue to "aquamarine",
        Blocks.STAINED_GLASS.green to "peridot",
        Blocks.STAINED_GLASS_PANE.green to "peridot",
        Blocks.STAINED_GLASS.black to "onyx",
        Blocks.STAINED_GLASS_PANE.black to "onyx",
        Blocks.STAINED_GLASS.brown to "citrine",
        Blocks.STAINED_GLASS_PANE.brown to "citrine"
    )

    val gemstoneCollections = setOf(
        "ruby", "amber", "sapphire", "jade", "amethyst", "opal",
        "topaz", "jasper", "aquamarine", "peridot", "onyx", "citrine"
    )
}