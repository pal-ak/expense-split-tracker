package com.palak.expensesplit.service;

import com.palak.expensesplit.dto.request.AddExpenseRequest;
import com.palak.expensesplit.dto.response.ExpenseResponse;
import com.palak.expensesplit.model.*;
import com.palak.expensesplit.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepo;
    private final ExpenseShareRepository shareRepo;
    private final GroupRepository groupRepo;
    private final GroupMemberRepository memberRepo;

    public ExpenseResponse addExpense(Long groupId, AddExpenseRequest req) {
        ExpenseGroup group = groupRepo.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found"));

        if (!req.getCurrency().equals(group.getBaseCurrency())) {
            throw new IllegalArgumentException("Expense currency must match group currency");
        }

        List<GroupMember> members = memberRepo.findByGroupId(groupId);
        if (members.isEmpty()) throw new IllegalArgumentException("Group has no members");

        Expense expense = Expense.builder()
                .groupId(groupId)
                .payerId(req.getPayerId())
                .amount(req.getAmount())
                .currency(req.getCurrency())
                .splitType(req.getSplitType())
                .description(req.getDescription())
                .build();
        expense = expenseRepo.save(expense);

        switch (req.getSplitType().toUpperCase()) {
            case "EQUAL" -> handleEqualSplit(expense, members);
            case "EXACT" -> handleExactSplit(expense, members, req.getExactShares());
            case "PERCENTAGE" -> handlePercentageSplit(expense, members, req.getPercentages());
            default -> throw new IllegalArgumentException("Invalid split type");
        }

        return new ExpenseResponse(
                expense.getId(),
                expense.getPayerId(),
                expense.getAmount(),
                expense.getCurrency(),
                expense.getSplitType(),
                expense.getDescription(),
                expense.getExpenseDate()
        );
    }

    private void handleEqualSplit(Expense e, List<GroupMember> members) {
        BigDecimal share = e.getAmount()
                .divide(BigDecimal.valueOf(members.size()), 2, java.math.RoundingMode.HALF_UP);
        for (GroupMember m : members) {
            shareRepo.save(ExpenseShare.builder()
                    .expenseId(e.getId())
                    .userId(m.getUserId())
                    .shareAmount(share)
                    .build());
        }
    }

    private void handleExactSplit(Expense e, List<GroupMember> members, List<BigDecimal> shares) {
        if (shares == null || shares.size() != members.size())
            throw new IllegalArgumentException("Exact shares must match group size");
        BigDecimal sum = shares.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (sum.compareTo(e.getAmount()) != 0) {
            throw new IllegalArgumentException("Exact shares must sum to total");
        }
        for (int i = 0; i < members.size(); i++) {
            shareRepo.save(ExpenseShare.builder()
                    .expenseId(e.getId())
                    .userId(members.get(i).getUserId())
                    .shareAmount(shares.get(i))
                    .build());
        }
    }

    private void handlePercentageSplit(Expense e, List<GroupMember> members, List<BigDecimal> percents) {
        if (percents == null || percents.size() != members.size())
            throw new IllegalArgumentException("Percentages must match group size");
        BigDecimal sum = percents.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (sum.compareTo(BigDecimal.valueOf(100)) != 0) {
            throw new IllegalArgumentException("Percentages must sum to 100");
        }
        for (int i = 0; i < members.size(); i++) {
            BigDecimal share = e.getAmount()
                    .multiply(percents.get(i))
                    .divide(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
            shareRepo.save(ExpenseShare.builder()
                    .expenseId(e.getId())
                    .userId(members.get(i).getUserId())
                    .shareAmount(share)
                    .sharePercent(percents.get(i))
                    .build());
        }
    }
}
