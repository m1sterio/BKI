package edu.rutmiit.demo.creditapicontract.endpoints;

import edu.rutmiit.demo.creditapicontract.dto.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Borrowers", description = "Заёмщики")
@RequestMapping(value = "/api/borrowers", produces = MediaType.APPLICATION_JSON_VALUE)
public interface BorrowerApi {

    @GetMapping
    PagedModel<EntityModel<BorrowerResponse>> getAllBorrowers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    );

    @GetMapping("/{id}")
    EntityModel<BorrowerResponse> getBorrowerById(@PathVariable Long id);

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<EntityModel<BorrowerResponse>> createBorrower(@Valid @RequestBody BorrowerRequest request);

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<BorrowerResponse> updateBorrower(@PathVariable Long id, @Valid @RequestBody BorrowerRequest request);

    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<BorrowerResponse> patchBorrower(@PathVariable Long id, @Valid @RequestBody PatchBorrowerRequest request);

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteBorrower(@PathVariable Long id);

    @GetMapping("/{id}/credit-records")
    PagedModel<EntityModel<CreditRecordResponse>> getCreditRecordsByBorrower(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    );
}
