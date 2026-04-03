package com.financetracker.service;

import com.financetracker.dto.request.TransactionRequest;
import com.financetracker.dto.response.TransactionResponse;
import com.financetracker.entity.Category;
import com.financetracker.entity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TransactionService {
    TransactionResponse create(TransactionRequest request, String email);
    TransactionResponse getById(Long id, String email);
    Page<TransactionResponse> getAll(String email, TransactionType type, Category category, Pageable pageable);
    TransactionResponse update(Long id, TransactionRequest request, String email);
    void delete(Long id, String email);
}
