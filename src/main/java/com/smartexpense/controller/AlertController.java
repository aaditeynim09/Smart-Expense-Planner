package com.smartexpense.controller;

import com.smartexpense.dto.ApiResponse;
import com.smartexpense.model.Alert;
import com.smartexpense.service.AlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
@CrossOrigin(origins = "*")
public class AlertController {
    
    @Autowired
    private AlertService alertService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<Alert>>> getAllAlerts(Authentication authentication) {
        try {
            List<Alert> alerts = alertService.getUserAlerts(authentication.getName());
            return ResponseEntity.ok(ApiResponse.success(alerts));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/unread")
    public ResponseEntity<ApiResponse<List<Alert>>> getUnreadAlerts(Authentication authentication) {
        try {
            List<Alert> alerts = alertService.getUnreadAlerts(authentication.getName());
            return ResponseEntity.ok(ApiResponse.success(alerts));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount(Authentication authentication) {
        try {
            Long count = alertService.getUnreadCount(authentication.getName());
            return ResponseEntity.ok(ApiResponse.success(count));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PutMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Alert>> markAsRead(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Alert alert = alertService.markAsRead(authentication.getName(), id);
            return ResponseEntity.ok(ApiResponse.success("Alert marked as read", alert));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PutMapping("/mark-all-read")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(Authentication authentication) {
        try {
            alertService.markAllAsRead(authentication.getName());
            return ResponseEntity.ok(ApiResponse.success("All alerts marked as read", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAlert(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            alertService.deleteAlert(authentication.getName(), id);
            return ResponseEntity.ok(ApiResponse.success("Alert deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
