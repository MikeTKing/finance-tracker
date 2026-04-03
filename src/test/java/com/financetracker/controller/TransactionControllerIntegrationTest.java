package com.financetracker.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.financetracker.dto.request.RegisterRequest;
import com.financetracker.dto.request.TransactionRequest;
import com.financetracker.entity.Category;
import com.financetracker.entity.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TransactionControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private String jwtToken;

    @BeforeEach
    void setUp() throws Exception {
        RegisterRequest register = new RegisterRequest();
        register.setFullName("Transaction Tester");
        register.setEmail("tx_" + System.currentTimeMillis() + "@example.com");
        register.setPassword("securepass123");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        jwtToken = objectMapper.readTree(body).get("token").asText();
    }

    @Test
    void createTransaction_shouldReturn201() throws Exception {
        TransactionRequest request = buildRequest("Coffee", new BigDecimal("4.50"),
                TransactionType.EXPENSE, Category.FOOD);

        mockMvc.perform(post("/api/transactions")
                .header("Authorization", "Bearer " + jwtToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.description").value("Coffee"))
                .andExpect(jsonPath("$.amount").value(4.50));
    }

    @Test
    void getTransactions_shouldReturnPagedResults() throws Exception {
        // Create two transactions
        mockMvc.perform(post("/api/transactions")
                .header("Authorization", "Bearer " + jwtToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        buildRequest("Rent", new BigDecimal("1200.00"), TransactionType.EXPENSE, Category.RENT))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/transactions")
                .header("Authorization", "Bearer " + jwtToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        buildRequest("Salary", new BigDecimal("3000.00"), TransactionType.INCOME, Category.SALARY))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/transactions")
                .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").isNumber());
    }

    @Test
    void createTransaction_shouldReturn401_withoutToken() throws Exception {
        TransactionRequest request = buildRequest("Unauthorized", new BigDecimal("10.00"),
                TransactionType.EXPENSE, Category.OTHER_EXPENSE);

        mockMvc.perform(post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deleteTransaction_shouldReturn204() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/transactions")
                .header("Authorization", "Bearer " + jwtToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        buildRequest("To delete", new BigDecimal("9.99"), TransactionType.EXPENSE, Category.OTHER_EXPENSE))))
                .andExpect(status().isCreated())
                .andReturn();

        Long id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(delete("/api/transactions/" + id)
                .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNoContent());
    }

    private TransactionRequest buildRequest(String desc, BigDecimal amount,
                                             TransactionType type, Category category) {
        TransactionRequest r = new TransactionRequest();
        r.setDescription(desc);
        r.setAmount(amount);
        r.setType(type);
        r.setCategory(category);
        r.setTransactionDate(LocalDate.now());
        return r;
    }
}
