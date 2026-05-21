package com.lee.dnf.domain.model

data class Item(
    val itemId: String,
    val itemName: String,
    val itemRarity: String,
    val itemType: String,
    val itemTypeDetail: String,
    val level: Int
) {
    fun getImageUrl(): String = "https://img-api.neople.co.kr/df/items/$itemId"
}
