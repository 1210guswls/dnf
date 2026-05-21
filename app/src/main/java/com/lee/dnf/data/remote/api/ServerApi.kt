package com.lee.dnf.data.remote.api

import com.lee.dnf.data.remote.model.ServerListResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ServerApi {
    @GET("df/servers")
    suspend fun getServers(
        @Query("apikey") apiKey: String
    ): ServerListResponse
}
