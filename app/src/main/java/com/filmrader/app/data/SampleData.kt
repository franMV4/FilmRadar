package com.filmrader.app.data

import com.filmrader.app.model.Alert
import com.filmrader.app.model.Movie
import com.filmrader.app.model.MovieStatus
import com.filmrader.app.model.StreamingPlatform
import com.filmrader.app.model.UserMovie
import com.filmrader.app.model.UserPreferences

object SampleData {
    val movies = listOf(
        Movie(
            id = "1",
            title = "Interstellar",
            year = 2014,
            genre = "Sci-Fi",
            synopsis = "Un grupo de exploradores viaja a través de un agujero de gusano en busca de un nuevo hogar para la humanidad.",
            rating = 8.6,
            platformAvailability = listOf(StreamingPlatform.NETFLIX, StreamingPlatform.PRIME),
            posterUrl = "https://image.tmdb.org/t/p/w500/nBNZadXqJSdt05SHLqgT0HuC5Gm.jpg"
        ),
        Movie(
            id = "2",
            title = "Dune",
            year = 2021,
            genre = "Aventura",
            synopsis = "Paul Atreides debe viajar al planeta más peligroso del universo para asegurar el futuro de su familia y su pueblo.",
            rating = 8.2,
            platformAvailability = listOf(StreamingPlatform.HBO),
            posterUrl = "https://image.tmdb.org/t/p/w500/d5NXSklXo0qyIYkgV94XAgMIckC.jpg"
        ),
        Movie(
            id = "3",
            title = "The Bear",
            year = 2022,
            genre = "Drama",
            synopsis = "Un chef regresa a Chicago para dirigir la humilde tienda de sándwiches de su familia.",
            rating = 8.4,
            platformAvailability = listOf(StreamingPlatform.HULU, StreamingPlatform.DISNEY),
            posterUrl = "https://image.tmdb.org/t/p/w500/eCdnVv0lS3psWcCGlG56s8pX5d5.jpg"
        ),
        Movie(
            id = "4",
            title = "Spider-Man: Across the Spider-Verse",
            year = 2023,
            genre = "Animación",
            synopsis = "Miles Morales se embarca en una aventura a través del multiverso junto a Gwen Stacy y un nuevo equipo de Spider-Personas.",
            rating = 8.7,
            platformAvailability = listOf(StreamingPlatform.DISNEY, StreamingPlatform.NETFLIX),
            posterUrl = "https://image.tmdb.org/t/p/w500/8Vt6mWEReuy4Of61Lnj5Xj704m8.jpg"
        )
    )

    val samplePreferences = UserPreferences(
        name = "Laura",
        email = "laura@example.com",
        platforms = setOf(StreamingPlatform.NETFLIX, StreamingPlatform.DISNEY, StreamingPlatform.PRIME),
        notificationsEnabled = true,
        darkTheme = false,
        language = "es"
    )

    val userMovies = listOf(
        UserMovie(movies[0], MovieStatus.POR_VER),
        UserMovie(movies[1], MovieStatus.VISTA),
        UserMovie(movies[2], MovieStatus.FAVORITA),
        UserMovie(movies[3], MovieStatus.POR_VER)
    )

    val alerts = listOf(
        Alert(
            movieTitle = "Interstellar",
            platform = StreamingPlatform.NETFLIX,
            isAvailable = true,
            message = "Interstellar ya está disponible en Netflix"
        ),
        Alert(
            movieTitle = "The Bear",
            platform = StreamingPlatform.DISNEY,
            isAvailable = false,
            message = "The Bear salió temporalmente de Disney+"
        )
    )
}
