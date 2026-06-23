package edu.rutmiit.demo.bureaurest.graphql.types;

import java.time.LocalDate;

public record CreateBorrowerInputGql(
        String firstName,
        String lastName,
        String middleName,
        LocalDate birthDate,
        String region,
        String externalId
) {}
