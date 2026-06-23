package edu.rutmiit.demo.bureaurest.graphql.types;

import java.time.LocalDate;

public record CreateCreditRecordInputGql(
        String type,
        String amount,
        String currency,
        LocalDate eventDate,
        String creditorName,
        String status,
        String contractReference,
        String borrowerId,
        String description
) {}
