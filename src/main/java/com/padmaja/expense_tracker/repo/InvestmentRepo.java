package com.padmaja.expense_tracker.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.padmaja.expense_tracker.entity.Investment;

public interface InvestmentRepo extends JpaRepository<Investment,Integer>
{
    
}
