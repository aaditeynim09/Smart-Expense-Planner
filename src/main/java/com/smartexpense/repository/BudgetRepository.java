package com.smartexpense.repository;

import com.smartexpense.model.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {
    
    List<Budget> findByUserId(Long userId);
    
    List<Budget> findByUserIdAndBudgetMonth(Long userId, String budgetMonth);
    
    Optional<Budget> findByUserIdAndCategoryIdAndBudgetMonth(Long userId, Long categoryId, String budgetMonth);
    
    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND b.actualSpent >= (b.budgetLimit * b.alertThreshold / 100) AND b.isAlertSent = false")
    List<Budget> findBudgetsExceedingThreshold(@Param("userId") Long userId);
    
    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND b.actualSpent > b.budgetLimit")
    List<Budget> findExceededBudgets(@Param("userId") Long userId);
}
