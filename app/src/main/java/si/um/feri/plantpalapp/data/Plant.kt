package si.um.feri.plantpalapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plants")
data class Plant(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,
    val species: String,
    val imageUri: String? = null,

    val wateringFrequencyDays: Int,
    val lastWateredDate: Long,

    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)