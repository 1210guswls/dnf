package com.lee.dnf.data.repository

import com.lee.dnf.BuildConfig
import com.lee.dnf.data.remote.api.AuctionApi
import com.lee.dnf.domain.model.AuctionSold
import com.lee.dnf.domain.repository.AuctionRepository
import javax.inject.Inject

class AuctionRepositoryImpl @Inject constructor(
    private val auctionApi: AuctionApi
) : AuctionRepository {

    override suspend fun searchAuctionSold(itemName: String): Result<List<AuctionSold>> {
        return try {
            val wordType = if (itemName.length in 2..12) "full" else "match"
            val response = auctionApi.searchAuctionSold(itemName, wordType, apiKey = BuildConfig.DNF_API_KEY)
            Result.success(response.rows.map { AuctionSold(it.itemId, it.itemName, it.itemRarity, it.soldDate, it.count, it.price, it.reinforce, it.refine) })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
