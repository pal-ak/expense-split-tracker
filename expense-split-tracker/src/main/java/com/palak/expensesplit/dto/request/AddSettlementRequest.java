package com.palak.expensesplit.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AddSettlementRequest {

    @NotNull
    private Long fromUserId;

    @NotNull
    private Long toUserId;

    @NotNull @Positive
    private BigDecimal amount;

    @NotBlank
    @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be 3 letters")
    private String currency;
}
