package com.padmaja.expense_tracker.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.padmaja.expense_tracker.entity.AppUser;
import com.padmaja.expense_tracker.repo.AppUserRepo;
import com.padmaja.expense_tracker.repo.ExpenseRepo;
import com.padmaja.expense_tracker.repo.IncomeRepo;
import com.padmaja.expense_tracker.repo.TransferRepo;

@Service
public class DashboardService {
    private static final List<String> WALLETS = List.of("BANK", "CASH", "UPI");

    private final AppUserRepo appUserRepo;
    private final ExpenseRepo expenseRepo;
    private final IncomeRepo incomeRepo;
    private final TransferRepo transferRepo;
    private final BudgetService budgetService;

    public DashboardService(
            AppUserRepo appUserRepo,
            ExpenseRepo expenseRepo,
            IncomeRepo incomeRepo,
            TransferRepo transferRepo,
            BudgetService budgetService) {
        this.appUserRepo = appUserRepo;
        this.expenseRepo = expenseRepo;
        this.incomeRepo = incomeRepo;
        this.transferRepo = transferRepo;
        this.budgetService = budgetService;
    }

    public DashboardSummary getSummary(String email, YearMonth requestedMonth) {
        AppUser user = appUserRepo.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalStateException("Signed-in account was not found."));
        YearMonth month = requestedMonth == null ? YearMonth.now() : requestedMonth;
        LocalDate start = month.atDay(1);
        LocalDate end = month.plusMonths(1).atDay(1);

        BigDecimal expenses = expenseRepo.sumForPeriod(user.getId(), start, end);
        BigDecimal income = incomeRepo.sumForPeriod(user.getId(), start, end);

        List<CategoryAmount> categoryAmounts = expenseRepo
                .totalsByCategory(user.getId(), start, end)
                .stream()
                .map(row -> new CategoryAmount(row.getCategory(), row.getAmount()))
                .toList();

        Map<String, BigDecimal> walletBalances = new LinkedHashMap<>();
        for (String wallet : WALLETS) {
            BigDecimal balance = incomeRepo.totalByPaymentMode(user.getId(), wallet)
                    .add(transferRepo.totalIncoming(user.getId(), wallet))
                    .subtract(expenseRepo.totalByPaymentMode(user.getId(), wallet))
                    .subtract(transferRepo.totalOutgoing(user.getId(), wallet));
            walletBalances.put(wallet, balance);
        }

        return new DashboardSummary(
                month.toString(), expenses, income, income.subtract(expenses),
                categoryAmounts, walletBalances,
                budgetService.getStatuses(email, month));
    }

    public record CategoryAmount(String category, BigDecimal amount) {
    }

    public record DashboardSummary(
            String month,
            BigDecimal totalExpenses,
            BigDecimal totalIncome,
            BigDecimal net,
            List<CategoryAmount> expensesByCategory,
            Map<String, BigDecimal> walletBalances,
            List<BudgetService.BudgetStatus> budgets) {
    }
}
