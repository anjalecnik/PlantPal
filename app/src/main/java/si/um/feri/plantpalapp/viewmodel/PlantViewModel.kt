package si.um.feri.plantpalapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import si.um.feri.plantpalapp.data.Plant
import si.um.feri.plantpalapp.data.PlantDatabase
import si.um.feri.plantpalapp.data.PlantRepository

class PlantViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PlantRepository

    val allPlants: StateFlow<List<Plant>>

    private val _syncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    init {
        val dao = PlantDatabase.getDatabase(application).plantDao()
        repository = PlantRepository(dao)

        allPlants = repository.allPlants.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        initFirebase()
    }

    private fun initFirebase() {
        viewModelScope.launch {
            try {
                _syncStatus.value = SyncStatus.Syncing
                repository.initFirebase(
                    onRemotePlant = { plant ->
                        viewModelScope.launch {
                            repository.upsertFromFirebase(plant)
                        }
                    },
                    onRemoteDelete = { id ->
                        viewModelScope.launch {
                            repository.deleteFromFirebase(id)
                        }
                    }
                )
                _syncStatus.value = SyncStatus.Connected
            } catch (e: Exception) {
                _syncStatus.value = SyncStatus.Error
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.stopFirebase()
    }

    fun insert(plant: Plant, onResult: (Int) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.insert(plant)
            onResult(id.toInt())
        }
    }

    fun update(plant: Plant, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.update(plant)
            onDone()
        }
    }

    fun delete(plant: Plant) {
        viewModelScope.launch {
            repository.delete(plant)
        }
    }

    fun getById(id: Int) = repository.getById(id)

    fun waterPlant(plant: Plant) {
        viewModelScope.launch {
            repository.update(plant.copy(lastWateredDate = System.currentTimeMillis()))
        }
    }
}

sealed class SyncStatus {
    object Idle : SyncStatus()
    object Syncing : SyncStatus()
    object Connected : SyncStatus()
    object Error : SyncStatus()
}
