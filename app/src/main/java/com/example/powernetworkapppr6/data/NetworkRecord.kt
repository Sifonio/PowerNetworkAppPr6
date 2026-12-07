package com.example.powernetworkapppr6.data

data class NetworkRecord(
    val date: String,
    val loadMw: Double,
    val status: String = "Штатний"
)