package com.padmaja.expense_tracker.controller;

import java.time.YearMonth;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.padmaja.expense_tracker.service.DashboardService;
import com.padmaja.expense_tracker.service.DashboardService.DashboardSummary;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public DashboardSummary summary(
            @RequestParam(required = false) String month,
            Authentication authentication) {
        return dashboardService.getSummary(
                authentication.getName(),
                month == null || month.isBlank() ? null : YearMonth.parse(month));
    }
}
