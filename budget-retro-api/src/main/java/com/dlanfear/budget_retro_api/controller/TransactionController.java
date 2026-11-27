package com.dlanfear.budget_retro_api.controller;

import com.dlanfear.budget_retro_api.model.Transaction;
import com.dlanfear.budget_retro_api.model.TransactionDraft;
import com.dlanfear.budget_retro_api.service.TransactionImportService;
import com.dlanfear.budget_retro_api.service.TransactionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/transactions")
@CrossOrigin(origins = {"https://hoppscotch.io", "http://localhost:5173"}, allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})

public class TransactionController {

    private final TransactionService transactionService;
    private final TransactionImportService transactionImportService;

    @Autowired
    public TransactionController(TransactionService transactionService, TransactionImportService transactionImportService) {
        this.transactionService = transactionService;
        this.transactionImportService = transactionImportService;
    }

    @GetMapping()
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        List<Transaction> transactions = transactionService.getAllTransactions();
        return ResponseEntity.ok(transactions);
    }

    @PostMapping()
    public ResponseEntity<List<Transaction>> saveTransactions(@RequestBody List<Transaction> transactions) {
        List<Transaction> savedTransactions = transactionService.saveTransactions(transactions);
        return ResponseEntity.ok(savedTransactions);
    }

    @PostMapping("/upload/transactions")
    public ResponseEntity<List<TransactionDraft>> processTransactionCsv(@RequestParam MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        try {
            List<TransactionDraft> transactions = this.transactionImportService.previewTransactions(file);
            return ResponseEntity.ok(transactions);
        } catch (IOException e) {
            log.error("Error processing file: {}", e.getMessage());
            return ResponseEntity.status(500).build();
        }
    }
}
