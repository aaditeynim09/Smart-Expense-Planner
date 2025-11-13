package com.smartexpense.controller;

import com.smartexpense.dto.ApiResponse;
import com.smartexpense.dto.ExpenseRequest;
import com.smartexpense.model.Expense;
import com.smartexpense.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@CrossOrigin(origins = "*")
public class ExpenseController {
    
    @Autowired
    private ExpenseService expenseService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<Expense>> createExpense(
            @Valid @RequestBody ExpenseRequest request,
            Authentication authentication) {
        try {
            Expense expense = expenseService.createExpense(authentication.getName(), request);
            return ResponseEntity.ok(ApiResponse.success("Expense created successfully", expense));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Expense>> updateExpense(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseRequest request,
            Authentication authentication) {
        try {
            Expense expense = expenseService.updateExpense(authentication.getName(), id, request);
            return ResponseEntity.ok(ApiResponse.success("Expense updated successfully", expense));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteExpense(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            expenseService.deleteExpense(authentication.getName(), id);
            return ResponseEntity.ok(ApiResponse.success("Expense deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<Expense>>> getAllExpenses(Authentication authentication) {
        try {
            List<Expense> expenses = expenseService.getUserExpenses(authentication.getName());
            return ResponseEntity.ok(ApiResponse.success(expenses));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<Expense>>> getExpensesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Authentication authentication) {
        try {
            List<Expense> expenses = expenseService.getExpensesByDateRange(
                    authentication.getName(), startDate, endDate);
            return ResponseEntity.ok(ApiResponse.success(expenses));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<List<Expense>>> getExpensesByCategory(
            @PathVariable Long categoryId,
            Authentication authentication) {
        try {
            List<Expense> expenses = expenseService.getExpensesByCategory(
                    authentication.getName(), categoryId);
            return ResponseEntity.ok(ApiResponse.success(expenses));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PutMapping("/{id}/verify-category")
    public ResponseEntity<ApiResponse<Expense>> verifyCategoryCorrection(
            @PathVariable Long id,
            @RequestParam Long categoryId,
            Authentication authentication) {
        try {
            Expense expense = expenseService.verifyCategoryCorrection(
                    authentication.getName(), id, categoryId);
            return ResponseEntity.ok(ApiResponse.success("Category verified successfully", expense));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/retrain-models")
    public ResponseEntity<ApiResponse<Void>> retrainModels(Authentication authentication) {
        try {
            String email = authentication.getName();
            expenseService.retrainModels(expenseService.getUserExpenses(email).get(0).getUser().getId());
            return ResponseEntity.ok(ApiResponse.success("Models retrained successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
