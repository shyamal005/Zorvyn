package com.zorvyn.finance.service;

import com.zorvyn.finance.api.dto.CategoryAggregateDto;
import com.zorvyn.finance.api.dto.DashboardSummaryResponse;
import com.zorvyn.finance.api.dto.RecentActivityDto;
import com.zorvyn.finance.api.dto.TrendPointDto;
import com.zorvyn.finance.domain.FinancialRecord;
import com.zorvyn.finance.domain.TransactionType;
import com.zorvyn.finance.repository.FinancialRecordRepository;
import com.zorvyn.finance.support.DateOrder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final FinancialRecordRepository records;

    @Transactional(readOnly = true)
    public DashboardSummaryResponse summarize(LocalDate fromParam, LocalDate toParam) {
        LocalDate to = toParam != null ? toParam : LocalDate.now();
        LocalDate from = fromParam != null ? fromParam : to.minusMonths(12);
        DateOrder.require(from, to);

        BigDecimal income = records.sumByTypeBetween(TransactionType.INCOME, from, to);
        BigDecimal expense = records.sumByTypeBetween(TransactionType.EXPENSE, from, to);
        if (income == null) {
            income = BigDecimal.ZERO;
        }
        if (expense == null) {
            expense = BigDecimal.ZERO;
        }

        List<FinancialRecord> inRange = records.findAllByOccurredOnBetween(from, to);

        return DashboardSummaryResponse.builder()
                .rangeFrom(from)
                .rangeTo(to)
                .totalIncome(income)
                .totalExpense(expense)
                .netBalance(income.subtract(expense))
                .categoryBreakdown(categoryBreakdown(from, to))
                .recentActivity(recentRows(from, to))
                .monthlyTrend(monthly(inRange))
                .weeklyTrend(weekly(inRange))
                .build();
    }

    private List<CategoryAggregateDto> categoryBreakdown(LocalDate from, LocalDate to) {
        List<Object[]> raw = records.sumByCategoryAndTypeBetween(from, to);
        Map<String, CategoryBucket> byCat = new HashMap<>();
        for (Object[] row : raw) {
            String cat = (String) row[0];
            TransactionType type = (TransactionType) row[1];
            BigDecimal sum = (BigDecimal) row[2];
            CategoryBucket b = byCat.computeIfAbsent(cat, c -> new CategoryBucket());
            if (type == TransactionType.INCOME) {
                b.income = b.income.add(sum);
            } else {
                b.spent = b.spent.add(sum);
            }
        }
        List<CategoryAggregateDto> out = new ArrayList<>();
        for (Map.Entry<String, CategoryBucket> e : byCat.entrySet()) {
            CategoryBucket b = e.getValue();
            out.add(CategoryAggregateDto.builder()
                    .category(e.getKey())
                    .incomeTotal(b.income)
                    .expenseTotal(b.spent)
                    .net(b.income.subtract(b.spent))
                    .build());
        }
        out.sort(Comparator.comparing(CategoryAggregateDto::getCategory));
        return out;
    }

    private List<RecentActivityDto> recentRows(LocalDate from, LocalDate to) {
        return records.findRecentBetween(from, to, PageRequest.of(0, 10)).getContent().stream()
                .map(r -> RecentActivityDto.builder()
                        .recordId(r.getId())
                        .amount(r.getAmount())
                        .type(r.getType())
                        .category(r.getCategory())
                        .occurredOn(r.getOccurredOn())
                        .createdByUsername(r.getCreatedBy().getUsername())
                        .build())
                .toList();
    }

    private static List<TrendPointDto> monthly(List<FinancialRecord> rows) {
        Map<YearMonth, TrendBucket> m = new TreeMap<>();
        for (FinancialRecord r : rows) {
            YearMonth ym = YearMonth.from(r.getOccurredOn());
            m.computeIfAbsent(ym, y -> new TrendBucket()).add(r);
        }
        List<TrendPointDto> out = new ArrayList<>();
        for (Map.Entry<YearMonth, TrendBucket> e : m.entrySet()) {
            TrendBucket t = e.getValue();
            out.add(TrendPointDto.builder()
                    .periodLabel(e.getKey().toString())
                    .income(t.in)
                    .expense(t.out)
                    .net(t.in.subtract(t.out))
                    .build());
        }
        return out;
    }

    private static List<TrendPointDto> weekly(List<FinancialRecord> rows) {
        Map<String, TrendBucket> m = new TreeMap<>();
        for (FinancialRecord r : rows) {
            String label = isoWeekLabel(r.getOccurredOn());
            m.computeIfAbsent(label, k -> new TrendBucket()).add(r);
        }
        List<TrendPointDto> out = new ArrayList<>();
        for (Map.Entry<String, TrendBucket> e : m.entrySet()) {
            TrendBucket t = e.getValue();
            out.add(TrendPointDto.builder()
                    .periodLabel(e.getKey())
                    .income(t.in)
                    .expense(t.out)
                    .net(t.in.subtract(t.out))
                    .build());
        }
        return out;
    }

    private static String isoWeekLabel(LocalDate d) {
        int y = d.get(IsoFields.WEEK_BASED_YEAR);
        int w = d.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
        return y + "-W" + String.format("%02d", w);
    }

    private static final class CategoryBucket {
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal spent = BigDecimal.ZERO;
    }

    private static final class TrendBucket {
        BigDecimal in = BigDecimal.ZERO;
        BigDecimal out = BigDecimal.ZERO;

        void add(FinancialRecord r) {
            if (r.getType() == TransactionType.INCOME) {
                in = in.add(r.getAmount());
            } else {
                out = out.add(r.getAmount());
            }
        }
    }
}
