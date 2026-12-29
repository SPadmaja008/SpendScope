package com.padmaja.expense_tracker.controller;

import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.padmaja.expense_tracker.entity.AppUser;
import com.padmaja.expense_tracker.service.UserAccountService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserAccountService userAccountService;

    public AuthController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @RequestBody RegisterRequest request) {

        AppUser appUser = userAccountService.register(
                request.displayName(),
                request.email(),
                request.password()
        );

        AuthResponse response = new AuthResponse(
                appUser.getId(),
                appUser.getDisplayName(),
                appUser.getEmail()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/csrf")
    public CsrfToken getCsrfToken(CsrfToken csrfToken) {
        return csrfToken;
    }

    public record RegisterRequest(
            String displayName,
            String email,
            String password) {
    }

    public record AuthResponse(
            Long id,
            String displayName,
            String email) {
    }
    @GetMapping("/me")
public AuthResponse currentUser(Authentication authentication) {
    AppUser appUser = userAccountService.findByEmail(authentication.getName());

    return new AuthResponse(
            appUser.getId(),
            appUser.getDisplayName(),
            appUser.getEmail()
    );
}
}