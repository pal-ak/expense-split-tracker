package com.palak.expensesplit.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.palak.expensesplit.dto.request.AddExpenseRequest;
import com.palak.expensesplit.dto.response.ExpenseResponse;
import com.palak.expensesplit.service.ExpenseService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ExpenseController.class)
class ExpenseControllerTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    @MockBean ExpenseService expenseService;

    @Test
    void postExpense_returns201AndBody() throws Exception {
        ExpenseResponse stub = new ExpenseResponse(
                99L, 1L, new BigDecimal("900.00"), "INR", "EQUAL", "Hotel", LocalDate.now()
        );
        when(expenseService.addExpense(Mockito.eq(1L), any(AddExpenseRequest.class)))
                .thenReturn(stub);

        AddExpenseRequest req = new AddExpenseRequest();
        req.setPayerId(1L);
        req.setAmount(new BigDecimal("900.00"));
        req.setCurrency("INR");
        req.setSplitType("EQUAL");
        req.setDescription("Hotel");

        mvc.perform(post("/api/v1/groups/1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(99))
                .andExpect(jsonPath("$.payerId").value(1))
                .andExpect(jsonPath("$.amount").value(900.00))
                .andExpect(jsonPath("$.currency").value("INR"))
                .andExpect(jsonPath("$.splitType").value("EQUAL"));
    }
}
