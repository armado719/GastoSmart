package com.tuapp.gastosmart

// Typealias mantenido para compatibilidad con FirestoreManager.kt que usa Expense sin importacion explicita.
// Este archivo puede eliminarse cuando FirestoreManager.kt importe directamente desde data.model.Expense.
typealias Expense = com.tuapp.gastosmart.data.model.Expense
