package com.expenseai.controller;

import com.expenseai.dto.*;
import com.expenseai.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping
    public ResponseEntity<ExpenseResponse> create(@Valid @RequestBody ExpenseRequest request) {
        return ResponseEntity.ok(expenseService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<ExpenseResponse>> getAll() {
        return ResponseEntity.ok(expenseService.getAll());
    }

    @GetMapping("/summary")
    public ResponseEntity<List<SummaryResponse>> summary() {
        return ResponseEntity.ok(expenseService.categoryBreakdown());
    }

    @PostMapping(value = "/extract-receipt", consumes = "multipart/form-data")
    public ResponseEntity<ReceiptExtractResponse> extractReceipt(@RequestParam("file") MultipartFile file) throws Exception {
        return ResponseEntity.ok(expenseService.extractFromReceipt(file));
    }
}
