package com.lee.dnf.domain.repository

import com.lee.dnf.domain.model.Server

interface ServerRepository {
    suspend fun getServers(): Result<List<Server>>
}
