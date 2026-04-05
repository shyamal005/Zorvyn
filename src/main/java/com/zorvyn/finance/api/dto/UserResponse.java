package com.zorvyn.finance.api.dto;

import com.zorvyn.finance.domain.Role;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UserResponse {
    Long id;
    String username;
    String email;
    Role role;
    boolean active;
}
