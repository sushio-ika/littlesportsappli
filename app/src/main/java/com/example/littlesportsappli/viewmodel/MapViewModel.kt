package com.example.littlesportsappli.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.littlesportsappli.BuildConfig
import com.example.littlesportsappli.data.LocationRepository
import com.example.littlesportsappli.data.RetrofitClient
import com.example.littlesportsappli.data.RouteRepository
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MapViewModel(application: Application) : AndroidViewModel(application) {
    private val locationRepository = LocationRepository(application.applicationContext)
    private val routeRepository = RouteRepository(RetrofitClient.routesApiService)

    // UIに公開する座標データ
    private val _currentLocation = MutableStateFlow<LatLng?>(null)
    val currentLocation = _currentLocation.asStateFlow()

    // UIに公開するルートデータ
    private val _walkingRoute = MutableStateFlow<List<LatLng>?>(null)
    val walkingRoute = _walkingRoute.asStateFlow()

    // 距離・時間データ
    private val _distance = MutableStateFlow(0.0)
    val distance = _distance.asStateFlow()
    private val _duration = MutableStateFlow("")
    val duration = _duration.asStateFlow()

    fun fetchLocation() {
        viewModelScope.launch {
            try {
                val loc = locationRepository.getCurrentLocation()
                _currentLocation.value = loc
            } catch (e: Exception) {
                _currentLocation.value = null
            }
        }
    }

    fun createRoute(targetMeter: Double) {
        val startPos = currentLocation.value ?: return // 現在地がない場合は中断
        viewModelScope.launch {
            // BuildConfig.MAPS_API_KEY を使用
            val route = routeRepository.generateLoopRoute(
                start = startPos,
                targetDistanceMeter = targetMeter,
                apiKey = BuildConfig.MAP_API_KEY
            )
            _walkingRoute.value = route
            Log.d("MapViewModel", "Route: $route")
        }
    }
}