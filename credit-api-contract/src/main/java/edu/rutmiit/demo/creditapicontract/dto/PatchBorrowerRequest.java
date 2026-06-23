package edu.rutmiit.demo.creditapicontract.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record PatchBorrowerRequest(
        @Size(max = 100) String firstName,
        @Size(max = 100) String lastName,
        @Size(max = 100) String middleName,
        LocalDate birthDate,
        @Size(max = 100) String region,
        @Size(max = 50) String externalId
) {}
