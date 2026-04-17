package com.tuapp.gastosmart.data.repository

import com.tuapp.gastosmart.FirestoreManager
import com.tuapp.gastosmart.data.model.Account
import kotlinx.coroutines.flow.Flow

class AccountRepository(private val fm: FirestoreManager = FirestoreManager()) {
    fun getAll(userId: String): Flow<List<Account>> = fm.getAccounts(userId)
    fun add(account: Account, onResult: (Boolean) -> Unit) = fm.addAccount(account, onResult)
    fun delete(id: String, onResult: (Boolean) -> Unit) = fm.deleteAccount(id, onResult)
}
