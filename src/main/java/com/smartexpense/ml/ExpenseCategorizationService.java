package com.smartexpense.ml;

import com.smartexpense.model.Category;
import com.smartexpense.model.Expense;
import org.springframework.stereotype.Service;
import smile.classification.RandomForest;
import smile.data.DataFrame;
import smile.data.formula.Formula;
import smile.data.vector.IntVector;
import smile.base.cart.SplitRule;


import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * ML-powered Expense Categorization Service using NLP and Random Forest.
 * Automatically categorizes expenses based on title, description, and merchant name.
 * 
 * Features:
 * - Text feature extraction (TF-IDF-like approach)
 * - Per-user model training with feedback loop
 * - Confidence scoring
 * - Keyword-based fallback
 */
@Service
public class ExpenseCategorizationService {
    
    private static final int MIN_TRAINING_SAMPLES = 5;
    private static final double CONFIDENCE_THRESHOLD = 0.6;
    
    // Cache models and vocabularies per user
    private final Map<Long, RandomForest> userModels = new ConcurrentHashMap<>();
    private final Map<Long, Vocabulary> userVocabularies = new ConcurrentHashMap<>();
    private final Map<Long, List<TrainingData>> userTrainingData = new ConcurrentHashMap<>();
    
    /**
     * Train categorization model for a specific user
     */
    public void trainModel(Long userId, List<Expense> verifiedExpenses) {
        if (verifiedExpenses.size() < MIN_TRAINING_SAMPLES) {
            return; // Not enough data
        }
        
        // Build vocabulary
        Vocabulary vocab = buildVocabulary(verifiedExpenses);
        userVocabularies.put(userId, vocab);
        
        // Prepare training data
        List<TrainingData> trainingData = new ArrayList<>();
        for (Expense expense : verifiedExpenses) {
            if (expense.getCategory() != null) {
                double[] features = extractTextFeatures(expense, vocab);
                String categoryName = expense.getCategory().getName();
                trainingData.add(new TrainingData(features, categoryName));
            }
        }
        
        userTrainingData.put(userId, trainingData);
        
        // Train Random Forest
        if (trainingData.size() >= MIN_TRAINING_SAMPLES) {
            trainRandomForest(userId, trainingData, vocab);
        }
    }
    
    /**
     * Predict category for an expense
     */
    public CategorizationResult predictCategory(Long userId, Expense expense, List<Category> availableCategories) {
        // Try keyword-based categorization first
        CategorizationResult keywordResult = categorizeByKeywords(expense, availableCategories);
        if (keywordResult.getConfidence() > 0.9) {
            return keywordResult;
        }
        
        // Try ML model
        RandomForest model = userModels.get(userId);
        Vocabulary vocab = userVocabularies.get(userId);
        
        if (model == null || vocab == null) {
            // Fall back to keyword-based
            return keywordResult.getConfidence() > 0 ? keywordResult : 
                   new CategorizationResult("Uncategorized", 0.0);
        }
        
        // Extract features
        double[] features = extractTextFeatures(expense, vocab);
        
        // Predict
        DataFrame one = DataFrame.of(new double[][]{features});   // one-row DF
        int[] preds = model.predict(one);
        int prediction = preds[0];
        String predictedCategory = vocab.indexToCategory.get(prediction);
        
        // Calculate confidence (simplified - using tree voting)
        double confidence = calculateConfidence(model, features);
        
        // If confidence is low, fall back to keyword-based
        if (confidence < CONFIDENCE_THRESHOLD && keywordResult.getConfidence() > 0) {
            return keywordResult;
        }
        
        return new CategorizationResult(predictedCategory, confidence);
    }
    
    /**
     * Add feedback to improve model
     */
    public void addFeedback(Long userId, Expense expense, String correctedCategory) {
        List<TrainingData> trainingData = userTrainingData.getOrDefault(userId, new ArrayList<>());
        Vocabulary vocab = userVocabularies.get(userId);
        
        if (vocab != null) {
            double[] features = extractTextFeatures(expense, vocab);
            trainingData.add(new TrainingData(features, correctedCategory));
            userTrainingData.put(userId, trainingData);
            
            // Retrain if enough samples
            if (trainingData.size() >= MIN_TRAINING_SAMPLES) {
                trainRandomForest(userId, trainingData, vocab);
            }
        }
    }
    
    /**
     * Build vocabulary from expenses
     */
    private Vocabulary buildVocabulary(List<Expense> expenses) {
        Vocabulary vocab = new Vocabulary();
        Map<String, Integer> wordFrequency = new HashMap<>();
        Set<String> categories = new HashSet<>();
        
        for (Expense expense : expenses) {
            // Extract words
            String text = getExpenseText(expense);
            String[] words = tokenize(text);
            
            for (String word : words) {
                wordFrequency.put(word, wordFrequency.getOrDefault(word, 0) + 1);
            }
            
            // Collect categories
            if (expense.getCategory() != null) {
                categories.add(expense.getCategory().getName());
            }
        }
        
        // Build word to index mapping (keep words that appear at least twice)
        int index = 0;
        for (Map.Entry<String, Integer> entry : wordFrequency.entrySet()) {
            if (entry.getValue() >= 2) {
                vocab.wordToIndex.put(entry.getKey(), index++);
            }
        }
        
        // Build category to index mapping
        index = 0;
        for (String category : categories) {
            vocab.categoryToIndex.put(category, index);
            vocab.indexToCategory.put(index, category);
            index++;
        }
        
        return vocab;
    }
    
