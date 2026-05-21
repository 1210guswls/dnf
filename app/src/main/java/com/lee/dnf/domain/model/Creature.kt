package com.lee.dnf.domain.model

data class Creature(
    val itemName: String,
    val itemRarity: String,
    val itemId: String
) {
    fun getImageUrl(): String = "https://img-api.neople.co.kr/df/items/$itemId"
}
