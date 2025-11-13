package com.smartexpense.service;

import com.smartexpense.dto.DashboardResponse;
import com.smartexpense.model.User;
import com.smartexpense.repository.AlertRepository;
import com.smartexpense.repository.ExpenseRepository;
import com.smartexpense.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DashboardService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ExpenseRepository expenseRepository;
    
    @Autowired
    private AlertRepository alertRepository;
    
    /**
     * Get dashboard data for user
     */
    public DashboardResponse getDashboardData(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        DashboardResponse response = new DashboardResponse();
        
        // Total income
        response.setTotalIncome(user.getMonthlyIncome() != null ? user.getMonthlyIncome() : 0.0);
        
        // Total expenses
        Double totalExpenses = expenseRepository.getTotalExpensesByUserId(user.getId());
        response.setTotalExpenses(totalExpenses != null ? totalExpenses : 0.0);
        
        // Remaining balance
        response.setRemainingBalance(response.getTotalIncome() - response.getTotalExpenses());
        
        // Monthly trends
        List<Object[]> trendsData = expenseRepository.getMonthlyExpenseTrends(user.getId());
        List<DashboardResponse.MonthlyTrend> trends = new ArrayList<>();
        for (Object[] row : trendsData) {
            String month = String.format("%d-%02d", row[0], row[1]);
            Double amount = ((Number) row[2]).doubleValue();
            trends.add(new DashboardResponse.MonthlyTrend(month, amount));
        }
        response.setMonthlyTrends(trends);
        
        // Category expenses
        List<Object[]> categoryData = expenseRepository.getExpensesByCategoryForUser(user.getId());
        List<DashboardResponse.CategoryExpense> categoryExpenses = new ArrayList<>();
        for (Object[] row : categoryData) {
            String category = (String) row[0];
            Double amount = ((Number) row[1]).doubleValue();
            Double percentage = (amount / response.getTotalExpenses()) * 100;
            categoryExpenses.add(new DashboardResponse.CategoryExpense(category, amount, percentage));
        }
        response.setCategoryExpenses(categoryExpenses);
        
        // Unread alerts count
        Long unreadCount = alertRepository.countUnreadAlertsByUserId(user.getId());
        response.setUnreadAlertsCount(unreadCount);
        
        return response;
    }
}
