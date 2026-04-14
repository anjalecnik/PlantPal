package si.um.feri.plantpalapp.data

import kotlinx.coroutines.flow.Flow

class PlantRepository(private val plantDao: PlantDao) {

    val allPlants: Flow<List<Plant>> = plantDao.getAll()

    suspend fun insert(plant: Plant): Long {
        return plantDao.insert(plant)
    }

    suspend fun update(plant: Plant): Int {
        return plantDao.update(plant)
    }

    suspend fun delete(plant: Plant): Int {
        return plantDao.delete(plant)
    }

    fun getById(id: Int): Flow<Plant?> {
        return plantDao.getById(id)
    }
}
