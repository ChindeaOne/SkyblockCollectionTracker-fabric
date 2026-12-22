package io.github.chindeaone.collectiontracker.utils

import io.github.chindeaone.collectiontracker.coleweight.ColeweightManager
import io.github.chindeaone.collectiontracker.config.ConfigHelper
import io.github.chindeaone.collectiontracker.config.customCWColor
import io.github.chindeaone.collectiontracker.config.customFWColor
import io.github.chindeaone.collectiontracker.config.customRWColor
import io.github.chindeaone.collectiontracker.config.enableCustomCWColor
import io.github.chindeaone.collectiontracker.config.enableCustomFWColor
import io.github.chindeaone.collectiontracker.config.enableCustomRWColor
import io.github.chindeaone.collectiontracker.farmingweight.FarmingweightManager
import io.github.chindeaone.collectiontracker.riftweight.RiftweightManager
import io.github.chindeaone.collectiontracker.utils.JsonUtils.jsonInstance
import io.github.chindeaone.collectiontracker.utils.render.ChromaText
import io.github.notenoughupdates.moulconfig.ChromaColour
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component

fun Int.toCWRankComponent(isMe: Boolean, playerName: String): Component =
    ColorUtils.customCWColorComponent(this, isMe, playerName)

fun Int.toFWRankComponent(isMe: Boolean, playerName: String): Component =
    ColorUtils.customFWColorComponent(this, isMe, playerName)

fun Int.toRWRankComponent(isMe: Boolean, playerName: String): Component =
    ColorUtils.customRWColorComponent(this, isMe, playerName)

fun Int.toChromaColor(alpha: Int = 255, chromaSpeedMillis: Int = 0): ChromaColour =
    ChromaColour.fromRGB(this.red(), this.green(), this.blue(), chromaSpeedMillis, alpha)

fun String.toColor(): Component = ColorUtils.collToColor(this)

fun Int.red(): Int = (this shr 16) and 0xFF
fun Int.green(): Int = (this shr 8) and 0xFF
fun Int.blue(): Int = this and 0xFF

@Suppress("unused")
enum class Colors(private val colorCode: Char, val color: Int) {
    BLACK('0', 0xFF000000.toInt()),
    DARK_BLUE('1', 0xFF0000AA.toInt()),
    DARK_GREEN('2', 0xFF00AA00.toInt()),
    DARK_AQUA('3', 0xFF00AAAA.toInt()),
    DARK_RED('4', 0xFFAA0000.toInt()),
    DARK_PURPLE('5', 0xFFAA00AA.toInt()),
    GOLD('6', 0xFFFFAA00.toInt()),
    GRAY('7', 0xFFAAAAAA.toInt()),
    DARK_GRAY('8', 0xFF555555.toInt()),
    BLUE('9', 0xFF5555FF.toInt()),
    GREEN('a', 0xFF55FF55.toInt()),
    AQUA('b', 0xFF55FFFF.toInt()),
    RED('c', 0xFFFF5555.toInt()),
    LIGHT_PURPLE('d', 0xFFFF55FF.toInt()),
    YELLOW('e', 0xFFFFFF55.toInt()),
    WHITE('f', 0xFFFFFFFF.toInt());
}

@Suppress("unused")
enum class Formatting(private val code: Char, val format: ChatFormatting) {
    OBFUSCATED('k', ChatFormatting.OBFUSCATED),
    BOLD('l', ChatFormatting.BOLD),
    STRIKETHROUGH('m', ChatFormatting.STRIKETHROUGH),
    UNDERLINE('n', ChatFormatting.UNDERLINE),
    ITALIC('o', ChatFormatting.ITALIC),
    RESET('r', ChatFormatting.RESET);
}

enum class ScreenColors(val color: Int) {
    SCREEN_BG(0xCC080808.toInt()),

    BUTTON(0xFF444444.toInt()),
    BUTTON_HOVER(0xFF777777.toInt()),

    DROPDOWN_HOVER(0xFF303030.toInt()),
    DROPDOWN(0xEE181818.toInt()),

    PANEL_BG(0xEE101010.toInt()),
    PANEL_BORDER(0xFF555555.toInt()),
    PANEL_HEADER(0xFF333333.toInt()),
    
    COLEWEIGHT_WIDGET_BG(0xFF2E6F7E.toInt()),
    FARMINGWEIGHT_WIDGET_BG(0xFF3B6E38.toInt()),
    RIFTWEIGHT_WIDGET_BG(0xFF781FE0.toInt()),

    COLEWEIGHT_TEXT(0xFF508FBA.toInt()),
    FARMINGWEIGHT_TEXT(0xFF659446.toInt()),
    RIFTWEIGHT_TEXT(0xFF925AD6.toInt()),

    WIDGET_TITLE_TEXT(0xFFE8F1F5.toInt()),
    WIDGET_VALUE_TEXT(0xFFFFD166.toInt()),
}

object ColorUtils {
    const val OVERLAY_VALUE_COLOR: Int = 0xFFCCD7E0.toInt()
    const val DUMMY_BG: Int = 0x80404040.toInt()
    const val TOOLTIP_BG: Int = 0x90000000.toInt()
    
    const val COLEWEIGHT: Int = 0xFF7FB4DB.toInt()
    const val FARMINGWEIGHT: Int = 0xFF58CF30.toInt()
    const val RIFTWEIGHT: Int = 0xFF9F61E8.toInt()

