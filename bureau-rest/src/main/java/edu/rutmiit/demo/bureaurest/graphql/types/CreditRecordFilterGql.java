package edu.rutmiit.demo.bureaurest.graphql.types;

public record CreditRecordFilterGql(
        String borrowerId,
        String type,
        String status,
        String creditorSearch
) {}
