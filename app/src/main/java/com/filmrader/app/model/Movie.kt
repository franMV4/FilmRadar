package com.filmrader.app.model

data class Movie(
    val id: String,
    val title: String,
    val year: Int,
    val genre: String,
    val synopsis: String,
    val rating: Double,
    val platformAvailability: List<StreamingPlatform>,
    val posterUrl: String
)

enum class MovieStatus { POR_VER, VISTA, FAVORITA }

data class UserMovie(
    val movie: Movie,
    val status: MovieStatus
)

data class Alert(
    val movieTitle: String,
    val platform: StreamingPlatform,
    val isAvailable: Boolean,
    val message: String
)

enum class StreamingPlatform(val label: String) {
    NETFLIX("Netflix"),
    PRIME("Prime Video"),
    DISNEY("Disney+"),
    HBO("HBO"),
    APPLE("Apple TV+"),
    HULU("Hulu")
}

data class UserPreferences(
    val name: String = "", 
    val email: String = "",
    val platforms: Set<StreamingPlatform> = emptySet(),
    val notificationsEnabled: Boolean = true,
    val darkTheme: Boolean = false,
    val language: String = "es"
)
