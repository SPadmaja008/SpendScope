package com.padmaja.expense_tracker.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.padmaja.expense_tracker.entity.AppUser;
import com.padmaja.expense_tracker.entity.Budget;
import com.padmaja.expense_tracker.entity.Expense;
import com.padmaja.expense_tracker.entity.Income;
import com.padmaja.expense_tracker.repo.BudgetRepo;
import com.padmaja.expense_tracker.repo.ExpenseRepo;
import com.padmaja.expense_tracker.repo.IncomeRepo;

@Service
public class DemoDataService {
    private final ExpenseRepo expenseRepo;
    private final IncomeRepo incomeRepo;
    private final BudgetRepo budgetRepo;

    public DemoDataService(ExpenseRepo expenseRepo, IncomeRepo incomeRepo, BudgetRepo budgetRepo) {
        this.expenseRepo = expenseRepo;
        this.incomeRepo = incomeRepo;
        this.budgetRepo = budgetRepo;
    }

    @Transactional
    public int seedForUser(AppUser user) {
        if (expenseRepo.existsByUser_Id(user.getId())) return 0;

        YearMonth current = YearMonth.now();
        String[] names = {"Groceries", "Electricity bill", "Bus pass", "Lunch", "Pharmacy",
                "Internet bill", "Household items", "Coffee", "Fuel", "Dinner", "Mobile recharge", "Books"};
        String[] categories = {"Food", "Bills", "Transport", "Food", "Health", "Bills",
                "Shopping", "Food", "Transport", "Food", "Bills", "Shopping"};
        String[] modes = {"UPI", "BANK", "CASH", "UPI", "CASH", "BANK",
                "UPI", "CASH", "BANK", "UPI", "UPI", "BANK"};
        String[] amounts = {"1850.00", "1200.00", "950.00", "420.00", "560.00", "799.00",
                "1450.00", "180.00", "2100.00", "680.00", "399.00", "890.00"};

        for (int i = 0; i < names.length; i++) {
            YearMonth month = current.minusMonths(i % 3);
            int day = Math.min(2 + (i * 2), month.lengthOfMonth());
            if (month.equals(current)) day = Math.min(day, LocalDate.now().getDayOfMonth());
            Expense expense = new Expense();
            expense.setName(names[i]);
            expense.setAmount(new BigDecimal(amounts[i]));
            expense.setCategory(categories[i]);
            expense.setExpenseDate(month.atDay(Math.max(1, day)));
            expense.setPaymentMode(modes[i]);
            expense.setNote("Sample transaction");
            expense.setUser(user);
            expenseRepo.save(expense);
        }

        for (int i = 0; i < 3; i++) {
            Income income = new Income();
            income.setSource(i == 0 ? "Monthly salary" : "Freelance work");
            income.setAmount(new BigDecimal(i == 0 ? "42000.00" : "3500.00"));
            income.setDescription("Sample income");
            income.setIncomeDate(current.minusMonths(i).atDay(5));
            income.setPaymentMode("BANK");
            income.setUser(user);
            incomeRepo.save(income);
        }

        for (int i = 0; i < 3; i++) {
            YearMonth month = current.minusMonths(i);
            for (String category : List.of("Food", "Bills", "Transport")) {
                Budget budget = new Budget();
                budget.setCategory(category);
                budget.setAmount(new BigDecimal(
                        category.equals("Food") ? "4000.00"
                                : category.equals("Bills") ? "3000.00" : "2500.00"));
                budget.setMonthStart(month.atDay(1));
                budget.setUser(user);
                budgetRepo.save(budget);
            }
        }
        return names.length;
    }
}
