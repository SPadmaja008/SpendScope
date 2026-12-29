package com.padmaja.expense_tracker.repo;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.padmaja.expense_tracker.entity.Budget;

public interface BudgetRepo extends JpaRepository<Budget, Integer> {
    List<Budget> findAllByUser_IdAndMonthStart(Long userId, LocalDate monthStart);

    Optional<Budget> findByUser_IdAndCategoryIgnoreCaseAndMonthStart(
            Long userId, String category, LocalDate monthStart);

    Optional<Budget> findByIdAndUser_Id(Integer id, Long userId);
}
