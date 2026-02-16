package com.example.myapplication.split

import com.example.myapplication.model.BillItem
import com.example.myapplication.model.Member

/**
 * All split algorithms for the BillSplit app.
 * All amounts are Long (VND, no decimals).
 */
object SplitCalculator {

    /**
     * Equal split among all members. Remainder distributed 1 VND at a time.
     */
    fun equalSplit(total: Long, members: List<Member>): Map<Long, Long> {
        if (members.isEmpty()) return emptyMap()
        val base = total / members.size
        val remainder = total % members.size
        val shares = mutableMapOf<Long, Long>()
        members.forEachIndexed { i, m ->
            shares[m.id] = if (i < remainder) base + 1 else base
        }
        return shares
    }

    /**
     * Equal split among selected members only.
     */
    fun selectedMembersSplit(total: Long, selectedMembers: List<Member>): Map<Long, Long> {
        return equalSplit(total, selectedMembers)
    }

    /**
     * Percentage-based split. Percentages must sum to 100.
     */
    fun percentageSplit(total: Long, percentages: Map<Long, Int>): Map<Long, Long> {
        require(percentages.values.sum() == 100) { "Percentages must sum to 100" }
        val shares = percentages.mapValues { (_, pct) ->
            total * pct / 100
        }.toMutableMap()
        adjustRounding(shares, total)
        return shares
    }

    /**
     * Weight-based split. Each member has an integer weight >= 1.
     */
    fun weightSplit(total: Long, weights: Map<Long, Int>): Map<Long, Long> {
        val totalWeight = weights.values.sum()
        require(totalWeight > 0) { "Total weight must be > 0" }
        val shares = weights.mapValues { (_, w) ->
            total * w / totalWeight
        }.toMutableMap()
        adjustRounding(shares, total)
        return shares
    }

    /**
     * Item-based split. Each item is assigned to specific members.
     * Unassigned items are split equally among all members.
     * Tax is split proportionally to each member's subtotal.
     */
    fun itemBasedSplit(
        items: List<BillItem>,
        assignments: Map<Int, List<Long>>,
        allMemberIds: List<Long>,
        tax: Long = 0L,
    ): Map<Long, Long> {
        val shares = allMemberIds.associateWith { 0L }.toMutableMap()

        items.forEachIndexed { index, item ->
            val assignedIds = assignments[index]?.takeIf { it.isNotEmpty() } ?: allMemberIds
            val itemTotal = item.amount * item.quantity
            val perPerson = itemTotal / assignedIds.size
            val remainder = itemTotal % assignedIds.size
            assignedIds.forEachIndexed { i, memberId ->
                val current = shares[memberId] ?: 0L
                shares[memberId] = current + perPerson + if (i < remainder) 1 else 0
            }
        }

        // Distribute tax proportionally
        val subtotal = shares.values.sum()
        if (subtotal > 0 && tax > 0) {
            val taxDistribution = mutableMapOf<Long, Long>()
            var distributedTax = 0L
            val memberIds = allMemberIds.toList()
            for (i in memberIds.indices) {
                val memberId = memberIds[i]
                val memberShare = shares[memberId] ?: 0L
                val memberTax = if (i == memberIds.lastIndex) {
                    tax - distributedTax
                } else {
                    tax * memberShare / subtotal
                }
                taxDistribution[memberId] = memberTax
                distributedTax += memberTax
            }
            taxDistribution.forEach { (memberId, taxAmount) ->
                shares[memberId] = (shares[memberId] ?: 0L) + taxAmount
            }
        }

        return shares
    }

    /**
     * Equal split with VND rounding to nearest 1000.
     */
    fun equalSplitRounded(total: Long, members: List<Member>): Map<Long, Long> {
        val raw = equalSplit(total, members)
        val rounded = raw.mapValues { (_, v) -> roundVnd(v) }.toMutableMap()
        adjustRounding(rounded, total)
        return rounded
    }
}
