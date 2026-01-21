package com.dhruv.savediscipline.data.local.converters

import androidx.room.TypeConverter
import com.dhruv.savediscipline.data.local.entities.GoalType
import com.dhruv.savediscipline.data.local.entities.TransactionType

class Converters {
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)

    @TypeConverter
    fun fromGoalType(value: GoalType): String = value.name

    @TypeConverter
    fun toGoalType(value: String): GoalType = GoalType.valueOf(value)
}
