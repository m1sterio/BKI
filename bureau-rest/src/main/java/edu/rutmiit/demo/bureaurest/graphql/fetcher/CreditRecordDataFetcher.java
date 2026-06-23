package edu.rutmiit.demo.bureaurest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import edu.rutmiit.demo.creditapicontract.dto.*;
import edu.rutmiit.demo.bureaurest.graphql.types.*;
import edu.rutmiit.demo.bureaurest.service.CreditRecordService;

import java.math.BigDecimal;

@DgsComponent
public class CreditRecordDataFetcher {

    private final CreditRecordService creditRecordService;

    public CreditRecordDataFetcher(CreditRecordService creditRecordService) {
        this.creditRecordService = creditRecordService;
    }

    @DgsQuery
    public CreditRecordResponse creditRecord(@InputArgument String id) {
        return creditRecordService.findById(Long.parseLong(id));
    }

    @DgsQuery
    public CreditRecordConnectionGql creditRecords(
            @InputArgument CreditRecordFilterGql filter,
            @InputArgument Integer page,
            @InputArgument Integer size) {
        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;
        Long borrowerId = null;
        String type = null;
        String status = null;
        String creditorSearch = null;
        if (filter != null) {
            borrowerId = filter.borrowerId() != null ? Long.parseLong(filter.borrowerId()) : null;
            type = filter.type();
            status = filter.status();
            creditorSearch = filter.creditorSearch();
        }
        PagedResponse<CreditRecordResponse> paged = creditRecordService.findAll(
                borrowerId, type, status, creditorSearch, pageNum, pageSize);
        return new CreditRecordConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(), paged.totalPages(), paged.last()),
                (int) paged.totalElements());
    }

    @DgsMutation
    public CreditRecordResponse createCreditRecord(@InputArgument CreateCreditRecordInputGql input) {
        return creditRecordService.create(new CreditRecordRequest(
                input.type(),
                new BigDecimal(input.amount()),
                input.currency(),
                input.eventDate(),
                input.creditorName(),
                input.status(),
                input.contractReference(),
                Long.parseLong(input.borrowerId()),
                input.description()
        ));
    }

    @DgsMutation
    public CreditRecordResponse updateCreditRecord(@InputArgument String id,
                                                   @InputArgument UpdateCreditRecordInputGql input) {
        return creditRecordService.update(Long.parseLong(id), new UpdateCreditRecordRequest(
                input.type(),
                new BigDecimal(input.amount()),
                input.currency(),
                input.eventDate(),
                input.creditorName(),
                input.status(),
                input.contractReference(),
                input.description()
        ));
    }

    @DgsMutation
    public boolean deleteCreditRecord(@InputArgument String id) {
        creditRecordService.delete(Long.parseLong(id));
        return true;
    }
}
