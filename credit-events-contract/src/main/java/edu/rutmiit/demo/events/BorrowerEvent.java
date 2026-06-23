package edu.rutmiit.demo.events;


public sealed interface BorrowerEvent {

    record Created(
            Long borrowerId,
            String firstName,
            String lastName,
            String fullName,
            String region,
            String externalId
    ) implements BorrowerEvent {}

    record Deleted(
            Long borrowerId,
            String fullName,
            int deletedRecordsCount
    ) implements BorrowerEvent {}
}
