package com.dlanfear.budget_retro_api.mapper;

import com.dlanfear.budget_retro_api.model.Transaction;
import com.dlanfear.budget_retro_api.model.TransactionDraft;
import com.dlanfear.budget_retro_api.model.csv.TransactionImportRow;
import com.dlanfear.budget_retro_api.model.documents.TransactionDocument;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Component
public class TransactionMapper {

    /**
     * Converts an object from a CSV record to a draft object
     *
     * @param row The CSV record
     * @return A Transaction object
     */
    public TransactionDraft toDraft(TransactionImportRow row) {
        if (row == null) {
            return null;
        }
        // Turn date string in csv to localDate
        LocalDate date = null;
        if (row.getDate() != null) {
            try {
                date = LocalDate.parse(row.getDate().trim(), DateTimeFormatter.ofPattern("MM/dd/yyyy"));
            } catch (DateTimeParseException exception) {
                throw new IllegalArgumentException("Invalid date: " + row.getDate(), exception);
            }
        }
        return TransactionDraft.builder()
                .date(date)
                .description(row.getDescription())
                .amount(row.getAmount())
                .category(row.getCategory())
                .build();
    }

    public Transaction toTransaction(TransactionDraft draft) {
        return Transaction.builder()
                .description(draft.getDescription())
                .amount(draft.getAmount())
                .date(draft.getDate())
                .category(draft.getCategory())
                .build();
    }

    /**
     * Converts a firestore document to a Transaction object
     *
     * @param document The firestore object
     * @return A transaction object with the document data
     */
    public Transaction toTransaction(QueryDocumentSnapshot document) {
        Transaction transaction = new Transaction();
        transaction.setId(document.getId());
        transaction.setDescription(document.getString("description"));
        transaction.setAmount(BigDecimal.valueOf(document.getDouble("amount")));
        transaction.setDate(parseDate(document.getTimestamp("date")));
        transaction.setCategory(document.getString("category"));
        return transaction;
    }

    /**
     * Turns a transaction object into a document for the firestore
     *
     * @param transaction The transaction object for the domain
     * @return QueryDocumentSnapshot of the transaction object
     */
    public TransactionDocument toDocument(Transaction transaction) {
        if (transaction == null) {
            return null;
        }
        TransactionDocument document = new TransactionDocument();
        document.setId(transaction.getId());
        document.setDescription(transaction.getDescription());
        document.setAmount(transaction.getAmount().doubleValue());
        document.setDate(transaction.getTimestamp());
        document.setCategory(transaction.getCategory());
        return document;
    }

    /**
     * Parses a firestore timestamp to a LocalDate object
     *
     * @param timestamp The firestore timestamp from the document
     * @return The LocalDate object of the timestamp, or null if the timestamp is null
     */
    private static LocalDate parseDate(Timestamp timestamp) {
        if (timestamp == null) {
            return null;
        }
        return timestamp.toDate().toInstant().atZone(ZoneId.of("UTC")).toLocalDate();
    }
}
