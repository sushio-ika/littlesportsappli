package com.example.littlesportsappli.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.littlesportsappli.data.LocationRepository
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MapViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LocationRepository(application.applicationContext)

    // UIに公開する座標データ
    private val _currentLocation = MutableStateFlow<LatLng?>(null)
    val currentLocation = _currentLocation.asStateFlow()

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
}