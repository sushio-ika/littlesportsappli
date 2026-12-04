package com.example.littlesportsappli.data

import android.util.Log
import com.google.maps.android.PolyUtil
import com.google.maps.android.SphericalUtil
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLng as GoogleLatLng

class RouteRepository(private val apiService: apiInterface) {
    // 運動別速さ (分速)
    val WALK = 70
    val JOGGING = 120
    val RUNNING = 150

    val field_mask = "routes.distanceMeters,routes.duration,routes.staticDuration,routes.polyline.encodedPolyline,routes.legs.steps.navigationInstruction"

    data class NavStep(
        val instructions: String,
        val distance: Int,
    )
    data class RouteDetail(
        val points: List<LatLng>,
        val distance: Int,
        val duration: String,
        val navigation: List<NavStep>
    )

    // 目標の距離から三角形のルートを生成
    suspend fun generateDistanceRoute(
        startLatLng: LatLng,
        targetDistanceMeter: Double,
        apiKey: String
    ): RouteDetail? {
        val waypoints = mutableListOf<LatLng>()
        val sideLength = targetDistanceMeter / 12 // 正三角形の1辺

        // ランダムな開始角度 (0〜360度)
        val randomAngle = (0..360).random().toDouble()

        // 中継点を計算
        val wp1 = SphericalUtil.computeOffset(startLatLng, sideLength, randomAngle)
        val wp2 = SphericalUtil.computeOffset(wp1, sideLength, randomAngle + 60.0)
        val wp3 = SphericalUtil.computeOffset(wp2, sideLength, randomAngle + 60.0)
        val wp4 = SphericalUtil.computeOffset(wp3, sideLength, randomAngle + 60.0)
        val wp5 = SphericalUtil.computeOffset(wp4, sideLength, randomAngle + 60.0)

        waypoints.add(wp1)
        waypoints.add(wp2)
        waypoints.add(wp3)
        waypoints.add(wp4)
        waypoints.add(wp5)

        val request = createRequest(startLatLng, waypoints)

        try {
            val response = apiService.getRoutes(apiKey = apiKey, fieldMask = field_mask, request = request)
            val route = response.routes.firstOrNull() ?: return null
            Log.d("RouteRepository", "API Response: $route")

            // 距離の判定
            val distance = route.distanceMeters.toDouble()
            if (distance in (targetDistanceMeter * 0.8)..(targetDistanceMeter * 1.2)) {
                val points = decodePolyline(route.polyline.encodedPolyline)
                val instructions = route.legs.flatMap { leg ->
                    leg.steps.mapNotNull { step ->
                        step.navigationInstruction?.let { nav ->
                            NavStep(
                                instructions = nav.instructions,
                                distance = nav.distanceMeters,
                            )
                        }
                    }
                }

                return RouteDetail(
                    points = points,
                    distance = route.distanceMeters,
                    duration = route.duration,
                    navigation = instructions
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("RouteRepository", "API Error: ${e.message}")
        }
        return null
    }

    // 目標の時間からルートを生成
    suspend fun generateTimeRoute(
        startLatLng: LatLng,
        targetTime: Int,
        type: String,
        apiKey: String
    ): List<LatLng>? {
        val waypoints = mutableListOf<LatLng>()
        val distance = translateDistance(targetTime, type)
        val sideLength = distance / 3.3 // 正三角形の1辺

        // ランダムな開始角度 (0〜360度)
        val randomAngle = (0..360).random().toDouble()

        // 中継点を計算
        val wp1 = SphericalUtil.computeOffset(startLatLng, sideLength, randomAngle)
        val wp2 = SphericalUtil.computeOffset(wp1, sideLength, randomAngle + 120.0)

        waypoints.add(wp1)
        waypoints.add(wp2)

        val request = createRequest(startLatLng, waypoints)

        try {
            val response = apiService.getRoutes(apiKey = apiKey, fieldMask = field_mask, request = request)
            val route = response.routes.firstOrNull() ?: return null
            Log.d("RouteRepository", "API Response: $response")
            // 距離の判定 (例: 目標の 80% 〜 120% なら合格)
            val distanceMeter = route.distanceMeters.toDouble()
            if (distanceMeter in (distanceMeter * 0.8)..(distanceMeter * 1.2)) {
                // 合格ならポリラインをデコードして返す
                return decodePolyline(route.polyline.encodedPolyline)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("RouteRepository", "API Error: ${e.message}")
        }
        return null
    }

    private fun translateDistance(time: Int, type: String): Double {
        // 時間（分）を距離（m）に変換
        return when (type) {
            "jog" -> (time * JOGGING).toDouble()
            "run" -> (time * RUNNING).toDouble()
            else -> (time * WALK).toDouble()
        }
    }

    private fun decodePolyline(encodedPath: String): List<GoogleLatLng> {
        // Polyline をデコードする関数
        return PolyUtil.decode(encodedPath)
    }

    private fun createRequest(
        start: LatLng,
        waypoints: List<LatLng>
    ): RoutesRequest {
        // LatLng を Waypoint 形式に変換
        fun toWaypoint(latLng: LatLng) = Waypoint(
            location = WaypointLocation(
                latLng = RequestLatLng(latLng.latitude, latLng.longitude)
            ),
            via = false
        )

        return RoutesRequest(
            origin = toWaypoint(start),
            destination = toWaypoint(start),
            intermediates = waypoints.map { toWaypoint(it) },
            travelMode = "WALK"
        )
    }
}