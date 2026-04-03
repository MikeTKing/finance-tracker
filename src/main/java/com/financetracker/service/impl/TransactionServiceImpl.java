package com.financetracker.service.impl;

import com.financetracker.dto.request.TransactionRequest;
import com.financetracker.dto.response.TransactionResponse;
import com.financetracker.entity.Category;
import com.financetracker.entity.Transaction;
import com.financetracker.entity.TransactionType;
import com.financetracker.entity.User;
import com.financetracker.exception.ResourceNotFoundException;
import com.financetracker.exception.UnauthorizedException;
import com.financetracker.repository.TransactionRepository;
import com.financetracker.repository.UserRepository;
import com.financetracker.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Override
    public TransactionResponse create(TransactionRequest request, String email) {
        User user = getUser(email);
        Transaction transaction = Transaction.builder()
                .description(request.getDescription())
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory())
                .transactionDate(request.getTransactionDate())
                .notes(request.getNotes())
                .user(user)
                .build();
        return toResponse(transactionRepository.save(transaction));
    }

    @Override
    public TransactionResponse getById(Long id, String email) {
        Transaction transaction = findAndVerifyOwner(id, email);
        return toResponse(transaction);
    }

    @Override
    public Page<TransactionResponse> getAll(String email, TransactionType type, Category category, Pageable pageable) {
        User user = getUser(email);
        Page<Transaction> page;

        if (type != null) {
            page = transactionRepository.findByUserIdAndType(user.getId(), type, pageable);
        } else if (category != null) {
            page = transactionRepository.findByUserIdAndCategory(user.getId(), category, pageable);
        } else {
            page = transactionRepository.findByUserId(user.getId(), pageable);
        }

        return page.map(this::toResponse);
    }

    @Override
    public TransactionResponse update(Long id, TransactionRequest request, String email) {
        Transaction transaction = findAndVerifyOwner(id, email);
        transaction.setDescription(request.getDescription());
        transaction.setAmount(request.getAmount());
        transaction.setType(request.getType());
        transaction.setCategory(request.getCategory());
        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setNotes(request.getNotes());
        return toResponse(transactionRepository.save(transaction));
    }

    @Override
    public void delete(Long id, String email) {
        Transaction transaction = findAndVerifyOwner(id, email);
        transactionRepository.delete(transaction);
    }

    private Transaction findAndVerifyOwner(Long id, String email) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
        if (!transaction.getUser().getEmail().equals(email)) {
            throw new UnauthorizedException("You do not have permission to access this transaction");
        }
        return transaction;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }

    private TransactionResponse toResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .description(t.getDescription())
                .amount(t.getAmount())
                .type(t.getType())
                .category(t.getCategory())
                .transactionDate(t.getTransactionDate())
                .notes(t.getNotes())
                .build();
    }
}
