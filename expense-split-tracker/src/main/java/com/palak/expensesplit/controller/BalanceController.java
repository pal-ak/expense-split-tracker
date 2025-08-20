package com.palak.expensesplit.controller;

import com.palak.expensesplit.dto.response.BalanceResponse;
import com.palak.expensesplit.service.BalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/groups/{groupId}/balances")
@RequiredArgsConstructor
public class BalanceController {

    private final BalanceService balanceService;

    @GetMapping
    public List<BalanceResponse> getBalances(@PathVariable Long groupId) {
        return balanceService.getBalances(groupId);
    }
}
