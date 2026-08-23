package com.expenseai.dto;

import com.expenseai.entity.Expense;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ExpenseResponse {
    private Long id;
    private String vendor;
    private BigDecimal amount;
    private String category;
    private String description;
    private LocalDate expenseDate;
    private Boolean aiCategorized;

    public static ExpenseResponse from(Expense e) {
        ExpenseResponse r = new ExpenseResponse();
        r.setId(e.getId());
        r.setVendor(e.getVendor());
        r.setAmount(e.getAmount());
        r.setCategory(e.getCategory());
        r.setDescription(e.getDescription());
        r.setExpenseDate(e.getExpenseDate());
        r.setAiCategorized(e.getAiCategorized());
        return r;
    }
}
