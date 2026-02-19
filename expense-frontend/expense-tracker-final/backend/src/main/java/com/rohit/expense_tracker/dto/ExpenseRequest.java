package com.rohit.expense_tracker.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseRequest(
        @NotNull @Positive BigDecimal amount,
        @NotBlank String category,
        String description,
        @NotNull LocalDate date
) {}

