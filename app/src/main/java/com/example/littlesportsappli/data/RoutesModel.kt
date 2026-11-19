package com.example.littlesportsappli.data

import com.google.gson.annotations.SerializedName

/*リクエスト*/
data class RoutesRequest(
    val origin: Waypoint,
    val destination: Waypoint,
    val intermediates: List<Waypoint>? = null,
    val travelMode: String = "WALK", // 徒歩
    val routingPreference: String = "ROUTING_PREFERENCE_UNSPECIFIED",
    val computeAlternativeRoutes: Boolean = false,
    val languageCode: String = "ja-JP",
    val units: String = "METRIC"
)

// 地点情報を包むクラス
data class Waypoint(
    val location: WaypointLocation
)

// 座標情報を包むクラス
data class WaypointLocation(
    val latLng: RequestLatLng
)

// リクエスト用の座標（Response用と構造を合わせるため）
data class RequestLatLng(
    val latitude: Double,
    val longitude: Double
)

/*レスポンス*/
// ルートの配列
data class RoutesResponse (
    val routes: List<Route>
)

// ルートごとの情報
data class Route (
    val distanceMeters: Int,
    val duration: String,
    val staticDuration: String,
    val polyline: Polyline,
    //val legs: List<Leg>,
    //val viewport: Viewport
)

// ルートを地図に表示するための文字列
data class Polyline (
    val encodedPolyline: String
)

// 経路の各部分
data class Leg (
    val distanceMeters: Int,
    val duration: String,
    val steps: List<Step>
)

// 経路の各部分ごとの情報
data class Step (
    val distanceMeters: Int,
    val duration: String,
    val polyline: Polyline
)

// ルート全体が綺麗に収まる座標の範囲
data class Viewport (
    val low: LatLng,
    val high: LatLng
)

// 座標
data class LatLng (
    val lat: Double,
    val lng: Double
)