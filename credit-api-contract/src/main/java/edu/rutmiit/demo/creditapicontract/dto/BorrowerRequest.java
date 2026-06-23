package edu.rutmiit.demo.creditapicontract.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "Запрос на создание/обновление заёмщика")
public record BorrowerRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @Size(max = 100) String middleName,
        @NotNull LocalDate birthDate,
        @NotBlank @Size(max = 100) String region,
        @NotBlank @Size(max = 50) String externalId
) {}
