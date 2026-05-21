package com.lee.dnf.data.remote.model

import com.google.gson.annotations.SerializedName

data class AuctionSoldResponse(
    @SerializedName("rows") val rows: List<AuctionSoldDto>
)

data class AuctionSoldDto(
    @SerializedName("itemId") val itemId: String,
    @SerializedName("itemName") val itemName: String,
    @SerializedName("itemAvailableLevel") val itemAvailableLevel: Int,
    @SerializedName("itemRarity") val itemRarity: String,
    @SerializedName("itemType") val itemType: String,
    @SerializedName("itemTypeDetail") val itemTypeDetail: String,
    @SerializedName("soldDate") val soldDate: String,
    @SerializedName("count") val count: Int,
    @SerializedName("price") val price: Long,
    @SerializedName("reinforce") val reinforce: Int,
    @SerializedName("amplifyName") val amplifyName: String?,
    @SerializedName("refine") val refine: Int
)
