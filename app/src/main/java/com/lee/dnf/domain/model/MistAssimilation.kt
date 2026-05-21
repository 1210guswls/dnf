package com.lee.dnf.domain.model

data class MistAssimilation(
    val level: Int,
    val expRate: String,
    val stats: List<MistStat>
)

data class MistStat(
    val name: String,
    val value: String
)
