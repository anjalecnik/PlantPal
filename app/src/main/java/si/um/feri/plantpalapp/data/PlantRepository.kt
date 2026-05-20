package si.um.feri.plantpalapp.data

import kotlinx.coroutines.flow.Flow

class PlantRepository(
    private val plantDao: PlantDao,
    private val firebase: FirebaseSyncService = FirebaseSyncService()
) {
    val allPlants: Flow<List<Plant>> = plantDao.getAll()

    // ── Write ops — Room + Firebase ────────────────────────────────────────────

    suspend fun insert(plant: Plant): Long {
        val id = plantDao.insert(plant)
        // Push to Firebase with real auto-generated ID
        val withId = plant.copy(id = id.toInt())
        firebase.push(withId)
        return id
    }

    suspend fun update(plant: Plant): Int {
        val rows = plantDao.update(plant)
        firebase.push(plant)
        return rows
    }

    suspend fun delete(plant: Plant): Int {
        val rows = plantDao.delete(plant)
        firebase.remove(plant.id)
        return rows
    }

    // ── Called only from Firebase listener (no re-push to Firebase) ────────────

    suspend fun upsertFromFirebase(plant: Plant) {
        val existing = plantDao.getByIdOnce(plant.id)
        if (existing == null) {
            plantDao.insertWithId(plant)
        } else if (existing != plant) {
            plantDao.update(plant)
        }
    }

    suspend fun deleteFromFirebase(plantId: Int) {
        plantDao.deleteById(plantId)
    }

    // ── Firebase auth + listener setup ─────────────────────────────────────────

    suspend fun initFirebase(
        onRemotePlant: (Plant) -> Unit,
        onRemoteDelete: (Int) -> Unit
    ) {
        firebase.signInIfNeeded()
        // Po prijavi potisnemo vse lokalne rastline v Firebase (initial sync)
        val localPlants = plantDao.getAllPlantsList()
        localPlants.forEach { firebase.push(it) }
        // Začnemo poslušati spremembe iz Firebase
        firebase.startListening(onRemotePlant, onRemoteDelete)
    }

    fun stopFirebase() {
        firebase.stopListening()
    }

    fun getById(id: Int): Flow<Plant?> = plantDao.getById(id)
}
