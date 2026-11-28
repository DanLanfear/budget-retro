package com.dlanfear.budget_retro_api.service;

import com.dlanfear.budget_retro_api.mapper.TransactionMapper;
import com.dlanfear.budget_retro_api.model.TransactionDraft;
import com.dlanfear.budget_retro_api.model.csv.TransactionImportRow;
import com.dlanfear.budget_retro_api.validator.TransactionDraftValidator;
import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Service
@Slf4j
public class TransactionImportService {

    private final TransactionMapper transactionMapper;
    private final TransactionDraftValidator transactionDraftValidator;

    @Autowired
    public TransactionImportService(TransactionMapper mapper, TransactionDraftValidator validator) {
        this.transactionMapper = mapper;
        this.transactionDraftValidator = validator;
    }

    /**
     * Produces a previewable list of transactions from the file
     *
     * @param file The file to process
     * @return the draft transactions as a list
     * @throws IOException on failure to read the file
     */
    public List<TransactionDraft> previewTransactions(MultipartFile file) throws IOException {
        List<TransactionImportRow> rows = parse(file);

        return rows.stream()
                .map(this::normalizeAndValidate)
                .toList();
    }

    /**
     * Parses a multipart file and extracts the rows from it
     *
     * @param file the file to read
     * @return the rows from the file
     * @throws IOException on failure to read the file
     */
    private List<TransactionImportRow> parse(MultipartFile file) throws IOException {
        try (InputStream inputStream = file.getInputStream()) {
            CsvMapper csvMapper = new CsvMapper();
            CsvSchema csvSchema = csvMapper.schemaFor(TransactionImportRow.class).withHeader().withColumnReordering(true);
            MappingIterator<TransactionImportRow> mappingIterator = csvMapper.readerFor(TransactionImportRow.class).with(csvSchema).readValues(inputStream);
            return mappingIterator.readAll();
        } catch (IOException e) {
            System.out.println("Error processing file: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Normalizes input and validates that data is present
     *
     * @param row the row to validate
     * @return a TransactionDraft object with the normalized values
     */
    private TransactionDraft normalizeAndValidate(TransactionImportRow row) {
        TransactionDraft draft = transactionMapper.toDraft(row);
        return transactionDraftValidator.validate(draft);
    }
}
