package com.palak.expensesplit.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class SettlementResponse {
    private Long id;
    private Long fromUserId;
    private Long toUserId;
    private BigDecimal amount;
    private String currency;
}
