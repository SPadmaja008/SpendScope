package com.padmaja.expense_tracker.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.padmaja.expense_tracker.entity.Investment;
import com.padmaja.expense_tracker.service.InvestmentService;


@RestController
@RequestMapping("/api/investments")


public class InvestmentController {
    @Autowired 
    private InvestmentService investmentService;
    @PostMapping("/add")
     public ResponseEntity<Investment> addInvestment(@RequestBody Investment investment)
    {
        return ResponseEntity.ok(investmentService.addInvestment(investment));
    }
    @GetMapping("/all")
    public ResponseEntity<List<Investment>> getAllInvestments()
    {
        return ResponseEntity.ok(investmentService.getAllInvestments());
    }
}
