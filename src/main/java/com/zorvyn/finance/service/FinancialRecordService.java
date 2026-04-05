package com.zorvyn.finance.service;

import com.zorvyn.finance.api.dto.FinancialRecordRequest;
import com.zorvyn.finance.api.dto.FinancialRecordResponse;
import com.zorvyn.finance.domain.FinancialRecord;
import com.zorvyn.finance.domain.UserAccount;
import com.zorvyn.finance.domain.TransactionType;
import com.zorvyn.finance.repository.FinancialRecordRepository;
import com.zorvyn.finance.repository.FinancialRecordSpecification;
import com.zorvyn.finance.repository.UserAccountRepository;
import com.zorvyn.finance.support.DateOrder;
import java.time.Instant;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class FinancialRecordService {

    private final FinancialRecordRepository financialRecordRepository;
    private final UserAccountRepository userAccountRepository;

    @Transactional
    public FinancialRecordResponse create(FinancialRecordRequest request, Long creatorUserId) {
        UserAccount creator = userAccountRepository
                .findById(creatorUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Creator not found"));
        FinancialRecord r = FinancialRecord.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory().trim())
                .occurredOn(request.getOccurredOn())
                .notes(request.getNotes())
                .createdBy(creator)
                .createdAt(Instant.now())
                .build();
        r = financialRecordRepository.save(r);
        return toResponse(r);
    }

    @Transactional(readOnly = true)
    public Page<FinancialRecordResponse> search(
            LocalDate from,
            LocalDate to,
            String category,
            TransactionType type,
            int page,
            int size) {
        int pageSize = Math.min(Math.max(size, 1), 100);
        int pageIndex = Math.max(page, 0);
        DateOrder.require(from, to);
        Specification<FinancialRecord> spec = Specification.allOf(
                FinancialRecordSpecification.occurredOnFrom(from),
                FinancialRecordSpecification.occurredOnTo(to),
                FinancialRecordSpecification.categoryEquals(category),
                FinancialRecordSpecification.typeEquals(type));
        Page<FinancialRecord> result = financialRecordRepository.findAll(
                spec, PageRequest.of(pageIndex, pageSize, Sort.by(Sort.Order.desc("occurredOn"), Sort.Order.desc("id"))));
        return result.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public FinancialRecordResponse getById(Long id) {
        FinancialRecord r = financialRecordRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found"));
        return toResponse(r);
    }

    @Transactional
    public FinancialRecordResponse update(Long id, FinancialRecordRequest request) {
        FinancialRecord r = financialRecordRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found"));
        r.setAmount(request.getAmount());
        r.setType(request.getType());
        r.setCategory(request.getCategory().trim());
        r.setOccurredOn(request.getOccurredOn());
        r.setNotes(request.getNotes());
        return toResponse(financialRecordRepository.save(r));
    }

    @Transactional
    public void delete(Long id) {
        if (!financialRecordRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found");
        }
        financialRecordRepository.deleteById(id);
    }

    private FinancialRecordResponse toResponse(FinancialRecord r) {
        return FinancialRecordResponse.builder()
                .id(r.getId())
                .amount(r.getAmount())
                .type(r.getType())
                .category(r.getCategory())
                .occurredOn(r.getOccurredOn())
                .notes(r.getNotes())
                .createdByUsername(r.getCreatedBy().getUsername())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
