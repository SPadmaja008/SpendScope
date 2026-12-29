package com.padmaja.expense_tracker.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.padmaja.expense_tracker.entity.AppUser;

public interface AppUserRepo extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmail(String email);

    boolean existsByEmail(String email);
}