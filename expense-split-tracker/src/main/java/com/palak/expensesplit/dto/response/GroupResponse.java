package com.palak.expensesplit.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GroupResponse {
    private Long id;
    private String name;
    private String baseCurrency;
}
