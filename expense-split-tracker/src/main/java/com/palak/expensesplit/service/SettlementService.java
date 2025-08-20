package com.palak.expensesplit.service;

import com.palak.expensesplit.dto.request.AddSettlementRequest;
import com.palak.expensesplit.dto.response.SettlementResponse;
import com.palak.expensesplit.model.*;
import com.palak.expensesplit.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class SettlementService {
    private final SettlementRepository settleRepo;
    private final GroupRepository groupRepo;

    public SettlementResponse addSettlement(Long groupId, AddSettlementRequest req) {
        ExpenseGroup group = groupRepo.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found"));

        if (!req.getCurrency().equals(group.getBaseCurrency())) {
            throw new IllegalArgumentException("Settlement currency mismatch");
        }

        // TODO: compute outstanding owed (BalanceService) and validate
        // For now: assume valid, we’ll plug into BalanceService later

        Settlement s = Settlement.builder()
                .groupId(groupId)
                .fromUserId(req.getFromUserId())
                .toUserId(req.getToUserId())
                .amount(req.getAmount())
                .currency(req.getCurrency())
                .status("COMPLETED")
                .build();
        s = settleRepo.save(s);

        return new SettlementResponse(
                s.getId(),
                s.getFromUserId(),
                s.getToUserId(),
                s.getAmount(),
                s.getCurrency()
        );
    }
}
