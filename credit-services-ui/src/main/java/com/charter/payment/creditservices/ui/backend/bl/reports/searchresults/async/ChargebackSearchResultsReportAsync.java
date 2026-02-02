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
public class ChargebackSearchResultsReportAsync extends SearchResultsReportAsync {
    @Autowired
    public ChargebackSearchResultsReportAsync(CreditServicesOps creditServicesOps, ReportMapper reportMapper, CreditServicesUIBackendProperties properties) {
        super(creditServicesOps, reportMapper, properties);
    }

    @Async
    public void createReport(File processedFile, File temporaryFile, SearchParamsModel searchParams) {
        StringBuilder header = new StringBuilder();
        header
                .append("source").append(',')
                .append("divisionId").append(',')
                .append("billingAccountNumber").append(',')
                .append("billerInstanceId").append(',')
                .append("billerNotificationStatus").append(',')
                .append("spsTransId").append(',')
                .append("sequenceNum").append(',')
                .append("dateInitiated").append(',')
                .append("responseDueDate").append(',')
                .append("chargebackAmount").append(',')
                .append("paymentAmount").append(',')
                .append("paymentMethodName").append(',')
                .append("paymentMethodType").append(',')
                .append("paymentMethodLast4").append(',')

                .append("CCAuthCode").append(',')
                .append("CCAuthToken").append(',')
                .append("CCType").append(',')

                .append("chargebackStatus").append(',')
                .append("chargebackResult").append(',')
                .append("response").append(',')
                .append("providerRefTransId").append(',')
                .append("lastUpdatedBy");

        APIResponseContainerModel<SearchReturnModel<ChargebackTransactionModel>> chargebackTransactionResults = creditServicesOps.retrieveChargebacks((ChargebackSearchParamsModel)searchParams, 1,50);
        List<String> mappedResults = reportMapper.mapChargebackSearchResultsReport(chargebackTransactionResults.getBody().getRecords());

        try {
            buildCSVReport(temporaryFile, processedFile, header.toString(), mappedResults);
        } catch (Exception ex) {
            log.error("Caught exception during Chargeback Search Results Export", ex);
            // this is an asynchronous method, so throwing an error will not propagate to the UI, and we do not have F&A in cs-backend
        }

        log.info("END REPORT GENERATING: Chargeback Search Results ({})", processedFile);
    }
}
