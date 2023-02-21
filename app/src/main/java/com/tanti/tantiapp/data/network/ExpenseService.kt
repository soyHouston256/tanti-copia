package com.tanti.tantiapp.data.network

import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.tanti.tantiapp.data.model.ExpenseModel
import com.tanti.tantiapp.data.model.UserModel
import com.tanti.tantiapp.shared.utils.print
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ExpenseService @Inject constructor() {
    companion object {
        const val TAG = "ExpenseService"
    }
    suspend fun all (date: String): List<ExpenseModel>{
        return withContext(Dispatchers.IO) {
            val db = Firebase.firestore
            val currentUser = FirebaseAuth.getInstance().currentUser
            val expenses: List<ExpenseModel> = db.collection("users").document(currentUser?.uid!!)
                .collection("expenses")
                .whereEqualTo("date", date)
                .get().await().documents.mapNotNull { doc ->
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
                "date" to expense.date,
                "source_id" to expense.source,
                "budget_id" to expense.budget
            )
            db.collection("users").document(currentUser?.uid!!)
                .collection("expenses").document(expense.id!!).set(data).await()
            expense
        }
    }

    suspend fun delete (id: String): ExpenseModel{
        return withContext(Dispatchers.IO) {
            val db = Firebase.firestore
            val currentUser = FirebaseAuth.getInstance().currentUser
            db.collection("users").document(currentUser?.uid!!)
                .collection("expenses")
                .document(id)
                .delete().await()
            ExpenseModel(id)
        }
    }
}