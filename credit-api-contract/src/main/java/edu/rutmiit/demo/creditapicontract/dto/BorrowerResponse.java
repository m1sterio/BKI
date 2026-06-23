package edu.rutmiit.demo.creditapicontract.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDate;

@Getter
@Builder(toBuilder = true)
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Relation(collectionRelation = "borrowers", itemRelation = "borrower")
@Schema(description = "Заёмщик")
public class BorrowerResponse extends RepresentationModel<BorrowerResponse> {

    private final Long id;
    private final String firstName;
    private final String lastName;
    private final String middleName;
    private final String fullName;
    private final LocalDate birthDate;
    private final String region;
    private final String externalId;
    private final Integer recordsCount;
}
