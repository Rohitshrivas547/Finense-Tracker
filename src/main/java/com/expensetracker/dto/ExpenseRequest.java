package com.expensetracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ExpenseRequest {

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotBlank(message = "Category is required")
    private String category;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Date is required")
    private LocalDate date;

    private String idempotencyKey;

    public ExpenseRequest() {}

    public ExpenseRequest(BigDecimal amount, String category, String description, LocalDate date, String idempotencyKey) {
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.date = date;
        this.idempotencyKey = idempotencyKey;
    }

    // Getters and Setters
    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    // Builder
    public static ExpenseRequestBuilder builder() {
        return new ExpenseRequestBuilder();
    }

    public static class ExpenseRequestBuilder {
        private BigDecimal amount;
        private String category;
        private String description;
        private LocalDate date;
        private String idempotencyKey;

        public ExpenseRequestBuilder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public ExpenseRequestBuilder category(String category) {
            this.category = category;
            return this;
        }

        public ExpenseRequestBuilder description(String description) {
            this.description = description;
            return this;
        }

        public ExpenseRequestBuilder date(LocalDate date) {
            this.date = date;
            return this;
        }

        public ExpenseRequestBuilder idempotencyKey(String idempotencyKey) {
            this.idempotencyKey = idempotencyKey;
            return this;
        }

        public ExpenseRequest build() {
            return new ExpenseRequest(this.amount, this.category, this.description, this.date, this.idempotencyKey);
        }
    }
}
