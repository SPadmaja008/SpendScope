package com.padmaja.expense_tracker.repo;

import java.math.BigDecimal;

public interface CategorySpendView {
    String getCategory();
    BigDecimal getAmount();
}
