package edu.rutmiit.demo.bureaurest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import edu.rutmiit.demo.creditapicontract.dto.BorrowerResponse;
import edu.rutmiit.demo.creditapicontract.dto.CreditRecordResponse;

@DgsComponent
public class CreditRecordBorrowerDataFetcher {

    @DgsData(parentType = "CreditRecord", field = "borrower")
    public BorrowerResponse borrower(DgsDataFetchingEnvironment dfe) {
        CreditRecordResponse record = dfe.getSource();
        return record.getBorrower();
    }
}
