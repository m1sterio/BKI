package edu.rutmiit.demo.bureaurest.graphql.types;

import edu.rutmiit.demo.creditapicontract.dto.CreditRecordResponse;

import java.util.List;


public record CreditRecordConnectionGql(
        List<CreditRecordResponse> content,
        PageInfoGql pageInfo,
        int totalElements
) {}
