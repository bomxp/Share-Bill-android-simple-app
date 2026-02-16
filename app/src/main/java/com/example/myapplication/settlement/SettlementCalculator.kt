package com.example.myapplication.settlement

import com.example.myapplication.model.Expense
import com.example.myapplication.model.ExpenseSplit
import com.example.myapplication.model.Member
import com.example.myapplication.model.Transaction
import com.example.myapplication.split.roundVnd
import java.util.PriorityQueue

/**
 * Calculates optimized settlement transactions using a greedy approach.
 */
object SettlementCalculator {

    /**
     * Calculate net balances for each member in a group given expenses and their splits.
     * Balance > 0: member is owed money (creditor)
     * Balance < 0: member owes money (debtor)
     */
    fun calculateBalances(
        expenses: List<Expense>,
        allSplits: Map<Long, List<ExpenseSplit>>,
        members: List<Member>,
    ): Map<Member, Long> {
        val balanceMap = members.associateWith { 0L }.toMutableMap()

        for (expense in expenses) {
            // The payer paid the full amount, so they are owed that much
            val payer = members.find { it.id == expense.payerId } ?: continue
            balanceMap[payer] = (balanceMap[payer] ?: 0L) + expense.totalAmount

            // Each split represents what a member owes for this expense
            val splits = allSplits[expense.id] ?: emptyList()
            for (split in splits) {
                if (split.isSettled) continue
                val member = members.find { it.id == split.userId } ?: continue
                balanceMap[member] = (balanceMap[member] ?: 0L) - split.amount
            }
        }

        return balanceMap
    }

    /**
     * Greedy debt settlement: match largest creditor with largest debtor.
     * O(n log n) complexity, optimal or near-optimal for small groups.
     */
    fun calculateSettlements(balances: Map<Member, Long>): List<Transaction> {
        val creditors = PriorityQueue<Pair<Long, Member>>(compareByDescending { it.first })
        val debtors = PriorityQueue<Pair<Long, Member>>(compareByDescending { it.first })

        balances.forEach { (member, balance) ->
            when {
                balance > 0 -> creditors.add(balance to member)
                balance < 0 -> debtors.add(-balance to member)
            }
        }

        val transactions = mutableListOf<Transaction>()
        while (creditors.isNotEmpty() && debtors.isNotEmpty()) {
            val (creditAmt, creditor) = creditors.poll() ?: break
            val (debtAmt, debtor) = debtors.poll() ?: break
            val settle = minOf(creditAmt, debtAmt)

            transactions.add(Transaction(from = debtor, to = creditor, amount = settle))

            val diff = creditAmt - debtAmt
            if (diff > 0) creditors.add(diff to creditor)
            else if (diff < 0) debtors.add(-diff to debtor)
        }
        return transactions
    }

    /**
     * Round settlement amounts to nearest 1000 VND.
     */
    fun roundSettlements(transactions: List<Transaction>): List<Transaction> {
        return transactions.map { tx ->
            tx.copy(amount = roundVnd(tx.amount))
        }.filter { it.amount > 0 }
    }
}
