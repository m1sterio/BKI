package edu.rutmiit.demo.bureaurest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import com.netflix.graphql.dgs.InputArgument;
import edu.rutmiit.demo.creditapicontract.dto.BorrowerResponse;
import edu.rutmiit.demo.creditapicontract.dto.CreditRecordResponse;
import edu.rutmiit.demo.creditapicontract.dto.PagedResponse;
import edu.rutmiit.demo.bureaurest.graphql.types.CreditRecordConnectionGql;
import edu.rutmiit.demo.bureaurest.graphql.types.PageInfoGql;
import edu.rutmiit.demo.bureaurest.service.CreditRecordService;

@DgsComponent
public class BorrowerRecordsDataFetcher {

    private final CreditRecordService creditRecordService;

    public BorrowerRecordsDataFetcher(CreditRecordService creditRecordService) {
        this.creditRecordService = creditRecordService;
    }

    @DgsData(parentType = "Borrower", field = "creditRecords")
    public CreditRecordConnectionGql creditRecords(DgsDataFetchingEnvironment dfe,
                                                   @InputArgument Integer page,
                                                   @InputArgument Integer size) {
        BorrowerResponse borrower = dfe.getSource();
        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;
        PagedResponse<CreditRecordResponse> paged = creditRecordService.findAll(
                borrower.getId(), null, null, null, pageNum, pageSize);
        return new CreditRecordConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(), paged.totalPages(), paged.last()),
                (int) paged.totalElements());
    }
}
