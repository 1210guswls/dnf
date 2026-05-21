package com.lee.dnf.data.remote.model

import com.google.gson.annotations.SerializedName

data class StatDto(
    @SerializedName("name") val name: String,
    @SerializedName("value") val value: Double
)

data class ItemStatDto(
    @SerializedName("name") val name: String,
    @SerializedName("value") val value: Any
)
