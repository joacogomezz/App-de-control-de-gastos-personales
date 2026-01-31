package com.joaqo.myapplication.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.joaqo.myapplication.data.model.Country
import com.joaqo.myapplication.viewmodel.CountryUiState
import com.joaqo.myapplication.viewmodel.CountryViewModel

@Composable
fun CountryScreen(viewModel: CountryViewModel = viewModel()) {
    // Lista de países y estado para el índice actual
    val countries = remember { listOf("mexico", "japan", "france", "brazil", "canada") }
    var countryIndex by remember { mutableStateOf(0) }

    // Observa el estado de la UI desde el ViewModel
    val uiState by viewModel.uiState.observeAsState()

    // Carga el país actual cada vez que el índice cambia
    LaunchedEffect(countryIndex) {
        viewModel.loadCountry(countries[countryIndex])
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedContent(
            targetState = uiState,
            modifier = Modifier.weight(1f),
            transitionSpec = { fadeIn() togetherWith fadeOut() }, label = ""
        ) { state ->
            when (state) {
                is CountryUiState.Loading -> LoadingScreen()
                is CountryUiState.Success -> CountryContent(state.country)
                is CountryUiState.Error -> ErrorScreen(message = state.message) {
                    // Reintenta cargar el país actual en caso de error
                    viewModel.loadCountry(countries[countryIndex])
                }
                null -> LoadingScreen() // Estado inicial mientras se carga por primera vez
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // El botón ahora muestra el siguiente país y actualiza el índice
        val nextCountryIndex = (countryIndex + 1) % countries.size
        Button(
            onClick = { countryIndex = nextCountryIndex },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Siguiente: ${countries[nextCountryIndex].replaceFirstChar { it.titlecase() }}")
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun CountryContent(country: Country) {
    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        Card(elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)) {
            AsyncImage(
                model = country.flags.png,
                contentDescription = "Bandera de ${country.name.common}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = country.name.common,
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Capital: ${country.capital.firstOrNull() ?: "N/A"}")
        Spacer(modifier = Modifier.height(8.dp))
        Text("Región: ${country.region}")
        Spacer(modifier = Modifier.height(8.dp))
        Text("Población: ${country.population}")
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Este país pertenece a la región de ${country.region} y cuenta con una población aproximada de ${country.population} habitantes.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Justify
        )
    }
}

@Composable
fun ErrorScreen(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Reintentar")
        }
    }
}
