package edu.rutmiit.demo.creditapicontract.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Запрос на создание записи кредитной истории")
public record CreditRecordRequest(
        @NotBlank @Size(max = 50) String type,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotBlank @Size(min = 3, max = 3) String currency,
        @NotNull LocalDate eventDate,
        @NotBlank @Size(max = 200) String creditorName,
        @NotBlank @Size(max = 30) String status,
        @NotBlank @Size(max = 50) String contractReference,
        @NotNull Long borrowerId,
        @Size(max = 5000) String description
) {}