    /**
     * Extract text features using bag-of-words approach
     */
    private double[] extractTextFeatures(Expense expense, Vocabulary vocab) {
        double[] features = new double[vocab.wordToIndex.size() + 3]; // +3 for additional features
        
        String text = getExpenseText(expense);
        String[] words = tokenize(text);
        
        // Bag of words
        for (String word : words) {
            Integer index = vocab.wordToIndex.get(word);
            if (index != null) {
                features[index] += 1.0;
            }
        }
        
        // Additional features
        int baseFeatureCount = vocab.wordToIndex.size();
        features[baseFeatureCount] = expense.getAmount(); // Amount
        features[baseFeatureCount + 1] = words.length; // Text length
        features[baseFeatureCount + 2] = expense.getMerchantName() != null ? 1.0 : 0.0; // Has merchant
        
        return features;
    }
    
    /**
     * Get combined text from expense
     */
    private String getExpenseText(Expense expense) {
        StringBuilder text = new StringBuilder();
        
        if (expense.getTitle() != null) {
            text.append(expense.getTitle()).append(" ");
        }
        if (expense.getDescription() != null) {
            text.append(expense.getDescription()).append(" ");
        }
        if (expense.getMerchantName() != null) {
            text.append(expense.getMerchantName()).append(" ");
        }
        
        return text.toString().toLowerCase();
    }
    
    /**
     * Simple tokenization
     */
    private String[] tokenize(String text) {
        return text.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .split("\\s+");
    }
    
    /**
     * Categorize by keywords (fallback method)
     */
    private CategorizationResult categorizeByKeywords(Expense expense, List<Category> categories) {
        String text = getExpenseText(expense);
        
        for (Category category : categories) {
            if (category.getKeywords() != null && !category.getKeywords().isEmpty()) {
                for (String keyword : category.getKeywords()) {
                    if (text.contains(keyword.toLowerCase())) {
                        return new CategorizationResult(category.getName(), 0.95);
                    }
                }
            }
        }
        
        return new CategorizationResult("Uncategorized", 0.0);
    }
    
    /**
     * Train Random Forest model
     */
    private void trainRandomForest(Long userId, List<TrainingData> trainingData, Vocabulary vocab) {
        int numSamples = trainingData.size();
        int numFeatures = vocab.wordToIndex.size() + 3;
        
        double[][] X = new double[numSamples][numFeatures];
        int[] y = new int[numSamples];
        
        for (int i = 0; i < numSamples; i++) {
            X[i] = trainingData.get(i).features;
            y[i] = vocab.categoryToIndex.getOrDefault(trainingData.get(i).category, 0);
        }
        
        // Train Random Forest with 50 trees
        DataFrame df = DataFrame.of(X);                       // features
        df = df.merge(IntVector.of("y", y));                  // add label column

        int nTrees    = 50;
        int maxDepth  = 100;
        SplitRule rule = SplitRule.GINI;                      // required in Smile 3
        int maxNodes  = 1000;                                 // adjust as needed
        int nodeSize  = 5;
        int mtry      = Math.max(1, numFeatures / 3);
        double subsample = 0.7;                               // 70% per tree

        RandomForest model = RandomForest.fit(
                Formula.lhs("y"),
                df,
                nTrees,
                maxDepth,
                rule,
                maxNodes,
                nodeSize,
                mtry,
                subsample
        );

        userModels.put(userId, model);

    }
    
    /**
     * Calculate prediction confidence
     */
    private double calculateConfidence(RandomForest model, double[] features) {
        // Simplified confidence based on prediction consistency
        // In a real implementation, you'd use the tree voting distribution
        return 0.75; // Placeholder
    }
    
    /**
     * Clear user model
     */
    public void clearUserModel(Long userId) {
        userModels.remove(userId);
        userVocabularies.remove(userId);
        userTrainingData.remove(userId);
    }
    
    /**
     * Vocabulary holder
     */
    private static class Vocabulary {
        Map<String, Integer> wordToIndex = new HashMap<>();
        Map<String, Integer> categoryToIndex = new HashMap<>();
        Map<Integer, String> indexToCategory = new HashMap<>();
    }
    
    /**
     * Training data holder
     */
    private static class TrainingData {
        double[] features;
        String category;
        
        TrainingData(double[] features, String category) {
            this.features = features;
            this.category = category;
        }
    }
    
    /**
     * Categorization result
     */
    public static class CategorizationResult {
        private final String category;
        private final double confidence;
        
        public CategorizationResult(String category, double confidence) {
            this.category = category;
            this.confidence = confidence;
        }
        
        public String getCategory() {
            return category;
        }
        
        public double getConfidence() {
            return confidence;
        }
    }
}
