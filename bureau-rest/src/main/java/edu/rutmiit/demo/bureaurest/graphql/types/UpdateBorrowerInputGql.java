package edu.rutmiit.demo.bureaurest.graphql.types;

import java.time.LocalDate;

public record UpdateBorrowerInputGql(
        String firstName,
        String lastName,
        String middleName,
        LocalDate birthDate,
        String region,
        String externalId
) {}
