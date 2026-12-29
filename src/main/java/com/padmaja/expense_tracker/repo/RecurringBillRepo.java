package com.padmaja.expense_tracker.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.padmaja.expense_tracker.entity.RecurringBill;

public interface RecurringBillRepo extends JpaRepository<RecurringBill, Long> {
    List<RecurringBill> findAllByUser_IdOrderByDayOfMonthAsc(Long userId);
    List<RecurringBill> findAllByActiveTrue();
    Optional<RecurringBill> findByIdAndUser_Id(Long id, Long userId);
}
