package com.example.hongkongweather

data class NineDayWeatherResponse(
    val generalSituation: String?,
    val weatherForecast: List<ForecastDay>?,
    val updateTime: String
)

data class ValueObject(
    val value: Int,
    val unit: String
)

data class ForecastDay(
    val forecastDate: String,
    val week: String,
    val forecastWeather: String,
    val forecastMaxtemp: ValueObject,
    val forecastMintemp: ValueObject,
    val forecastMaxrh: ValueObject,
    val forecastMinrh: ValueObject,
    val forecastWind: String,
    val ForecastIcon: Int,
    val PSR: String?
)