package com.financetracker.dto.request;

import com.financetracker.entity.Category;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class BudgetRequest {

    @NotNull(message = "Category is required")
    private Category category;

    @NotNull(message = "Monthly limit is required")
    @DecimalMin(value = "0.01", message = "Monthly limit must be greater than 0")
    private BigDecimal monthlyLimit;

    @NotNull(message = "Month is required")
    @Min(value = 1) @Max(value = 12)
    private Integer month;

    @NotNull(message = "Year is required")
    @Min(value = 2000)
    private Integer year;
}
