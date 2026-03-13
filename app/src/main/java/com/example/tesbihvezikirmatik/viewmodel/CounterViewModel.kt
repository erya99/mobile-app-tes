package com.example.tesbihvezikirmatik.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tesbihvezikirmatik.data.ZikirDatabase
import com.example.tesbihvezikirmatik.data.entity.ZikirEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CounterViewModel(application: Application) : AndroidViewModel(application) {

    private val zikirDao = ZikirDatabase.getDatabase(application).zikirDao()

    // Mevcut Sayı
    private val _currentCount = MutableStateFlow(0)
    val currentCount: StateFlow<Int> = _currentCount.asStateFlow()

    // Hedef Sayı
    private val _targetCount = MutableStateFlow(33)
    val targetCount: StateFlow<Int> = _targetCount.asStateFlow()

    // Mod Durumu
    private val _isTesbihMode = MutableStateFlow(true)
    val isTesbihMode: StateFlow<Boolean> = _isTesbihMode.asStateFlow()

    // TİTREŞİM DURUMU (Yeni eklenen kısım)
    private val _isVibrationEnabled = MutableStateFlow(true) // Varsayılan olarak titreşim açık
    val isVibrationEnabled: StateFlow<Boolean> = _isVibrationEnabled.asStateFlow()

    init {
        // Uygulama açıldığında veritabanından en son kalınan yeri yükle
        viewModelScope.launch {
            zikirDao.getLastZikir().collect { zikir ->
                zikir?.let {
                    _currentCount.value = it.count
                    _targetCount.value = it.target
                }
            }
        }
    }

    // Titreşim Aç/Kapa
    fun toggleVibration() {
        _isVibrationEnabled.value = !_isVibrationEnabled.value
    }

    // Mod Değiştirme (Tesbih <-> Sayaç)
    fun toggleMode() {
        _isTesbihMode.value = !_isTesbihMode.value
    }

    // Sayıyı Artır ve Kaydet
    fun incrementCount() {
        _currentCount.value++
        saveToDatabase()
    }

    // Sayıyı Geri Al ve Kaydet
    fun decrementCount() {
        if (_currentCount.value > 0) {
            _currentCount.value--
            saveToDatabase()
        }
    }

    // Sıfırla ve Kaydet
    fun resetCount() {
        _currentCount.value = 0
        saveToDatabase()
    }

    // Yeni Hedef Belirle ve Kaydet
    fun setTargetCount(newTarget: Int) {
        _targetCount.value = newTarget
        saveToDatabase()
    }

    // Arka planda Room Veritabanına Kayıt İşlemi
    private fun saveToDatabase() {
        viewModelScope.launch {
            val currentZikir = ZikirEntity(
                id = 1,
                name = "Genel Zikir",
                count = _currentCount.value,
                target = _targetCount.value
            )
            zikirDao.insertZikir(currentZikir)
        }
    }
}