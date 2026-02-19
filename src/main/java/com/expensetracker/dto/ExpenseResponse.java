package com.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ExpenseResponse {
    private Long id;
    private BigDecimal amount;
    private String category;
    private String description;
    private LocalDate date;
    private LocalDateTime createdAt;

    public ExpenseResponse() {}

    public ExpenseResponse(Long id, BigDecimal amount, String category, String description, LocalDate date, LocalDateTime createdAt) {
        this.id = id;
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.date = date;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Builder
    public static ExpenseResponseBuilder builder() {
        return new ExpenseResponseBuilder();
    }

    public static class ExpenseResponseBuilder {
        private Long id;
        private BigDecimal amount;
        private String category;
        private String description;
        private LocalDate date;
        private LocalDateTime createdAt;

        public ExpenseResponseBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public ExpenseResponseBuilder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public ExpenseResponseBuilder category(String category) {
            this.category = category;
            return this;
        }

        public ExpenseResponseBuilder description(String description) {
            this.description = description;
            return this;
        }

        public ExpenseResponseBuilder date(LocalDate date) {
            this.date = date;
            return this;
        }

        public ExpenseResponseBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public ExpenseResponse build() {
            return new ExpenseResponse(this.id, this.amount, this.category, this.description, this.date, this.createdAt);
        }
    }
}
