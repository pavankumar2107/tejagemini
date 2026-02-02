package com.charter.payment.creditservices.ui.backend.bl.reports.mapper;

import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentDepositType;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentMethodIdentifier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ObjectUtils;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class ArchivedTransactionSearchResultsReportMapper {
    public List<String> map(List<ArchivedTransactionModel> transactions) {

        List<String> results = new ArrayList<>();

        for (ArchivedTransactionModel row : transactions) {
            PaymentModel paymentTransaction = row.getPaymentTransaction();
            List<AllocationModel> allocations = paymentTransaction.getAllocations();
            for (AllocationModel allocation : allocations) {
                try{
                    TransactionExportModel exportedTransaction = new TransactionExportModel();

                    exportedTransaction.setDivisionId(allocation.getScDivId());
                    exportedTransaction.setBillingAccountNumber(allocation.getBan());
                    exportedTransaction.setBillerInstanceId(allocation.getBillerInstanceId());
                    exportedTransaction.setSpsTransId(paymentTransaction.getCpsTransId());
                    exportedTransaction.setPaymentAmount(paymentTransaction.getAmount());
                    exportedTransaction.setProviderRefTransId(paymentTransaction.getProviderRefTransId());

                    if(!ObjectUtils.isEmpty(paymentTransaction.getTimestamp())){
                        exportedTransaction.setPaymentDate(paymentTransaction.getTimestamp().atZone(ZoneOffset.UTC).toLocalDate());
                    }
                    if(!ObjectUtils.isEmpty(paymentTransaction.getAccountHolderName())){
                        exportedTransaction.setPaymentMethodName(paymentTransaction.getAccountHolderName().getCombinedName());
                    }
                    if(!ObjectUtils.isEmpty(paymentTransaction.getStatus())){
                        exportedTransaction.setStatus(paymentTransaction.getStatus().toString());
                    }
                    
                    exportedTransaction.setChannel(paymentTransaction.getPayment().getChannel());

                    if(!ObjectUtils.isEmpty(paymentTransaction.getPayment().getPaymentMethodIdentifier())){

                        exportedTransaction.setPaymentMethodType(paymentTransaction.getPayment().getPaymentMethodIdentifier().toString());
                        if(!ObjectUtils.isEmpty(paymentTransaction.getPayment().getPaymentMethodInfo())){
                            if (paymentTransaction.getPayment().getPaymentMethodIdentifier() == PaymentMethodIdentifier.CC) {
                                CreditCardModel cc = (CreditCardModel)paymentTransaction.getPayment().getPaymentMethodInfo();
        
                                exportedTransaction.setPaymentMethodLast4(cc.getCardLastFour());
                                exportedTransaction.setCCType(Optional.ofNullable(cc.getCardType()).map(Enum::toString).orElse(null));
                                
                                if(!ObjectUtils.isEmpty(cc.getCardAuth())) {
                                    exportedTransaction.setCCAuthCode(cc.getCardAuth().getAuthCode());
                                    exportedTransaction.setCCAuthToken(cc.getCardAuth().getAuthToken());
                                }
                            } else if (paymentTransaction.getPayment().getPaymentMethodIdentifier() == PaymentMethodIdentifier.EFT) {
                                ElectronicFundsTransferModel eft = (ElectronicFundsTransferModel)paymentTransaction.getPayment().getPaymentMethodInfo();
                                exportedTransaction.setPaymentMethodLast4(eft.getMaskedAccountNumber());
                            }
                        }
                    }

                    if(ObjectUtils.isEmpty(exportedTransaction.getPaymentMethodLast4())){
                        exportedTransaction.setPaymentMethodLast4("UNKNOWN");
                    }
                    if(!paymentTransaction.getPaymentOrigin().isEmpty()){
                        Map<String, String> paymentOrigin = paymentTransaction.getPaymentOrigin();
                        exportedTransaction.setIdentityGuid(paymentOrigin.get("identityGuid"));
                        exportedTransaction.setPreferredUsername(paymentOrigin.get("preferredUsername"));
                        exportedTransaction.setIpAddress(paymentOrigin.get("ipAddress"));
                        exportedTransaction.setDeviceFingerPrint(paymentOrigin.get("deviceFingerPrint"));
                        exportedTransaction.setDeviceId(paymentOrigin.get("deviceId"));
                    }

                    results.add(exportedTransaction.toString());
                } catch (Exception e) {
                    TransactionExportModel exportedTransaction = new TransactionExportModel();

                    if (paymentTransaction.getCpsTransId() != null) {
                        exportedTransaction.setSpsTransId(paymentTransaction.getCpsTransId());
                        exportedTransaction.setDivisionId("EXPORT_FAILED");
                    } else {
                        exportedTransaction.setDivisionId("EXPORT_FAILED");
                    }
                    log.error("TransactionSearchResultsReportMapper failed to export transaction: {}", row, e);
                    results.add(exportedTransaction.toString());
                }
            }
        }

        return results;
    }
}