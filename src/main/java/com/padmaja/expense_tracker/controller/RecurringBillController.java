package com.padmaja.expense_tracker.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.padmaja.expense_tracker.entity.Expense;
import com.padmaja.expense_tracker.entity.RecurringBill;
import com.padmaja.expense_tracker.service.RecurringBillService;

@RestController
@RequestMapping("/api/recurring-bills")
public class RecurringBillController {
    private final RecurringBillService recurringBillService;

    public RecurringBillController(RecurringBillService recurringBillService) {
        this.recurringBillService = recurringBillService;
    }

    @GetMapping
    public List<RecurringBill> list(Authentication authentication) {
        return recurringBillService.list(authentication.getName());
    }

    @PostMapping
    public ResponseEntity<RecurringBill> create(
            @RequestBody RecurringBill bill, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recurringBillService.create(bill, authentication.getName()));
    }

    @PostMapping("/{id}/run")
    public Expense runNow(@PathVariable Long id, Authentication authentication) {
        return recurringBillService.runNow(id, authentication.getName());
    }
}
