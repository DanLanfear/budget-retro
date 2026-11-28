package com.dlanfear.budget_retro_api.service;

import com.dlanfear.budget_retro_api.mapper.TransactionMapper;
import com.dlanfear.budget_retro_api.model.Transaction;
import com.dlanfear.budget_retro_api.model.TransactionDraft;
import com.dlanfear.budget_retro_api.model.documents.TransactionDocument;
import com.dlanfear.budget_retro_api.repository.TransactionRepository;
import com.dlanfear.budget_retro_api.validator.TransactionDraftValidator;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;
    private final TransactionDraftValidator transactionDraftValidator;

    @Autowired
    public TransactionService(TransactionRepository transactionRepository, TransactionMapper transactionMapper, TransactionDraftValidator transactionDraftValidator) {
        this.transactionRepository = transactionRepository;
        this.transactionMapper = transactionMapper;
        this.transactionDraftValidator = transactionDraftValidator;
    }

    /**
     * Saves all transactions to the database
     *
     * @param drafts The list of transactions to save as drafts
     * @return The saved transactions
     */
    public List<Transaction> saveTransactions(List<TransactionDraft> drafts) {
        log.info("Processing {} transactions", drafts.size());
        List<Transaction> transactions = drafts.stream()
                .map(transactionDraftValidator::validate)
                .map(transactionMapper::toTransaction)
                .toList();

        List<TransactionDocument> documents = new ArrayList<>();
        for (Transaction transaction : transactions) {
            TransactionDocument document = transactionMapper.toDocument(transaction);
            documents.add(document);
        }
        this.transactionRepository.saveTransactions(documents);
        return transactions;
    }

    /**
     * Retrieves all transactions in the database
     *
     * @return All transactions in the database
     */
    public List<Transaction> getAllTransactions() {
        log.debug("Fetching all transactions from the repository");
        try {
            List<QueryDocumentSnapshot> documents = this.transactionRepository.getAllTransactions();
            List<Transaction> transactions = new ArrayList<>();
            for (QueryDocumentSnapshot document : documents) {
                transactions.add(this.transactionMapper.toTransaction(document));
            }
            return transactions.stream().sorted(Comparator.comparing(Transaction::getDate)).toList();
        } catch (Exception e) {
            log.error("Error occurred while fetching all transactions", e);
            throw new RuntimeException("Error occurred while fetching all transactions", e);
        }
    }
}
