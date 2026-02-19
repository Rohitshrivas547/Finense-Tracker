package com.expensetracker.service;

import com.expensetracker.dto.ExpenseRequest;
import com.expensetracker.dto.ExpenseResponse;
import com.expensetracker.entity.Expense;
import com.expensetracker.entity.IdempotencyKey;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.IdempotencyKeyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
public class ExpenseService {
    private static final Logger log = Logger.getLogger(ExpenseService.class.getName());

    private final ExpenseRepository expenseRepository;
    private final IdempotencyKeyRepository idempotencyKeyRepository;

    public ExpenseService(ExpenseRepository expenseRepository, IdempotencyKeyRepository idempotencyKeyRepository) {
        this.expenseRepository = expenseRepository;
        this.idempotencyKeyRepository = idempotencyKeyRepository;
    }

    /**
     * Creates a new expense with idempotency handling.
     * If the same request is retried (same idempotency key), returns the previous response.
     * This ensures that network retries don't create duplicate expenses.
     */
    @Transactional
    public ExpenseResponse createExpense(ExpenseRequest request) {
        // If no idempotency key provided, generate one
        String idempotencyKey = request.getIdempotencyKey() != null 
            ? request.getIdempotencyKey() 
            : UUID.randomUUID().toString();

        // Check if this request has already been processed
        return idempotencyKeyRepository.findByIdempotencyKey(idempotencyKey)
            .map(existingKey -> {
                log.info("Duplicate request detected for idempotency key: " + idempotencyKey);
                Expense existingExpense = expenseRepository.findById(existingKey.getExpenseId())
                    .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
                return convertToResponse(existingExpense);
            })
            .orElseGet(() -> {
                // First time processing this request
                Expense expense = Expense.builder()
                    .amount(request.getAmount())
                    .category(request.getCategory().trim())
                    .description(request.getDescription().trim())
                    .date(request.getDate())
                    .build();

                // Save the expense
                Expense savedExpense = expenseRepository.save(expense);
                log.info("Created new expense with ID: " + savedExpense.getId());

                // Store the idempotency key linking this request to the expense
                IdempotencyKey idempotencyKeyEntity = IdempotencyKey.builder()
                    .idempotencyKey(idempotencyKey)
                    .expenseId(savedExpense.getId())
                    .build();
                idempotencyKeyRepository.save(idempotencyKeyEntity);

                return convertToResponse(savedExpense);
            });
    }

    /**
     * Retrieves all expenses or filters by category and sorts by date (newest first).
     */
    public List<ExpenseResponse> getExpenses(String category) {
        List<Expense> expenses;

        if (category != null && !category.isBlank()) {
            category = category.trim();
            log.info("Fetching expenses for category: " + category);
            expenses = expenseRepository.findByCategoryOrderByDateDesc(category);
        } else {
            log.info("Fetching all expenses");
            expenses = expenseRepository.findAllByOrderByDateDesc();
        }

        return expenses.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }

    /**
     * Retrieves a single expense by ID.
     */
    public ExpenseResponse getExpenseById(Long id) {
        return expenseRepository.findById(id)
            .map(this::convertToResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Expense not found with ID: " + id));
    }

    /**
     * Deletes an expense by ID.
     */
    @Transactional
    public void deleteExpense(Long id) {
        if (!expenseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Expense not found with ID: " + id);
        }
        expenseRepository.deleteById(id);
        log.info("Deleted expense with ID: " + id);
    }

    /**
     * Converts Expense entity to ExpenseResponse DTO.
     */
    private ExpenseResponse convertToResponse(Expense expense) {
        return ExpenseResponse.builder()
            .id(expense.getId())
            .amount(expense.getAmount())
            .category(expense.getCategory())
            .description(expense.getDescription())
            .date(expense.getDate())
            .createdAt(expense.getCreatedAt())
            .build();
    }
}
