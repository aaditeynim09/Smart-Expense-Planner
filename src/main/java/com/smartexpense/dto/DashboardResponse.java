package com.smartexpense.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    
    private Double totalIncome;
    private Double totalExpenses;
    private Double remainingBalance;
    private List<MonthlyTrend> monthlyTrends;
    private List<CategoryExpense> categoryExpenses;
    private Long unreadAlertsCount;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyTrend {
        private String month;
        private Double amount;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryExpense {
        private String category;
        private Double amount;
        private Double percentage;
    }
}
