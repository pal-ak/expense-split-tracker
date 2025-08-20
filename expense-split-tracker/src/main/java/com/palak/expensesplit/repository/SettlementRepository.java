package com.palak.expensesplit.repository;

import com.palak.expensesplit.model.Settlement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SettlementRepository extends JpaRepository<Settlement, Long> {
    List<Settlement> findByGroupId(Long groupId);
    List<Settlement> findByFromUserId(Long fromUserId);
    List<Settlement> findByToUserId(Long toUserId);
}
