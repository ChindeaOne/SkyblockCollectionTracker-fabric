package io.github.chindeaone.collectiontracker.api.hypixelapi

import io.github.chindeaone.collectiontracker.api.ApiManager
import io.github.chindeaone.collectiontracker.api.tokenapi.TokenManager
import io.github.chindeaone.collectiontracker.config.ConfigHelper
import io.github.chindeaone.collectiontracker.config.categories.foraging.HotfLoadout
import io.github.chindeaone.collectiontracker.config.categories.mining.hotm.HotmLoadout
import io.github.chindeaone.collectiontracker.config.hotfConfig
import io.github.chindeaone.collectiontracker.config.hotmConfig
import io.github.chindeaone.collectiontracker.utils.JsonUtils.jsonInstance
import io.github.chindeaone.collectiontracker.utils.PlayerData
import io.github.chindeaone.collectiontracker.utils.ability.Ability
import io.github.chindeaone.collectiontracker.utils.chat.ChatUtils
import io.github.chindeaone.collectiontracker.utils.hotx.HotxPerkState
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import java.net.http.HttpResponse
import java.util.concurrent.CompletableFuture

object HypixelHotxFetcher {

    private val logger: Logger = LogManager.getLogger(HypixelHotxFetcher::class.java)

    @Serializable
    private data class PerkData(
        val level: Int? = null,
        val state: Boolean? = null
    )
    @Serializable
    private data class HotmData(
        val name: String? = null,
        @SerialName("Professional") val professional: PerkData? = null,
        @SerialName("Strong Arm") val strongArm: PerkData? = null,
        @SerialName("SKY_MALL") val skyMall: Boolean? = null,
        @SerialName("Ability") val ability: String? = null
    )
    @Serializable
    private data class HotfData(
        val name: String? = null,
        @SerialName("LOTTERY") val lottery: Boolean? = null,
        @SerialName("BEEKEEPER") val beekeeper: Boolean? = null,
        @SerialName("Ability") val ability: String? = null
    )


    fun fetchLoadoutData(): CompletableFuture<Void> {
        return ApiManager.requestAsync("${ApiManager.API_URL}/hotx-data", headers())
            .thenAccept { response ->
                when (response.statusCode()) {
                    200 -> processLoadoutResponse(response)
                    404 -> {
                        logger.warn("[SCT]: Hypixel's API unreachable!")
                    }
                    else -> logger.error("[SCT]: Failed to fetch hotx loadout data. HTTP ${response.statusCode()}")
                }
            }
            .exceptionally { e ->
                logger.error("[SCT]: Error while fetching hotx loadout data", e)
                null
            }
    }

    private fun processLoadoutResponse(response: HttpResponse<String>) {
        try {
            val root = jsonInstance.decodeFromString<Map<String, JsonElement>>(response.body())

            (root["COTM"] as? JsonPrimitive)?.content?.toIntOrNull()?.let { ConfigHelper.setCotmLevel(it) }
            (root["COTF"] as? JsonPrimitive)?.content?.toIntOrNull()?.let { ConfigHelper.setCotfLevel(it) }
            (root["PICKAXE_COOLDOWN_LEVEL"] as? JsonPrimitive)?.content?.toIntOrNull()?.let { ConfigHelper.setAttributeLevel(it) }

            val hotmMap = LinkedHashMap<String, HotmLoadout>()
            for (i in 1..5) {
                val defaultKey = "Heart of the Mountain $i"
                val data = root[defaultKey]?.let { jsonInstance.decodeFromJsonElement<HotmData>(it) }
                if (data != null) {
                    hotmMap[data.name?.takeIf { it.isNotBlank() } ?: defaultKey ] = parseHotmLoadout(data)
                } else {
                    hotmMap[defaultKey] = HotmLoadout()
                }
            }
            hotmConfig.loadouts = hotmMap

            val hotfMap = LinkedHashMap<String, HotfLoadout>()
            for (i in 1..5) {
                val defaultKey = "Heart of the Forest $i"
                val data = root[defaultKey]?.let { jsonInstance.decodeFromJsonElement<HotfData>(it) }
                if (data != null) {
                    hotfMap[data.name?.takeIf { it.isNotBlank() } ?: defaultKey ] = parseHotfLoadout(data)
                } else {
                    hotfMap[defaultKey] = HotfLoadout()
                }
            }
            hotfConfig.loadouts = hotfMap

            val selected = root["SELECTED"]?.let { jsonInstance.decodeFromJsonElement<List<String>>(it) }.orEmpty()

            selected.getOrNull(0)?.let { key ->
                val customName = root[key]?.let { jsonInstance.decodeFromJsonElement<HotmData>(it) }?.name
                hotmConfig.activeLoadoutName = customName?.takeIf { it.isNotBlank() } ?: key
            }
            selected.getOrNull(1)?.let { key ->
                val customName = root[key]?.let { jsonInstance.decodeFromJsonElement<HotfData>(it) }?.name
                hotfConfig.activeLoadoutName = customName?.takeIf { it.isNotBlank() } ?: key
            }

            ConfigHelper.setHotxDataFetched(true)
            ChatUtils.sendMessage("§eLoaded HotM and HotF data.")
            logger.info("[SCT]: Successfully loaded HotM and HotF loadout data from API.")
        } catch (e: Exception) {
            logger.error("[SCT]: Failed to parse hotx loadout API response", e)
        }
    }

    private fun parseHotmLoadout(data: HotmData): HotmLoadout {
        val loadout = HotmLoadout()

        data.professional?.let { (val level1 = level, val state) ->
            val level = level1 ?: 0
            loadout.professional.level = level
            loadout.professional.state = HotxPerkState.fromApi(level, state ?: false)
        }

        data.strongArm?.let { (val level1 = level, val state) ->
            val level = level1 ?: 0
            loadout.strongArm.level = level
            loadout.strongArm.state = HotxPerkState.fromApi(level, state ?: false)
        }

        data.skyMall?.let { enabled ->
            loadout.skyMall.state = if (enabled) HotxPerkState.UNLOCKED else HotxPerkState.DISABLED
        }

        data.ability?.let { abilityName ->
            loadout.pickaxeAbility.ability =
                try {
                    Ability.valueOf(abilityName)
                } catch (_: IllegalArgumentException) {
                    Ability.fromName(abilityName) ?: Ability.UNKNOWN
                }
        }

        return loadout
    }

    private fun parseHotfLoadout(data: HotfData): HotfLoadout {
        val loadout = HotfLoadout()

        data.lottery?.let { enabled ->
            loadout.lottery.state = if (enabled) HotxPerkState.UNLOCKED else HotxPerkState.DISABLED
        }

        data.beekeeper?.let { enabled ->
            loadout.beekeeper.state = if (enabled) HotxPerkState.UNLOCKED else HotxPerkState.DISABLED
        }

        data.ability?.let { abilityName ->
            loadout.axeAbility.ability =
                try {
                    Ability.valueOf(abilityName)
                } catch (_: IllegalArgumentException) {
                    Ability.fromName(abilityName) ?: Ability.UNKNOWN
                }
        }

        return loadout
    }

    private fun headers() = mapOf(
        "Authorization" to "Bearer ${TokenManager.token}",
        "X-UUID" to PlayerData.playerUUID
    )
}