package com.padmaja.expense_tracker.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.padmaja.expense_tracker.entity.AppUser;
import com.padmaja.expense_tracker.entity.Income;
import com.padmaja.expense_tracker.repo.AppUserRepo;
import com.padmaja.expense_tracker.repo.IncomeRepo;

@Service
public class IncomeService {
    private final IncomeRepo incomeRepo;
    private final AppUserRepo appUserRepo;

    public IncomeService(IncomeRepo incomeRepo, AppUserRepo appUserRepo) {
        this.incomeRepo = incomeRepo;
        this.appUserRepo = appUserRepo;
    }

    public Income addIncome(Income income, String email) {
        AppUser user = findUser(email);
        if (income.getSource() == null || income.getSource().isBlank()
                || income.getAmount() == null || income.getAmount().signum() <= 0
                || income.getIncomeDate() == null) {
            throw new IllegalArgumentException("Source, positive amount, and date are required.");
        }
        income.setId(null);
        income.setUser(user);
        income.setSource(income.getSource().trim());
        income.setPaymentMode(normalizeWallet(income.getPaymentMode()));
        return incomeRepo.save(income);
    }

    public List<Income> getAllIncomes(String email) {
        return incomeRepo.findAllByUser_IdOrderByIncomeDateDesc(findUser(email).getId());
    }

    public Income updateIncome(Integer id, Income changes, String email) {
        Income existing = findOwnedIncome(id, findUser(email).getId());
        validate(changes);
        existing.setSource(changes.getSource().trim());
        existing.setAmount(changes.getAmount());
        existing.setIncomeDate(changes.getIncomeDate());
        existing.setPaymentMode(normalizeWallet(changes.getPaymentMode()));
        existing.setDescription(changes.getDescription());
        return incomeRepo.save(existing);
    }

    public void deleteIncome(Integer id, String email) {
        incomeRepo.delete(findOwnedIncome(id, findUser(email).getId()));
    }

    private Income findOwnedIncome(Integer id, Long userId) {
        return incomeRepo.findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Income entry was not found."));
    }

    private void validate(Income income) {
        if (income == null || income.getSource() == null || income.getSource().isBlank()
                || income.getAmount() == null || income.getAmount().signum() <= 0
                || income.getIncomeDate() == null) {
            throw new IllegalArgumentException("Source, positive amount, and date are required.");
        }
    }
    private String normalizeWallet(String wallet) {
        String value = wallet == null || wallet.isBlank() ? "Bank" : wallet.trim();
        if (!List.of("Bank", "Cash", "UPI").stream().anyMatch(value::equalsIgnoreCase)) {
            throw new IllegalArgumentException("Payment mode must be Bank, Cash, or UPI.");
        }
        return value.toUpperCase(Locale.ROOT);
    }

    private AppUser findUser(String email) {
        return appUserRepo.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalStateException("Signed-in account was not found."));
    }
}

