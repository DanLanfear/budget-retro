package com.dlanfear.budget_retro_api.model.csv;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.math.BigDecimal;


@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@JsonPropertyOrder({"date", "description", "amount", "category"})
public class TransactionImportRow {
    private String date;
    private String description;
    private BigDecimal amount;
    private String category;
}
