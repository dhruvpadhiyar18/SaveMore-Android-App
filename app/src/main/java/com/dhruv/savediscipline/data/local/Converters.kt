package com.dhruv.savediscipline.data.local

import androidx.room.TypeConverter
import com.dhruv.savediscipline.data.model.TransactionType

class Converters {
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)
}
