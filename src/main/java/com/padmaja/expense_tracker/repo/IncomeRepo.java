package com.padmaja.expense_tracker.repo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.padmaja.expense_tracker.entity.Income;

public interface IncomeRepo extends JpaRepository<Income, Integer> {
    List<Income> findAllByUser_IdOrderByIncomeDateDesc(Long userId);

    Optional<Income> findByIdAndUser_Id(Integer id, Long userId);

    @Query("""
        select coalesce(sum(i.amount), 0)
        from Income i
        where i.user.id = :userId
          and i.incomeDate >= :startDate
          and i.incomeDate < :endDate
        """)
    BigDecimal sumForPeriod(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("""
        select coalesce(sum(i.amount), 0)
        from Income i
        where i.user.id = :userId and i.paymentMode = :paymentMode
        """)
    BigDecimal totalByPaymentMode(
            @Param("userId") Long userId,
            @Param("paymentMode") String paymentMode);
}
