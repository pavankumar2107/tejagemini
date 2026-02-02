package com.charter.payment.creditservices.ui.backend.bl.reports.searchresults;

import com.charter.payment.common.exception.ValidationException;
import com.charter.payment.creditservices.ui.backend.api.model.SearchParamsModel;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOps;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportGenerationStatus;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportMapper;
import com.charter.payment.creditservices.ui.backend.bl.reports.searchresults.async.SearchResultsReportAsync;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
public abstract class SearchResultsReport {
    protected final CreditServicesOps creditServicesOps;
    protected final ReportMapper reportMapper;
    protected final SearchResultsReportAsync asyncHandler;

    protected final String reportGenerationBasePath;
    protected final String reportGenerationTemporaryFileSuffix;

    public SearchResultsReport(CreditServicesOps creditServicesOps, ReportMapper reportMapper, SearchResultsReportAsync asyncHandler, CreditServicesUIBackendProperties properties) {
        this.creditServicesOps = creditServicesOps;
        this.reportMapper = reportMapper;
        this.asyncHandler = asyncHandler;
        this.reportGenerationBasePath = properties.getReportGenerationBasePath();
        this.reportGenerationTemporaryFileSuffix = properties.getReportGenerationTemporaryFileSuffix();
    }

    protected abstract String getReportPath(String searchIdentifier);
    protected void createReport(File processedFile, File temporaryFile, SearchParamsModel searchParams) {
        asyncHandler.createReport(processedFile, temporaryFile, searchParams);
    }

    public String startReportGeneration(SearchParamsModel searchParams) {
        String searchIdentifier = searchParams.getSearchIdentifier();

        if (this.checkReportStatus(searchIdentifier) == ReportGenerationStatus.IN_PROGRESS) {
            return searchIdentifier;
        }

        // prepare the filesystem (check it is writable)
        String path = this.getReportPath(searchIdentifier);
        log.info("START REPORT GENERATING: {} Export ({})", this.getClass().getSimpleName(), path);

        File processedFile = new File(path);
        File temporaryFile = prepareReportFileFlag(processedFile);

        if (temporaryFile == null) {
            return null;
        }

        createReport(processedFile, temporaryFile, searchParams);

        return searchIdentifier;
    }

    protected String getReportTemporaryPath(String searchIdentifier) {
        return this.getReportPath(searchIdentifier) + this.reportGenerationTemporaryFileSuffix;
    }

    public ReportGenerationStatus checkReportStatus(String searchIdentifier) {
        String processedPath = this.getReportPath(searchIdentifier);
        String temporaryPath = this.getReportTemporaryPath(searchIdentifier);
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

    public String getReport(String searchIdentifier) {
        String path = getReportPath(searchIdentifier);
        try {
            return FileUtils.readFileToString(new File(path), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new ValidationException("Unable to find report file: " + path);
        }
    }

    protected File prepareReportFileFlag(File processedFile) {
        try {
            File temporaryFile = new File(processedFile.getAbsolutePath() + this.reportGenerationTemporaryFileSuffix);
            FileUtils.touch(temporaryFile);
            return temporaryFile;
        } catch (IOException ex) {
            // an exception here will most likely be due to the file path not being writable
            return null;
        }
    }

    protected void buildCSVReport(File temporaryFile, File processedFile, String header, List<String> results) throws Exception {
        StringBuilder csv = new StringBuilder();
        csv.append(header).append("\r\n");

        for (String result : results) {
            csv.append(result).append("\r\n");
        }

        FileUtils.writeStringToFile(processedFile, csv.toString(), StandardCharsets.UTF_8);
        FileUtils.forceDelete(temporaryFile);
    }
}
