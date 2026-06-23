package edu.rutmiit.demo.events;

import java.math.BigDecimal;
import java.time.LocalDate;

public sealed interface CreditRecordEvent {

    record Created(
            Long recordId,
            Long borrowerId,
            String borrowerFullName,
            String type,
            BigDecimal amount,
            String currency,
            LocalDate eventDate,
            String creditorName,
            String status,
            String contractReference
    ) implements CreditRecordEvent {}

    record Updated(
            Long recordId,
            String type,
            BigDecimal amount,
            String currency,
            LocalDate eventDate,
            String creditorName,
            String status,
            String contractReference
    ) implements CreditRecordEvent {}

    record Deleted(
            Long recordId,
            String contractReference
    ) implements CreditRecordEvent {}

    record Enriched(
            Long recordId,
            String contractReference,
            String riskLevel,
            BigDecimal recommendedLimit,
            double debtBurdenPercent,
            String severity
    ) implements CreditRecordEvent {}
}
