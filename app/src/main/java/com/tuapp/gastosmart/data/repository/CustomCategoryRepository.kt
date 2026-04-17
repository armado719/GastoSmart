package com.tuapp.gastosmart.data.repository

import com.tuapp.gastosmart.FirestoreManager
import com.tuapp.gastosmart.data.model.CustomCategory
import kotlinx.coroutines.flow.Flow

class CustomCategoryRepository(private val fm: FirestoreManager = FirestoreManager()) {
    fun getAll(userId: String): Flow<List<CustomCategory>> = fm.getCustomCategories(userId)
    fun add(cat: CustomCategory, onResult: (Boolean) -> Unit) = fm.addCustomCategory(cat, onResult)
    fun delete(id: String, onResult: (Boolean) -> Unit) = fm.deleteCustomCategory(id, onResult)
}
