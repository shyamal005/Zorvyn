package com.zorvyn.finance.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserStatusPatchRequest {

    @NotNull
    private Boolean active;
}
