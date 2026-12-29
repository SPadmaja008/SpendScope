package com.padmaja.expense_tracker.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.padmaja.expense_tracker.entity.AppUser;
import com.padmaja.expense_tracker.entity.Budget;
import com.padmaja.expense_tracker.repo.AppUserRepo;
import com.padmaja.expense_tracker.repo.BudgetRepo;
import com.padmaja.expense_tracker.repo.ExpenseRepo;

@Service
public class BudgetService {
    private final BudgetRepo budgetRepo;
    private final ExpenseRepo expenseRepo;
    private final AppUserRepo appUserRepo;

    public BudgetService(BudgetRepo budgetRepo, ExpenseRepo expenseRepo, AppUserRepo appUserRepo) {
        this.budgetRepo = budgetRepo;
        this.expenseRepo = expenseRepo;
        this.appUserRepo = appUserRepo;
    }

    @Transactional
    public Budget save(Budget request, String email) {
        AppUser user = findUser(email);
        if (request.getCategory() == null || request.getCategory().isBlank()) {
            throw new IllegalArgumentException("Category is required.");
        }
        if (request.getAmount() == null || request.getAmount().signum() <= 0) {
            throw new IllegalArgumentException("Budget must be greater than zero.");
        }
        LocalDate monthStart = request.getMonthStart() == null
                ? YearMonth.now().atDay(1)
                : YearMonth.from(request.getMonthStart()).atDay(1);

        Budget budget = budgetRepo.findByUser_IdAndCategoryIgnoreCaseAndMonthStart(
                user.getId(), request.getCategory().trim(), monthStart)
                .orElseGet(Budget::new);
        budget.setUser(user);
        budget.setCategory(request.getCategory().trim());
        budget.setAmount(request.getAmount());
        budget.setMonthStart(monthStart);
        return budgetRepo.save(budget);
    }

    @Transactional(readOnly = true)
    public List<BudgetStatus> getStatuses(String email, YearMonth month) {
        AppUser user = findUser(email);
        YearMonth target = month == null ? YearMonth.now() : month;
        LocalDate start = target.atDay(1);
        LocalDate end = target.plusMonths(1).atDay(1);

        return budgetRepo.findAllByUser_IdAndMonthStart(user.getId(), start)
                .stream()
                .map(budget -> {
                    BigDecimal spent = expenseRepo.sumForCategoryAndPeriod(
                            user.getId(), budget.getCategory(), start, end);
                    BigDecimal percent = spent.multiply(BigDecimal.valueOf(100))
                            .divide(budget.getAmount(), 2, RoundingMode.HALF_UP);
                    String status = percent.compareTo(BigDecimal.valueOf(100)) >= 0
                            ? "OVER"
                            : percent.compareTo(BigDecimal.valueOf(80)) >= 0
                                ? "WARNING"
                                : "OK";
                    return new BudgetStatus(
                            budget.getId(), budget.getCategory(), budget.getAmount(),
                            spent, percent, status, start.toString());
                })
                .toList();
    }

    @Transactional
    public void delete(Integer id, String email) {
        AppUser user = findUser(email);
        Budget budget = budgetRepo.findByIdAndUser_Id(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Budget was not found."));
        budgetRepo.delete(budget);
    }

    private AppUser findUser(String email) {
        return appUserRepo.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalStateException("Signed-in account was not found."));
    }

    public record BudgetStatus(
            Integer id,
            String category,
            BigDecimal limit,
            BigDecimal spent,
            BigDecimal percent,
            String status,
            String monthStart) {
    }
}
