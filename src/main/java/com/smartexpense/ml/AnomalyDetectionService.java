package com.smartexpense.ml;

import com.smartexpense.model.Expense;
import org.springframework.stereotype.Service;
import smile.anomaly.IsolationForest;
import smile.data.DataFrame;
import smile.data.vector.DoubleVector;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ML-powered Anomaly Detection Service using Isolation Forest algorithm.
 * Detects unusual transactions based on user's historical expense patterns.
 * 
 * Features:
 * - Per-user model training
 * - Multi-dimensional feature extraction (amount, day of week, category frequency)
 * - Configurable anomaly threshold
 * - Model caching for performance
 */
@Service
public class AnomalyDetectionService {
    
    private static final double ANOMALY_THRESHOLD = -0.5; // Isolation Forest score threshold
    private static final int MIN_TRAINING_SAMPLES = 10;
    private static final int NUM_TREES = 100;
    private static final int SAMPLE_SIZE = 256;
    
    // Cache models per user
    private final Map<Long, IsolationForest> userModels = new ConcurrentHashMap<>();
    private final Map<Long, ExpenseStatistics> userStatistics = new ConcurrentHashMap<>();
    
    /**
     * Train anomaly detection model for a specific user
     */
    public void trainModel(Long userId, List<Expense> historicalExpenses) {
        if (historicalExpenses.size() < MIN_TRAINING_SAMPLES) {
            return; // Not enough data to train
        }
        
        // Calculate statistics
        ExpenseStatistics stats = calculateStatistics(historicalExpenses);
        userStatistics.put(userId, stats);
        
        // Extract features
        double[][] features = extractFeatures(historicalExpenses, stats);
        
        // Train Isolation Forest
        IsolationForest model = IsolationForest.fit(features);
        userModels.put(userId, model);
    }
    
    /**
     * Detect if an expense is anomalous
     */
    public AnomalyResult detectAnomaly(Long userId, Expense expense, List<Expense> historicalExpenses) {
        // Train model if not exists
        if (!userModels.containsKey(userId)) {
            if (historicalExpenses.size() >= MIN_TRAINING_SAMPLES) {
                trainModel(userId, historicalExpenses);
            } else {
                return new AnomalyResult(false, 0.0, "Insufficient training data");
            }
        }
        
        IsolationForest model = userModels.get(userId);
        ExpenseStatistics stats = userStatistics.get(userId);
        
        if (model == null || stats == null) {
            return new AnomalyResult(false, 0.0, "Model not trained");
        }
        
        // Extract features for the new expense
        double[] features = extractFeatures(expense, stats);
        
        // Get anomaly score
        double score = model.score(features);
        
        // Determine if anomalous
        boolean isAnomaly = score < ANOMALY_THRESHOLD;
        String reason = determineAnomalyReason(expense, stats, score);
        
        return new AnomalyResult(isAnomaly, score, reason);
    }
    
    /**
     * Extract features from a list of expenses for training
     */
    private double[][] extractFeatures(List<Expense> expenses, ExpenseStatistics stats) {
        double[][] features = new double[expenses.size()][4];
        
        for (int i = 0; i < expenses.size(); i++) {
            features[i] = extractFeatures(expenses.get(i), stats);
        }
        
        return features;
    }
    
    /**
     * Extract features from a single expense
     * Features: [normalized_amount, day_of_week, hour_of_day, category_frequency]
     */
    private double[] extractFeatures(Expense expense, ExpenseStatistics stats) {
        double[] features = new double[4];
        
        // Feature 1: Normalized amount (z-score)
        features[0] = (expense.getAmount() - stats.meanAmount) / (stats.stdAmount + 1e-10);
        
        // Feature 2: Day of week (0-6)
        features[1] = expense.getExpenseDate().getDayOfWeek().getValue();
        
        // Feature 3: Day of month (1-31)
        features[2] = expense.getExpenseDate().getDayOfMonth();
        
        // Feature 4: Category frequency (normalized)
        String categoryName = expense.getCategory() != null ? expense.getCategory().getName() : "Unknown";
        features[3] = stats.categoryFrequency.getOrDefault(categoryName, 0.0);
        
        return features;
    }
    
    /**
     * Calculate statistics from historical expenses
     */
    private ExpenseStatistics calculateStatistics(List<Expense> expenses) {
        ExpenseStatistics stats = new ExpenseStatistics();
        
        // Calculate mean and std of amounts
        double sum = 0.0;
        double sumSquares = 0.0;
        Map<String, Integer> categoryCount = new ConcurrentHashMap<>();
        
        for (Expense expense : expenses) {
            sum += expense.getAmount();
            sumSquares += expense.getAmount() * expense.getAmount();
            
            String categoryName = expense.getCategory() != null ? expense.getCategory().getName() : "Unknown";
            categoryCount.put(categoryName, categoryCount.getOrDefault(categoryName, 0) + 1);
        }
        
        stats.meanAmount = sum / expenses.size();
        stats.stdAmount = Math.sqrt((sumSquares / expenses.size()) - (stats.meanAmount * stats.meanAmount));
        
        // Normalize category frequencies
        for (Map.Entry<String, Integer> entry : categoryCount.entrySet()) {
            stats.categoryFrequency.put(entry.getKey(), (double) entry.getValue() / expenses.size());
        }
        
        // Calculate percentiles
        List<Double> amounts = new ArrayList<>();
        for (Expense expense : expenses) {
            amounts.add(expense.getAmount());
        }
        amounts.sort(Double::compareTo);
        
        int p95Index = (int) (amounts.size() * 0.95);
        stats.percentile95 = amounts.get(Math.min(p95Index, amounts.size() - 1));
        
        return stats;
    }
    
    /**
     * Determine the reason for anomaly
     */
    private String determineAnomalyReason(Expense expense, ExpenseStatistics stats, double score) {
        List<String> reasons = new ArrayList<>();
        
        // Check if amount is unusually high
        if (expense.getAmount() > stats.percentile95) {
            reasons.add("Amount significantly higher than usual");
        }
        
        // Check if amount is unusually low
        if (expense.getAmount() < stats.meanAmount * 0.1) {
            reasons.add("Amount significantly lower than usual");
        }
        
        // Check if category is rare
        String categoryName = expense.getCategory() != null ? expense.getCategory().getName() : "Unknown";
        double categoryFreq = stats.categoryFrequency.getOrDefault(categoryName, 0.0);
        if (categoryFreq < 0.05) {
            reasons.add("Unusual category for this user");
        }
        
        if (reasons.isEmpty()) {
            reasons.add("Unusual pattern detected (score: " + String.format("%.2f", score) + ")");
        }
        
        return String.join("; ", reasons);
    }
    
    /**
     * Clear model cache for a user (useful when retraining)
     */
    public void clearUserModel(Long userId) {
        userModels.remove(userId);
        userStatistics.remove(userId);
    }
    
    /**
     * Statistics holder class
     */
    private static class ExpenseStatistics {
        double meanAmount;
        double stdAmount;
        double percentile95;
        Map<String, Double> categoryFrequency = new ConcurrentHashMap<>();
    }
    
    /**
     * Anomaly detection result
     */
    public static class AnomalyResult {
        private final boolean isAnomaly;
        private final double score;
        private final String reason;
        
        public AnomalyResult(boolean isAnomaly, double score, String reason) {
            this.isAnomaly = isAnomaly;
            this.score = score;
            this.reason = reason;
        }
        
        public boolean isAnomaly() {
            return isAnomaly;
        }
        
        public double getScore() {
            return score;
        }
        
        public String getReason() {
            return reason;
        }
    }
}
