package com.example.spaceexplorer.ui.model

enum class SpaceEventType { SOLAR_FLARE, CME, GEOMAGNETIC_STORM }

data class SpaceEvent(
    val id: String,
    val type: SpaceEventType,
    val title: String,
    val date: String,
    val intensity: String,
    val description: String
)
