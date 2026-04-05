package com.zorvyn.finance.api.dto;

import com.zorvyn.finance.domain.Role;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class LoginResponse {
    String accessToken;
    String tokenType;
    long expiresInMs;
    Role role;
    String username;
}
