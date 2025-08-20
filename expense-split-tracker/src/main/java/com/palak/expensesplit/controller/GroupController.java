package com.palak.expensesplit.controller;

import com.palak.expensesplit.dto.request.AddMemberRequest;
import com.palak.expensesplit.dto.request.CreateGroupRequest;
import com.palak.expensesplit.dto.response.GroupResponse;
import com.palak.expensesplit.service.GroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupResponse createGroup(@Valid @RequestBody CreateGroupRequest req) {
        return groupService.createGroup(req);
    }

    @PostMapping("/{groupId}/members")
    @ResponseStatus(HttpStatus.CREATED)
    public void addMember(@PathVariable Long groupId,
                          @Valid @RequestBody AddMemberRequest req) {
        groupService.addMember(groupId, req);
    }
}
