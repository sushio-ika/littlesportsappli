package com.example.littlesportsappli.viewmodel

import android.app.Application
import android.location.Location
import android.util.Log
import android.speech.tts.TextToSpeech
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

    fun startTracking() {
        viewModelScope.launch {
            // LocationRepository に Flow を返す startTracking を追加している想定
            locationRepository.getLocationUpdates().collect { location ->
                val newLatLng = LatLng(location.latitude, location.longitude)
                _currentLocation.value = newLatLng
                _direction.value = location.bearing // 進行方向を更新

                // 2. 進行状況を計算
                updateProgress(newLatLng)
            }
        }
    }

    fun updateProgress(userLocation: LatLng) {
        val currentSteps = _navigation.value.toMutableList()
        if (currentSteps.isEmpty()) return

        val nextStep = currentSteps.first()

        // 次の曲がり角との距離を計算
        val results = FloatArray(1)
        Location.distanceBetween(
            userLocation.latitude, userLocation.longitude,
            nextStep.location.latitude, nextStep.location.longitude,
            results
        )
        val distanceToNextTurn = results[0]

        // 到着判定 (例えば20m以内に近づいたら次のステップへ)
        if (distanceToNextTurn < 20.0) {
            currentSteps.removeAt(0)
            _navigation.value = currentSteps
            val nextMsg = if (currentSteps.isNotEmpty()) {
                currentSteps.first().instructions
            } else {
                "目的地に到着しました"
            }
            _currentInstruction.value = nextMsg
            speak(nextMsg)
        } else {
            // UI上の指示を更新「150m先、右に曲がる」
            val dist = distanceToNextTurn.toInt()
            // 例えば、100m, 50m, 20m のタイミングで読み上げる等の工夫も可能
            val instructionText = "${dist}メートル先、${nextStep.instructions}"
            _currentInstruction.value = instructionText

            if (dist == 100 || dist == 50) {
                speak(instructionText)
            }
        }
    }

    // 距離を引数としてルートを生成
    fun createRoute(targetMeter: Double) {
        val startPos = currentLocation.value ?: return // 現在地がない場合は中断
        viewModelScope.launch {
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
        }
    }

    // 時間を引数としてルートを生成
    fun createRoute(targetTime: Int) {
        val startPos = currentLocation.value ?: return // 現在地がない場合は中断
        val type = type.value ?: return // タイプがない場合は中断

        viewModelScope.launch {
            // BuildConfig.MAPS_API_KEY を使用
            val route = routeRepository.generateTimeRoute(
                startLatLng = startPos,
                targetTime = targetTime,
                type = type,
                apiKey = BuildConfig.MAP_API_KEY
            )
            _walkingRoute.value = route
            Log.d("MapViewModel", "Route: $route")
        }
    }

    fun updateType(newType: String) {
        _type.value = newType
    }

    override fun onCleared() {
        super.onCleared()
        tts?.stop()
        tts?.shutdown()
    }
}