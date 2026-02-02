package com.charter.payment.creditservices.ui.backend.bl.reports.searchresults.async;

import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOps;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportMapper;
import com.charter.payment.creditservices.ui.backend.bl.reports.searchresults.async.SearchResultsReportAsync;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@Component
public class ChargebacksProcessedReportAsync {
    protected final CreditServicesOps creditServicesOps;
    protected final ReportMapper reportMapper;

    protected final String reportGenerationBasePath;
    protected final String reportGenerationTemporaryFileSuffix;

    @Autowired
    public ChargebacksProcessedReportAsync(CreditServicesOps creditServicesOps, ReportMapper reportMapper, CreditServicesUIBackendProperties properties) {
        this.creditServicesOps = creditServicesOps;
        this.reportMapper = reportMapper;
        this.reportGenerationBasePath = properties.getReportGenerationBasePath();
        this.reportGenerationTemporaryFileSuffix = properties.getReportGenerationTemporaryFileSuffix();
    }

    @Async
    public void buildChargebacksProcessedRecordCSVReport(File processedFile, File temporaryFile, String chargebackFileId) {
        StringBuilder header = new StringBuilder();
        header
                .append("source").append(',')
                .append("type").append(',')
                .append("status").append(',')
                .append("result").append(',')
                .append("paymentExceptionId").append(',')
                .append("eventId").append(',')
                .append("eventType").append(',')
                .append("authTransactionId").append(',')
                .append("depositTransactionId").append(',')
                .append("divisionId").append(',')
                .append("billingAccountNumber").append(',')
                .append("biller").append(',')
                .append("cardLast4").append(',')
                .append("amount").append(',')
                .append("originalDepositAmount").append(',')
                .append("sequenceNumber").append(',')
                .append("exceptionDate").append(',')
                .append("depositDate").append(',')
                .append("reasonCode");

        List<PaymentExceptionTransactionModel> results = creditServicesOps.getPaymentExceptionTransactionsByChargebackFileId(chargebackFileId);
        List<String> mappedResults = reportMapper.mapChargebackProcessedReport(results, chargebackFileId);

        try {
            buildCSVReport(temporaryFile, processedFile, header.toString(), mappedResults);
        } catch (Exception ex) {
            log.error("Caught exception during Chargebacks Processed Export", ex);
            // suppress
            // this is an asynchronous method, so throwing an error will not propagate to the UI, and we do not have F&A in cs-backend
        }

        log.info("END REPORT GENERATING: Chargebacks Processed ({})", processedFile);
    }

    private void buildCSVReport(File temporaryFile, File processedFile, String header, List<String> results) throws Exception {
        StringBuilder csv = new StringBuilder();
        csv.append(header).append("\r\n");

        for (String result : results) {
            csv.append(result).append("\r\n");
        }

        FileUtils.writeStringToFile(processedFile, csv.toString(), StandardCharsets.UTF_8);
        FileUtils.forceDelete(temporaryFile);
    }
}
