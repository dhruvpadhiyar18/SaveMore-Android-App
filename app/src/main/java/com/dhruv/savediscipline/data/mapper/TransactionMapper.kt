package com.dhruv.savediscipline.data.mapper

import com.dhruv.savediscipline.data.local.entities.TransactionEntity
import com.dhruv.savediscipline.data.model.Transaction
import com.dhruv.savediscipline.data.model.TransactionType

fun TransactionEntity.toModel(): Transaction {
    return Transaction(
        id = id,
        amount = amount,
        type = TransactionType.valueOf(type),
        category = category,
        paymentMode = paymentMode,
        timestamp = timestamp,
        note = note,
        goalId = goalId,
        isEdited = isEdited,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = id,
        amount = amount,
        type = type.name,
        category = category,
        paymentMode = paymentMode,
        timestamp = timestamp,
        note = note,
        goalId = goalId,
        isEdited = isEdited,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
