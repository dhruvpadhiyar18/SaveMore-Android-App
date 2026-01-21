package com.dhruv.savediscipline.util

import com.dhruv.savediscipline.data.model.Transaction
import com.dhruv.savediscipline.data.model.TransactionType
import java.util.concurrent.TimeUnit

object DisciplineEngine {
    
    /**
     * Calculates a discipline score (0-100) based on logging consistency
     * and spending-to-saving ratio.
     */
    fun calculateScore(
        transactions: List<Transaction>,
        streak: Int,
        lastLogDate: Long
    ): Int {
        var score = 50 // Base score
        
        // 1. Consistency Bonus (max +30)
        score += (streak * 2).coerceAtMost(30)
        
        // 2. Recency Penalty (max -20)
        val daysSinceLastLog = if (lastLogDate == 0L) 0 else {
            val diff = System.currentTimeMillis() - lastLogDate
            TimeUnit.MILLISECONDS.toDays(diff).toInt()
        }
        score -= (daysSinceLastLog * 5).coerceAtMost(20)
        
        // 3. Balance Logic (max +/- 20)
        val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val expense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        
        if (income > 0) {
            val ratio = expense / income
            when {
                ratio < 0.3 -> score += 20 // Excellent saving
                ratio < 0.6 -> score += 10 // Good balance
                ratio > 0.9 -> score -= 10 // Heavy spending
                ratio > 1.2 -> score -= 20 // Deficit spending
            }
        }
        
        return score.coerceIn(0, 100)
    }

    fun getMomentumMessage(last7Days: Double, prev7Days: Double): String {
        return when {
            last7Days == 0.0 -> "Start small today. Every log counts. 🌱"
            last7Days > prev7Days * 1.2 -> "You're building incredible momentum! 🔥"
            last7Days >= prev7Days -> "Steady and consistent. This is how habits are made. ✨"
            else -> "Consistency over perfection. Just one log today is enough. ☁️"
        }
    }
}
