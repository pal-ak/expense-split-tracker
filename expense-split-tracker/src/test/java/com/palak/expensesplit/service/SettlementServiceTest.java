package com.palak.expensesplit.service;

import com.palak.expensesplit.dto.request.AddSettlementRequest;
import com.palak.expensesplit.dto.response.SettlementResponse;
import com.palak.expensesplit.model.ExpenseGroup;
import com.palak.expensesplit.model.Settlement;
import com.palak.expensesplit.repository.GroupRepository;
import com.palak.expensesplit.repository.SettlementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SettlementServiceTest {

    @Mock SettlementRepository settleRepo;
    @Mock GroupRepository groupRepo;

    @InjectMocks SettlementService service;

    @Test
    void addSettlement_currencyMismatch_throws() {
        when(groupRepo.findById(1L)).thenReturn(Optional.of(
                ExpenseGroup.builder().id(1L).baseCurrency("INR").build()
        ));

        AddSettlementRequest req = new AddSettlementRequest();
        req.setFromUserId(2L);
        req.setToUserId(1L);
        req.setAmount(new BigDecimal("500"));
        req.setCurrency("USD");

        assertThatThrownBy(() -> service.addSettlement(1L, req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("currency mismatch");
    }

    @Test
    void addSettlement_success_returnsResponse() {
        when(groupRepo.findById(1L)).thenReturn(Optional.of(
                ExpenseGroup.builder().id(1L).baseCurrency("INR").build()
        ));
        when(settleRepo.save(any(Settlement.class))).thenAnswer(inv -> {
            Settlement s = inv.getArgument(0);
            s.setId(42L);
            return s;
        });

        AddSettlementRequest req = new AddSettlementRequest();
        req.setFromUserId(2L);
        req.setToUserId(1L);
        req.setAmount(new BigDecimal("500"));
        req.setCurrency("INR");

        SettlementResponse resp = service.addSettlement(1L, req);
        assertThat(resp.getId()).isEqualTo(42L);
        assertThat(resp.getFromUserId()).isEqualTo(2L);
        assertThat(resp.getToUserId()).isEqualTo(1L);
        assertThat(resp.getAmount()).isEqualByComparingTo("500");
        assertThat(resp.getCurrency()).isEqualTo("INR");
    }
}
