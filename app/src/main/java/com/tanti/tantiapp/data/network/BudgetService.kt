package com.tanti.tantiapp.data.network

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.tanti.tantiapp.data.model.BudgetModel
import com.tanti.tantiapp.data.model.ExpenseModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

class BudgetService @Inject constructor() {
    companion object {
        const val TAG = "BudgetService"
    }

    suspend fun all(): List<BudgetModel> {
        return withContext(Dispatchers.IO) {
            val db = Firebase.firestore
            val currentUser = FirebaseAuth.getInstance().currentUser
            val budget: List<BudgetModel> = db.collection("users").document(currentUser?.uid!!)
                .collection("budget").get().await().documents.mapNotNull { doc ->
                    doc.toObject(BudgetModel::class.java)
                }
            budget
        }
    }

    suspend fun create(budget: BudgetModel): BudgetModel {
        return withContext(Dispatchers.IO) {
            val db = Firebase.firestore
            val currentUser = FirebaseAuth.getInstance().currentUser
            val data = hashMapOf<String, Any?>(
                "id" to budget.id,
                "name" to budget.name,
                "amount" to budget.amount,
                "budget_type" to budget.budget_type
            )
            db.collection("users").document(currentUser?.uid!!)
                .collection("budget").document(budget.id!!).set(data).await()
            budget
        }
    }

    suspend fun update(budget: BudgetModel): BudgetModel {
        return withContext(Dispatchers.IO) {
            val db = Firebase.firestore
            val currentUser = FirebaseAuth.getInstance().currentUser
            val data = hashMapOf<String, Any?>(
                "id" to budget.id,
                "name" to budget.name,
                "amount" to budget.amount,
                "budget_type" to budget.budget_type
            )
            db.collection("users").document(currentUser?.uid!!)
                .collection("budget").document(budget.id!!).update(data).await()
            budget
        }
    }
}