package ru.homework.dz_17.api

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ru.homework.dz_17.BuildConfig

object ApiProvider {

    private const val BASE_URL = "https://api.poiskkino.dev/"

    val api: KinoApi by lazy {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    // без ключа сервер отдает 401
                    .header("X-API-KEY", BuildConfig.KINO_API_KEY)
                    .build()
                chain.proceed(request)
            }
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(KinoApi::class.java)
    }
}