    const val GRADIENT_START_COLOR: Int = 0xFFFFD447.toInt()
    const val GRADIENT_END_COLOR: Int = 0xFFFF9F2E.toInt()

    @Volatile
    var skillColors: Map<String, Int> = emptyMap()
    @Volatile
    var collectionColors: Map<String, Int> = emptyMap()

    @Serializable
    private data class ColorPayload(
        val skills: Map<String, JsonElement>? = null,
        val collections: Map<String, JsonElement>? = null
    )

    fun setupColors(data: String) {
        (val skills, val collections) = jsonInstance.decodeFromString<ColorPayload>(data)

        skills?.let { parseColorMap(it) }?.let { skillColors = it }
        collections?.let { parseColorMap(it) }?.let { collectionColors = it }
    }

    private fun parseColorMap(map: Map<String, JsonElement>): Map<String, Int> {
        val result = mutableMapOf<String, Int>()
        for ([key, element] in map) {
            val intVal = (element as? JsonPrimitive)?.content?.toDoubleOrNull()?.toInt()
            if (intVal != null) result[key] = intVal
        }
        return result
    }

    // Inspired by Skyhanni's prefix gradient
    fun getPrefixComponent(): Component {
        return Component.empty()
            .append(Component.literal("[").withColor(Colors.DARK_AQUA.color))
            .append(Component.literal("SCT").withStyle { ChromaText.prefixStyle() })
            .append(Component.literal("]").withColor(Colors.DARK_AQUA.color))
            .append(Component.literal(" "))
    }

    fun customCWColorComponent(rank: Int, isMe: Boolean, playerName: String): Component {
        val color = getCWRankColor(rank, isMe, playerName)
        val text = "[⛏ $rank]"

        return Component.literal(text).withStyle(ChromaText.style(color))
    }

    fun customFWColorComponent(rank: Int, isMe: Boolean, playerName: String): Component {
        val color = getFWRankColor(rank, isMe, playerName)
        val text = "[🌾 $rank]"

        return Component.literal(text).withStyle(ChromaText.style(color))
    }

    fun customRWColorComponent(rank: Int, isMe: Boolean, playerName: String): Component {
        val color = getRWRankColor(rank, isMe, playerName)
        val text = "[ф $rank]"

        return Component.literal(text).withStyle(ChromaText.style(color))
    }

    fun getCWRankColor(rank: Int, isMe: Boolean, playerName: String): ChromaColour {
        if (isMe && enableCustomCWColor) return customCWColor

        if (playerName.isNotEmpty()) {
            val hexString = ConfigHelper.getColeweightColor(playerName)
            if (hexString != null) {
                return parseHexColor(hexString).toChromaColor()
            }
        }

        ColeweightManager.storage.topColors[playerName.lowercase()]?.let {
            return parseHexColor(it).toChromaColor()
        }

        return when (rank) {
            1 -> 0x00BFFF
            2 -> 0xFFD700
            3 -> 0xC0C0C0
            in 4..25 -> 0x4682B4
            in 26..100 -> 0x00FFFF
            in 101..250 -> 0xB0C4DE
            in 251..500 -> 0x2F4F4F
            in 501..1000 -> 0x708090
            else -> 0xFFFFFF
        }.toChromaColor()
    }

    fun getFWRankColor(rank: Int, isMe: Boolean, playerName: String): ChromaColour {
        if (isMe && enableCustomFWColor) return customFWColor

        if (playerName.isNotEmpty()) {
            val hexString = ConfigHelper.getFarmingweightColor(playerName)
            if (hexString != null) {
                return parseHexColor(hexString).toChromaColor()
            }
        }

        FarmingweightManager.storage.topColors[playerName.lowercase()]?.let {
            return parseHexColor(it).toChromaColor()
        }

        return when (rank) {
            1 -> 0xFFD700
            2 -> 0xFF8C00
            3 -> 0x8B4513
            in 4..25 -> 0x228B22
            in 26..100 -> 0xADFF2F
            in 101..250 -> 0xDAA520
            in 251..500 -> 0xF4A460
            in 501..1000 -> 0x6B8E23
            else -> Colors.WHITE.color
        }.toChromaColor()
    }

    fun getRWRankColor(rank: Int, isMe: Boolean, playerName: String): ChromaColour {
        if (isMe && enableCustomRWColor) return customRWColor

        if (playerName.isNotEmpty()) {
            val hexString = ConfigHelper.getRiftweightColor(playerName)
            if (hexString != null) {
                return parseHexColor(hexString).toChromaColor()
            }

            RiftweightManager.storage.topColors[playerName.lowercase()]?.let {
                return parseHexColor(it).toChromaColor()
            }
        }

        return when (rank) {
            1 -> 0xFFD700
            2 -> 0xFF8FCF
            3 -> 0xC77DFF
            in 4..25 -> 0x9D4EDD
            in 26..100 -> 0x7B2CBF
            in 101..250 -> 0x5A189A
            in 251..500 -> 0x2667FF
            in 501..1000 -> 0x0077B6
            else -> Colors.WHITE.color
        }.toChromaColor()
    }

    fun parseHexColor(hex: String): Int = hex.removePrefix("#").toIntOrNull(16) ?: Colors.WHITE.color

    fun collToColor(collection: String): Component = Component.literal(collection).withColor(collectionColors[collection.lowercase()] ?: Colors.WHITE.color)

    fun coloredText(color: String): Component = Component.literal(color).withColor(parseHexColor(color))
}