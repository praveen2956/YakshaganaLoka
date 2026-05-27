package com.yakshagana.loka.model

// Represents a Yakshagana Troupe
data class Mela(
    val id: String = "",
    val name: String = "",
    val contactNumber: String = "",
    val managerUserId: String = "",
)

// Represents an individual performer
data class Artist(
    val id: String = "",
    val name: String = "",
    val specialization: String = "",
    val imageUrl: String = "",
    val biography: String = ""
)

// Represents a single scheduled show
data class Performance(
    val id: String = "",
    val melaId: String = "",
    val date: String = "",
    val time: String = "",
    val locationName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
)

// Represents an audio clip for Talamaddale Radio
data class AudioClip(
    val id: String = "",
    val title: String = "",
    val artistName: String = "",
    val audioUrl: String = "",
    val duration: String = "",
)