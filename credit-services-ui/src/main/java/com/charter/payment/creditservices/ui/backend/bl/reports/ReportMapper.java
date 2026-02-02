package com.charter.payment.creditservices.ui.backend.bl.reports;

import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.bl.reports.mapper.*;
import com.charter.payment.creditservices.ui.backend.bl.service.client.ReturnReasonCodeService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor // Acts as @Autowired constructor
public class ReportMapper {
    private final ReturnReasonCodeService reasonCodeService;

    public List<String> mapChargebackProcessedReport(List<PaymentExceptionTransactionModel> transactions, String chargebackFileId) {
        ChargebackProcessedReportMapper mapper = new ChargebackProcessedReportMapper();
        return mapper.map(transactions, chargebackFileId);
    }

    public List<String> mapTransactionSearchResultsReport(List<TransactionModel> transactions) {
        TransactionSearchResultsReportMapper mapper = new TransactionSearchResultsReportMapper();
        return mapper.map(transactions);
    }

    public List<String> mapArchivedTransactionSearchResultsReport(List<ArchivedTransactionModel> transactions) {
        ArchivedTransactionSearchResultsReportMapper mapper = new ArchivedTransactionSearchResultsReportMapper();
        return mapper.map(transactions);
    }
    public List<String> mapArchivedTransactionViewSearchResultsReport(List<ArchivedTransactionsListViewModel> transactions) {
        ArchivedTransactionViewSearchResultsReportMapper mapper = new ArchivedTransactionViewSearchResultsReportMapper();
        return mapper.map(transactions);
    }
    public List<String> mapChargebackSearchResultsReport(List<ChargebackTransactionModel> transactions) {
        ChargebackSearchResultsReportMapper mapper = new ChargebackSearchResultsReportMapper();
        return mapper.map(transactions);
    }
    public List<String> mapReturnSearchResultsReport(List<TransactionModel> transactions) {
        ReturnSearchResultsReportMapper mapper = new ReturnSearchResultsReportMapper();
        return mapper.map(transactions, reasonCodeService.getReturnReasons());
    }
}
