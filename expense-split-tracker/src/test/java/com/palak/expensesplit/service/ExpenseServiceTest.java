package com.palak.expensesplit.service;

import com.palak.expensesplit.dto.request.AddExpenseRequest;
import com.palak.expensesplit.dto.response.ExpenseResponse;
import com.palak.expensesplit.model.*;
import com.palak.expensesplit.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ExpenseServiceTest {

    @Mock ExpenseRepository expenseRepo;
    @Mock ExpenseShareRepository shareRepo;
    @Mock GroupRepository groupRepo;
    @Mock GroupMemberRepository memberRepo;

    @InjectMocks ExpenseService expenseService;

    private ExpenseGroup group;
    private List<GroupMember> members;

    @BeforeEach
    void setUp() {
        group = ExpenseGroup.builder().id(1L).name("Trip").baseCurrency("INR").build();
        members = List.of(
                GroupMember.builder().groupId(1L).userId(1L).build(),
                GroupMember.builder().groupId(1L).userId(2L).build(),
                GroupMember.builder().groupId(1L).userId(3L).build()
        );
        when(groupRepo.findById(1L)).thenReturn(Optional.of(group));
        lenient().when(memberRepo.findByGroupId(1L)).thenReturn(members);
        // Save expense -> return with id
        when(expenseRepo.save(any(Expense.class))).thenAnswer(inv -> {
            Expense e = inv.getArgument(0);
            e.setId(100L);
            return e;
        });
    }

    @Test
    void addExpense_equalSplit_savesThreeSharesOf300() {
        AddExpenseRequest req = new AddExpenseRequest();
        req.setPayerId(1L);
        req.setAmount(new BigDecimal("900.00"));
        req.setCurrency("INR");
        req.setSplitType("EQUAL");
        req.setDescription("Hotel");

        ArgumentCaptor<ExpenseShare> shareCaptor = ArgumentCaptor.forClass(ExpenseShare.class);

        ExpenseResponse resp = expenseService.addExpense(1L, req);

        assertThat(resp.getId()).isEqualTo(100L);
        verify(shareRepo, times(3)).save(shareCaptor.capture());
        List<ExpenseShare> saved = shareCaptor.getAllValues();
        assertThat(saved).hasSize(3);
        // Every share should be 300.00
        assertThat(saved).extracting(ExpenseShare::getShareAmount)
                .containsExactlyInAnyOrder(
                        new BigDecimal("300.00"),
                        new BigDecimal("300.00"),
                        new BigDecimal("300.00"));
        // Users are the three members
        assertThat(saved).extracting(ExpenseShare::getUserId)
                .containsExactlyInAnyOrder(1L, 2L, 3L);
    }

    @Test
    void addExpense_exactSplit_validatesSumAndOrder() {
        AddExpenseRequest req = new AddExpenseRequest();
        req.setPayerId(2L);
        req.setAmount(new BigDecimal("100.00"));
        req.setCurrency("INR");
        req.setSplitType("EXACT");
        req.setDescription("Dinner");
        req.setExactShares(List.of(
                new BigDecimal("50.00"),
                new BigDecimal("30.00"),
                new BigDecimal("20.00")
        ));

        ArgumentCaptor<ExpenseShare> cap = ArgumentCaptor.forClass(ExpenseShare.class);
        expenseService.addExpense(1L, req);

        verify(shareRepo, times(3)).save(cap.capture());
        List<ExpenseShare> saved = cap.getAllValues();

        assertThat(saved.get(0).getUserId()).isEqualTo(1L);
        assertThat(saved.get(0).getShareAmount()).isEqualTo(new BigDecimal("50.00"));
        assertThat(saved.get(1).getUserId()).isEqualTo(2L);
        assertThat(saved.get(1).getShareAmount()).isEqualTo(new BigDecimal("30.00"));
        assertThat(saved.get(2).getUserId()).isEqualTo(3L);
        assertThat(saved.get(2).getShareAmount()).isEqualTo(new BigDecimal("20.00"));
    }

    @Test
    void addExpense_percentageSplit_splitsByPercent() {
        AddExpenseRequest req = new AddExpenseRequest();
        req.setPayerId(3L);
        req.setAmount(new BigDecimal("200.00"));
        req.setCurrency("INR");
        req.setSplitType("PERCENTAGE");
        req.setDescription("Taxi");
        req.setPercentages(List.of(
                new BigDecimal("50"),
                new BigDecimal("30"),
                new BigDecimal("20")
        ));

        ArgumentCaptor<ExpenseShare> cap = ArgumentCaptor.forClass(ExpenseShare.class);
        expenseService.addExpense(1L, req);

        verify(shareRepo, times(3)).save(cap.capture());
        List<ExpenseShare> saved = cap.getAllValues();

        // 50%, 30%, 20% of 200 = 100, 60, 40
        assertThat(saved).extracting(ExpenseShare::getShareAmount)
                .containsExactlyInAnyOrder(
                        new BigDecimal("100.00"),
                        new BigDecimal("60.00"),
                        new BigDecimal("40.00"));
    }

    @Test
    void addExpense_currencyMismatch_throws() {
        when(groupRepo.findById(1L))
                .thenReturn(Optional.of(ExpenseGroup.builder().id(1L).baseCurrency("USD").build()));

        AddExpenseRequest req = new AddExpenseRequest();
        req.setPayerId(1L);
        req.setAmount(new BigDecimal("50"));
        req.setCurrency("INR");
        req.setSplitType("EQUAL");

        assertThatThrownBy(() -> expenseService.addExpense(1L, req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("currency");
    }

    @Test
    void addExpense_invalidSplitType_throws() {
        AddExpenseRequest req = new AddExpenseRequest();
        req.setPayerId(1L);
        req.setAmount(new BigDecimal("50"));
        req.setCurrency("INR");
        req.setSplitType("WHATEVER");

        assertThatThrownBy(() -> expenseService.addExpense(1L, req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid split type");
    }
}
