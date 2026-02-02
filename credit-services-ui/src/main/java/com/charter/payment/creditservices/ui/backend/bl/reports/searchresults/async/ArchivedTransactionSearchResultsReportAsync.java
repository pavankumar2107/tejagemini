package com.charter.payment.creditservices.ui.backend.bl.reports.searchresults.async;

import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOps;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportMapper;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;

@Slf4j
@Component
public class ArchivedTransactionSearchResultsReportAsync extends SearchResultsReportAsync {

    private final Integer maxPageSize;

    @Autowired
    public ArchivedTransactionSearchResultsReportAsync(CreditServicesOps creditServicesOps, ReportMapper reportMapper, CreditServicesUIBackendProperties properties) {
        super(creditServicesOps, reportMapper, properties);
        this.maxPageSize = properties.getMaxPageSize();
    }

    @Async
    public void createReport(File processedFile, File temporaryFile, SearchParamsModel searchParams) {
        StringBuilder header = new StringBuilder();
        header
                .append("divisionId").append(',')
                .append("billingAccountNumber").append(',')
                .append("billerInstanceId").append(',')
                .append("spsTransId").append(',')
                .append("paymentDate").append(',')
                .append("paymentAmount").append(',')
                .append("paymentMethodName").append(',')
                .append("paymentMethodType").append(',')
                .append("paymentMethodLast4").append(',')

                .append("CCAuthCode").append(',')
                .append("CCAuthToken").append(',')
                .append("CCType").append(',')

                .append("status").append(',')
                .append("channel").append(',')
                .append("providerRefTxnId").append(',')
                .append("identityGuid").append(',')
                .append("preferredUsername").append(',')
                .append("ipAddress").append(',')
                .append("deviceFingerprint").append(',')
                .append("deviceId");

        APIResponseContainerModel<SearchReturnModel<ArchivedTransactionModel>> transactionsResults =
                creditServicesOps.retrieveArchivedTransactions((TransactionSearchParamsModel)searchParams, 1, this.maxPageSize);
        List<String> mappedResults = reportMapper.mapArchivedTransactionSearchResultsReport(transactionsResults.getBody().getRecords());

        try {
            buildCSVReport(temporaryFile, processedFile, header.toString(), mappedResults);
        } catch (Exception ex) {
            log.error("Caught exception during Archived Transaction Search Results Export", ex);
            // this is an asynchronous method, so throwing an error will not propagate to the UI, and we do not have F&A in cs-backend
        }

        log.info("END REPORT GENERATING: Transaction Search Results ({})", processedFile);
    }
}
