package com.dlanfear.budget_retro_api.validator;

import com.dlanfear.budget_retro_api.model.TransactionDraft;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class TransactionDraftValidator {

    /**
     * Validates a transaction draft and returns the normalized version of it
     *
     * @param draft the draft to validate
     * @return the validated and normalized transaction draft
     */
    public TransactionDraft validate(TransactionDraft draft) {
        if (draft == null) {
            throw new IllegalArgumentException("Transaction draft is required");
        }
        String description = normalize(draft.getDescription());
        String category = normalize(draft.getCategory());

        if (description == null) {
            throw new IllegalArgumentException("Description is required");
        }
        if (draft.getAmount() == null) {
            throw new IllegalArgumentException("Amount is required");
        }
        if (draft.getAmount().compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("Amount must not be zero");
        }
        if (draft.getDate() == null) {
            throw new IllegalArgumentException("Date is required");
        }

        draft.setDescription(description);
        draft.setCategory(category);
        return draft;
    }

    /**
     * trims a string value and sets it to null if it's empty
     *
     * @param value the value to normalize
     * @return the normalized string, or null if empty
     */
    private String normalize(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
