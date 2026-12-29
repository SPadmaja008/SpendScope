package com.padmaja.expense_tracker.service;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.padmaja.expense_tracker.entity.AppUser;
import com.padmaja.expense_tracker.repo.AppUserRepo;

@Service
public class UserAccountService {
    private final AppUserRepo appUserRepo;
    private final PasswordEncoder passwordEncoder;
    private final DemoDataService demoDataService;

    public UserAccountService(
            AppUserRepo appUserRepo,
            PasswordEncoder passwordEncoder,
            DemoDataService demoDataService) {
        this.appUserRepo = appUserRepo;
        this.passwordEncoder = passwordEncoder;
        this.demoDataService = demoDataService;
    }

    @Transactional
    public AppUser register(String displayName, String email, String rawPassword) {
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("Display name is required.");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }
        if (rawPassword == null || rawPassword.length() < 12) {
            throw new IllegalArgumentException("Password must be at least 12 characters.");
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (appUserRepo.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        AppUser user = new AppUser(
                displayName.trim(),
                normalizedEmail,
                passwordEncoder.encode(rawPassword));
        AppUser savedUser = appUserRepo.save(user);
        demoDataService.seedForUser(savedUser);
        return savedUser;
    }

    public AppUser findByEmail(String email) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        return appUserRepo.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new IllegalStateException("Signed-in account was not found."));
    }
}
