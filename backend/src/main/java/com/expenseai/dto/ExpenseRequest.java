package com.expenseai.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ExpenseRequest {

    @NotBlank(message = "Vendor is required")
    private String vendor;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be positive")
    private BigDecimal amount;

    // Optional — if omitted, AI auto-categorizes based on vendor + description
    private String category;

    private String description;

    @NotNull(message = "Date is required")
    private LocalDate expenseDate;
}
