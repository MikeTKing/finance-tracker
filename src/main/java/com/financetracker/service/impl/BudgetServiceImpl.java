package com.financetracker.service.impl;

import com.financetracker.dto.request.BudgetRequest;
import com.financetracker.dto.response.BudgetResponse;
import com.financetracker.dto.response.BudgetStatusResponse;
import com.financetracker.dto.response.MonthlySummaryResponse;
import com.financetracker.entity.Budget;
import com.financetracker.entity.TransactionType;
import com.financetracker.entity.User;
import com.financetracker.exception.ResourceNotFoundException;
import com.financetracker.exception.UnauthorizedException;
import com.financetracker.repository.BudgetRepository;
import com.financetracker.repository.TransactionRepository;
import com.financetracker.repository.UserRepository;
import com.financetracker.service.BudgetService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Override
    public BudgetResponse createOrUpdate(BudgetRequest request, String email) {
        User user = getUser(email);

        // Upsert: update if exists, create if not
        Budget budget = budgetRepository
                .findByUserIdAndCategoryAndMonthAndYear(
                        user.getId(), request.getCategory(), request.getMonth(), request.getYear())
                .orElse(Budget.builder().user(user).build());

        budget.setCategory(request.getCategory());
        budget.setMonthlyLimit(request.getMonthlyLimit());
        budget.setMonth(request.getMonth());
        budget.setYear(request.getYear());

        return toResponse(budgetRepository.save(budget));
    }

    @Override
    public List<BudgetResponse> getBudgetsByMonth(int month, int year, String email) {
        User user = getUser(email);
        return budgetRepository.findByUserIdAndMonthAndYear(user.getId(), month, year)
                .stream().map(this::toResponse).toList();
    }

    @Override
    public MonthlySummaryResponse getMonthlySummary(int month, int year, String email) {
        User user = getUser(email);
        Long userId = user.getId();

        BigDecimal totalIncome = getOrZero(
                transactionRepository.sumAmountByUserIdAndTypeAndMonthAndYear(userId, TransactionType.INCOME, month, year));
        BigDecimal totalExpenses = getOrZero(
                transactionRepository.sumAmountByUserIdAndTypeAndMonthAndYear(userId, TransactionType.EXPENSE, month, year));
        BigDecimal netSavings = totalIncome.subtract(totalExpenses);

        List<Budget> budgets = budgetRepository.findByUserIdAndMonthAndYear(userId, month, year);

        List<BudgetStatusResponse> budgetStatuses = budgets.stream().map(budget -> {
            BigDecimal spent = getOrZero(
                    transactionRepository.sumExpenseByUserIdAndCategoryAndMonthAndYear(
                            userId, budget.getCategory(), month, year));
            BigDecimal remaining = budget.getMonthlyLimit().subtract(spent);
            boolean overBudget = remaining.compareTo(BigDecimal.ZERO) < 0;
            double percentUsed = budget.getMonthlyLimit().compareTo(BigDecimal.ZERO) == 0 ? 0 :
                    spent.divide(budget.getMonthlyLimit(), 4, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100)).doubleValue();

            return BudgetStatusResponse.builder()
                    .budgetId(budget.getId())
                    .category(budget.getCategory())
                    .monthlyLimit(budget.getMonthlyLimit())
                    .amountSpent(spent)
                    .remaining(remaining)
                    .overBudget(overBudget)
                    .percentageUsed(percentUsed)
                    .build();
        }).toList();

        return MonthlySummaryResponse.builder()
                .month(month)
                .year(year)
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netSavings(netSavings)
                .budgetStatuses(budgetStatuses)
                .build();
    }

    @Override
    public void delete(Long id, String email) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with id: " + id));
        if (!budget.getUser().getEmail().equals(email)) {
            throw new UnauthorizedException("You do not have permission to delete this budget");
        }
        budgetRepository.delete(budget);
    }

    private BigDecimal getOrZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }

    private BudgetResponse toResponse(Budget b) {
        return BudgetResponse.builder()
                .id(b.getId())
                .category(b.getCategory())
                .monthlyLimit(b.getMonthlyLimit())
                .month(b.getMonth())
                .year(b.getYear())
                .build();
    }
}
