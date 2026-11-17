package com.example.littlesportsappli.data

import com.google.android.gms.maps.model.LatLng
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlin.math.cos
import kotlin.math.sin

// ルートを生成する処理
class RouteRepository {
    // 練習用：お天気API
    /*private val api = Retrofit.Builder()
        .baseUrl("https://api.openweathermap.org/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(apiInterface::class.java)

    suspend fun fetchWeather(lat: Double, lon: Double, apiKey: String): WeatherResponse? {
        return try {
            api.getWeather(lat, lon, apiKey)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }*/


    // 指定された距離での周回ルートを生成する処理
    fun generateCircularRoute(center: LatLng, distanceKm: Double): List<LatLng> {
        val points = mutableListOf<LatLng>()
        val radius = distanceKm / 111.0 // 大まかな緯度経度換算
        val numPoints = 5 // 経由地の数

        points.add(center) // スタート地点

        for (i in 1 until numPoints) {
            val angle = Math.toRadians((360.0 / numPoints) * i)
            // 少しランダム性を加える
            val randomRadius = radius * (0.8 + Math.random() * 0.4)
            val nextLat = center.latitude + randomRadius * cos(angle)
            val nextLng = center.longitude + randomRadius * sin(angle) / cos(Math.toRadians(center.latitude))
            points.add(LatLng(nextLat, nextLng))
        }

        points.add(center) // ゴール地点（スタートに戻る）
        return points
    }

    // 距離が指定された場合のルートを生成する処理（引数：中心座標、距離（m））
    fun geneRouteDistance(center: LatLng, distance: Double) {

    }

    // 時間が指定された場合のルートを生成する処理（引数：中心座標、時間（分））
    fun geneRouteTime(center: LatLng, time: Int) {

    }

    // 経由地が指定された場合のルートを生成する処理（引数：中心座標、経由地座標）
    fun geneRouteLocation(center: LatLng, location: LatLng) {

    }
}