package com.tuapp.gastosmart

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObjects
import com.tuapp.gastosmart.data.model.Budget
import com.tuapp.gastosmart.data.model.Income
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class FirestoreManager {
    private val firestore = FirebaseFirestore.getInstance()
    private val collection = firestore.collection("expenses")

    fun addExpense(expense: Expense, onResult: (Boolean) -> Unit) {
        val id = collection.document().id
        val newExpense = expense.copy(id = id)
        collection.document(id).set(newExpense)
            .addOnCompleteListener { onResult(it.isSuccessful) }
    }

    fun getExpenses(userId: String): Flow<List<Expense>> = callbackFlow {
        val subscription = collection
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val expenses = snapshot.toObjects<Expense>()
                    trySend(expenses)
                }
            }
        awaitClose { subscription.remove() }
    }

    fun deleteExpense(expenseId: String, onResult: (Boolean) -> Unit) {
        collection.document(expenseId).delete()
            .addOnCompleteListener { onResult(it.isSuccessful) }
    }

    private val budgetsCollection = firestore.collection("budgets")

    fun addBudget(budget: Budget, onResult: (Boolean) -> Unit) {
        val id = budgetsCollection.document().id
        val newBudget = budget.copy(id = id)
        budgetsCollection.document(id).set(newBudget)
            .addOnCompleteListener { onResult(it.isSuccessful) }
    }

    fun getBudgets(userId: String): Flow<List<Budget>> = callbackFlow {
        val subscription = budgetsCollection
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                if (snapshot != null) trySend(snapshot.toObjects(Budget::class.java))
            }
        awaitClose { subscription.remove() }
    }

    fun deleteBudget(budgetId: String, onResult: (Boolean) -> Unit) {
        budgetsCollection.document(budgetId).delete()
            .addOnCompleteListener { onResult(it.isSuccessful) }
    }

    private val incomesCollection = firestore.collection("incomes")

    fun addIncome(income: Income, onResult: (Boolean) -> Unit) {
        val id = incomesCollection.document().id
        incomesCollection.document(id).set(income.copy(id = id))
            .addOnCompleteListener { onResult(it.isSuccessful) }
    }

    fun getIncomes(userId: String): Flow<List<Income>> = callbackFlow {
        val subscription = incomesCollection
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                if (snapshot != null) trySend(snapshot.toObjects(Income::class.java))
            }
        awaitClose { subscription.remove() }
    }
}
