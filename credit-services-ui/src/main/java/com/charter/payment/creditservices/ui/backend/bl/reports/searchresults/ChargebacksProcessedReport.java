package com.charter.payment.creditservices.ui.backend.bl.reports.searchresults;

import com.charter.payment.common.exception.ValidationException;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportGenerationStatus;
import com.charter.payment.creditservices.ui.backend.bl.reports.searchresults.async.ChargebacksProcessedReportAsync;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class ChargebacksProcessedReport {
    private final ChargebacksProcessedReportAsync asyncHandler;

    private final String reportGenerationBasePath;
    private final String reportGenerationTemporaryFileSuffix;

    @Autowired
    public ChargebacksProcessedReport(ChargebacksProcessedReportAsync asyncHandler, CreditServicesUIBackendProperties properties) {
        this.asyncHandler = asyncHandler;
        this.reportGenerationBasePath = properties.getReportGenerationBasePath();
        this.reportGenerationTemporaryFileSuffix = properties.getReportGenerationTemporaryFileSuffix();
    }

    private File prepareReportFileFlag(File processedFile) {
        try {
            File temporaryFile = new File(processedFile.getAbsolutePath() + this.reportGenerationTemporaryFileSuffix);
            FileUtils.touch(temporaryFile);
            return temporaryFile;
        } catch (IOException ex) {
            // an exception here will most likely be due to the file path not being writable
            return null;
        }
    }

    /* chargebacks */
    public String getChargebackProcessedReport(String chargebackFilename) {
        String path = getChargebackProcessedReportPath(chargebackFilename);
        try {
            return FileUtils.readFileToString(new File(path), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new ValidationException("Unable to find report file: " + path);
        }
    }

    public boolean checkChargebackProcessedReportExists(String chargebackFilename) {
        String path = this.getChargebackProcessedReportPath(chargebackFilename);
        File report = new File(path);
        return report.exists();
    }

    public ReportGenerationStatus checkChargebackProcessedReportStatus(String chargebackFilename) {
        String processedPath = this.getChargebackProcessedReportPath(chargebackFilename);
        String temporaryPath = this.getChargebackProcessedReportTemporaryPath(chargebackFilename);
        File processedFile = new File(processedPath);
        File temporaryFile = new File(temporaryPath);

        if (temporaryFile.exists()) {
            return ReportGenerationStatus.IN_PROGRESS;
        } else if (processedFile.exists()) {
            return ReportGenerationStatus.COMPLETED;
        } else {
            return ReportGenerationStatus.NOT_STARTED;
        }
    }

    public String getChargebackProcessedReportPath(String chargebackFilename) {
        return this.reportGenerationBasePath + "/chargebacks/" + chargebackFilename + "-processed.csv";
    }
    public String getChargebackProcessedReportTemporaryPath(String chargebackFilename) {
        return this.getChargebackProcessedReportPath(chargebackFilename) + this.reportGenerationTemporaryFileSuffix;
    }

    public boolean startChargebackProcessedReportGeneration(String chargebackFileId, String chargebackFilename) {

        if (this.checkChargebackProcessedReportStatus(chargebackFilename) == ReportGenerationStatus.IN_PROGRESS) {
            return true;
        }

        // prepare the filesystem (check it is writable)
        String path = this.getChargebackProcessedReportPath(chargebackFilename);
        log.info("START REPORT GENERATING: Chargebacks Processed ({})", path);

        File processedFile = new File(path);
        File temporaryFile = prepareReportFileFlag(processedFile);

        if (temporaryFile == null) {
            return false;
        }

        // call async
        buildChargebacksProcessedRecordCSVReport(processedFile, temporaryFile, chargebackFileId);

        return true;
    }

    public void buildChargebacksProcessedRecordCSVReport(File processedFile, File temporaryFile, String chargebackFileId) {
        asyncHandler.buildChargebacksProcessedRecordCSVReport(processedFile, temporaryFile, chargebackFileId);
    }
}
