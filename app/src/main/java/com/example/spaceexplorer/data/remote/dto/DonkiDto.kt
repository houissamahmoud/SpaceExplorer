package com.example.spaceexplorer.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SolarFlareDto(
    @SerializedName("flrID") val flrId: String? = null,
    @SerializedName("beginTime") val beginTime: String? = null,
    @SerializedName("peakTime") val peakTime: String? = null,
    @SerializedName("endTime") val endTime: String? = null,
    @SerializedName("classType") val classType: String? = null,
    @SerializedName("sourceLocation") val sourceLocation: String? = null,
    @SerializedName("activeRegionNum") val activeRegionNum: Int? = null,
    @SerializedName("note") val note: String? = null
)

data class CmeDto(
    @SerializedName("activityID") val activityId: String? = null,
    @SerializedName("startTime") val startTime: String? = null,
    @SerializedName("sourceLocation") val sourceLocation: String? = null,
    @SerializedName("note") val note: String? = null,
    @SerializedName("cmeAnalyses") val cmeAnalyses: List<CmeAnalysisDto>? = null
)

data class CmeAnalysisDto(
    @SerializedName("speed") val speed: Double? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("isMostAccurate") val isMostAccurate: Boolean? = null,
    @SerializedName("note") val note: String? = null
)

data class GeomagneticStormDto(
    @SerializedName("gstID") val gstId: String? = null,
    @SerializedName("startTime") val startTime: String? = null,
    @SerializedName("allKpIndex") val allKpIndex: List<KpIndexDto>? = null,
    @SerializedName("messageURL") val messageUrl: String? = null
)

data class KpIndexDto(
    @SerializedName("observedTime") val observedTime: String? = null,
    @SerializedName("kpIndex") val kpIndex: Double? = null,
    @SerializedName("source") val source: String? = null
)
