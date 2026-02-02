package com.charter.payment.creditservices.ui.backend.bl.reports.mapper;

import com.charter.payment.creditservices.ui.backend.api.model.ArchivedTransactionModel;
import com.charter.payment.creditservices.ui.backend.api.model.ArchivedTransactionsListViewModel;
import com.charter.payment.creditservices.ui.backend.api.model.CustomerIdentityModel;
import com.charter.payment.creditservices.ui.backend.api.model.TransactionExportModel;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentMethodIdentifier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ObjectUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static java.time.ZoneId.systemDefault;

@Slf4j
public class ArchivedTransactionViewSearchResultsReportMapper {
    public List<String> map(List<ArchivedTransactionsListViewModel> transactions) {
        List<String> results = new ArrayList<>();
        for (ArchivedTransactionsListViewModel transaction : transactions) {
            for (CustomerIdentityModel customer : transaction.getAllocations()) {
                try {

                    TransactionExportModel exportedTransaction = new TransactionExportModel();
                    exportedTransaction.setDivisionId(customer.getSpectrumCoreDivisionId());
                    exportedTransaction.setBillingAccountNumber(customer.getBillingAccountNumber());
                    exportedTransaction.setSpsTransId(transaction.getTransId());
                    exportedTransaction.setStatus(transaction.getStatus());
                    exportedTransaction.setBillerInstanceId(transaction.getBillerInstance());
                    exportedTransaction.setPaymentDate(transaction.getDate() != null ? LocalDate.ofInstant(transaction.getDate(), systemDefault()) : null);
                    exportedTransaction.setPaymentAmount(transaction.getAmount());
                    exportedTransaction.setPaymentMethodName(transaction.getHolderName());
                    exportedTransaction.setPaymentMethodType(transaction.getPaymentType());
                    exportedTransaction.setPaymentMethodLast4(transaction.getLastFour());
                    if(transaction.getToken() != null){
                        exportedTransaction.setCCAuthCode(transaction.getAuthCode());
                        exportedTransaction.setCCAuthToken(transaction.getToken());
                        exportedTransaction.setCCType(transaction.getPymtMethodType());
                    }
                    exportedTransaction.setChannel(transaction.getChannel());
                    exportedTransaction.setProviderRefTransId(transaction.getProviderRefTxnId());
                    exportedTransaction.setIdentityGuid(transaction.getIdentityGuid());
                    exportedTransaction.setPreferredUsername(transaction.getPreferredUsername());
                    exportedTransaction.setIpAddress(transaction.getIpAddress());
                    exportedTransaction.setDeviceFingerPrint(transaction.getDeviceFingerPrint());
                    exportedTransaction.setDeviceId(transaction.getDeviceId());
                    results.add(exportedTransaction.toString());

                    if(ObjectUtils.isEmpty(exportedTransaction.getPaymentMethodLast4())){
                        exportedTransaction.setPaymentMethodLast4("UNKNOWN");
                    }
                } catch (Exception e) {
                    TransactionExportModel exportedTransaction = new TransactionExportModel();

                    if (transaction.getTransId() != null) {
                        exportedTransaction.setSpsTransId(transaction.getTransId());
                        exportedTransaction.setDivisionId("EXPORT_FAILED");
                    } else {
                        exportedTransaction.setDivisionId("EXPORT_FAILED");
                    }
                    log.error("TransactionSearchResultsReportMapper failed to export transaction: {}", transaction, e);
                    results.add(exportedTransaction.toString());
                }
            }
        }
        return results;
    }
}
