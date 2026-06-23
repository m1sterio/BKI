package edu.rutmiit.demo.bureaurest.controllers;

import edu.rutmiit.demo.creditapicontract.dto.*;
import edu.rutmiit.demo.creditapicontract.endpoints.CreditRecordApi;
import edu.rutmiit.demo.bureaurest.assemblers.CreditRecordModelAssembler;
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
public class CreditRecordController implements CreditRecordApi {

    private final CreditRecordService creditRecordService;
    private final CreditRecordModelAssembler assembler;
    private final PagedResourcesAssembler<CreditRecordResponse> pagedAssembler;

    public CreditRecordController(CreditRecordService creditRecordService,
                                  CreditRecordModelAssembler assembler,
                                  PagedResourcesAssembler<CreditRecordResponse> pagedAssembler) {
        this.creditRecordService = creditRecordService;
        this.assembler = assembler;
        this.pagedAssembler = pagedAssembler;
    }

    @Override
    public EntityModel<CreditRecordResponse> getCreditRecordById(Long id) {
        return assembler.toModel(creditRecordService.findById(id));
    }

    @Override
    public PagedModel<EntityModel<CreditRecordResponse>> getAllCreditRecords(
            Long borrowerId, String type, String status, String creditorSearch, int page, int size) {
        PagedResponse<CreditRecordResponse> paged = creditRecordService.findAll(
                borrowerId, type, status, creditorSearch, page, size);
        Page<CreditRecordResponse> springPage = new PageImpl<>(
                paged.content(),
                PageRequest.of(paged.pageNumber(), paged.pageSize()),
                paged.totalElements()
        );
        return pagedAssembler.toModel(springPage, assembler);
    }

    @Override
    public ResponseEntity<EntityModel<CreditRecordResponse>> createCreditRecord(CreditRecordRequest request) {
        CreditRecordResponse created = creditRecordService.create(request);
        EntityModel<CreditRecordResponse> model = assembler.toModel(created);
        return ResponseEntity.created(model.getRequiredLink("self").toUri()).body(model);
    }

    @Override
    public EntityModel<CreditRecordResponse> updateCreditRecord(Long id, UpdateCreditRecordRequest request) {
        return assembler.toModel(creditRecordService.update(id, request));
    }

    @Override
    public EntityModel<CreditRecordResponse> patchCreditRecord(Long id, PatchCreditRecordRequest request) {
        return assembler.toModel(creditRecordService.patch(id, request));
    }

    @Override
    public void deleteCreditRecord(Long id) {
        creditRecordService.delete(id);
    }
}
