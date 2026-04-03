package com.financetracker.dto.response;

import com.financetracker.entity.Category;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data @Builder
public class BudgetResponse {
    private Long id;
    private Category category;
    private BigDecimal monthlyLimit;
    private int month;
    private int year;
}
