package com.zorvyn.finance.repository;

import com.zorvyn.finance.domain.FinancialRecord;
import com.zorvyn.finance.domain.TransactionType;
import java.time.LocalDate;
import org.springframework.data.jpa.domain.Specification;

public final class FinancialRecordSpecification {

    private FinancialRecordSpecification() {}

    public static Specification<FinancialRecord> occurredOnFrom(LocalDate from) {
        return (root, q, cb) -> from == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("occurredOn"), from);
    }

    public static Specification<FinancialRecord> occurredOnTo(LocalDate to) {
        return (root, q, cb) -> to == null ? cb.conjunction() : cb.lessThanOrEqualTo(root.get("occurredOn"), to);
    }

    public static Specification<FinancialRecord> categoryEquals(String category) {
        return (root, q, cb) ->
                category == null || category.isBlank() ? cb.conjunction() : cb.equal(root.get("category"), category);
    }

    public static Specification<FinancialRecord> typeEquals(TransactionType type) {
        return (root, q, cb) -> type == null ? cb.conjunction() : cb.equal(root.get("type"), type);
    }
}
