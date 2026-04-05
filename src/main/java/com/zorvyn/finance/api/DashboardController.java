package com.zorvyn.finance.api;

import com.zorvyn.finance.api.dto.DashboardSummaryResponse;
import com.zorvyn.finance.service.DashboardService;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST','VIEWER')")
    public DashboardSummaryResponse summary(
            @RequestParam(required = false) LocalDate from, @RequestParam(required = false) LocalDate to) {
        return dashboardService.summarize(from, to);
    }
}
