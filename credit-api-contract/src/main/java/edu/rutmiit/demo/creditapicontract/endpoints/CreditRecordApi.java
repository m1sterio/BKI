package edu.rutmiit.demo.creditapicontract.endpoints;

import edu.rutmiit.demo.creditapicontract.config.CreditApiContractConfig;
import edu.rutmiit.demo.creditapicontract.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "CreditRecords", description = "Записи кредитной истории")
@RequestMapping(value = "/api/credit-records", produces = MediaType.APPLICATION_JSON_VALUE)
public interface CreditRecordApi {

    @GetMapping("/{id}")
    EntityModel<CreditRecordResponse> getCreditRecordById(@PathVariable Long id);

    @GetMapping
    PagedModel<EntityModel<CreditRecordResponse>> getAllCreditRecords(
            @RequestParam(required = false) Long borrowerId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String creditorSearch,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    );

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<EntityModel<CreditRecordResponse>> createCreditRecord(@Valid @RequestBody CreditRecordRequest request);

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<CreditRecordResponse> updateCreditRecord(@PathVariable Long id, @Valid @RequestBody UpdateCreditRecordRequest request);

    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<CreditRecordResponse> patchCreditRecord(@PathVariable Long id, @Valid @RequestBody PatchCreditRecordRequest request);

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteCreditRecord(@PathVariable Long id);
}
