package com.zorvyn.finance.api;

import com.zorvyn.finance.api.dto.FinancialRecordRequest;
import com.zorvyn.finance.api.dto.FinancialRecordResponse;
import com.zorvyn.finance.domain.TransactionType;
import com.zorvyn.finance.security.AuthUser;
import com.zorvyn.finance.service.FinancialRecordService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class FinancialRecordController {

    private final FinancialRecordService financialRecordService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public FinancialRecordResponse create(
            @Valid @RequestBody FinancialRecordRequest request, @AuthenticationPrincipal AuthUser user) {
        return financialRecordService.create(request, user.getId());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')")
    public Page<FinancialRecordResponse> search(
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return financialRecordService.search(from, to, category, type, page, size);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')")
    public FinancialRecordResponse getOne(@PathVariable Long id) {
        return financialRecordService.getById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public FinancialRecordResponse update(@PathVariable Long id, @Valid @RequestBody FinancialRecordRequest request) {
        return financialRecordService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        financialRecordService.delete(id);
    }
}
