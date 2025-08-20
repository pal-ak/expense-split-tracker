package com.palak.expensesplit.repository;

import com.palak.expensesplit.model.AuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {
    List<AuditEvent> findByGroupId(Long groupId);
}
