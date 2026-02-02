package com.charter.payment.creditservices.ui.backend.bl.reports.mapper;

import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.BillerNotificationStatus;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentMethodIdentifier;
import lombok.extern.slf4j.Slf4j;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.util.ObjectUtils;

@Slf4j
public class ChargebackSearchResultsReportMapper {
    public List<String> map(List<ChargebackTransactionModel> chargebackTransactions) {

        List<String> results = new ArrayList<>();

        for(ChargebackTransactionModel row : chargebackTransactions) {
            PaymentModel paymentTransaction = row.getTransaction().getPaymentTransaction();
            List<AllocationModel> allocations = paymentTransaction.getAllocations();

            for (AllocationModel allocation : allocations) {
                try {
                    CreditCardChargebackModel ccChargeback = row.getChargeback();
                    ChargebackExportModel exportedChargeback = new ChargebackExportModel();

                    exportedChargeback.setDivisionId(allocation.getScDivId());
                    exportedChargeback.setBillingAccountNumber(allocation.getBan());
                    exportedChargeback.setBillerInstanceId(allocation.getBillerInstanceId());
                    exportedChargeback.setSpsTransId(paymentTransaction.getCpsTransId());
                    exportedChargeback.setProviderRefTransId(paymentTransaction.getProviderRefTransId());
                    exportedChargeback.setPaymentAmount(paymentTransaction.getAmount());

                    //Logic to populate billerNotificationStatus
                    for(AllocationModel chargebackAllocation: ccChargeback.getAllocations())
                    {
                      if(chargebackAllocation.equals(allocation)){
                          exportedChargeback.setBillerNotificationStatus(mapBillerNotificationStatus(chargebackAllocation.getBillerNotifications()));
                          break;
                      }
                      else{
                         exportedChargeback.setBillerNotificationStatus("NONE_SENT");
                      }
                    }

                    if(!ObjectUtils.isEmpty(ccChargeback)){
                        exportedChargeback.setSource(ccChargeback.getSource());
                        exportedChargeback.setSequenceNum(ccChargeback.getSequenceNumber());
                        exportedChargeback.setChargebackAmount(ccChargeback.getChargebackAmount());
                        exportedChargeback.setChargebackStatus(ccChargeback.getChargebackStatus());
                        exportedChargeback.setChargebackResult(ccChargeback.getChargebackResult());
                        exportedChargeback.setResponse(ccChargeback.getChargebackRepresentment());
                        BasicUserModel updatedBy = Optional.ofNullable(ccChargeback.getEvents()).map(events -> events.get(events.size() - 1).getUpdatedBy()).orElse(null);
                        if (updatedBy != null) {
                            exportedChargeback.setLastUpdatedBy('"' + updatedBy.getName().getCombinedName() + " / " + updatedBy.getUserId() + '"');
                        }
                        if(!ObjectUtils.isEmpty(ccChargeback.getChargebackInitiatedDate())){
                            exportedChargeback.setDateInitiated(ccChargeback.getChargebackInitiatedDate());
                        }
                        if(!ObjectUtils.isEmpty(ccChargeback.getResponseDueDate())){
                            exportedChargeback.setResponseDueDate(ccChargeback.getResponseDueDate());
                        }
                    }
                    
                    if(!ObjectUtils.isEmpty(paymentTransaction.getAccountHolderName())){
                        exportedChargeback.setPaymentMethodName(paymentTransaction.getAccountHolderName().getCombinedName());
                    }

                    if(!ObjectUtils.isEmpty(paymentTransaction.getPayment().getPaymentMethodIdentifier())){
                        exportedChargeback.setPaymentMethodType(paymentTransaction.getPayment().getPaymentMethodIdentifier().toString());

                        if (paymentTransaction.getPayment().getPaymentMethodIdentifier() == PaymentMethodIdentifier.CC) {
                            CreditCardModel cc = (CreditCardModel)paymentTransaction.getPayment().getPaymentMethodInfo();
                            exportedChargeback.setPaymentMethodLast4(cc.getCardLastFour());
                            if(!ObjectUtils.isEmpty(cc.getCardAuth())){
                                exportedChargeback.setCCAuthCode(cc.getCardAuth().getAuthCode());
                                exportedChargeback.setCCAuthToken(cc.getCardAuth().getAuthToken());
                            }
                            if(!ObjectUtils.isEmpty(cc.getCardType())){
                                exportedChargeback.setCCType(cc.getCardType().toString());
                            }
                            
                        } else if (paymentTransaction.getPayment().getPaymentMethodIdentifier() == PaymentMethodIdentifier.EFT) {
                            ElectronicFundsTransferModel eft = (ElectronicFundsTransferModel) paymentTransaction.getPayment().getPaymentMethodInfo();
                            exportedChargeback.setPaymentMethodLast4(eft.getMaskedAccountNumber());
                        } 
                    }

                    results.add(exportedChargeback.toString());
                } catch (Exception e) {
                    ChargebackExportModel exportedChargeback = new ChargebackExportModel();

                    if(!ObjectUtils.isEmpty(paymentTransaction.getCpsTransId())) {
                        exportedChargeback.setSpsTransId(paymentTransaction.getCpsTransId());
                    } 
                    exportedChargeback.setDivisionId("EXPORT_FAILED");
                    log.error("Failed to export transaction: {} ", row);
                    results.add(exportedChargeback.toString());
                }
            }
        }

        return results;
    }

    private String mapBillerNotificationStatus(List<BillerNotificationModel> billerNotifications) {

        if(ObjectUtils.isEmpty(billerNotifications))
        {
            return "NONE_SENT";
        }

        int notifiedCount = 0,
                pendingCount = 0,
                waitingCount = 0,
                billerNotificationCount = billerNotifications.size();

        for (BillerNotificationModel billerNotification: billerNotifications) {
            if(billerNotification.getBillerNotificationStatus().equals(BillerNotificationStatus.FAILED)){
                //If one of Notifications is in FAILED status,
                // then the notification status in the report is set to FAILURE
                return "FAILURE";
            }
            else if(billerNotification.getBillerNotificationStatus().equals(BillerNotificationStatus.NOTIFIED)) {
                notifiedCount++;
            }
            else if(billerNotification.getBillerNotificationStatus().equals(BillerNotificationStatus.PENDING)){
                pendingCount++;
            }
            else if(billerNotification.getBillerNotificationStatus().equals(BillerNotificationStatus.WAITING)){
                waitingCount++;
            }
        }

        if(pendingCount !=0) return "PENDING";
        else if(waitingCount !=0) return "WAITING";
        else if(billerNotificationCount == notifiedCount) return "SUCCESS";

        return "UNKNOWN/ERROR";
    }
}