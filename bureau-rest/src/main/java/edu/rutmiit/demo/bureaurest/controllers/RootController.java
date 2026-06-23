package edu.rutmiit.demo.bureaurest.controllers;

import org.springframework.hateoas.RepresentationModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api")
public class RootController {

    @GetMapping
    public RepresentationModel<?> getRoot() {
        RepresentationModel<?> root = new RepresentationModel<>();
        root.add(
                linkTo(methodOn(BorrowerController.class).getAllBorrowers(0, 20)).withRel("borrowers"),
                linkTo(methodOn(CreditRecordController.class).getAllCreditRecords(null, null, null, null, 0, 20))
                        .withRel("creditRecords")
        );
        return root;
    }
}
