package si.um.feri.plantpalapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DiagnosisRecordDao {

    @Insert
    suspend fun insert(record: DiagnosisRecord)

    @Query("SELECT * FROM diagnosis_history WHERE plantId = :plantId ORDER BY timestamp DESC")
    fun getByPlantId(plantId: Int): Flow<List<DiagnosisRecord>>

    @Delete
    suspend fun delete(record: DiagnosisRecord)
}
