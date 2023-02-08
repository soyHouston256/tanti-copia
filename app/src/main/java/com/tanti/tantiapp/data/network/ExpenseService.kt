package com.tanti.tantiapp.data.network

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.tanti.tantiapp.data.model.ExpenseModel
import com.tanti.tantiapp.data.model.UserModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ExpenseService @Inject constructor() {
    companion object {
        const val TAG = "ExpenseService"
    }
    suspend fun all (): List<ExpenseModel>{
        return withContext(Dispatchers.IO) {
            val db = Firebase.firestore
            val currentUser = FirebaseAuth.getInstance().currentUser
            val expenses: List<ExpenseModel> = db.collection("users").document(currentUser?.uid!!)
                .collection("expenses").get().await().documents.mapNotNull { doc ->
                    doc.toObject(ExpenseModel::class.java) }
            expenses
        }
    }

    suspend fun create (expense: ExpenseModel): ExpenseModel{
        return withContext(Dispatchers.IO) {
            val db = Firebase.firestore
            val currentUser = FirebaseAuth.getInstance().currentUser
            val data = hashMapOf<String, Any?>(
                "id" to expense.id,
                "name" to expense.name,
                "amount" to expense.amount,
                "source_id" to expense.source,
                "budget_id" to expense.budget
            )
            db.collection("users").document(currentUser?.uid!!)
                .collection("expenses").document().set(data).await()
            expense
        }
    }
}