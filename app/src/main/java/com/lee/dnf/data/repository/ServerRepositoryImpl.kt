package com.lee.dnf.data.repository

import com.lee.dnf.BuildConfig
import com.lee.dnf.data.remote.api.ServerApi
import com.lee.dnf.domain.model.Server
import com.lee.dnf.domain.repository.ServerRepository
import javax.inject.Inject

class ServerRepositoryImpl @Inject constructor(
    private val serverApi: ServerApi
) : ServerRepository {

    override suspend fun getServers(): Result<List<Server>> {
        return try {
            val response = serverApi.getServers(BuildConfig.DNF_API_KEY)
            Result.success(response.rows.map { Server(it.serverId, it.serverName) })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
