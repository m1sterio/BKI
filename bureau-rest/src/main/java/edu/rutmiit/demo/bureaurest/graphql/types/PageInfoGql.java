package edu.rutmiit.demo.bureaurest.graphql.types;


public record PageInfoGql(
        int pageNumber,
        int pageSize,
        int totalPages,
        boolean last
) {}
