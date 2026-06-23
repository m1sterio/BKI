package edu.rutmiit.demo.bureaurest.graphql.types;

import edu.rutmiit.demo.creditapicontract.dto.BorrowerResponse;

import java.util.List;


public record BorrowerConnectionGql(
        List<BorrowerResponse> content,
        PageInfoGql pageInfo,
        int totalElements
) {}
