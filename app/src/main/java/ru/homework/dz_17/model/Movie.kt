package ru.homework.dz_17.model

data class Movie(
    val id: Long,
    val name: String? = null,
    val alternativeName: String? = null,
    val enName: String? = null,
    val year: Int? = null,
    val description: String? = null,
    val shortDescription: String? = null,
    val movieLength: Int? = null,
    val type: String? = null,
    val genres: List<Genre>? = null,
    val countries: List<Country>? = null,
    val rating: Rating? = null,
    val poster: Poster? = null,
    val videos: Videos? = null
) {
    // у части фильмов name пустой
    val displayName: String
        get() = name?.takeIf { it.isNotBlank() }
            ?: alternativeName?.takeIf { it.isNotBlank() }
            ?: enName.orEmpty()
}

data class Genre(
    val id: Int? = null,
    val name: String? = null,
    val slug: String? = null
)

data class Country(
    val id: Int? = null,
    val name: String? = null
)

data class Rating(
    val kp: Double? = null,
    val imdb: Double? = null
)

data class Poster(
    val url: String? = null,
    val previewUrl: String? = null
)

data class Videos(
    val trailers: List<Trailer>? = null
)

data class Trailer(
    val url: String? = null,
    val name: String? = null,
    val site: String? = null
)

data class MoviesCursorResponse(
    val docs: List<Movie>? = null,
    val hasNext: Boolean? = null,
    val next: String? = null,
    val limit: Int? = null,
    val total: Long? = null
)