package com.example.hongkongweather

import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import retrofit2.Response
import android.net.ConnectivityManager

class MainActivity : AppCompatActivity() {

    private lateinit var btnFetchWeather: Button
    private lateinit var tvWeatherInfo: TextView
    private lateinit var progressBar: ProgressBar
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnFetchWeather = findViewById(R.id.btnFetchWeather)
        tvWeatherInfo = findViewById(R.id.tvWeatherInfo)
        progressBar = findViewById(R.id.progressBar)


        btnFetchWeather.setOnClickListener {
            fetchWeatherData()
        }
    }

    private fun fetchWeatherData() {
        if (!isNetworkAvailable()) {
            progressBar.visibility = android.view.View.GONE
            tvWeatherInfo.text = "Please check your network."
            Toast.makeText(this, "No internet", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = android.view.View.VISIBLE
        tvWeatherInfo.text = "Loading..."

        lifecycleScope.launch {
            try {
                tvWeatherInfo.text = "Connecting to the observatory..."
                val response: Response<NineDayWeatherResponse> =
                    RetrofitClient.instance.getNineDayForecast()

                progressBar.visibility = android.view.View.GONE

                if (response.isSuccessful) {
                    val weatherData = response.body()
                    if (weatherData != null) {
                        displayWeatherInfo(weatherData)
                    } else {
                        tvWeatherInfo.text = "Connection successful, but data is empty."
                    }
                } else {
                    tvWeatherInfo.text = "HTTP error: ${response.code()}\n"
                    val errorBody = response.errorBody()?.string()
                    if (errorBody != null) {
                        tvWeatherInfo.text = "error: $errorBody"
                    }
                }
            } catch (e: Exception) {
                progressBar.visibility = android.view.View.GONE
                tvWeatherInfo.text = "Error Type: ${e.javaClass.simpleName}\nmessage: ${e.message}"
                e.printStackTrace()
            }
        }
    }

    private fun displayWeatherInfo(data: NineDayWeatherResponse) {
        val sb = StringBuilder()

        sb.append("📅 Update time：${data.updateTime}\n\n")

        data.generalSituation?.let {
            sb.append("🌏 Overview：$it\n\n")
        }

        sb.append("📋 Forecast for the next three days：\n\n")

        data.weatherForecast?.take(3)?.forEach { day ->
            sb.append("${day.forecastDate} (${day.week})\n")
            sb.append("☀️ Weather：${day.forecastWeather}\n")

            sb.append("🌡️ temperature：${day.forecastMintemp.value}°C - ${day.forecastMaxtemp.value}°C\n")

            sb.append("💧 humidity：${day.forecastMinrh.value}% - ${day.forecastMaxrh.value}%\n")
            sb.append("💨 wind：${day.forecastWind}\n")

            day.PSR?.let {
                if (it.isNotEmpty()) {
                    sb.append("☔ Rainfall probability：$it\n")
                }
            }
            sb.append("------------------\n")
        }

        tvWeatherInfo.text = sb.toString()
    }

    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val networkInfo = connectivityManager.activeNetworkInfo
        return networkInfo != null && networkInfo.isConnected
    }
}