package com.smartexpense.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class BudgetRequest {
    
    @NotNull(message = "Category ID is required")
    private Long categoryId;
    
    @NotNull(message = "Budget limit is required")
    @Positive(message = "Budget limit must be positive")
    private Double budgetLimit;
    
    @NotNull(message = "Budget month is required")
    private String budgetMonth; // Format: YYYY-MM
    
    private Double alertThreshold = 80.0;
}
