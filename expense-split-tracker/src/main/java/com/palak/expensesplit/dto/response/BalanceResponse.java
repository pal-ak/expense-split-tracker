package com.palak.expensesplit.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
@AllArgsConstructor
public class BalanceResponse {
    private Long userId;
    private BigDecimal netBalance;
    // map of otherUserId -> amount owed (positive = this user owes them, negative = they owe this user)
    private Map<Long, BigDecimal> pairwiseBalances;
}
