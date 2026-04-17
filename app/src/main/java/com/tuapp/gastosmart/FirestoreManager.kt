package com.tuapp.gastosmart

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObjects
import com.tuapp.gastosmart.data.model.Account
import com.tuapp.gastosmart.data.model.Budget
import com.tuapp.gastosmart.data.model.CustomCategory
import com.tuapp.gastosmart.data.model.Income
import com.tuapp.gastosmart.data.model.RecurringExpense
import com.tuapp.gastosmart.data.model.SavingsGoal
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

    // Recurring Expenses
    private val recurringCollection = firestore.collection("recurring_expenses")

    fun addRecurringExpense(r: RecurringExpense, onResult: (Boolean) -> Unit) {
        val id = recurringCollection.document().id
        recurringCollection.document(id).set(r.copy(id = id))
            .addOnCompleteListener { onResult(it.isSuccessful) }
    }

    fun getRecurringExpenses(userId: String): Flow<List<RecurringExpense>> = callbackFlow {
        val sub = recurringCollection.whereEqualTo("userId", userId)
            .addSnapshotListener { snap, err ->
                if (err != null) { close(err); return@addSnapshotListener }
                if (snap != null) trySend(snap.toObjects(RecurringExpense::class.java))
            }
        awaitClose { sub.remove() }
    }

    fun updateRecurringExpense(r: RecurringExpense, onResult: (Boolean) -> Unit) {
        recurringCollection.document(r.id).set(r)
            .addOnCompleteListener { onResult(it.isSuccessful) }
    }

    fun deleteRecurringExpense(id: String, onResult: (Boolean) -> Unit) {
        recurringCollection.document(id).delete()
            .addOnCompleteListener { onResult(it.isSuccessful) }
    }

    // Savings Goals
    private val savingsCollection = firestore.collection("savings_goals")

    fun addSavingsGoal(goal: SavingsGoal, onResult: (Boolean) -> Unit) {
        val id = savingsCollection.document().id
        savingsCollection.document(id).set(goal.copy(id = id))
            .addOnCompleteListener { onResult(it.isSuccessful) }
    }

    fun getSavingsGoals(userId: String): Flow<List<SavingsGoal>> = callbackFlow {
        val sub = savingsCollection.whereEqualTo("userId", userId)
            .addSnapshotListener { snap, err ->
                if (err != null) { close(err); return@addSnapshotListener }
                if (snap != null) trySend(snap.toObjects(SavingsGoal::class.java))
            }
        awaitClose { sub.remove() }
    }

    fun updateSavingsGoal(goal: SavingsGoal, onResult: (Boolean) -> Unit) {
        savingsCollection.document(goal.id).set(goal)
            .addOnCompleteListener { onResult(it.isSuccessful) }
    }

    fun deleteSavingsGoal(id: String, onResult: (Boolean) -> Unit) {
        savingsCollection.document(id).delete()
            .addOnCompleteListener { onResult(it.isSuccessful) }
    }

    // Custom Categories
    private val categoriesCollection = firestore.collection("custom_categories")

    fun addCustomCategory(cat: CustomCategory, onResult: (Boolean) -> Unit) {
        val id = categoriesCollection.document().id
        categoriesCollection.document(id).set(cat.copy(id = id))
            .addOnCompleteListener { onResult(it.isSuccessful) }
    }

    fun getCustomCategories(userId: String): Flow<List<CustomCategory>> = callbackFlow {
        val sub = categoriesCollection.whereEqualTo("userId", userId)
            .addSnapshotListener { snap, err ->
                if (err != null) { close(err); return@addSnapshotListener }
                if (snap != null) trySend(snap.toObjects(CustomCategory::class.java))
            }
        awaitClose { sub.remove() }
    }

    fun deleteCustomCategory(id: String, onResult: (Boolean) -> Unit) {
        categoriesCollection.document(id).delete()
            .addOnCompleteListener { onResult(it.isSuccessful) }
    }

    // Accounts
    private val accountsCollection = firestore.collection("accounts")

    fun addAccount(account: Account, onResult: (Boolean) -> Unit) {
        val id = accountsCollection.document().id
        accountsCollection.document(id).set(account.copy(id = id))
            .addOnCompleteListener { onResult(it.isSuccessful) }
    }

    fun getAccounts(userId: String): Flow<List<Account>> = callbackFlow {
        val sub = accountsCollection.whereEqualTo("userId", userId)
            .addSnapshotListener { snap, err ->
                if (err != null) { close(err); return@addSnapshotListener }
                if (snap != null) trySend(snap.toObjects(Account::class.java))
            }
        awaitClose { sub.remove() }
    }

    fun deleteAccount(id: String, onResult: (Boolean) -> Unit) {
        accountsCollection.document(id).delete()
            .addOnCompleteListener { onResult(it.isSuccessful) }
    }
}
