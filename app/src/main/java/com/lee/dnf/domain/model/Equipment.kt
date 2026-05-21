package com.lee.dnf.domain.model

data class Equipment(
    val slotName: String,
    val itemName: String,
    val itemRarity: String,
    val reinforce: Int,
    val amplifyName: String?,
    val refine: Int,
    val itemId: String
) {
    fun getImageUrl(): String {
        return "https://img-api.neople.co.kr/df/items/$itemId"
    }
}
