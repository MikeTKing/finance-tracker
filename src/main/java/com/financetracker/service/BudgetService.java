package com.financetracker.service;

import com.financetracker.dto.request.BudgetRequest;
import com.financetracker.dto.response.BudgetResponse;
import com.financetracker.dto.response.MonthlySummaryResponse;

import java.util.List;

public interface BudgetService {
    BudgetResponse createOrUpdate(BudgetRequest request, String email);
    List<BudgetResponse> getBudgetsByMonth(int month, int year, String email);
    MonthlySummaryResponse getMonthlySummary(int month, int year, String email);
    void delete(Long id, String email);
}
