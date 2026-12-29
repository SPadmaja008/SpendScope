package com.padmaja.expense_tracker.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.padmaja.expense_tracker.service.DemoDataService;
import com.padmaja.expense_tracker.service.UserAccountService;

@RestController
@RequestMapping("/api/demo")
public class DemoDataController {
    private final DemoDataService demoDataService;
    private final UserAccountService userAccountService;

    public DemoDataController(DemoDataService demoDataService, UserAccountService userAccountService) {
        this.demoDataService = demoDataService;
        this.userAccountService = userAccountService;
    }

    @PostMapping("/load")
    public DemoResult load(Authentication authentication) {
        int count = demoDataService.seedForUser(
                userAccountService.findByEmail(authentication.getName()));
        return new DemoResult(count);
    }

    public record DemoResult(int importedExpenses) {
    }
}
