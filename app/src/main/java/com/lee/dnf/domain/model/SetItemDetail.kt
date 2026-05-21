package com.lee.dnf.domain.model

data class SetItemDetail(
    val setItemId: String,
    val setItemName: String,
    val items: List<SetItemInner>,
    val options: List<SetOption>
)

data class SetOption(
    val explain: String?,
    val buffExplain: String?,
    val status: List<ItemStat> = emptyList()
)

data class SetItemInner(
    val itemId: String,
    val itemName: String,
    val itemRarity: String,
    val slotName: String?
) {
    fun getImageUrl(): String = "https://img-api.neople.co.kr/df/items/$itemId"
}
