package edu.rutmiit.demo.creditapicontract.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Relation(collectionRelation = "creditRecords", itemRelation = "creditRecord")
@Schema(description = "Запись кредитной истории")
public class CreditRecordResponse extends RepresentationModel<CreditRecordResponse> {

    private final Long id;
    private final String type;
    private final BigDecimal amount;
    private final String currency;
    private final LocalDate eventDate;
    private final String creditorName;
    private final String status;
    private final String contractReference;
    private final String description;
    private final BorrowerResponse borrower;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
}
