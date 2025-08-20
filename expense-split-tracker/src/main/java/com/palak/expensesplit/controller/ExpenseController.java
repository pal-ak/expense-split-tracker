package com.palak.expensesplit.controller;

import com.palak.expensesplit.dto.request.AddExpenseRequest;
import com.palak.expensesplit.dto.response.ExpenseResponse;
import com.palak.expensesplit.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/groups/{groupId}/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse addExpense(@PathVariable Long groupId,
                                      @Valid @RequestBody AddExpenseRequest req) {
        return expenseService.addExpense(groupId, req);
    }
}
