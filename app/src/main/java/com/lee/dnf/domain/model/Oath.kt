package com.lee.dnf.domain.model

data class CharacterOath(
    val oath: OathInfo?,
    val decisions: List<OathDecision>
)

data class OathInfo(
    val itemId: String,
    val itemName: String,
    val itemRarity: String,
    val oathPoint: Int
) {
    fun getImageUrl(): String = "https://img-api.neople.co.kr/df/items/$itemId"
}

data class OathDecision(
    val slotNo: Int,
    val itemId: String,
    val itemName: String,
    val itemRarity: String,
    val oathPoint: Int
) {
    fun getImageUrl(): String = "https://img-api.neople.co.kr/df/items/$itemId"
}
