package edu.rutmiit.demo.bureaurest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import edu.rutmiit.demo.creditapicontract.dto.*;
import edu.rutmiit.demo.bureaurest.graphql.types.*;
import edu.rutmiit.demo.bureaurest.service.BorrowerService;

@DgsComponent
public class BorrowerDataFetcher {

    private final BorrowerService borrowerService;

    public BorrowerDataFetcher(BorrowerService borrowerService) {
        this.borrowerService = borrowerService;
    }

    @DgsQuery
    public BorrowerResponse borrower(@InputArgument String id) {
        return borrowerService.findById(Long.parseLong(id));
    }

    @DgsQuery
    public BorrowerConnectionGql borrowers(@InputArgument Integer page, @InputArgument Integer size) {
        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;
        PagedResponse<BorrowerResponse> paged = borrowerService.findAll(pageNum, pageSize);
        return new BorrowerConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(), paged.totalPages(), paged.last()),
                (int) paged.totalElements());
    }

    @DgsMutation
    public BorrowerResponse createBorrower(@InputArgument CreateBorrowerInputGql input) {
        return borrowerService.create(new BorrowerRequest(
                input.firstName(), input.lastName(), input.middleName(),
                input.birthDate(), input.region(), input.externalId()));
    }

    @DgsMutation
    public BorrowerResponse updateBorrower(@InputArgument String id, @InputArgument UpdateBorrowerInputGql input) {
        return borrowerService.update(Long.parseLong(id), new BorrowerRequest(
                input.firstName(), input.lastName(), input.middleName(),
                input.birthDate(), input.region(), input.externalId()));
    }

    @DgsMutation
    public boolean deleteBorrower(@InputArgument String id) {
        borrowerService.delete(Long.parseLong(id));
        return true;
    }
}
