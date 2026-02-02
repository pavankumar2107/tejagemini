package com.charter.payment.creditservices.ui.backend.bl.reports.mapper;

import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ReturnType;
import lombok.extern.slf4j.Slf4j;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.util.ObjectUtils;

@Slf4j
public class ReturnSearchResultsReportMapper {
    public List<String> map(List<TransactionModel> transactions, Map<String, EFTReturnReasonCodeModel> reasonCodes) {

        List<String> results = new ArrayList<>();

        for (TransactionModel row : transactions) {
            PaymentModel paymentTransaction = row.getPaymentTransaction();
            List<AllocationModel> allocations = paymentTransaction.getAllocations();            

            for (AllocationModel allocation : allocations) {

                try {
                    ElectronicFundsTransferModel eft = (ElectronicFundsTransferModel) paymentTransaction.getPayment().getPaymentMethodInfo();
                    ElectronicFundsTransferReturnModel eftReturn = eft.getEFTReturn();
                    String reasonCode = eftReturn.getReturnReasonCode();
                    EFTReturnReasonCodeModel reasonCodeModel = reasonCodes.get(reasonCode);

                    ReturnExportModel exportedReturn = new ReturnExportModel();

                    exportedReturn.setDivisionId(allocation.getScDivId());
                    exportedReturn.setBillingAccountNumber(allocation.getBan());
                    exportedReturn.setBillerInstanceId(allocation.getBillerInstanceId());
                    exportedReturn.setSpsTransId(paymentTransaction.getCpsTransId());
                    exportedReturn.setSequenceNumber(eftReturn.getSequenceNumber());
                    exportedReturn.setReturnAmount(eftReturn.getReturnAmount());
                    exportedReturn.setReturnFee(eftReturn.getReturnFee());

                    if(!ObjectUtils.isEmpty(eftReturn.getReturnTimestamp())){
                        exportedReturn.setReturnDate(eftReturn.getReturnTimestamp().atZone(ZoneOffset.UTC).toLocalDate());
                    }
                    if(!ObjectUtils.isEmpty(eftReturn.getForteReturnTimestamp())) {
                        exportedReturn.setForteReceivedDate(eftReturn.getForteReturnTimestamp().atZone(ZoneOffset.UTC).toLocalDate().toString());
                    } 
                    else {
                        //Check if Admin or NSF return and populate with corresponding value
                        if(ObjectUtils.nullSafeEquals(eftReturn.getReturnType(),ReturnType.ADMIN)
                             || ObjectUtils.nullSafeEquals(eftReturn.getReturnType(), ReturnType.ADMIN_FEE)) {
                            exportedReturn.setForteReceivedDate("N/A");
                        }
                        else {
                            exportedReturn.setForteReceivedDate("Not Yet Received");
                        }
                    }

                    if (!ObjectUtils.isEmpty(paymentTransaction.getAccountHolderName())){
                        exportedReturn.setPaymentMethodName(paymentTransaction.getAccountHolderName().getCombinedName());
                    }
                    if(!ObjectUtils.isEmpty(paymentTransaction.getPayment().getPaymentMethodIdentifier())){
                        exportedReturn.setPaymentMethodType(paymentTransaction.getPayment().getPaymentMethodIdentifier().toString());
                    }

                    exportedReturn.setPaymentMethodLast4(eft.getMaskedAccountNumber());
                    exportedReturn.setReasonCode(reasonCode);
                    exportedReturn.setReasonCodeDescription(ObjectUtils.isEmpty(reasonCodeModel) ? null : reasonCodeModel.getValue());
                    exportedReturn.setReasonCodeType(eftReturn.getReturnType());
                    exportedReturn.setStatus(eftReturn.getReturnStatus());

                    results.add(exportedReturn.toString());
                } catch (Exception e) {
                    ReturnExportModel exportedReturn = new ReturnExportModel();

                    if(!ObjectUtils.isEmpty(paymentTransaction.getCpsTransId())) {
                        exportedReturn.setSpsTransId(paymentTransaction.getCpsTransId());
                    }
                    exportedReturn.setDivisionId("EXPORT_FAILED");
                    log.error("Failed to export transaction: {} ", row);
                    results.add(exportedReturn.toString());
                }
            }
        }

        return results;
    }
}