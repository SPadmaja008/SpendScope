package com.padmaja.expense_tracker.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.padmaja.expense_tracker.entity.AppUser;
import com.padmaja.expense_tracker.entity.Expense;
import com.padmaja.expense_tracker.entity.RecurringBill;
import com.padmaja.expense_tracker.repo.AppUserRepo;
import com.padmaja.expense_tracker.repo.ExpenseRepo;
import com.padmaja.expense_tracker.repo.RecurringBillRepo;

@Service
public class RecurringBillService {
    private final RecurringBillRepo billRepo;
    private final ExpenseRepo expenseRepo;
    private final AppUserRepo appUserRepo;

    @Value("${app.scheduler.zone:Asia/Kolkata}")
    private String schedulerZone;

    public RecurringBillService(
            RecurringBillRepo billRepo, ExpenseRepo expenseRepo, AppUserRepo appUserRepo) {
        this.billRepo = billRepo;
        this.expenseRepo = expenseRepo;
        this.appUserRepo = appUserRepo;
    }

    public List<RecurringBill> list(String email) {
        return billRepo.findAllByUser_IdOrderByDayOfMonthAsc(findUser(email).getId());
    }

    public RecurringBill create(RecurringBill bill, String email) {
        AppUser user = findUser(email);
        validate(bill);
        bill.setId(null);
        bill.setUser(user);
        bill.setPaymentMode(normalizeWallet(bill.getPaymentMode()));
        bill.setActive(true);
        return billRepo.save(bill);
    }

    @Transactional
    public Expense runNow(Long id, String email) {
        AppUser user = findUser(email);
        RecurringBill bill = billRepo.findByIdAndUser_Id(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Recurring bill was not found."));
        YearMonth current = YearMonth.now(ZoneId.of(schedulerZone));
        if (current.atDay(1).equals(bill.getLastGeneratedMonth())) {
            throw new IllegalArgumentException("This recurring bill already ran this month.");
        }
        return generate(bill, LocalDate.now(ZoneId.of(schedulerZone)), current);
    }

    @Scheduled(cron = "0 5 0 * * *", zone = "${app.scheduler.zone:Asia/Kolkata}")
    @Transactional
    public void createDueBills() {
        LocalDate today = LocalDate.now(ZoneId.of(schedulerZone));
        YearMonth current = YearMonth.from(today);
        for (RecurringBill bill : billRepo.findAllByActiveTrue()) {
            if (bill.getDayOfMonth() <= today.getDayOfMonth()
                    && !current.atDay(1).equals(bill.getLastGeneratedMonth())) {
                generate(bill, today, current);
            }
        }
    }

    private Expense generate(RecurringBill bill, LocalDate date, YearMonth month) {
        Expense expense = new Expense();
        expense.setName(bill.getName());
        expense.setAmount(bill.getAmount());
        expense.setCategory(bill.getCategory());
        expense.setExpenseDate(date);
        expense.setNote(bill.getNote());
        expense.setPaymentMode(bill.getPaymentMode());
        expense.setUser(bill.getUser());
        expenseRepo.save(expense);
        bill.setLastGeneratedMonth(month.atDay(1));
        billRepo.save(bill);
        return expense;
    }

    private void validate(RecurringBill bill) {
        if (bill.getName() == null || bill.getName().isBlank()
                || bill.getCategory() == null || bill.getCategory().isBlank()) {
            throw new IllegalArgumentException("Name and category are required.");
        }
        if (bill.getAmount() == null || bill.getAmount().signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (bill.getDayOfMonth() == null || bill.getDayOfMonth() < 1 || bill.getDayOfMonth() > 28) {
            throw new IllegalArgumentException("Recurring day must be between 1 and 28.");
        }
    }

    private String normalizeWallet(String value) {
        String wallet = value == null ? "BANK" : value.trim().toUpperCase(Locale.ROOT);
        if (!List.of("BANK", "CASH", "UPI").contains(wallet)) {
            throw new IllegalArgumentException("Payment mode must be Bank, Cash, or UPI.");
        }
        return wallet;
    }

    private AppUser findUser(String email) {
        return appUserRepo.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalStateException("Signed-in account was not found."));
    }
}
