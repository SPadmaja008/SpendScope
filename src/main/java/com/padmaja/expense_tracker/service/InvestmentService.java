package com.padmaja.expense_tracker.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.padmaja.expense_tracker.entity.Investment;
import com.padmaja.expense_tracker.repo.InvestmentRepo;

@Service
public class InvestmentService {
    @Autowired
    private InvestmentRepo investmentRepo;
    public Investment addInvestment(Investment investment)
    {
        return investmentRepo.save(investment);
    }
    public List<Investment> getAllInvestments()
    {
        return investmentRepo.findAll();
    }
    public Optional<Investment> getInvestmentById(Integer id)
    {
        return investmentRepo.findById(id);
    }
    public Investment updateInvestment(Integer id,Investment investment)
    {
        investment.setId(id);
        return investmentRepo.save(investment);
    }
    public void deleteInvestment(Integer id)
    {
        investmentRepo.deleteById(id);
    }
}
