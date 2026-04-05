package com.zorvyn.finance.api.dto;

import com.zorvyn.finance.domain.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RecentActivityDto {
    Long recordId;
    BigDecimal amount;
    TransactionType type;
    String category;
    LocalDate occurredOn;
    String createdByUsername;
}
