package com.palak.expensesplit.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public class ExpenseResponse {
    private Long id;
    private Long payerId;
    private BigDecimal amount;
    private String currency;
    private String splitType;
    private String description;
    private LocalDate expenseDate;
}
