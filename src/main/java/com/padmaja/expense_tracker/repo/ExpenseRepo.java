package com.padmaja.expense_tracker.repo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.padmaja.expense_tracker.entity.Expense;

public interface ExpenseRepo extends JpaRepository<Expense, Integer> {
    List<Expense> findAllByUser_Id(Long userId);
    boolean existsByUser_Id(Long userId);
    Optional<Expense> findByIdAndUser_Id(Integer expenseId, Long userId);

    @Query("""
        select e from Expense e
        where e.user.id = :userId
          and (:startDate is null or e.expenseDate >= :startDate)
          and (:endDate is null or e.expenseDate < :endDate)
          and (:category is null or lower(e.category) = lower(:category))
          and (:paymentMode is null or lower(e.paymentMode) = lower(:paymentMode))
          and (:keyword is null
               or lower(e.name) like lower(concat('%', :keyword, '%'))
               or lower(coalesce(e.note, '')) like lower(concat('%', :keyword, '%')))
        order by e.expenseDate desc, e.id desc
        """)
    List<Expense> searchForUser(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("category") String category,
            @Param("paymentMode") String paymentMode,
            @Param("keyword") String keyword);

    @Query("""
        select coalesce(sum(e.amount), 0)
        from Expense e
        where e.user.id = :userId
          and e.expenseDate >= :startDate
          and e.expenseDate < :endDate
        """)
    BigDecimal sumForPeriod(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("""
        select coalesce(sum(e.amount), 0)
        from Expense e
        where e.user.id = :userId
          and e.category = :category
          and e.expenseDate >= :startDate
          and e.expenseDate < :endDate
        """)
    BigDecimal sumForCategoryAndPeriod(
            @Param("userId") Long userId,
            @Param("category") String category,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("""
        select e.category as category, sum(e.amount) as amount
        from Expense e
        where e.user.id = :userId
          and e.expenseDate >= :startDate
          and e.expenseDate < :endDate
        group by e.category
        order by sum(e.amount) desc
        """)
    List<CategorySpendView> totalsByCategory(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("""
        select coalesce(sum(e.amount), 0)
        from Expense e
        where e.user.id = :userId and e.paymentMode = :paymentMode
        """)
    BigDecimal totalByPaymentMode(
            @Param("userId") Long userId,
            @Param("paymentMode") String paymentMode);
}


