package edu.rutmiit.demo.bureaurest.assemblers;

import edu.rutmiit.demo.creditapicontract.dto.BorrowerResponse;
import edu.rutmiit.demo.bureaurest.controllers.BorrowerController;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class BorrowerModelAssembler implements RepresentationModelAssembler<BorrowerResponse, EntityModel<BorrowerResponse>> {

    @Override
    public EntityModel<BorrowerResponse> toModel(BorrowerResponse borrower) {
        return EntityModel.of(borrower,
                linkTo(methodOn(BorrowerController.class).getBorrowerById(borrower.getId())).withSelfRel(),
                linkTo(methodOn(BorrowerController.class).getAllBorrowers(0, 20)).withRel("collection"),
                linkTo(methodOn(BorrowerController.class).getCreditRecordsByBorrower(borrower.getId(), 0, 20))
                        .withRel("creditRecords"));
    }
}
