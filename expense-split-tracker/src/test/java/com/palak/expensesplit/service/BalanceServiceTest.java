package com.palak.expensesplit.service;

import com.palak.expensesplit.dto.response.BalanceResponse;
import com.palak.expensesplit.model.*;
import com.palak.expensesplit.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BalanceServiceTest {

    @Mock ExpenseRepository expenseRepo;
    @Mock ExpenseShareRepository shareRepo;
    @Mock SettlementRepository settlementRepo;
    @Mock GroupMemberRepository memberRepo;

    @InjectMocks BalanceService balanceService;

    private List<GroupMember> members() {
        return List.of(
                GroupMember.builder().groupId(1L).userId(1L).build(),
                GroupMember.builder().groupId(1L).userId(2L).build(),
                GroupMember.builder().groupId(1L).userId(3L).build()
        );
    }

    @Test
    void balances_afterSingleEqualExpense() {
        when(memberRepo.findByGroupId(1L)).thenReturn(members());

        Expense e = Expense.builder().id(10L).groupId(1L).payerId(1L).amount(new BigDecimal("90.00")).build();
        when(expenseRepo.findByGroupId(1L)).thenReturn(List.of(e));

        when(shareRepo.findByExpenseId(10L)).thenReturn(List.of(
                ExpenseShare.builder().expenseId(10L).userId(1L).shareAmount(new BigDecimal("30.00")).build(),
                ExpenseShare.builder().expenseId(10L).userId(2L).shareAmount(new BigDecimal("30.00")).build(),
                ExpenseShare.builder().expenseId(10L).userId(3L).shareAmount(new BigDecimal("30.00")).build()
        ));

        when(settlementRepo.findByGroupId(1L)).thenReturn(List.of());

        List<BalanceResponse> out = balanceService.getBalances(1L);

        // Expected: user1 +60 (paid 90, owes 30), others -30 each
        assertThat(out).anySatisfy(b -> {
            if (b.getUserId() == 1L) assertThat(b.getNetBalance()).isEqualByComparingTo("60.00");
        });
        assertThat(out).anySatisfy(b -> {
            if (b.getUserId() == 2L) assertThat(b.getNetBalance()).isEqualByComparingTo("-30.00");
        });
        assertThat(out).anySatisfy(b -> {
            if (b.getUserId() == 3L) assertThat(b.getNetBalance()).isEqualByComparingTo("-30.00");
        });
    }

    @Test
    void balances_afterSettlement_adjustsTowardZero() {
        when(memberRepo.findByGroupId(1L)).thenReturn(members());

        Expense e = Expense.builder().id(11L).groupId(1L).payerId(1L).amount(new BigDecimal("90.00")).build();
        when(expenseRepo.findByGroupId(1L)).thenReturn(List.of(e));
        when(shareRepo.findByExpenseId(11L)).thenReturn(List.of(
                ExpenseShare.builder().expenseId(11L).userId(1L).shareAmount(new BigDecimal("30.00")).build(),
                ExpenseShare.builder().expenseId(11L).userId(2L).shareAmount(new BigDecimal("30.00")).build(),
                ExpenseShare.builder().expenseId(11L).userId(3L).shareAmount(new BigDecimal("30.00")).build()
        ));

        Settlement s = Settlement.builder()
                .groupId(1L).fromUserId(2L).toUserId(1L).amount(new BigDecimal("30.00"))
                .currency("INR").status("COMPLETED").build();

        when(settlementRepo.findByGroupId(1L)).thenReturn(List.of(s));

        List<BalanceResponse> out = balanceService.getBalances(1L);

        // Before settlement: [ +60, -30, -30 ]
        // 2 paid 30 to 1 => 2 goes to 0, 1 goes to +30, 3 stays -30
        assertThat(out).anySatisfy(b -> {
            if (b.getUserId() == 1L) assertThat(b.getNetBalance()).isEqualByComparingTo("30.00");
        });
        assertThat(out).anySatisfy(b -> {
            if (b.getUserId() == 2L) assertThat(b.getNetBalance()).isEqualByComparingTo("0.00");
        });
        assertThat(out).anySatisfy(b -> {
            if (b.getUserId() == 3L) assertThat(b.getNetBalance()).isEqualByComparingTo("-30.00");
        });
    }
}
