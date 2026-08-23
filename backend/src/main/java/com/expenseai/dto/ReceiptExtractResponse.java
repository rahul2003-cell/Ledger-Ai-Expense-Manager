package com.expenseai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReceiptExtractResponse {
    private boolean success;
    private String vendor;
    private BigDecimal amount;
    private String category;
    private String expenseDate; // ISO string, parsed client-side
    private String message;     // explains fallback if AI vision isn't configured
}
