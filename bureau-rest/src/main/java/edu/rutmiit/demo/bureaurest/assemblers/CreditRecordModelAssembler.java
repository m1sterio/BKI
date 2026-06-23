package edu.rutmiit.demo.bureaurest.assemblers;

import edu.rutmiit.demo.creditapicontract.dto.CreditRecordResponse;
import edu.rutmiit.demo.bureaurest.controllers.BorrowerController;
import edu.rutmiit.demo.bureaurest.controllers.CreditRecordController;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class CreditRecordModelAssembler implements RepresentationModelAssembler<CreditRecordResponse, EntityModel<CreditRecordResponse>> {

    @Override
    public EntityModel<CreditRecordResponse> toModel(CreditRecordResponse record) {
        EntityModel<CreditRecordResponse> model = EntityModel.of(record,
                linkTo(methodOn(CreditRecordController.class).getCreditRecordById(record.getId())).withSelfRel(),
                linkTo(methodOn(CreditRecordController.class).getAllCreditRecords(null, null, null, null, 0, 20))
                        .withRel("collection"));
        if (record.getBorrower() != null) {
            model.add(linkTo(methodOn(BorrowerController.class)
                    .getBorrowerById(record.getBorrower().getId())).withRel("borrower"));
        }
        return model;
    }
}
