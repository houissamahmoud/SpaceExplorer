package com.example.spaceexplorer.domain.model

data class Favorite(
    val id: Int,
    val nasaId: String,
    val itemType: String, // "Planet" ou "Asteroid"
    val name: String,
    val description: String,
    val imageUrl: String,
    val note: String?,
    val createdAt: String
)
