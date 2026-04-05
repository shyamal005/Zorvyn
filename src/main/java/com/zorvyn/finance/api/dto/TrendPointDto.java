package com.zorvyn.finance.api.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TrendPointDto {
    String periodLabel;
    BigDecimal income;
    BigDecimal expense;
    BigDecimal net;
}
