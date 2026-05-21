package com.lee.dnf.domain.model

data class ServerList(
    val rows: List<Server>
)

data class Server(
    val serverId: String,
    val serverName: String
)
