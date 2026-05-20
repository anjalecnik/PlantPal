package si.um.feri.plantpalapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(plant: Plant): Long

    @Update
    suspend fun update(plant: Plant): Int

    @Delete
    suspend fun delete(plant: Plant): Int

    @Query("SELECT * FROM plants ORDER BY createdAt DESC")
    fun getAll(): Flow<List<Plant>>

    @Query("SELECT * FROM plants WHERE id = :id")
    fun getById(id: Int): Flow<Plant?>

    @Query("SELECT * FROM plants ORDER BY createdAt DESC")
    suspend fun getAllPlantsList(): List<Plant>

    // Za Firebase sync
    @Query("SELECT * FROM plants WHERE id = :id LIMIT 1")
    suspend fun getByIdOnce(id: Int): Plant?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWithId(plant: Plant)

    @Query("DELETE FROM plants WHERE id = :id")
    suspend fun deleteById(id: Int)
}
