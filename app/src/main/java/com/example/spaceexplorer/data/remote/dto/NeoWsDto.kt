package com.example.spaceexplorer.data.remote.dto

import com.google.gson.annotations.SerializedName

data class NeoWsFeedDto(
    @SerializedName("element_count") val elementCount: Int? = null,
    @SerializedName("near_earth_objects") val nearEarthObjects: Map<String, List<NeoWsItemDto>>? = null
)

data class NeoWsItemDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("nasa_jpl_url") val nasaJplUrl: String? = null,
    @SerializedName("absolute_magnitude_h") val absoluteMagnitudeH: Double? = null,
    @SerializedName("estimated_diameter") val estimatedDiameter: EstimatedDiameterDto? = null,
    @SerializedName("is_potentially_hazardous_asteroid") val isPotentiallyHazardousAsteroid: Boolean? = null,
    @SerializedName("close_approach_data") val closeApproachData: List<CloseApproachDataDto>? = null
)

data class EstimatedDiameterDto(
    @SerializedName("kilometers") val kilometers: DiameterMinMaxDto? = null
)

data class DiameterMinMaxDto(
    @SerializedName("estimated_diameter_min") val min: Double? = null,
    @SerializedName("estimated_diameter_max") val max: Double? = null
)

data class CloseApproachDataDto(
    @SerializedName("close_approach_date") val closeApproachDate: String? = null,
    @SerializedName("close_approach_date_full") val closeApproachDateFull: String? = null,
    @SerializedName("epoch_date_close_approach") val epochDateCloseApproach: Long? = null,
    @SerializedName("relative_velocity") val relativeVelocity: RelativeVelocityDto? = null,
    @SerializedName("miss_distance") val missDistance: MissDistanceDto? = null,
    @SerializedName("orbiting_body") val orbitingBody: String? = null
)

data class RelativeVelocityDto(
    @SerializedName("kilometers_per_hour") val kmPerHour: String? = null,
    @SerializedName("kilometers_per_second") val kmPerSec: String? = null
)

data class MissDistanceDto(
    @SerializedName("kilometers") val kilometers: String? = null,
    @SerializedName("lunar") val lunar: String? = null
)
