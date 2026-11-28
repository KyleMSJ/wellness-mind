package ifsp.project.welnessmind.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreService @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun saveUserName(uid: String, name: String) {
        firestore.collection("users").document(uid).set(
            mapOf(
                "name" to name
            )
        )
    }

    suspend fun getUserName(uid: String): String? {
        return firestore.collection("users").document(uid).get().await().getString("name")
    }

    fun saveUserData(uid: String, name: String, email: String) {
        firestore.collection("users").document(uid).set(
            mapOf(
                "name" to name,
                "email" to email
            )
        )
    }

    suspend fun getUserData(uid: String): Map<String, String>? {
        val document = firestore.collection("users").document(uid).get().await()
        return if (document.exists()) {
            mapOf(
                "name" to (document.getString("name") ?: ""),
                "email" to (document.getString("email") ?: "")
            )
        } else null
    }
}