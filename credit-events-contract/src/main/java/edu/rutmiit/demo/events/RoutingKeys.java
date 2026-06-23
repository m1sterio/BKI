package edu.rutmiit.demo.events;

public final class RoutingKeys {

    private RoutingKeys() {}

    public static final String EXCHANGE = "credit.events";

    public static final String CREDIT_RECORD_CREATED = "credit.record.created";
    public static final String CREDIT_RECORD_UPDATED = "credit.record.updated";
    public static final String CREDIT_RECORD_DELETED = "credit.record.deleted";
    public static final String CREDIT_RECORD_ENRICHED = "credit.record.enriched";

    public static final String BORROWER_CREATED = "borrower.created";
    public static final String BORROWER_DELETED = "borrower.deleted";

    public static final String ALL_CREDIT_RECORD_EVENTS = "credit.record.*";
    public static final String ALL_BORROWER_EVENTS = "borrower.*";
    public static final String ALL_EVENTS = "#";
}
