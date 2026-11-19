package com.example.littlesportsappli.data

import android.util.Log
import kotlin.text.firstOrNull
import kotlin.text.toDouble
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil
import com.google.android.gms.maps.model.LatLng as GoogleLatLng

class RouteRepository(private val apiService: apiInterface) {

    suspend fun generateLoopRoute(
        start: LatLng,
        targetDistanceMeter: Double,
        apiKey: String
    ): List<LatLng>? {
        val maxRetries = 1
        var currentRetry = 0

        Log.d("RouteRepository", "Generating loop route...")
        while (currentRetry < maxRetries) {
            // 1. ランダムな経由地を生成 (半径は目標距離の約1/8〜1/6程度が目安)
            val waypoints = createRandomWaypoints(start, targetDistanceMeter / 6)

            // 2. APIリクエスト用オブジェクト作成
            val request = createRequest(start, waypoints)

            try {
                val fieldMask = "routes.distanceMeters,routes.duration,routes.polyline.encodedPolyline"
                val response = apiService.getRoutes(apiKey = apiKey, fieldMask = fieldMask, request = request)
                val route = response.routes.firstOrNull() ?: continue
                Log.d("RouteRepository", "API Response: $response")
                // 3. 距離の判定 (例: 目標の 80% 〜 120% なら合格)
                val distance = route.distanceMeters.toDouble()
                if (distance in (targetDistanceMeter * 0.8)..(targetDistanceMeter * 1.2)) {
                    // 合格ならポリラインをデコードして返す
                    return decodePolyline(route.polyline.encodedPolyline)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("RouteRepository", "API Error: ${e.message}")
            }
            currentRetry++
        }
        return null // 見つからなかった場合
    }

    private fun createRandomWaypoints(center: LatLng, radiusMeter: Double): List<LatLng> {
        // ここで北東、南東、南西のように角度を分けてランダム地点を作ると四角に近い形になりやすい
        return listOf(
            calculateOffset(center, radiusMeter, 45.0 + Math.random() * 90.0), // 北東〜南東
            calculateOffset(center, radiusMeter * 1.4, 135.0 + Math.random() * 90.0), // 南東〜南西
            calculateOffset(center, radiusMeter, 225.0 + Math.random() * 90.0)  // 南西〜北西
        )
    }

    // 緯度経度の計算ロジック (簡易版)
    private fun calculateOffset(base: LatLng, distance: Double, bearing: Double): LatLng {
        val latR = Math.toRadians(base.latitude)
        val lngR = Math.toRadians(base.longitude)
        val bR = Math.toRadians(bearing)
        val rEarth = 6378137.0 // 地球の半径(m)

        val newLat = Math.asin(Math.sin(latR) * Math.cos(distance / rEarth) +
                Math.cos(latR) * Math.sin(distance / rEarth) * Math.cos(bR))
        val newLng = lngR + Math.atan2(Math.sin(bR) * Math.sin(distance / rEarth) * Math.cos(latR),
            Math.cos(distance / rEarth) - Math.sin(latR) * Math.sin(newLat))

        return LatLng(Math.toDegrees(newLat), Math.toDegrees(newLng))
    }

    private fun decodePolyline(encodedPath: String): List<GoogleLatLng> {
        return PolyUtil.decode(encodedPath)
    }

    private fun createRequest(
        start: LatLng,
        waypoints: List<LatLng>
    ): RoutesRequest {
        // LatLng を Waypoint 形式に変換する関数
        fun toWaypoint(latLng: LatLng) = Waypoint(
            location = WaypointLocation(
                latLng = RequestLatLng(latLng.latitude, latLng.longitude)
            )
        )

        return RoutesRequest(
            origin = toWaypoint(start),
            destination = toWaypoint(start), // 周回ルートなのでスタートとゴールは同じ
            intermediates = waypoints.map { toWaypoint(it) },
            travelMode = "WALK"
        )
    }
}