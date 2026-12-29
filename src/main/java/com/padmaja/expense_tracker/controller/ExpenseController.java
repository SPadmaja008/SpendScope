package com.padmaja.expense_tracker.controller;

import java.time.YearMonth;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.padmaja.expense_tracker.entity.Expense;
import com.padmaja.expense_tracker.service.ExpenseService;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {
    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    public ResponseEntity<Expense> addExpense(
            @RequestBody Expense expense, Authentication authentication) {
        return ResponseEntity.status(201)
                .body(expenseService.addExpense(expense, authentication.getName()));
    }

    @GetMapping
    public List<Expense> search(
            @RequestParam(required = false) String month,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String paymentMode,
            @RequestParam(required = false) String keyword,
            Authentication authentication) {
        return expenseService.search(
                authentication.getName(),
                month == null || month.isBlank() ? null : YearMonth.parse(month),
                category, paymentMode, keyword);
    }

    @PutMapping("/{id}")
    public Expense update(
            @PathVariable Integer id,
            @RequestBody Expense expense,
            Authentication authentication) {
        return expenseService.updateExpense(id, expense, authentication.getName());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Integer id, Authentication authentication) {
        expenseService.deleteExpense(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/export.csv", produces = "text/csv")
    public ResponseEntity<String> exportCsv(Authentication authentication) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"expense-tracker.csv\"")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(expenseService.exportCsv(authentication.getName()));
    }

    @PostMapping(value = "/import.csv", consumes = MediaType.TEXT_PLAIN_VALUE)
    public ImportResult importCsv(
            @RequestBody String csv, Authentication authentication) {
        return new ImportResult(expenseService.importCsv(csv, authentication.getName()));
    }

    public record ImportResult(int importedRows) {
    }
}
