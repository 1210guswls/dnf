package com.lee.dnf.domain.repository

import com.lee.dnf.domain.model.AuctionSold

interface AuctionRepository {
    suspend fun searchAuctionSold(itemName: String): Result<List<AuctionSold>>
}
