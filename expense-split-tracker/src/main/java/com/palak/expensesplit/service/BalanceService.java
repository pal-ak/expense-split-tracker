package com.palak.expensesplit.service;

import com.palak.expensesplit.dto.response.BalanceResponse;
import com.palak.expensesplit.model.Expense;
import com.palak.expensesplit.model.ExpenseShare;
import com.palak.expensesplit.model.GroupMember;
import com.palak.expensesplit.model.Settlement;
import com.palak.expensesplit.repository.ExpenseRepository;
import com.palak.expensesplit.repository.ExpenseShareRepository;
import com.palak.expensesplit.repository.GroupMemberRepository;
import com.palak.expensesplit.repository.SettlementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BalanceService {

    private final ExpenseRepository expenseRepo;
    private final ExpenseShareRepository shareRepo;
    private final SettlementRepository settlementRepo;
    private final GroupMemberRepository memberRepo;

    public List<BalanceResponse> getBalances(Long groupId) {
        List<GroupMember> members = memberRepo.findByGroupId(groupId);
        Map<Long, BigDecimal> net = new HashMap<>();
        Map<Long, Map<Long, BigDecimal>> pairwise = new HashMap<>();

        // initialize maps
        for (GroupMember m : members) {
            net.put(m.getUserId(), BigDecimal.ZERO);
            pairwise.put(m.getUserId(), new HashMap<>());
        }

        // --- expenses ---
        List<Expense> expenses = expenseRepo.findByGroupId(groupId);
        for (Expense e : expenses) {
            List<ExpenseShare> shares = shareRepo.findByExpenseId(e.getId());
            for (ExpenseShare s : shares) {
                // each participant owes their share
                net.put(s.getUserId(),
                        net.get(s.getUserId()).subtract(s.getShareAmount()));
                pairwise.get(s.getUserId()).merge(
                        e.getPayerId(),
                        s.getShareAmount(),
                        BigDecimal::add
                );
            }
            // payer gets credit for the full amount
            net.put(e.getPayerId(),
                    net.get(e.getPayerId()).add(e.getAmount()));
        }

        // --- settlements ---
        List<Settlement> settlements = settlementRepo.findByGroupId(groupId);
        for (Settlement s : settlements) {
            // A (fromUser) paid B (toUser) amount
            // So A's balance goes up (they owe less), B's balance goes down
            net.put(s.getFromUserId(),
                    net.get(s.getFromUserId()).add(s.getAmount()));
            net.put(s.getToUserId(),
                    net.get(s.getToUserId()).subtract(s.getAmount()));

            // Pairwise: subtract amount from what A owes B
            pairwise.get(s.getFromUserId()).merge(
                    s.getToUserId(),
                    s.getAmount().negate(),
                    BigDecimal::add
            );
        }

        // --- build response ---
        List<BalanceResponse> result = new ArrayList<>();
        for (GroupMember m : members) {
            result.add(new BalanceResponse(
                    m.getUserId(),
                    net.get(m.getUserId()),
                    pairwise.get(m.getUserId())
            ));
        }
        return result;
    }
}
