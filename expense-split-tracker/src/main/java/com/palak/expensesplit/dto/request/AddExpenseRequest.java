package com.palak.expensesplit.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AddExpenseRequest {

    @NotNull
    private Long payerId;

    @NotNull @Positive
    private BigDecimal amount;

    @NotBlank
    @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be 3 letters")
    private String currency;

    @NotBlank
    private String splitType; // EQUAL | EXACT | PERCENTAGE

    private String description;

    // used when splitType = EXACT
    private List<BigDecimal> exactShares;

    // used when splitType = PERCENTAGE
    private List<BigDecimal> percentages;
}
