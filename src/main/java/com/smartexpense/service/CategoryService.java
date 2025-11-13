package com.smartexpense.service;

import com.smartexpense.model.Category;
import com.smartexpense.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    /**
     * Get all categories
     */
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }
    
    /**
     * Get category by ID
     */
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
    }
    
    /**
     * Create a new category
     */
    @Transactional
    public Category createCategory(Category category) {
        if (categoryRepository.existsByName(category.getName())) {
            throw new RuntimeException("Category already exists");
        }
        
        return categoryRepository.save(category);
    }
    
    /**
     * Update a category
     */
    @Transactional
    public Category updateCategory(Long id, Category categoryDetails) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        
        category.setName(categoryDetails.getName());
        category.setDescription(categoryDetails.getDescription());
        category.setIconName(categoryDetails.getIconName());
        category.setColorCode(categoryDetails.getColorCode());
        category.setKeywords(categoryDetails.getKeywords());
        
        return categoryRepository.save(category);
    }
    
    /**
     * Delete a category
     */
    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        
        if (category.getIsSystemCategory()) {
            throw new RuntimeException("Cannot delete system category");
        }
        
        categoryRepository.delete(category);
    }
}
