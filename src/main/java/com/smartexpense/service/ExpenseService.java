package com.smartexpense.service;

import com.smartexpense.dto.ExpenseRequest;
import com.smartexpense.ml.AnomalyDetectionService;
import com.smartexpense.ml.ExpenseCategorizationService;
import com.smartexpense.model.*;
import com.smartexpense.repository.CategoryRepository;
import com.smartexpense.repository.ExpenseRepository;
import com.smartexpense.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class ExpenseService {
    
    @Autowired
    private ExpenseRepository expenseRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private AnomalyDetectionService anomalyDetectionService;
    
    @Autowired
    private ExpenseCategorizationService categorizationService;
    
    @Autowired
    private AlertService alertService;
    
    @Autowired
    private BudgetService budgetService;
    
    /**
     * Create a new expense with ML-powered categorization and anomaly detection
     */
    @Transactional
    public Expense createExpense(String userEmail, ExpenseRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Expense expense = new Expense();
        expense.setUser(user);
        expense.setTitle(request.getTitle());
        expense.setAmount(request.getAmount());
        expense.setDescription(request.getDescription());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setMerchantName(request.getMerchantName());
        expense.setPaymentMethod(request.getPaymentMethod());
        expense.setIsRecurring(request.getIsRecurring());
        
        // Auto-categorization using ML
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            expense.setCategory(category);
            expense.setIsCategoryVerified(true);
        } else {
            // Use ML to predict category
            List<Category> availableCategories = categoryRepository.findAll();
            ExpenseCategorizationService.CategorizationResult result = 
                    categorizationService.predictCategory(user.getId(), expense, availableCategories);
            
            if (result.getConfidence() > 0.5) {
                Category predictedCategory = categoryRepository.findByName(result.getCategory())
                        .orElse(null);
                expense.setCategory(predictedCategory);
                expense.setPredictedCategory(result.getCategory());
                expense.setCategoryConfidence(result.getConfidence());
                expense.setIsCategoryVerified(false);
            }
        }
        
        // Save expense first
        expense = expenseRepository.save(expense);
        
        // Anomaly detection using ML
        List<Expense> historicalExpenses = expenseRepository.findByUserId(user.getId());
        AnomalyDetectionService.AnomalyResult anomalyResult = 
                anomalyDetectionService.detectAnomaly(user.getId(), expense, historicalExpenses);
        
        expense.setIsAnomaly(anomalyResult.isAnomaly());
        expense.setAnomalyScore(anomalyResult.getScore());
        expense.setAnomalyReason(anomalyResult.getReason());
        
        // Create alert if anomaly detected
        if (anomalyResult.isAnomaly()) {
            alertService.createAnomalyAlert(user, expense, anomalyResult.getReason());
        }
        
        // Update budget tracking
        if (expense.getCategory() != null) {
            budgetService.updateBudgetSpending(user.getId(), expense);
        }
        
        // Retrain models periodically
        if (historicalExpenses.size() % 10 == 0) {
            retrainModels(user.getId());
        }
        
        return expenseRepository.save(expense);
    }
    
    /**
     * Update an existing expense
     */
    @Transactional
    public Expense updateExpense(String userEmail, Long expenseId, ExpenseRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        
        // Verify ownership
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access");
        }
        
        // Store old amount for budget adjustment
        Double oldAmount = expense.getAmount();
        Category oldCategory = expense.getCategory();
        
        // Update fields
        expense.setTitle(request.getTitle());
        expense.setAmount(request.getAmount());
        expense.setDescription(request.getDescription());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setMerchantName(request.getMerchantName());
        expense.setPaymentMethod(request.getPaymentMethod());
        expense.setIsRecurring(request.getIsRecurring());
        
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            expense.setCategory(category);
            expense.setIsCategoryVerified(true);
        }
        
        // Update budget tracking
        budgetService.adjustBudgetForExpenseUpdate(user.getId(), oldAmount, oldCategory, expense);
        
        return expenseRepository.save(expense);
    }
    
    /**
     * Delete an expense
     */
    @Transactional
    public void deleteExpense(String userEmail, Long expenseId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        
        // Verify ownership
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access");
        }
        
        // Update budget tracking
        budgetService.adjustBudgetForExpenseDelete(user.getId(), expense);
        
        expenseRepository.delete(expense);
    }
    
    /**
     * Get all expenses for a user
     */
    public List<Expense> getUserExpenses(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return expenseRepository.findByUserIdOrderByExpenseDateDesc(user.getId());
    }
    
    /**
     * Get expenses by date range
     */
    public List<Expense> getExpensesByDateRange(String userEmail, LocalDate startDate, LocalDate endDate) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return expenseRepository.findByUserIdAndExpenseDateBetween(user.getId(), startDate, endDate);
    }
    
    /**
     * Get expenses by category
     */
    public List<Expense> getExpensesByCategory(String userEmail, Long categoryId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return expenseRepository.findByUserIdAndCategoryId(user.getId(), categoryId);
    }
    
    /**
     * Verify/correct expense category (feedback for ML)
     */
    @Transactional
    public Expense verifyCategoryCorrection(String userEmail, Long expenseId, Long categoryId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access");
        }
        
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        
        // Update category
        expense.setCategory(category);
        expense.setIsCategoryVerified(true);
        
        // Provide feedback to ML model
        categorizationService.addFeedback(user.getId(), expense, category.getName());
        
        return expenseRepository.save(expense);
    }
    
    /**
     * Retrain ML models for a user
     */
    @Transactional
    public void retrainModels(Long userId) {
        List<Expense> allExpenses = expenseRepository.findByUserId(userId);
        
        // Retrain anomaly detection
        if (allExpenses.size() >= 10) {
            anomalyDetectionService.trainModel(userId, allExpenses);
        }
        
        // Retrain categorization with verified expenses
        List<Expense> verifiedExpenses = allExpenses.stream()
                .filter(e -> e.getIsCategoryVerified() != null && e.getIsCategoryVerified())
                .toList();
        
        if (verifiedExpenses.size() >= 5) {
            categorizationService.trainModel(userId, verifiedExpenses);
        }
    }
    
    /**
     * Get total expenses for user
     */
    public Double getTotalExpenses(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Double total = expenseRepository.getTotalExpensesByUserId(user.getId());
        return total != null ? total : 0.0;
    }
    
    /**
     * Get expenses by month
     */
    public List<Expense> getExpensesByMonth(String userEmail, int year, int month) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return expenseRepository.findByUserIdAndYearMonth(user.getId(), year, month);
    }
}
