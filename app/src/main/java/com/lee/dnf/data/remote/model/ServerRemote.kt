package com.lee.dnf.data.remote.model

import com.google.gson.annotations.SerializedName

data class ServerListResponse(
    @SerializedName("rows") val rows: List<ServerDto>
)

data class ServerDto(
    @SerializedName("serverId") val serverId: String,
    @SerializedName("serverName") val serverName: String
)
