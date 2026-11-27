package com.dlanfear.budget_retro_api.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionDraft {
    private String description;
    private BigDecimal amount;
    private LocalDate date;
    private String category;
}
