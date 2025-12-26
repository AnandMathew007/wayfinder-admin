package com.example.wayfinder_prototype.models

data class RoomModel(
    val roomId: String,
    val name: String,
    val floor: Int,
    val x: Double,
    val y: Double,
    val z: Double
)
