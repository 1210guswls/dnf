package com.lee.dnf.data.remote.model

import com.google.gson.annotations.SerializedName

data class ItemResponse(
    @SerializedName("rows") val rows: List<ItemDto>
)

data class ItemDto(
    @SerializedName("itemId") val itemId: String,
    @SerializedName("itemName") val itemName: String,
    @SerializedName("itemRarity") val itemRarity: String,
    @SerializedName("itemType") val itemType: String,
    @SerializedName("itemTypeDetail") val itemTypeDetail: String,
    @SerializedName("itemAvailableLevel") val itemAvailableLevel: Int
)

data class ItemDetailDto(
    @SerializedName("itemId") val itemId: String,
    @SerializedName("itemName") val itemName: String,
    @SerializedName("itemRarity") val itemRarity: String,
    @SerializedName("itemType") val itemType: String,
    @SerializedName("itemTypeDetail") val itemTypeDetail: String,
    @SerializedName("itemAvailableLevel") val itemAvailableLevel: Int,
    @SerializedName("itemExplain") val itemExplain: String?,
    @SerializedName("itemFlavorText") val itemFlavorText: String?,
    @SerializedName("itemStatus") val itemStatus: List<ItemStatDto>?,
    @SerializedName("setItemId") val setItemId: String?,
    @SerializedName("setItemName") val setItemName: String?,
    @SerializedName("fame") val fame: Int?
)

data class SetItemResponse(
    @SerializedName("rows") val rows: List<SetItemDto>
)

data class SetItemDto(
    @SerializedName("setItemId") val setItemId: String,
    @SerializedName("setItemName") val setItemName: String
)

data class SetItemDetailDto(
    @SerializedName("setItemId") val setItemId: String,
    @SerializedName("setItemName") val setItemName: String,
    @SerializedName("setItems") val setItems: List<SetItemInnerDto>?,
    @SerializedName("setItemOption") val setItemOption: List<SetOptionDto>?
)

data class SetOptionDto(
    @SerializedName("explain") val explain: String?,
    @SerializedName("detailExplain") val detailExplain: String?,
    @SerializedName("buffExplain") val buffExplain: String?,
    @SerializedName("buffExplainDetail") val buffExplainDetail: String?,
    @SerializedName("status") val status: List<ItemStatDto>?
)

data class SetItemInnerDto(
    @SerializedName("slotId") val slotId: String?,
    @SerializedName("slotName") val slotName: String?,
    @SerializedName("itemId") val itemId: String,
    @SerializedName("itemName") val itemName: String,
    @SerializedName("itemRarity") val itemRarity: String
)
