package com.zorvyn.finance.api.dto;

import com.zorvyn.finance.domain.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class FinancialRecordResponse {
    Long id;
    BigDecimal amount;
    TransactionType type;
    String category;
    LocalDate occurredOn;
    String notes;
    String createdByUsername;
    Instant createdAt;
}
