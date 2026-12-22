package ru.homework.dz_17.api

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import ru.homework.dz_17.model.Movie
import ru.homework.dz_17.model.MoviesCursorResponse

interface KinoApi {

    @GET("v1.5/movie")
    suspend fun catalogMovies(
        @Query("sortField") sortField: String = "rating.kp",
        @Query("sortType") sortType: String = "-1",
        @Query("rating.kp") rating: String = "7-10",
        @Query("limit") limit: Int = 30
    ): MoviesCursorResponse

    @GET("v1.5/movie")
    // жанр русским названием: slug api игнорирует
    suspend fun filteredMovies(
        @Query("genres.name") genres: String? = null,
        @Query("rating.kp") rating: String? = null,
        @Query("year") year: String? = null,
        @Query("sortField") sortField: String = "rating.kp",
        @Query("sortType") sortType: String = "-1",
        @Query("limit") limit: Int = 30
    ): MoviesCursorResponse

    @GET("v1.5/movie/{id}")
    suspend fun movieById(@Path("id") id: Long): Movie
}