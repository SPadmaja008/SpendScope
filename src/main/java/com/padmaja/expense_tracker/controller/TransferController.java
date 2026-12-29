package com.padmaja.expense_tracker.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.padmaja.expense_tracker.entity.Transfer;
import com.padmaja.expense_tracker.service.TransferService;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {
    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<Transfer> create(
            @RequestBody Transfer transfer,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transferService.create(transfer, authentication.getName()));
    }

    @GetMapping
    public List<Transfer> list(Authentication authentication) {
        return transferService.list(authentication.getName());
    }
}
