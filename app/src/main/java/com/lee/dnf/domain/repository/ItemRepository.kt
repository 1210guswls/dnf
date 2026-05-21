package com.lee.dnf.domain.repository

import com.lee.dnf.domain.model.*

interface ItemRepository {
    suspend fun searchItems(itemName: String): Result<List<Item>>
    suspend fun getItemDetail(itemId: String): Result<ItemDetail>
    suspend fun searchSetItems(setItemName: String): Result<List<SetItem>>
    suspend fun getSetItemDetail(setItemId: String): Result<SetItemDetail>
}
