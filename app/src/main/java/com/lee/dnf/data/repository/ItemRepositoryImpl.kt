package com.lee.dnf.data.repository

import com.lee.dnf.BuildConfig
import com.lee.dnf.data.remote.api.ItemApi
import com.lee.dnf.domain.model.*
import com.lee.dnf.domain.repository.ItemRepository
import javax.inject.Inject

class ItemRepositoryImpl @Inject constructor(
    private val itemApi: ItemApi
) : ItemRepository {

    override suspend fun searchItems(itemName: String): Result<List<Item>> {
        return try {
            val wordType = if (itemName.length in 2..12) "full" else "match"
            val response = itemApi.searchItems(itemName, wordType, limit = 100, apiKey = BuildConfig.DNF_API_KEY)
            Result.success(response.rows.map { Item(it.itemId, it.itemName, it.itemRarity, it.itemType, it.itemTypeDetail, it.itemAvailableLevel) })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getItemDetail(itemId: String): Result<ItemDetail> {
        return try {
            val dto = itemApi.getItemDetail(itemId, BuildConfig.DNF_API_KEY)
            Result.success(ItemDetail(dto.itemId, dto.itemName, dto.itemRarity, dto.itemType, dto.itemTypeDetail, dto.itemAvailableLevel, dto.itemExplain, dto.itemFlavorText, dto.itemStatus?.map { ItemStat(it.name, it.value.toString()) } ?: emptyList(), dto.setItemName, dto.fame))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun searchSetItems(setItemName: String): Result<List<SetItem>> {
        return try {
            val wordType = if (setItemName.length in 2..12) "full" else "match"
            val response = itemApi.searchSetItems(setItemName, wordType, limit = 100, apiKey = BuildConfig.DNF_API_KEY)
            Result.success(response.rows.map { SetItem(it.setItemId, it.setItemName) })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSetItemDetail(setItemId: String): Result<SetItemDetail> {
        return try {
            val dto = itemApi.getSetItemDetail(setItemId, BuildConfig.DNF_API_KEY)
            Result.success(SetItemDetail(
                dto.setItemId, dto.setItemName,
                dto.setItems?.map { SetItemInner(it.itemId, it.itemName, it.itemRarity, it.slotName) } ?: emptyList(),
                dto.setItemOption?.map { opt -> SetOption(opt.explain ?: opt.detailExplain, opt.buffExplain ?: opt.buffExplainDetail, opt.status?.map { s -> ItemStat(s.name, s.value.toString()) } ?: emptyList()) } ?: emptyList()
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
