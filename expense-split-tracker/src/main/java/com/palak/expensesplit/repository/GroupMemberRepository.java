package com.palak.expensesplit.repository;

import com.palak.expensesplit.model.GroupMember;
import com.palak.expensesplit.model.GroupMemberId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GroupMemberRepository extends JpaRepository<GroupMember, GroupMemberId> {
    List<GroupMember> findByGroupId(Long groupId);
    List<GroupMember> findByUserId(Long userId);
}
