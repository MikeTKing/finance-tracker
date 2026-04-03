package com.financetracker.service;

import com.financetracker.dto.request.TransactionRequest;
import com.financetracker.dto.response.TransactionResponse;
import com.financetracker.entity.*;
import com.financetracker.exception.UnauthorizedException;
import com.financetracker.repository.TransactionRepository;
import com.financetracker.repository.UserRepository;
import com.financetracker.service.impl.TransactionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock private TransactionRepository transactionRepository;
    @Mock private UserRepository userRepository;
    @InjectMocks private TransactionServiceImpl transactionService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .fullName("Test User")
                .password("encoded")
                .build();
    }

    @Test
    void create_shouldSaveAndReturnTransaction() {
        TransactionRequest request = new TransactionRequest();
        request.setDescription("Grocery shopping");
        request.setAmount(new BigDecimal("75.50"));
        request.setType(TransactionType.EXPENSE);
        request.setCategory(Category.FOOD);
        request.setTransactionDate(LocalDate.now());

        Transaction savedTransaction = Transaction.builder()
                .id(1L)
                .description(request.getDescription())
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory())
                .transactionDate(request.getTransactionDate())
                .user(testUser)
                .build();

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTransaction);

        TransactionResponse response = transactionService.create(request, "test@example.com");

        assertThat(response).isNotNull();
        assertThat(response.getDescription()).isEqualTo("Grocery shopping");
        assertThat(response.getAmount()).isEqualByComparingTo("75.50");
        verify(transactionRepository, times(1)).save(any());
    }

    @Test
    void delete_shouldThrowUnauthorized_whenUserDoesNotOwnTransaction() {
        User otherUser = User.builder().id(2L).email("other@example.com").build();
        Transaction transaction = Transaction.builder()
                .id(1L)
                .user(otherUser)
                .build();

        when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));

        assertThatThrownBy(() -> transactionService.delete(1L, "test@example.com"))
                .isInstanceOf(UnauthorizedException.class);
    }
}
