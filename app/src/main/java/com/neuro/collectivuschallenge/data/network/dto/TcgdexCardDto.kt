package com.neuro.collectivuschallenge.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TcgdexCardDto(
    @SerialName("id") val id: String,
    @SerialName("localId") val localId: String,
    @SerialName("name") val name: String,
    @SerialName("image") val image: String? = null,
    @SerialName("category") val category: String,
    @SerialName("illustrator") val illustrator: String? = null,
    @SerialName("rarity") val rarity: String? = null,
    @SerialName("set") val set: TcgdexSetBriefDto,
    @SerialName("variants") val variants: TcgdexVariantsDto,
    @SerialName("boosters") val boosters: List<TcgdexBoosterDto>? = null,
    @SerialName("pricing") val pricing: TcgdexPricingDto? = null,
    @SerialName("updated") val updated: String,
    @SerialName("dexId") val dexId: List<Int>? = null,
    @SerialName("hp") val hp: Int? = null,
    @SerialName("types") val types: List<String>? = null,
    @SerialName("evolveFrom") val evolveFrom: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("level") val level: String? = null,
    @SerialName("stage") val stage: String? = null,
    @SerialName("suffix") val suffix: String? = null,
    @SerialName("item") val item: TcgdexItemDto? = null,
    @SerialName("attacks") val attacks: List<TcgdexAttackDto>? = null,
    @SerialName("weaknesses") val weaknesses: List<TcgdexWeaknessDto>? = null,
    @SerialName("resistances") val resistances: List<TcgdexResistanceDto>? = null,
    @SerialName("retreat") val retreat: Int? = null,
    @SerialName("regulationMark") val regulationMark: String? = null,
    @SerialName("legal") val legal: TcgdexLegalDto? = null,
    @SerialName("effect") val effect: String? = null,
    @SerialName("trainerType") val trainerType: String? = null,
    @SerialName("energyType") val energyType: String? = null,
)

@Serializable
data class TcgdexSetBriefDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("logo") val logo: String? = null,
    @SerialName("symbol") val symbol: String? = null,
    @SerialName("cardCount") val cardCount: TcgdexCardCountDto,
)

@Serializable
data class TcgdexCardCountDto(
    @SerialName("official") val official: Int? = null,
    @SerialName("total") val total: Int? = null,
)

@Serializable
data class TcgdexVariantsDto(
    @SerialName("normal") val normal: Boolean? = null,
    @SerialName("reverse") val reverse: Boolean? = null,
    @SerialName("holo") val holo: Boolean? = null,
    @SerialName("firstEdition") val firstEdition: Boolean? = null,
    @SerialName("wPromo") val wPromo: Boolean? = null,
)

@Serializable
data class TcgdexBoosterDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("logo") val logo: String? = null,
    @SerialName("artwork_front") val artwork_front: String? = null,
    @SerialName("artwork_back") val artwork_back: String? = null,
)

@Serializable
data class TcgdexPricingDto(
    @SerialName("tcgplayer") val tcgplayer: TcgdexTcgPlayerPricingDto? = null,
    @SerialName("cardmarket") val cardmarket: TcgdexCardMarketPricingDto? = null,
)

@Serializable
data class TcgdexTcgPlayerPricingDto(
    @SerialName("updated") val updated: Long,
    @SerialName("unit") val unit: Int,
    @SerialName("normal") val normal: TcgdexPriceVariantDto? = null,
    @SerialName("holofoil") val holofoil: TcgdexPriceVariantDto? = null,
    @SerialName("reverse-holofoil") val reverseHolofoil: TcgdexPriceVariantDto? = null,
    @SerialName("1st-edition") val firstEdition: TcgdexPriceVariantDto? = null,
    @SerialName("1st-edition-holofoil") val firstEditionHolofoil: TcgdexPriceVariantDto? = null,
    @SerialName("unlimited") val unlimited: TcgdexPriceVariantDto? = null,
    @SerialName("unlimited-holofoil") val unlimitedHolofoil: TcgdexPriceVariantDto? = null,
)

@Serializable
data class TcgdexPriceVariantDto(
    @SerialName("lowPrice") val lowPrice: Double? = null,
    @SerialName("midPrice") val midPrice: Double? = null,
    @SerialName("highPrice") val highPrice: Double? = null,
    @SerialName("marketPrice") val marketPrice: Double? = null,
    @SerialName("directLowPrice") val directLowPrice: Double? = null,
)

@Serializable
data class TcgdexCardMarketPricingDto(
    @SerialName("updated") val updated: String? = null,
    @SerialName("unit") val unit: String? = null,
    @SerialName("avg") val avg: Double? = null,
    @SerialName("low") val low: Double? = null,
    @SerialName("trend") val trend: Double? = null,
    @SerialName("avg1") val avg1: Double? = null,
    @SerialName("avg7") val avg7: Double? = null,
    @SerialName("avg30") val avg30: Double? = null,
    @SerialName("avg-holo") val avgHolo: Double? = null,
    @SerialName("low-holo") val lowHolo: Double? = null,
    @SerialName("trend-holo") val trendHolo: Double? = null,
    @SerialName("avg1-holo") val avg1Holo: Double? = null,
    @SerialName("avg7-holo") val avg7Holo: Double? = null,
    @SerialName("avg30-holo") val avg30Holo: Double? = null,
)

@Serializable
data class TcgdexItemDto(
    @SerialName("name") val name: String,
    @SerialName("effect") val effect: String,
)

@Serializable
data class TcgdexAttackDto(
    @SerialName("cost") val cost: List<String>? = null,
    @SerialName("name") val name: String,
    @SerialName("effect") val effect: String? = null,
    @SerialName("damage") val damage: Int? = null,
)

@Serializable
data class TcgdexWeaknessDto(
    @SerialName("type") val type: String,
    @SerialName("value") val value: String,
)

@Serializable
data class TcgdexResistanceDto(
    @SerialName("type") val type: String,
    @SerialName("value") val value: String,
)

@Serializable
data class TcgdexLegalDto(
    @SerialName("standard") val standard: Boolean? = null,
    @SerialName("expanded") val expanded: Boolean? = null,
)
