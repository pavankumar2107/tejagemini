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
public class ReturnSearchResultsReportAsync extends SearchResultsReportAsync {
    @Autowired
    public ReturnSearchResultsReportAsync(CreditServicesOps creditServicesOps, ReportMapper reportMapper, CreditServicesUIBackendProperties properties) {
        super(creditServicesOps, reportMapper, properties);
    }

    @Async
    public void createReport(File processedFile, File temporaryFile, SearchParamsModel searchParams) {
        StringBuilder header = new StringBuilder();
        header
                .append("divisionId").append(',')
                .append("billingAccountNumber").append(',')
                .append("billerInstanceId").append(',')
                .append("spsTransId").append(',')
                .append("sequenceNumber").append(',')
                .append("returnDate").append(',')
                .append("forteReceivedDate").append(',')
                .append("returnAmount").append(',')
                .append("returnFee").append(',')
                .append("paymentMethodName").append(',')
                .append("paymentMethodType").append(',')
                .append("paymentMethodLast4").append(',')
                .append("reasonCode").append(',')
                .append("reasonCodeType").append(',')
                .append("reasonCodeDescription").append(',')
                .append("status").append(',');

        APIResponseContainerModel<SearchReturnModel<TransactionModel>> transactionsResults = creditServicesOps.retrieveReturns((ReturnSearchParamsModel) searchParams);
        List<String> mappedResults = reportMapper.mapReturnSearchResultsReport(transactionsResults.getBody().getRecords());

        try {
            buildCSVReport(temporaryFile, processedFile, header.toString(), mappedResults);
        } catch (Exception ex) {
            log.error("Caught exception during Return Search Results Export", ex);
            // this is an asynchronous method, so throwing an error will not propagate to the UI, and we do not have F&A in cs-backend
        }

        log.info("END REPORT GENERATING: Return Search Results ({})", processedFile);
    }
}
