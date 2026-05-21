package com.lee.dnf.domain.model

data class AuctionSold(
    val itemId: String,
    val itemName: String,
    val itemRarity: String,
    val soldDate: String,
    val count: Int,
    val price: Long,
    val reinforce: Int,
    val refine: Int
) {
    fun getImageUrl(): String = "https://img-api.neople.co.kr/df/items/$itemId"
}
