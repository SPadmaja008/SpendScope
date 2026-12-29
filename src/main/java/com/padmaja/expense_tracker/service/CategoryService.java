package com.padmaja.expense_tracker.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.padmaja.expense_tracker.entity.Category;
import com.padmaja.expense_tracker.repo.CategoryRepo;

@Service

public class CategoryService {
    @Autowired
    private CategoryRepo categoryRepo;
    public Category addCategory(Category category)
    {
        return categoryRepo.save(category);
    }
    public List<Category> getAllCategories()
    {
        return categoryRepo.findAll();
    }
    public Optional<Category> getCategoryById(Integer id)
    {
        return categoryRepo.findById(id);
    }
    public Category updateCategory(Integer id,Category category)
    {
        category.setId(id);
        return categoryRepo.save(category);
    }
    public void deleteCategory(Integer id)
    {
        categoryRepo.deleteById(id);
    }
}
