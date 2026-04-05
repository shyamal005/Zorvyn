package com.zorvyn.finance.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class DashboardSummaryResponse {
    LocalDate rangeFrom;
    LocalDate rangeTo;
    BigDecimal totalIncome;
    BigDecimal totalExpense;
    BigDecimal netBalance;
    List<CategoryAggregateDto> categoryBreakdown;
    List<RecentActivityDto> recentActivity;
    List<TrendPointDto> monthlyTrend;
    List<TrendPointDto> weeklyTrend;
}
