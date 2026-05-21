package com.lee.dnf.domain.model

data class CharacterStatus(
    val buff: List<Stat>,
    val status: List<Stat>
)

data class Stat(
    val name: String,
    val value: Double
)
