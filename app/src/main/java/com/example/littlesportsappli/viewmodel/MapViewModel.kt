package com.example.littlesportsappli.viewmodel

import android.app.Application
import android.location.Location
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.compose.ui.geometry.isEmpty
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.util.Locale
import com.example.littlesportsappli.BuildConfig
import com.example.littlesportsappli.data.LocationRepository
import com.example.littlesportsappli.data.RetrofitClient
import com.example.littlesportsappli.data.RouteRepository
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import android.content.Intent
import com.example.littlesportsappli.service.LocationTrackingService


class MapViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {
    private val locationRepository = LocationRepository(application.applicationContext)
    private val routeRepository = RouteRepository(RetrofitClient.routesApiService)

    // UIに公開する現在地と方位
    private val _currentLocation = MutableStateFlow<LatLng?>(null)
    val currentLocation = _currentLocation.asStateFlow()
    private val _direction = MutableStateFlow(0f)
    val direction = _direction.asStateFlow()

    // 距離・時間データ
    private val _distance = MutableStateFlow(0.0)
    val distance = _distance.asStateFlow()
    private val _duration = MutableStateFlow(0)
    val duration = _duration.asStateFlow()

    // ルート全体データ
    private val _walkingRoute = MutableStateFlow<List<LatLng>?>(null)
    val walkingRoute = _walkingRoute.asStateFlow()

    // ナビゲーションデータ
    private val _navigation = MutableStateFlow<List<RouteRepository.NavStep>>(emptyList())
    val navigation = _navigation.asStateFlow()
    private val _currentInstruction = MutableStateFlow<String?>("目的地を入力してください")
    val currentInstruction = _currentInstruction.asStateFlow()

    // 運動種別
    private val _type = MutableStateFlow<String?>("walk")
    val type = _type.asStateFlow()

    // 音声案内
    private var tts: TextToSpeech? = null
    private var lastSpokenInstruction: String? = null

    // 獲得ポイント
    private val _points = MutableStateFlow(0)
    val points = _points.asStateFlow()

    /* フラグ */
    // 検索状態
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()
    // 到着状態
    private val _isArrived = MutableStateFlow(false)
    val isArrived = _isArrived.asStateFlow()

    // サービスから取得するデータ
    val isTracking = LocationTrackingService.isRunning.asStateFlow()
    // 実際の距離・時間データ
    val trainingDistance = LocationTrackingService.distance.asStateFlow()
    val trainingDuration = LocationTrackingService.timeSeconds.asStateFlow()
    // 実際に歩いた軌跡
    val walkingRouteHistory = LocationTrackingService.walkingRoute.asStateFlow()



    init {
        tts = TextToSpeech(application.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            // 日本語に設定
            tts?.language = Locale.JAPANESE
        }
    }

    // 音声読み上げ用関数
    private fun speak(text: String) {
        // 同じ案内を何度も読み上げないようにチェック
        if (text != lastSpokenInstruction) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "NavID")
            lastSpokenInstruction = text
        }
    }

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

    // サービスを開始する関数
    fun startTrainingService() {
        val intent = Intent(getApplication(), LocationTrackingService::class.java)
        getApplication<Application>().startForegroundService(intent)
        // 初期化が必要な場合はここで reset 処理を行う
        LocationTrackingService.distance.value = 0f
        LocationTrackingService.timeSeconds.value = 0
        LocationTrackingService.walkingRoute.value = emptyList()
    }

    // サービスを停止する関数
    fun stopTrainingService() {
        val intent = Intent(getApplication(), LocationTrackingService::class.java)
        getApplication<Application>().stopService(intent)
    }

    // 既存の startTracking は「地図上の現在地表示」のみに専念させる
    fun startLocationUpdates() {
        viewModelScope.launch {
            locationRepository.getLocationUpdates().collect { location ->
                val newLatLng = LatLng(location.latitude, location.longitude)
                _currentLocation.value = newLatLng
                _direction.value = location.bearing

                // ナビゲーション判定は現在地が更新されるたびに行う
                updateProgress(newLatLng)
            }
        }
    }

    // updateProgress 内の到着判定でサービスを止める
    fun updateProgress(userLocation: LatLng) {
        val currentSteps = _navigation.value.toMutableList()
        if (currentSteps.isEmpty()) return

        val nextStep = currentSteps.first()
        val results = FloatArray(1)
        Location.distanceBetween(
            userLocation.latitude, userLocation.longitude,
            nextStep.location.latitude, nextStep.location.longitude,
            results
        )
        val distanceToNextTurn = results[0]

        if (distanceToNextTurn < 15.0) {
            currentSteps.removeAt(0)
            _navigation.value = currentSteps

            if (currentSteps.isEmpty()) {
                // 到着時
                stopTrainingService()
                // サービスの最終距離からポイント計算
                val earnedPoints = (LocationTrackingService.distance.value / 100).toInt() * 10
                _points.value = earnedPoints
                changeArrived(true)
            } else {
                val nextMsg = currentSteps.first().instructions
                _currentInstruction.value = nextMsg
                speak("次は、$nextMsg")
            }
        } else {
            // 残り距離の表示更新
            _currentInstruction.value = "${distanceToNextTurn.toInt()}m先、${nextStep.instructions}"
        }
    }

    // 距離を引数としてルートを生成
    fun createRoute(targetMeter: Double) {
        val startPos = currentLocation.value ?: return // 現在地がない場合は中断
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val route = routeRepository.generateDistanceRoute(
                    startLatLng = startPos,
                    targetDistanceMeter = targetMeter,
                    apiKey = BuildConfig.MAP_API_KEY
                )
                route?.let {
                    _walkingRoute.value = it.points
                    _navigation.value = it.navigation
                    _currentInstruction.value = it.navigation.firstOrNull()?.instructions ?: "案内情報がありません"
                    _distance.value = it.distance.toDouble()
                    _duration.value = it.duration ?: 0
                }
            } catch (e: Exception) {
                Log.e("MapViewModel", "Error generating route", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 時間を引数としてルートを生成
    fun createRoute(targetTime: Int) {
        val startPos = currentLocation.value ?: return // 現在地がない場合は中断
        val type = type.value ?: return // タイプがない場合は中断

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val route = routeRepository.generateTimeRoute(
                    startLatLng = startPos,
                    targetTime = targetTime,
                    type = type,
                    apiKey = BuildConfig.MAP_API_KEY
                )
                route?.let {
                    _walkingRoute.value = it.points
                    _navigation.value = it.navigation
                    _currentInstruction.value = it.navigation.firstOrNull()?.instructions ?: "案内情報がありません"
                    _distance.value = it.distance.toDouble()
                    _duration.value = it.duration ?: 0
                }
            } catch (e: Exception) {
                Log.e("MapViewModel", "Error generating route", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateType(newType: String) {
        _type.value = newType
    }

    fun changeArrived(arrived: Boolean) {
        _isArrived.value = arrived
    }

    fun resetGoalFlag() {
        _isArrived.value = false
    }

    override fun onCleared() {
        super.onCleared()
        tts?.stop()
        tts?.shutdown()
    }
}