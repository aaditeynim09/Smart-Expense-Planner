package com.smartexpense.service;

import com.smartexpense.dto.BudgetRequest;
import com.smartexpense.model.Budget;
import com.smartexpense.model.Category;
import com.smartexpense.model.Expense;
import com.smartexpense.model.User;
import com.smartexpense.repository.BudgetRepository;
import com.smartexpense.repository.CategoryRepository;
import com.smartexpense.repository.ExpenseRepository;
import com.smartexpense.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class BudgetService {
    
    @Autowired
    private BudgetRepository budgetRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private ExpenseRepository expenseRepository;
    
    @Autowired
    private AlertService alertService;
    
    /**
     * Create a new budget
     */
    @Transactional
    public Budget createBudget(String userEmail, BudgetRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        
        // Check if budget already exists for this category and month
        Optional<Budget> existing = budgetRepository.findByUserIdAndCategoryIdAndBudgetMonth(
                user.getId(), category.getId(), request.getBudgetMonth());
        
        if (existing.isPresent()) {
            throw new RuntimeException("Budget already exists for this category and month");
        }
        
        Budget budget = new Budget();
        budget.setUser(user);
        budget.setCategory(category);
        budget.setBudgetLimit(request.getBudgetLimit());
        budget.setBudgetMonth(request.getBudgetMonth());
        budget.setAlertThreshold(request.getAlertThreshold());
        
        // Calculate actual spent for this month
        Double actualSpent = calculateActualSpent(user.getId(), category.getId(), request.getBudgetMonth());
        budget.setActualSpent(actualSpent);
        
        budget = budgetRepository.save(budget);
        
        // Check if alert should be sent
        checkBudgetThreshold(budget);
        
        return budget;
    }
    
    /**
     * Update a budget
     */
    @Transactional
    public Budget updateBudget(String userEmail, Long budgetId, BudgetRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new RuntimeException("Budget not found"));
        
        if (!budget.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access");
        }
        
        budget.setBudgetLimit(request.getBudgetLimit());
        budget.setAlertThreshold(request.getAlertThreshold());
        budget.setIsAlertSent(false); // Reset alert flag
        
        budget = budgetRepository.save(budget);
        
        // Check if alert should be sent
        checkBudgetThreshold(budget);
        
        return budget;
    }
    
    /**
     * Delete a budget
     */
    @Transactional
    public void deleteBudget(String userEmail, Long budgetId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new RuntimeException("Budget not found"));
        
        if (!budget.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access");
        }
        
        budgetRepository.delete(budget);
    }
    
    /**
     * Get all budgets for a user
     */
    public List<Budget> getUserBudgets(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return budgetRepository.findByUserId(user.getId());
    }
    
    /**
     * Get budgets for a specific month
     */
    public List<Budget> getBudgetsByMonth(String userEmail, String budgetMonth) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return budgetRepository.findByUserIdAndBudgetMonth(user.getId(), budgetMonth);
    }
    
    /**
     * Update budget spending when expense is added
     */
    @Transactional
    public void updateBudgetSpending(Long userId, Expense expense) {
        if (expense.getCategory() == null) {
            return;
        }
        
        String budgetMonth = YearMonth.from(expense.getExpenseDate()).toString();
        
        Optional<Budget> budgetOpt = budgetRepository.findByUserIdAndCategoryIdAndBudgetMonth(
                userId, expense.getCategory().getId(), budgetMonth);
        
        if (budgetOpt.isPresent()) {
            Budget budget = budgetOpt.get();
            budget.setActualSpent(budget.getActualSpent() + expense.getAmount());
            budgetRepository.save(budget);
            
            checkBudgetThreshold(budget);
        }
    }
    
    /**
     * Adjust budget when expense is updated
     */
    @Transactional
    public void adjustBudgetForExpenseUpdate(Long userId, Double oldAmount, Category oldCategory, Expense updatedExpense) {
        // Remove old amount from old category budget
        if (oldCategory != null) {
            String oldMonth = YearMonth.from(updatedExpense.getExpenseDate()).toString();
            Optional<Budget> oldBudgetOpt = budgetRepository.findByUserIdAndCategoryIdAndBudgetMonth(
                    userId, oldCategory.getId(), oldMonth);
            
            if (oldBudgetOpt.isPresent()) {
                Budget oldBudget = oldBudgetOpt.get();
                oldBudget.setActualSpent(Math.max(0, oldBudget.getActualSpent() - oldAmount));
                budgetRepository.save(oldBudget);
            }
        }
        
        // Add new amount to new category budget
        if (updatedExpense.getCategory() != null) {
            String newMonth = YearMonth.from(updatedExpense.getExpenseDate()).toString();
            Optional<Budget> newBudgetOpt = budgetRepository.findByUserIdAndCategoryIdAndBudgetMonth(
                    userId, updatedExpense.getCategory().getId(), newMonth);
            
            if (newBudgetOpt.isPresent()) {
                Budget newBudget = newBudgetOpt.get();
                newBudget.setActualSpent(newBudget.getActualSpent() + updatedExpense.getAmount());
                budgetRepository.save(newBudget);
                
                checkBudgetThreshold(newBudget);
            }
        }
    }
    
    /**
     * Adjust budget when expense is deleted
     */
    @Transactional
    public void adjustBudgetForExpenseDelete(Long userId, Expense expense) {
        if (expense.getCategory() == null) {
            return;
        }
        
        String budgetMonth = YearMonth.from(expense.getExpenseDate()).toString();
        
        Optional<Budget> budgetOpt = budgetRepository.findByUserIdAndCategoryIdAndBudgetMonth(
                userId, expense.getCategory().getId(), budgetMonth);
        
        if (budgetOpt.isPresent()) {
            Budget budget = budgetOpt.get();
            budget.setActualSpent(Math.max(0, budget.getActualSpent() - expense.getAmount()));
            budgetRepository.save(budget);
        }
    }
    
    /**
     * Calculate actual spent for a category in a month
     */
    private Double calculateActualSpent(Long userId, Long categoryId, String budgetMonth) {
        YearMonth ym = YearMonth.parse(budgetMonth);
        LocalDate startDate = ym.atDay(1);
        LocalDate endDate = ym.atEndOfMonth();
        
        List<Expense> expenses = expenseRepository.findByUserIdAndExpenseDateBetween(userId, startDate, endDate);
        
        return expenses.stream()
                .filter(e -> e.getCategory() != null && e.getCategory().getId().equals(categoryId))
                .mapToDouble(Expense::getAmount)
                .sum();
    }
    
    /**
     * Check if budget threshold is exceeded and send alert
     */
    private void checkBudgetThreshold(Budget budget) {
        double percentageUsed = budget.getPercentageUsed();
        
        if (percentageUsed >= budget.getAlertThreshold() && !budget.getIsAlertSent()) {
            alertService.createBudgetAlert(budget);
            budget.setIsAlertSent(true);
            budgetRepository.save(budget);
        }
    }
}
