package com.padmaja.expense_tracker.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.padmaja.expense_tracker.entity.Income;
import com.padmaja.expense_tracker.service.IncomeService;

@RestController
@RequestMapping("/api/incomes")
public class IncomeController {
    private final IncomeService incomeService;

    public IncomeController(IncomeService incomeService) {
        this.incomeService = incomeService;
    }

    @PostMapping
    public ResponseEntity<Income> addIncome(
            @RequestBody Income income, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(incomeService.addIncome(income, authentication.getName()));
    }

    @GetMapping
    public List<Income> getAllIncomes(Authentication authentication) {
        return incomeService.getAllIncomes(authentication.getName());
    }

    @PutMapping("/{id}")
    public Income updateIncome(@PathVariable Integer id, @RequestBody Income income,
            Authentication authentication) {
        return incomeService.updateIncome(id, income, authentication.getName());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIncome(@PathVariable Integer id,
            Authentication authentication) {
        incomeService.deleteIncome(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
