package com.joaqo.myapplication.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.joaqo.myapplication.data.model.Country
import com.joaqo.myapplication.data.remote.RetrofitClient
import kotlinx.coroutines.launch

sealed interface CountryUiState {
    data class Success(val country: Country) : CountryUiState
    data class Error(val message: String) : CountryUiState
    object Loading : CountryUiState
}

class CountryViewModel : ViewModel() {

    private val _uiState = MutableLiveData<CountryUiState>()

    val uiState: LiveData<CountryUiState> = _uiState

    fun loadCountry(countryName: String) {
        // Inicia en estado de carga
        _uiState.value = CountryUiState.Loading
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getCountryByName(countryName)
                if (response.isNotEmpty()) {
                    _uiState.postValue(CountryUiState.Success(response.first()))
                } else {
                    Log.e("CountryViewModel", "Response for $countryName is empty")
                    _uiState.postValue(CountryUiState.Error("No se encontró información para el país: $countryName"))
                }
            } catch (e: Exception) {
                Log.e("CountryViewModel", "Error loading country", e)
                _uiState.postValue(CountryUiState.Error("Error de red. Por favor, revisa tu conexión."))
            }
        }
    }
}
