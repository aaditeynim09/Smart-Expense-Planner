package com.smartexpense.controller;

import com.smartexpense.dto.ApiResponse;
import com.smartexpense.dto.BudgetRequest;
import com.smartexpense.model.Budget;
import com.smartexpense.service.BudgetService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@CrossOrigin(origins = "*")
public class BudgetController {
    
    @Autowired
    private BudgetService budgetService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<Budget>> createBudget(
            @Valid @RequestBody BudgetRequest request,
            Authentication authentication) {
        try {
            Budget budget = budgetService.createBudget(authentication.getName(), request);
            return ResponseEntity.ok(ApiResponse.success("Budget created successfully", budget));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Budget>> updateBudget(
            @PathVariable Long id,
            @Valid @RequestBody BudgetRequest request,
            Authentication authentication) {
        try {
            Budget budget = budgetService.updateBudget(authentication.getName(), id, request);
            return ResponseEntity.ok(ApiResponse.success("Budget updated successfully", budget));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBudget(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            budgetService.deleteBudget(authentication.getName(), id);
            return ResponseEntity.ok(ApiResponse.success("Budget deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<Budget>>> getAllBudgets(Authentication authentication) {
        try {
            List<Budget> budgets = budgetService.getUserBudgets(authentication.getName());
            return ResponseEntity.ok(ApiResponse.success(budgets));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/month/{budgetMonth}")
    public ResponseEntity<ApiResponse<List<Budget>>> getBudgetsByMonth(
            @PathVariable String budgetMonth,
            Authentication authentication) {
        try {
            List<Budget> budgets = budgetService.getBudgetsByMonth(authentication.getName(), budgetMonth);
            return ResponseEntity.ok(ApiResponse.success(budgets));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
