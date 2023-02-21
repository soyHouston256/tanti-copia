package com.tanti.tantiapp.data.network

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.tanti.tantiapp.data.model.IncomeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

class IncomeService @Inject constructor() {
    companion object {
        const val TAG = "IncomeService"
    }
    suspend fun all (date: String): List<IncomeModel>{
        return withContext(Dispatchers.IO) {
            val db = Firebase.firestore
            val currentUser = FirebaseAuth.getInstance().currentUser
            val incomes: List<IncomeModel> = db.collection("users").document(currentUser?.uid!!)
                .collection("incomes")
                .whereEqualTo("date", date)
                .get().await().documents.mapNotNull { doc ->
                    doc.toObject(IncomeModel::class.java) }
            incomes
        }
    }

    suspend fun create (income: IncomeModel): IncomeModel{
        return withContext(Dispatchers.IO) {
            val db = Firebase.firestore
            val currentUser = FirebaseAuth.getInstance().currentUser
            val data = hashMapOf<String, Any?>(
                "id" to income.id,
                "name" to income.name,
                "amount" to income.amount,
                "source_id" to income.source,
                "date" to income.date,
            )
            db.collection("users").document(currentUser?.uid!!)
                .collection("incomes").document(income.id!!).set(data).await()
            income
        }
    }

    suspend fun delete (id: String): IncomeModel {
        return withContext(Dispatchers.IO) {
            val db = Firebase.firestore
            val currentUser = FirebaseAuth.getInstance().currentUser
            db.collection("users").document(currentUser?.uid!!)
                .collection("incomes")
                .document(id)
                .delete().await()
            IncomeModel(id)
        }
    }
}