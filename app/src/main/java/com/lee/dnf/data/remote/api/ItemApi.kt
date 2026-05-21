package com.lee.dnf.data.remote.api

import com.lee.dnf.data.remote.model.*
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ItemApi {
    @GET("df/items")
    suspend fun searchItems(
        @Query("itemName") itemName: String,
        @Query("wordType") wordType: String? = "match",
        @Query("q") query: String? = null,
        @Query("limit") limit: Int? = 20,
        @Query("apikey") apiKey: String
    ): ItemResponse

    @GET("df/items/{itemId}")
    suspend fun getItemDetail(
        @Path("itemId") itemId: String,
        @Query("apikey") apiKey: String
    ): ItemDetailDto

    @GET("df/setitems")
    suspend fun searchSetItems(
        @Query("setItemName") setItemName: String,
        @Query("wordType") wordType: String? = "match",
        @Query("limit") limit: Int? = 20,
        @Query("apikey") apiKey: String
    ): SetItemResponse

    @GET("df/setitems/{setItemId}")
    suspend fun getSetItemDetail(
        @Path("setItemId") setItemId: String,
        @Query("apikey") apiKey: String
    ): SetItemDetailDto
}
