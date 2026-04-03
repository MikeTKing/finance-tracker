package com.financetracker.dto.response;

import com.financetracker.entity.Category;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data @Builder
public class BudgetStatusResponse {
    private Long budgetId;
    private Category category;
    private BigDecimal monthlyLimit;
    private BigDecimal amountSpent;
    private BigDecimal remaining;
    private boolean overBudget;
    private double percentageUsed;
}
