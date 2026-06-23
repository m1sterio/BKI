package edu.rutmiit.demo.creditapicontract.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PatchCreditRecordRequest(
        @Size(max = 50) String type,
        @DecimalMin("0.01") BigDecimal amount,
        @Size(min = 3, max = 3) String currency,
        LocalDate eventDate,
        @Size(max = 200) String creditorName,
        @Size(max = 30) String status,
        @Size(max = 50) String contractReference,
        @Size(max = 5000) String description
) {}
