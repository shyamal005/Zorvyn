package com.zorvyn.finance.repository;

import com.zorvyn.finance.domain.FinancialRecord;
import com.zorvyn.finance.domain.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long>,
        JpaSpecificationExecutor<FinancialRecord> {

    @EntityGraph(attributePaths = "createdBy")
    @Override
    Page<FinancialRecord> findAll(Specification<FinancialRecord> spec, Pageable pageable);

    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.type = :type "
            + "AND r.occurredOn BETWEEN :from AND :to")
    BigDecimal sumByTypeBetween(@Param("type") TransactionType type,
                              @Param("from") LocalDate from,
                              @Param("to") LocalDate to);

    @Query("SELECT r.category, r.type, COALESCE(SUM(r.amount), 0) FROM FinancialRecord r "
            + "WHERE r.occurredOn BETWEEN :from AND :to GROUP BY r.category, r.type")
    List<Object[]> sumByCategoryAndTypeBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    List<FinancialRecord> findAllByOccurredOnBetween(LocalDate from, LocalDate to);

    @EntityGraph(attributePaths = "createdBy")
    @Query("SELECT r FROM FinancialRecord r WHERE r.occurredOn BETWEEN :from AND :to ORDER BY r.occurredOn DESC, r.createdAt DESC")
    Page<FinancialRecord> findRecentBetween(@Param("from") LocalDate from, @Param("to") LocalDate to, Pageable pageable);
}
