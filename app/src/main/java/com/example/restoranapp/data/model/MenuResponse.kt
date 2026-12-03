package com.example.restoranapp.data.model

import com.google.gson.annotations.SerializedName

data class MenuResponse(
    @SerializedName("data")
    val data: List<Menu>? = emptyList(),
)
