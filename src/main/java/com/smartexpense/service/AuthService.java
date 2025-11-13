package com.smartexpense.service;

import com.smartexpense.dto.LoginRequest;
import com.smartexpense.dto.RegisterRequest;
import com.smartexpense.dto.SendOtpRequest;
import com.smartexpense.model.User;
import com.smartexpense.repository.UserRepository;
import com.smartexpense.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;

@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private EmailService emailService;
    
    /**
     * Register a new user
     */
    @Transactional
    public Map<String, Object> register(RegisterRequest request) {
        // Check if user already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }
        
        // Create new user
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setMonthlyIncome(request.getMonthlyIncome());
        user.setIsActive(true);
        
        // Set default role
        HashSet<String> roles = new HashSet<>();
        roles.add("USER");
        user.setRoles(roles);
        
        userRepository.save(user);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User registered successfully");
        response.put("email", user.getEmail());
        
        return response;
    }
    
    /**
     * Send OTP to user's email (auto-creates user if not found)
     */
    @Transactional
    public Map<String, Object> sendOtp(SendOtpRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        
        // Find or create user
        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setFullName(defaultNameFromEmail(email));
            newUser.setIsActive(true);
            newUser.setMonthlyIncome(0.0);
            
            // Set a dummy encoded password to satisfy @NotBlank validation
            // This password won't be used since we use OTP-only login
            String dummyPassword = java.util.UUID.randomUUID().toString();
            newUser.setPassword(passwordEncoder.encode(dummyPassword));
            
            // Set default role
            HashSet<String> roles = new HashSet<>();
            roles.add("USER");
            newUser.setRoles(roles);
            
            return userRepository.save(newUser);
        });
        
        // Generate 6-digit OTP
        String otp = generateOtp();
        
        // Save OTP and expiry (valid for 10 minutes)
        user.setOtpCode(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(10));
        userRepository.save(user);
        
        // Send OTP via email (or log to console if email not configured)
        try {
            emailService.sendOtpEmail(user.getEmail(), otp);
        } catch (Exception e) {
            // If email service fails, log OTP to console for testing
            System.out.println("\n===== OTP for " + email + ": " + otp + " =====\n");
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "OTP sent successfully");
        response.put("email", user.getEmail());
        response.put("expiresInSeconds", 600); // 10 minutes
        
        return response;
    }
    
    /**
     * Generate default name from email
     */
    private String defaultNameFromEmail(String email) {
        String left = email.split("@")[0];
        if (left.isEmpty()) return "User";
        return left.substring(0, 1).toUpperCase() + left.substring(1);
    }
    
    /**
     * Login with OTP
     */
    @Transactional
    public Map<String, Object> login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));
        
        // Verify OTP
        if (user.getOtpCode() == null || !user.getOtpCode().equals(request.getOtp())) {
            throw new RuntimeException("Invalid OTP");
        }
        
        // Check OTP expiry
        if (user.getOtpExpiry() == null || user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP expired");
        }
        
        // Clear OTP
        user.setOtpCode(null);
        user.setOtpExpiry(null);
        userRepository.save(user);
        
        // Generate JWT token
        String token = jwtUtil.generateToken(user.getEmail());
        
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("email", user.getEmail());
        response.put("fullName", user.getFullName());
        response.put("roles", user.getRoles());
        
        return response;
    }
    
    /**
     * Get user by email
     */
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    /**
     * Generate random 6-digit OTP
     */
    private String generateOtp() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }
}
