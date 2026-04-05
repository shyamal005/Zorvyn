package com.zorvyn.finance.service;

import com.zorvyn.finance.api.dto.CreateUserRequest;
import com.zorvyn.finance.api.dto.UserResponse;
import com.zorvyn.finance.domain.UserAccount;
import com.zorvyn.finance.repository.UserAccountRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse create(CreateUserRequest request) {
        if (userAccountRepository.existsByUsername(request.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
        UserAccount u = UserAccount.builder()
                .username(request.getUsername())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .role(request.getRole())
                .active(true)
                .build();
        u = userAccountRepository.save(u);
        return toResponse(u);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listAll() {
        return userAccountRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public UserResponse setActive(Long id, boolean active) {
        UserAccount u = userAccountRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        u.setActive(active);
        return toResponse(u);
    }

    private UserResponse toResponse(UserAccount u) {
        return UserResponse.builder()
                .id(u.getId())
                .username(u.getUsername())
                .email(u.getEmail())
                .role(u.getRole())
                .active(u.isActive())
                .build();
    }
}
