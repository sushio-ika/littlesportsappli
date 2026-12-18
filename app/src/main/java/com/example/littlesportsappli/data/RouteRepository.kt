package com.example.littlesportsappli.data

import android.util.Log
import com.google.maps.android.PolyUtil
import com.google.maps.android.SphericalUtil
import com.google.android.gms.maps.model.LatLng
import kotlin.text.replace
import kotlin.text.toIntOrNull
import com.google.android.gms.maps.model.LatLng as GoogleLatLng

class RouteRepository(private val apiService: apiInterface) {
    // 運動別速さ (分速)
    val WALK = 70
    val JOGGING = 120
    val RUNNING = 150

    val field_mask = "routes.distanceMeters,routes.duration,routes.staticDuration,routes.polyline.encodedPolyline,routes.legs.steps,routes.legs.steps.navigationInstruction"

    data class NavStep(
        val maneuver: String,
        val instructions: String,
        val distance: Int,
        val duration: Int,
        val location: LatLng = LatLng(0.0, 0.0)
    )
    data class RouteDetail(
        val points: List<LatLng>,
        val distance: Int,
        val duration: Int?,
        val navigation: List<NavStep>
    )

    // 目標の距離から三角形のルートを生成
    suspend fun generateDistanceRoute(
        startLatLng: LatLng,
        targetDistanceMeter: Double,
        apiKey: String
    ): RouteDetail? {
        val waypoints = mutableListOf<LatLng>()
        val sideLength = targetDistanceMeter / 6 - (targetDistanceMeter / 16) // 正六角形の1辺

        // ランダムな開始角度 (0〜360度)
        val randomAngle = (0..360).random().toDouble()

        // 中継点を計算
        val wp1 = SphericalUtil.computeOffset(startLatLng, sideLength, randomAngle)
        val wp2 = SphericalUtil.computeOffset(wp1, sideLength, randomAngle + 60.0)
        val wp3 = SphericalUtil.computeOffset(wp2, sideLength, randomAngle + 120.0)
        val wp4 = SphericalUtil.computeOffset(wp3, sideLength, randomAngle + 180.0)
        val wp5 = SphericalUtil.computeOffset(wp4, sideLength, randomAngle + 240.0)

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
            // if (distance in (targetDistanceMeter * 0.8)..(targetDistanceMeter * 1.2)) {
                val points = decodePolyline(route.polyline.encodedPolyline)
                val sec = route.duration.replace("s", "").toIntOrNull()
                val instructions = route.legs.flatMap { leg ->
                    leg.steps.mapNotNull { step ->
                        step.navigationInstruction?.let { nav ->
                            val stepSec = step.duration?.replace("s", "")?.toIntOrNull() ?: 0
                            val location = decodePolyline(step.polyline.encodedPolyline)
                            Log.d("RouteRepository", "location: $location")
                            NavStep(
                                maneuver = translateManeuver(nav.maneuver),
                                instructions = nav.instructions,
                                distance = step.distanceMeters ?: 0,
                                duration = stepSec,
                                location = location.firstOrNull() ?: LatLng(0.0, 0.0)
                            )
                        }
                    }
                }

                return RouteDetail(
                    points = points,
                    distance = route.distanceMeters,
                    duration = sec,
                    navigation = instructions
                )
            // }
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
    ): RouteDetail? {
        val waypoints = mutableListOf<LatLng>()
        val distance = translateDistance(targetTime, type)
        Log.d("RouteRepository", "distance: $distance")
        val sideLength = distance / 6 - (distance / 16)

        // ランダムな開始角度 (0〜360度)
        val randomAngle = (0..360).random().toDouble()

        // 中継点を計算
        val wp1 = SphericalUtil.computeOffset(startLatLng, sideLength, randomAngle)
        val wp2 = SphericalUtil.computeOffset(wp1, sideLength, randomAngle + 60.0)
        val wp3 = SphericalUtil.computeOffset(wp2, sideLength, randomAngle + 120.0)
        val wp4 = SphericalUtil.computeOffset(wp3, sideLength, randomAngle + 180.0)
        val wp5 = SphericalUtil.computeOffset(wp4, sideLength, randomAngle + 240.0)

        waypoints.add(wp1)
        waypoints.add(wp2)
        waypoints.add(wp3)
        waypoints.add(wp4)
        waypoints.add(wp5)

        val request = createRequest(startLatLng, waypoints)

        try {
            val response = apiService.getRoutes(apiKey = apiKey, fieldMask = field_mask, request = request)
            val route = response.routes.firstOrNull() ?: return null
            Log.d("RouteRepository", "API Response: $response")
            // 距離の判定 (例: 目標の 80% 〜 120% なら合格)
            val distanceMeter = route.distanceMeters.toDouble()
            if (distanceMeter in (distanceMeter * 0.8)..(distanceMeter * 1.2)) {
                val points = decodePolyline(route.polyline.encodedPolyline)
                val sec = route.duration.replace("s", "").toIntOrNull()
                val instructions = route.legs.flatMap { leg ->
                    leg.steps.mapNotNull { step ->
                        step.navigationInstruction?.let { nav ->
                            val stepSec = step.duration?.replace("s", "")?.toIntOrNull() ?: 0
                            val location = decodePolyline(step.polyline.encodedPolyline)
                            Log.d("RouteRepository", "location: $location")
                            NavStep(
                                maneuver = translateManeuver(nav.maneuver),
                                instructions = nav.instructions,
                                distance = step.distanceMeters ?: 0,
                                duration = stepSec,
                                location = location.firstOrNull() ?: LatLng(0.0, 0.0)
                            )
                        }
                    }
                }

                return RouteDetail(
                    points = points,
                    distance = route.distanceMeters,
                    duration = sec,
                    navigation = instructions
                )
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

    private fun translateManeuver(english: String): String {
        // レスポンスのルート案内を日本語に変換
        return when(english) {
            "DEPART" -> "出発"
            "ARRIVE" -> "到着"
            "HEADING" -> "進行方向"
            "TURN_LEFT" -> "左折"
            "TURN_RIGHT" -> "右折"
            "TURN_SHARP_LEFT" -> "急左折"
            "TURN_SHARP_RIGHT" -> "急右折"
            "TURN_SLIGHT_LEFT" -> "緩左折"
            "TURN_SLIGHT_RIGHT" -> "緩右折"
            else -> english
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
        fun toWaypoint(latLng: LatLng, isVia: Boolean) = Waypoint(
            location = WaypointLocation(
                latLng = RequestLatLng(latLng.latitude, latLng.longitude)
            ),
            via = isVia
        )

        return RoutesRequest(
            origin = toWaypoint(start, false),
            destination = toWaypoint(start, false),
            intermediates = waypoints.map { toWaypoint(it, true) },
            travelMode = "WALK"
        )
    }
}