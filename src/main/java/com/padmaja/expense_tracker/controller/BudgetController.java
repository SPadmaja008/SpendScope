package com.padmaja.expense_tracker.controller;

import java.time.YearMonth;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.padmaja.expense_tracker.entity.Budget;
import com.padmaja.expense_tracker.service.BudgetService;
import com.padmaja.expense_tracker.service.BudgetService.BudgetStatus;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {
    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping
    public List<BudgetStatus> getBudgets(
            @RequestParam(required = false) String month,
            Authentication authentication) {
        return budgetService.getStatuses(
                authentication.getName(),
                month == null || month.isBlank() ? null : YearMonth.parse(month));
    }

    @PostMapping
    public Budget saveBudget(
            @RequestBody Budget budget,
            Authentication authentication) {
        return budgetService.save(budget, authentication.getName());
    }

    @DeleteMapping("/{id}")
    public void deleteBudget(@PathVariable Integer id, Authentication authentication) {
        budgetService.delete(id, authentication.getName());
    }
}
