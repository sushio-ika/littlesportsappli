package com.example.littlesportsappli.viewmodel

import android.app.Application
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.littlesportsappli.data.LocationRepository
import com.example.littlesportsappli.data.RouteRepository
//import com.example.littlesportsappli.data.WeatherResponse
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.littlesportsappli.BuildConfig

class MapViewModel(application: Application) : AndroidViewModel(application) {
    // データ層アクセス用
    private val repository = LocationRepository(application.applicationContext)
    private val routeRepository = RouteRepository()

    // UIに公開する座標データ
    private val _currentLocation = MutableStateFlow<LatLng?>(null)
    val currentLocation = _currentLocation.asStateFlow()
    private val _routePoints = MutableStateFlow<List<LatLng>>(emptyList())
    val routePoints = _routePoints.asStateFlow()


    // 練習用：お天気API
    /*private val _weatherData = mutableStateOf<WeatherResponse?>(null)
    val weatherData: State<WeatherResponse?> = _weatherData

    fun loadWeather(lat: Double, lon: Double) {
        var apiKey = BuildConfig.WEATHER_API_KEY
        viewModelScope.launch {
            _weatherData.value = routeRepository.fetchWeather(lat, lon, apiKey)
        }
    }*/


    // 現在地を取得する
    fun fetchLocation() {
        viewModelScope.launch {
            try {
                val loc = repository.getCurrentLocation()
                _currentLocation.value = loc
            } catch (e: Exception) {
                _currentLocation.value = null
            }
        }
    }

    // 直線のルートを生成
    fun createWalkingRoute(distance: Double) {
        val currentPos = _currentLocation.value ?: return
        viewModelScope.launch {
            // ルート生成を実行
            _routePoints.value = routeRepository.generateCircularRoute(currentPos, distance)
        }
    }
}