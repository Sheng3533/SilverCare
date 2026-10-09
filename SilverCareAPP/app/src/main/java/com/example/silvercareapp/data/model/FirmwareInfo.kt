package com.example.silvercareapp.data.model

data class FirmwareInfo(
    val currentVersion: String,
    val latestVersion: String,
    val updateSize: String,
    val releaseDate: String,
    val description: String,
    val updateAvailable: Boolean,
)
