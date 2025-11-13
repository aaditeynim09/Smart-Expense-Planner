package com.smartexpense.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.time.YearMonth;

@Entity
@Table(name = "budgets", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "category_id", "budget_month"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Budget {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
    
    @NotNull(message = "Budget limit is required")
    @Positive(message = "Budget limit must be positive")
    @Column(name = "budget_limit", nullable = false)
    private Double budgetLimit;
    
    @Column(name = "actual_spent")
    private Double actualSpent = 0.0;
    
    @NotNull(message = "Budget month is required")
    @Column(name = "budget_month", nullable = false)
    private String budgetMonth; // Format: YYYY-MM
    
    @Column(name = "alert_threshold")
    private Double alertThreshold = 80.0; // Alert when 80% of budget is reached
    
    @Column(name = "is_alert_sent")
    private Boolean isAlertSent = false;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Transient
    public Double getRemainingBudget() {
        return budgetLimit - actualSpent;
    }
    
    @Transient
    public Double getPercentageUsed() {
        return (actualSpent / budgetLimit) * 100;
    }
}
