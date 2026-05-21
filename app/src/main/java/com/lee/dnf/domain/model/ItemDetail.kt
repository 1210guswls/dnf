package com.lee.dnf.domain.model

data class ItemDetail(
    val itemId: String,
    val itemName: String,
    val itemRarity: String,
    val itemType: String,
    val itemTypeDetail: String,
    val level: Int,
    val explain: String?,
    val flavorText: String?,
    val status: List<ItemStat> = emptyList(),
    val setItemName: String? = null,
    val fame: Int? = null
) {
    fun getImageUrl(): String = "https://img-api.neople.co.kr/df/items/$itemId"
}

data class ItemStat(
    val name: String,
    val value: String
)
