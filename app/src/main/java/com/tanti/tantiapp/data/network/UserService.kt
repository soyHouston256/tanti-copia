package com.tanti.tantiapp.data.network

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.tanti.tantiapp.data.model.UserModel
import com.tanti.tantiapp.utils.print
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UserService @Inject constructor() {
    companion object {
        const val TAG = "UserService"
    }
    suspend fun find (): UserModel {
        return withContext(Dispatchers.IO) {
            val db = Firebase.firestore
            val currentUser = FirebaseAuth.getInstance().currentUser
            val user: UserModel? = db.collection("users").document(currentUser?.uid!!).get().await()?.toObject(UserModel::class.java)
            user ?: UserModel()
        }
    }

    suspend fun create (): UserModel {
        return withContext(Dispatchers.IO) {
            val db = Firebase.firestore
            val currentUser = FirebaseAuth.getInstance().currentUser
            val data = hashMapOf<String, Any?>(
                "name" to currentUser?.displayName,
                "email" to currentUser?.email,
                "photo" to currentUser?.photoUrl
            )

            db.collection("users").document(currentUser?.uid!!)
                .set(data)
                .addOnSuccessListener { Log.d(TAG, "DocumentSnapshot successfully written!") }
                .addOnFailureListener { e -> Log.w(TAG, "Error writing document", e) }

            UserModel()
        }
    }

    suspend fun update (user: UserModel): UserModel {
        return withContext(Dispatchers.IO) {
            val db = Firebase.firestore
            val currentUser = FirebaseAuth.getInstance().currentUser
            val data = hashMapOf<String, Any?>()

            if (user.recurring_expense ?: 0 > 0) data["recurring_expense"] = user.recurring_expense
            if (user.amount_monthly ?: 0.0 > 0.0) data["amount_monthly"] = user.amount_monthly

            db.collection("users").document(currentUser?.uid!!)
                .update(data)
                .addOnSuccessListener { Log.d(TAG, "DocumentSnapshot successfully written!") }
                .addOnFailureListener { e -> Log.w(TAG, "Error writing document", e) }

            UserModel()
        }
    }
}