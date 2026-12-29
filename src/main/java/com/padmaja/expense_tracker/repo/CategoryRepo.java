package com.padmaja.expense_tracker.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.padmaja.expense_tracker.entity.Category;

public interface CategoryRepo extends JpaRepository<Category,Integer>
{
    
}
