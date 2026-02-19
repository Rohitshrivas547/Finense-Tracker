package com.expensetracker.controller;

import com.expensetracker.dto.ExpenseRequest;
import com.expensetracker.dto.ExpenseResponse;
import com.expensetracker.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/expenses")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class ExpenseController {
    private static final Logger log = Logger.getLogger(ExpenseController.class.getName());

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    /**
     * POST /api/expenses
     * Creates a new expense.
     * 
     * Request body:
     * {
     *   "amount": 100.50,
     *   "category": "Food",
     *   "description": "Lunch at restaurant",
     *   "date": "2026-02-19",
     *   "idempotencyKey": "optional-unique-key"
     * }
     * 
     * The API handles retries gracefully via idempotency keys.
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createExpense(@Valid @RequestBody ExpenseRequest request) {
        log.info("Creating expense: amount=" + request.getAmount() + ", category=" + request.getCategory());
        
        ExpenseResponse response = expenseService.createExpense(request);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", response);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    /**
     * GET /api/expenses
     * Retrieves all expenses or filters by category.
     * Query parameters:
     * - category: (optional) Filter by category
     * - sort: "date_desc" (default, hardcoded as per design)
     * 
     * Returns: List of expenses sorted by date (newest first)
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getExpenses(
            @RequestParam(required = false) String category) {
        
        log.info("Fetching expenses, category=" + category);
        List<ExpenseResponse> expenses = expenseService.getExpenses(category);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", expenses);
        result.put("total", expenses.size());
        
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/expenses/{id}
     * Retrieves a single expense by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getExpenseById(@PathVariable Long id) {
        log.info("Fetching expense with ID: " + id);
        ExpenseResponse response = expenseService.getExpenseById(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", response);
        
        return ResponseEntity.ok(result);
    }

    /**
     * DELETE /api/expenses/{id}
     * Deletes an expense by ID.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteExpense(@PathVariable Long id) {
        log.info("Deleting expense with ID: " + id);
        expenseService.deleteExpense(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Expense deleted successfully");
        
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/expenses/calculate/total
     * Calculates the total amount for the current list of expenses.
     * Supports optional category filter.
     */
    @GetMapping("/calculate/total")
    public ResponseEntity<Map<String, Object>> calculateTotal(
            @RequestParam(required = false) String category) {
        
        log.info("Calculating total, category=" + category);
        List<ExpenseResponse> expenses = expenseService.getExpenses(category);
        
        var total = expenses.stream()
            .map(ExpenseResponse::getAmount)
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("total", total);
        result.put("count", expenses.size());
        
        return ResponseEntity.ok(result);
    }
}
