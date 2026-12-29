package com.padmaja.expense_tracker.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.padmaja.expense_tracker.entity.AppUser;
import com.padmaja.expense_tracker.entity.Expense;
import com.padmaja.expense_tracker.repo.AppUserRepo;
import com.padmaja.expense_tracker.repo.ExpenseRepo;

@Service
public class ExpenseService {
    private static final List<String> PAYMENT_MODES = List.of("BANK", "CASH", "UPI");

    private final ExpenseRepo expenseRepo;
    private final AppUserRepo appUserRepo;

    public ExpenseService(ExpenseRepo expenseRepo, AppUserRepo appUserRepo) {
        this.expenseRepo = expenseRepo;
        this.appUserRepo = appUserRepo;
    }

    public Expense addExpense(Expense expense, String email) {
        AppUser user = findUser(email);
        validateExpense(expense);
        expense.setId(null);
        expense.setUser(user);
        expense.setName(expense.getName().trim());
        expense.setCategory(expense.getCategory().trim());
        expense.setPaymentMode(normalizePaymentMode(expense.getPaymentMode()));
        return expenseRepo.save(expense);
    }

    public List<Expense> search(
            String email, YearMonth month, String category, String paymentMode, String keyword) {
        AppUser user = findUser(email);
        LocalDate start = month == null ? null : month.atDay(1);
        LocalDate end = month == null ? null : month.plusMonths(1).atDay(1);
        String normalizedCategory = blankToNull(category);
        String normalizedPaymentMode = blankToNull(paymentMode) == null
                ? null : normalizePaymentMode(paymentMode);
        String normalizedKeyword = blankToNull(keyword);

        return expenseRepo.searchForUser(
                user.getId(), start, end, normalizedCategory, normalizedPaymentMode, normalizedKeyword);
    }
    public Expense updateExpense(Integer id, Expense changes, String email) {
        AppUser user = findUser(email);
        Expense existing = findOwnedExpense(id, user.getId());
        validateExpense(changes);
        existing.setName(changes.getName().trim());
        existing.setAmount(changes.getAmount());
        existing.setCategory(changes.getCategory().trim());
        existing.setExpenseDate(changes.getExpenseDate());
        existing.setNote(changes.getNote());
        existing.setPaymentMode(normalizePaymentMode(changes.getPaymentMode()));
        return expenseRepo.save(existing);
    }

    public void deleteExpense(Integer id, String email) {
        AppUser user = findUser(email);
        expenseRepo.delete(findOwnedExpense(id, user.getId()));
    }

    @Transactional
    public int importCsv(String csv, String email) {
        AppUser user = findUser(email);
        if (csv == null || csv.isBlank()) {
            throw new IllegalArgumentException("CSV file is empty.");
        }

        List<Expense> imported = new ArrayList<>();
        String[] lines = csv.replace("\uFEFF", "").split("\\R");
        for (int lineNumber = 0; lineNumber < lines.length; lineNumber++) {
            String line = lines[lineNumber];
            if (line.isBlank()) continue;
            List<String> values = parseCsvLine(line);
            if (lineNumber == 0 && !values.isEmpty()
                    && values.get(0).trim().equalsIgnoreCase("name")) continue;
            if (values.size() < 5) {
                throw new IllegalArgumentException("CSV row " + (lineNumber + 1) + " needs at least 5 columns.");
            }

            try {
                Expense expense = new Expense();
                expense.setName(values.get(0).trim());
                expense.setAmount(new BigDecimal(values.get(1).trim()));
                expense.setCategory(values.get(2).trim());
                expense.setExpenseDate(LocalDate.parse(values.get(3).trim()));
                expense.setNote(values.get(4).trim());
                expense.setPaymentMode(values.size() > 5 ? normalizePaymentMode(values.get(5)) : "CASH");
                expense.setUser(user);
                validateExpense(expense);
                imported.add(expense);
            } catch (RuntimeException exception) {
                throw new IllegalArgumentException(
                        "CSV row " + (lineNumber + 1) + " has invalid data.");
            }
        }

        expenseRepo.saveAll(imported);
        return imported.size();
    }

    public String exportCsv(String email) {
        List<Expense> rows = search(email, null, null, null, null);
        StringBuilder csv = new StringBuilder("\uFEFFname,amount,category,expenseDate,note,paymentMode\r\n");
        for (Expense expense : rows) {
            csv.append(csvCell(expense.getName())).append(',')
                    .append(csvCell(expense.getAmount())).append(',')
                    .append(csvCell(expense.getCategory())).append(',')
                    .append(csvCell(expense.getExpenseDate())).append(',')
                    .append(csvCell(expense.getNote())).append(',')
                    .append(csvCell(expense.getPaymentMode())).append("\r\n");
        }
        return csv.toString();
    }

    private String csvCell(Object value) {
        String text = value == null ? "" : value.toString();
        if (text.matches("^[\\t\\r ]*[=+@-].*")) text = "'" + text;
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    private List<String> parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);
            if (current == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    cell.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (current == ',' && !quoted) {
                values.add(cell.toString());
                cell.setLength(0);
            } else {
                cell.append(current);
            }
        }
        values.add(cell.toString());
        return values;
    }

    private String normalizePaymentMode(String value) {
        String normalized = value == null || value.isBlank()
                ? "CASH" : value.trim().toUpperCase(Locale.ROOT);
        if (!PAYMENT_MODES.contains(normalized)) {
            throw new IllegalArgumentException("Payment mode must be Bank, Cash, or UPI.");
        }
        return normalized;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private AppUser findUser(String email) {
        return appUserRepo.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalStateException("Signed-in account was not found."));
    }

    private Expense findOwnedExpense(Integer id, Long userId) {
        return expenseRepo.findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Expense was not found."));
    }

    private void validateExpense(Expense expense) {
        if (expense == null || expense.getName() == null || expense.getName().isBlank()) {
            throw new IllegalArgumentException("Expense name is required.");
        }
        if (expense.getAmount() == null || expense.getAmount().signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (expense.getCategory() == null || expense.getCategory().isBlank()) {
            throw new IllegalArgumentException("Category is required.");
        }
        if (expense.getExpenseDate() == null) {
            throw new IllegalArgumentException("Expense date is required.");
        }
    }
}

