package si.um.feri.plantpalapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diagnosis_history")
data class DiagnosisRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val plantId: Int,
    val plantName: String,
    val healthStatus: String,
    val detectedIssue: String,
    val symptoms: String,
    val treatment: String,
    val confidence: String,
    val timestamp: Long = System.currentTimeMillis()
)
