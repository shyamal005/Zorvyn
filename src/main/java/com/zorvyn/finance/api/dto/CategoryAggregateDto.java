package com.zorvyn.finance.api.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CategoryAggregateDto {
    String category;
    BigDecimal incomeTotal;
    BigDecimal expenseTotal;
    BigDecimal net;
}
