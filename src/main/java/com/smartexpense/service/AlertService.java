package com.smartexpense.service;

import com.smartexpense.model.Alert;
import com.smartexpense.model.Budget;
import com.smartexpense.model.Expense;
import com.smartexpense.model.User;
import com.smartexpense.repository.AlertRepository;
import com.smartexpense.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AlertService {
    
    @Autowired
    private AlertRepository alertRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private EmailService emailService;
    
    /**
     * Create anomaly alert
     */
    @Transactional
    public Alert createAnomalyAlert(User user, Expense expense, String reason) {
        Alert alert = new Alert();
        alert.setUser(user);
        alert.setAlertType("ANOMALY_DETECTED");
        alert.setTitle("Unusual Transaction Detected");
        alert.setMessage(String.format("An unusual transaction of ₹%.2f was detected for '%s'. Reason: %s", 
                expense.getAmount(), expense.getTitle(), reason));
        alert.setSeverity("MEDIUM");
        alert.setRelatedExpense(expense);
        
        alert = alertRepository.save(alert);
        
        // Send email notification
        emailService.sendAlertEmail(user.getEmail(), alert.getTitle(), alert.getMessage());
        
        return alert;
    }
    
    /**
     * Create budget alert
     */
    @Transactional
    public Alert createBudgetAlert(Budget budget) {
        Alert alert = new Alert();
        alert.setUser(budget.getUser());
        alert.setRelatedBudget(budget);
        
        double percentageUsed = budget.getPercentageUsed();
        
        if (percentageUsed >= 100) {
            alert.setAlertType("BUDGET_EXCEEDED");
            alert.setTitle("Budget Exceeded");
            alert.setMessage(String.format("Your budget for %s in %s has been exceeded! Spent: ₹%.2f / ₹%.2f", 
                    budget.getCategory().getName(), budget.getBudgetMonth(), 
                    budget.getActualSpent(), budget.getBudgetLimit()));
            alert.setSeverity("HIGH");
        } else {
            alert.setAlertType("BUDGET_WARNING");
            alert.setTitle("Budget Warning");
            alert.setMessage(String.format("You've used %.1f%% of your %s budget for %s. Spent: ₹%.2f / ₹%.2f", 
                    percentageUsed, budget.getCategory().getName(), budget.getBudgetMonth(),
                    budget.getActualSpent(), budget.getBudgetLimit()));
            alert.setSeverity("MEDIUM");
        }
        
        alert = alertRepository.save(alert);
        
        // Send email notification
        emailService.sendAlertEmail(budget.getUser().getEmail(), alert.getTitle(), alert.getMessage());
        
        return alert;
    }
    
    /**
     * Get all alerts for a user
     */
    public List<Alert> getUserAlerts(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return alertRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }
    
    /**
     * Get unread alerts
     */
    public List<Alert> getUnreadAlerts(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return alertRepository.findByUserIdAndIsReadOrderByCreatedAtDesc(user.getId(), false);
    }
    
    /**
     * Mark alert as read
     */
    @Transactional
    public Alert markAsRead(String userEmail, Long alertId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found"));
        
        if (!alert.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access");
        }
        
        alert.setIsRead(true);
        alert.setReadAt(LocalDateTime.now());
        
        return alertRepository.save(alert);
    }
    
    /**
     * Mark all alerts as read
     */
    @Transactional
    public void markAllAsRead(String userEmail) {
        List<Alert> unreadAlerts = getUnreadAlerts(userEmail);
        
        for (Alert alert : unreadAlerts) {
            alert.setIsRead(true);
            alert.setReadAt(LocalDateTime.now());
            alertRepository.save(alert);
        }
    }
    
    /**
     * Delete an alert
     */
    @Transactional
    public void deleteAlert(String userEmail, Long alertId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found"));
        
        if (!alert.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access");
        }
        
        alertRepository.delete(alert);
    }
    
    /**
     * Get unread alert count
     */
    public Long getUnreadCount(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return alertRepository.countUnreadAlertsByUserId(user.getId());
    }
}
