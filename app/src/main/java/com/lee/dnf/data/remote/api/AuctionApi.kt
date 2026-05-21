package com.lee.dnf.data.remote.api

import com.lee.dnf.data.remote.model.AuctionSoldResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface AuctionApi {
    @GET("df/auction-sold")
    suspend fun searchAuctionSold(
        @Query("itemName") itemName: String,
        @Query("wordType") wordType: String? = "match",
        @Query("limit") limit: Int? = 10,
        @Query("apikey") apiKey: String
    ): AuctionSoldResponse
}
