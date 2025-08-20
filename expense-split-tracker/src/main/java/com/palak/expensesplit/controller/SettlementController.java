package com.palak.expensesplit.controller;

import com.palak.expensesplit.dto.request.AddSettlementRequest;
import com.palak.expensesplit.dto.response.SettlementResponse;
import com.palak.expensesplit.service.SettlementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/groups/{groupId}/settlements")
@RequiredArgsConstructor
public class SettlementController {

    private final SettlementService settlementService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SettlementResponse addSettlement(@PathVariable Long groupId,
                                            @Valid @RequestBody AddSettlementRequest req) {
        return settlementService.addSettlement(groupId, req);
    }
}
