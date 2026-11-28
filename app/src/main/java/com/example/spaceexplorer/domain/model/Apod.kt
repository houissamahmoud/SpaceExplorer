package com.example.spaceexplorer.domain.model

data class Apod(
    val title: String,
    val date: String,
    val explanation: String,
    val url: String,
    val hdUrl: String? = null,
    val mediaType: String? = null,
    val copyright: String? = null
)
