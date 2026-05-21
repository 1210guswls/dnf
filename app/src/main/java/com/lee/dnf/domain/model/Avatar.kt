package com.lee.dnf.domain.model

data class Avatar(
    val slotName: String,
    val itemName: String,
    val itemRarity: String,
    val itemId: String,
    val emblems: List<Emblem> = emptyList()
) {
    fun getImageUrl(): String = "https://img-api.neople.co.kr/df/items/$itemId"
}

data class Emblem(
    val itemName: String,
    val itemRarity: String
)
