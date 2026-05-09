package si.um.feri.plantpalapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import si.um.feri.plantpalapp.network.RetrofitInstance
import si.um.feri.plantpalapp.network.WikipediaSummary

sealed class PlantInfoState {
    object Idle : PlantInfoState()
    object Loading : PlantInfoState()
    data class Success(val summary: WikipediaSummary) : PlantInfoState()
    data class Error(val message: String) : PlantInfoState()
}

class PlantInfoViewModel : ViewModel() {

    private val _state = MutableStateFlow<PlantInfoState>(PlantInfoState.Idle)
    val state: StateFlow<PlantInfoState> = _state

    // Simple in-memory cache to avoid repeated API calls for the same species
    private val cache = mutableMapOf<String, WikipediaSummary>()

    fun fetchPlantInfo(species: String) {
        if (species.isBlank()) return

        // Check cache first
        cache[species]?.let {
            _state.value = PlantInfoState.Success(it)
            return
        }

        viewModelScope.launch {
            _state.value = PlantInfoState.Loading
            try {
                // Replace spaces with underscores for Wikipedia URL
                val wikiTitle = species.trim().replace(" ", "_")
                val summary = RetrofitInstance.wikipedia.getPlantSummary(wikiTitle)

                if (summary.extract.isBlank()) {
                    _state.value = PlantInfoState.Error("No information found for this species.")
                } else {
                    cache[species] = summary
                    _state.value = PlantInfoState.Success(summary)
                }
            } catch (e: retrofit2.HttpException) {
                when (e.code()) {
                    404 -> _state.value = PlantInfoState.Error("Species not found on Wikipedia.")
                    else -> _state.value = PlantInfoState.Error("Server error (${e.code()}). Try again.")
                }
            } catch (e: java.net.UnknownHostException) {
                _state.value = PlantInfoState.Error("No internet connection.")
            } catch (e: java.net.SocketTimeoutException) {
                _state.value = PlantInfoState.Error("Connection timed out. Try again.")
            } catch (e: Exception) {
                _state.value = PlantInfoState.Error("Could not load info: ${e.message}")
            }
        }
    }

    fun retry(species: String) {
        cache.remove(species)
        fetchPlantInfo(species)
    }
}
