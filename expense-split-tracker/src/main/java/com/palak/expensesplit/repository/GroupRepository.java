package com.palak.expensesplit.repository;

import com.palak.expensesplit.model.ExpenseGroup;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupRepository extends JpaRepository<ExpenseGroup, Long> {
}
