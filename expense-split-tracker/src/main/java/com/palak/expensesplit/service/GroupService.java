package com.palak.expensesplit.service;

import com.palak.expensesplit.dto.request.AddMemberRequest;
import com.palak.expensesplit.dto.request.CreateGroupRequest;
import com.palak.expensesplit.dto.response.GroupResponse;
import com.palak.expensesplit.model.*;
import com.palak.expensesplit.repository.GroupMemberRepository;
import com.palak.expensesplit.repository.GroupRepository;
import com.palak.expensesplit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final GroupRepository groupRepo;
    private final GroupMemberRepository memberRepo;
    private final UserRepository userRepo;

    public GroupResponse createGroup(CreateGroupRequest req) {
        ExpenseGroup group = ExpenseGroup.builder()
                .name(req.getName())
                .baseCurrency(req.getBaseCurrency())
                .build();
        group = groupRepo.save(group);
        return new GroupResponse(group.getId(), group.getName(), group.getBaseCurrency());
    }

    public void addMember(Long groupId, AddMemberRequest req) {
        ExpenseGroup g = groupRepo.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found"));
        User u = userRepo.findById(req.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        GroupMember gm = GroupMember.builder()
                .groupId(groupId)
                .userId(req.getUserId())
                .role("MEMBER")
                .build();
        memberRepo.save(gm);
    }
}
