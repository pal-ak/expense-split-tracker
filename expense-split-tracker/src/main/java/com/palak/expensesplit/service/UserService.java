package com.palak.expensesplit.service;

import com.palak.expensesplit.dto.request.CreateUserRequest;
import com.palak.expensesplit.dto.response.UserResponse;
import com.palak.expensesplit.model.User;
import com.palak.expensesplit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepo;

    public UserResponse createUser(CreateUserRequest req) {
        if (userRepo.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .build();
        user = userRepo.save(user);
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }

    public UserResponse getUser(Long id) {
        User u = userRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return new UserResponse(u.getId(), u.getName(), u.getEmail());
    }
}
