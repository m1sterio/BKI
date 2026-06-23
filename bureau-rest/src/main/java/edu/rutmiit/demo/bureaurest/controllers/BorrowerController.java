package edu.rutmiit.demo.bureaurest.controllers;

import edu.rutmiit.demo.creditapicontract.dto.*;
import edu.rutmiit.demo.creditapicontract.endpoints.BorrowerApi;
import edu.rutmiit.demo.bureaurest.assemblers.BorrowerModelAssembler;
import edu.rutmiit.demo.bureaurest.assemblers.CreditRecordModelAssembler;
import edu.rutmiit.demo.bureaurest.service.BorrowerService;
import edu.rutmiit.demo.bureaurest.service.CreditRecordService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BorrowerController implements BorrowerApi {

    private final BorrowerService borrowerService;
    private final CreditRecordService creditRecordService;
    private final BorrowerModelAssembler borrowerAssembler;
    private final CreditRecordModelAssembler recordAssembler;
    private final PagedResourcesAssembler<BorrowerResponse> pagedBorrowers;
    private final PagedResourcesAssembler<CreditRecordResponse> pagedRecords;

    public BorrowerController(BorrowerService borrowerService,
                              CreditRecordService creditRecordService,
                              BorrowerModelAssembler borrowerAssembler,
                              CreditRecordModelAssembler recordAssembler,
                              PagedResourcesAssembler<BorrowerResponse> pagedBorrowers,
                              PagedResourcesAssembler<CreditRecordResponse> pagedRecords) {
        this.borrowerService = borrowerService;
        this.creditRecordService = creditRecordService;
        this.borrowerAssembler = borrowerAssembler;
        this.recordAssembler = recordAssembler;
        this.pagedBorrowers = pagedBorrowers;
        this.pagedRecords = pagedRecords;
    }

    @Override
    public PagedModel<EntityModel<BorrowerResponse>> getAllBorrowers(int page, int size) {
        PagedResponse<BorrowerResponse> paged = borrowerService.findAll(page, size);
        Page<BorrowerResponse> springPage = new PageImpl<>(
                paged.content(), PageRequest.of(paged.pageNumber(), paged.pageSize()), paged.totalElements());
        return pagedBorrowers.toModel(springPage, borrowerAssembler);
    }

    @Override
    public EntityModel<BorrowerResponse> getBorrowerById(Long id) {
        return borrowerAssembler.toModel(borrowerService.findById(id));
    }

    @Override
    public ResponseEntity<EntityModel<BorrowerResponse>> createBorrower(BorrowerRequest request) {
        EntityModel<BorrowerResponse> model = borrowerAssembler.toModel(borrowerService.create(request));
        return ResponseEntity.created(model.getRequiredLink("self").toUri()).body(model);
    }

    @Override
    public EntityModel<BorrowerResponse> updateBorrower(Long id, BorrowerRequest request) {
        return borrowerAssembler.toModel(borrowerService.update(id, request));
    }

    @Override
    public EntityModel<BorrowerResponse> patchBorrower(Long id, PatchBorrowerRequest request) {
        return borrowerAssembler.toModel(borrowerService.patch(id, request));
    }

    @Override
    public void deleteBorrower(Long id) {
        borrowerService.delete(id);
    }

    @Override
    public PagedModel<EntityModel<CreditRecordResponse>> getCreditRecordsByBorrower(Long id, int page, int size) {
        borrowerService.findById(id);
        PagedResponse<CreditRecordResponse> paged = creditRecordService.findAll(id, null, null, null, page, size);
        Page<CreditRecordResponse> springPage = new PageImpl<>(
                paged.content(), PageRequest.of(paged.pageNumber(), paged.pageSize()), paged.totalElements());
        return pagedRecords.toModel(springPage, recordAssembler);
    }
}
