package ru.homework.dz_17

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ru.homework.dz_17.model.Movie

// юнит-тест модели: проверяем, что Gson правильно читает ответ API
class MovieTest {

    private val gson = Gson()

    @Test
    fun parsesBasicFields() {
        val json = """
            {
              "id": 31,
              "name": "Тестовый фильм",
              "year": 2024,
              "movieLength": 120,
              "rating": { "kp": 8.1, "imdb": 7.4 },
              "genres": [ { "id": 1, "name": "комедия" } ],
              "poster": { "previewUrl": "https://example.com/poster.jpg" }
            }
        """.trimIndent()

        val movie = gson.fromJson(json, Movie::class.java)

        assertEquals(31L, movie.id)
        assertEquals("Тестовый фильм", movie.name)
        assertEquals(2024, movie.year)
        assertEquals(120, movie.movieLength)
        // для double в JUnit нужен допуск
        assertEquals(8.1, movie.rating?.kp!!, 0.0)
        assertEquals(7.4, movie.rating?.imdb!!, 0.0)
        assertEquals("комедия", movie.genres?.first()?.name)
        assertEquals("https://example.com/poster.jpg", movie.poster?.previewUrl)
    }

    @Test
    fun missingFieldsAreNull() {
        val movie = gson.fromJson("""{"id": 7}""", Movie::class.java)

        assertEquals(7L, movie.id)
        assertNull(movie.name)
        assertNull(movie.year)
        assertNull(movie.rating)
        assertNull(movie.genres)
    }

    @Test
    fun displayNameUsesName() {
        val movie = Movie(id = 1, name = "Основное", alternativeName = "Запасное")
        assertEquals("Основное", movie.displayName)
    }

    @Test
    fun displayNameFallsBackToAlternativeName() {
        // у части фильмов в API name пустой, тогда берём alternativeName
        val movie = Movie(id = 2, name = "  ", alternativeName = "Альтернативное")
        assertEquals("Альтернативное", movie.displayName)
    }

    @Test
    fun displayNameFallsBackToEnName() {
        val movie = Movie(id = 3, enName = "English Title")
        assertEquals("English Title", movie.displayName)
    }

    @Test
    fun displayNameEmptyWhenAllNamesMissing() {
        val movie = Movie(id = 4)
        assertEquals("", movie.displayName)
    }
}