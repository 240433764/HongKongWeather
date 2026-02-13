package com.example.hongkongweather

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface HkoApiService {

    @GET("weather.php")
    suspend fun getNineDayForecast(
        @Query("dataType") dataType: String = "fnd",
        @Query("lang") lang: String = "tc"
    ): Response<NineDayWeatherResponse>
}