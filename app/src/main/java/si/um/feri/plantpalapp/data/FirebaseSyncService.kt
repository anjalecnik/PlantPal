package si.um.feri.plantpalapp.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

class FirebaseSyncService {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance()
    private var childListener: ChildEventListener? = null

    // ── Auth ───────────────────────────────────────────────────────────────────

    suspend fun signInIfNeeded() {
        if (auth.currentUser == null) {
            auth.signInAnonymously().await()
        }
    }

    private fun plantsRef(): DatabaseReference? {
        val uid = auth.currentUser?.uid ?: return null
        return db.reference.child("users").child(uid).child("plants")
    }

    // ── Push ───────────────────────────────────────────────────────────────────

    fun push(plant: Plant) {
        plantsRef()?.child(plant.id.toString())?.setValue(plant.toMap())
    }

    fun remove(plantId: Int) {
        plantsRef()?.child(plantId.toString())?.removeValue()
    }

    // ── Listen for remote changes ──────────────────────────────────────────────

    fun startListening(
        onAddedOrChanged: (Plant) -> Unit,
        onRemoved: (Int) -> Unit
    ) {
        val ref = plantsRef() ?: return
        childListener = object : ChildEventListener {
            override fun onChildAdded(snap: DataSnapshot, prev: String?) {
                snap.toPlant()?.let(onAddedOrChanged)
            }

            override fun onChildChanged(snap: DataSnapshot, prev: String?) {
                snap.toPlant()?.let(onAddedOrChanged)
            }

            override fun onChildRemoved(snap: DataSnapshot) {
                snap.key?.toIntOrNull()?.let(onRemoved)
            }

            override fun onChildMoved(snap: DataSnapshot, prev: String?) {}
            override fun onCancelled(error: DatabaseError) {}
        }
        ref.addChildEventListener(childListener!!)
    }

    fun stopListening() {
        childListener?.let { plantsRef()?.removeEventListener(it) }
        childListener = null
    }

    // ── Serialization helpers ──────────────────────────────────────────────────

    private fun Plant.toMap(): Map<String, Any?> = mapOf(
        "id"                   to id,
        "name"                 to name,
        "species"              to species,
        "imageUri"             to imageUri,
        "wateringFrequencyDays" to wateringFrequencyDays,
        "lastWateredDate"      to lastWateredDate,
        "notes"                to notes,
        "createdAt"            to createdAt
    )

    private fun DataSnapshot.toPlant(): Plant? {
        return try {
            Plant(
                id                    = (child("id").getValue(Long::class.java) ?: return null).toInt(),
                name                  = child("name").getValue(String::class.java) ?: return null,
                species               = child("species").getValue(String::class.java) ?: return null,
                imageUri              = child("imageUri").getValue(String::class.java),
                wateringFrequencyDays = (child("wateringFrequencyDays").getValue(Long::class.java) ?: return null).toInt(),
                lastWateredDate       = child("lastWateredDate").getValue(Long::class.java) ?: return null,
                notes                 = child("notes").getValue(String::class.java) ?: "",
                createdAt             = child("createdAt").getValue(Long::class.java) ?: System.currentTimeMillis()
            )
        } catch (e: Exception) { null }
    }
}
