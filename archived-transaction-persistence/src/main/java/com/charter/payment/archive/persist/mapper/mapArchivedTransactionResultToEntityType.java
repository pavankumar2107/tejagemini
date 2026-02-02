package com.charter.payment.archive.persist.mapper;

import com.charter.payment.archive.persist.domain.ArchivedFDPOTPRecurringTransaction;
import com.charter.payment.archive.persist.domain.ArchivedFDPOTPTransaction;
import com.charter.payment.archive.persist.domain.ArchivedRecurringTransaction;
import com.charter.payment.archive.persist.domain.FDPOTPCompositeID;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class mapArchivedTransactionResultToEntityType {
    /**
     * These indexes represent the column and position of the results from the archive transaction search query.
     * If the query results are ever changed, this will need to be updated as well.
     */
    public static final int TRANSACTION_ID = 0;
    public static final int PROVIDER_REF_TXN_ID = 1;
    public static final int STATUS = 2;
    public static final int CHANNEL = 3;
    public static final int SOURCE_ID = 7;
    public static final int SOURCE = 8;
    public static final int SPM_ID = 9;
    public static final int PAYMENT_METHOD = 10;
    public static final int PAYMENT_TYPE = 11;
    public static final int PAYMENT_METHOD_TYPE = 12;
    public static final int FIRST_SIX = 13;
    public static final int LAST_FOUR = 14;
    public static final int EXPIRY_MONTH = 15;
    public static final int EXPIRY_YEAR = 16;
    public static final int HOLDER_NAME = 17;
    public static final int POSTING_STATUS = 18;
    public static final int RESPONSE_CODE = 21;
    public static final int PROVIDER_RESPONSE_CODE = 22;
    public static final int REASON_TEXT = 23;
    public static final int RECEIPT_TIMESTAMP = 24;
    public static final int TRANSACTION_DATE = 25;
    public static final int PROCESSED_TIMESTAMP = 26;
    public static final int IS_PREPAID = 35;
    public static final int IS_RELOADABLE_CARD = 36;
    public static final int IS_PINLESS_DEBIT = 37;
    public static final int ENHANCED_PROCESSING = 38;
    public static final int HAS_RETURN = 39;
    public static final int HAS_CHARGEBACK = 40;
    public static final int HAS_REFUND = 41;
    public static final int HAS_MISAPPLIED = 42;
    public static final int CONTENT_FILENAME = 45;
    public static final int TOKEN = 46;
    public static final int ACCOUNT_NUMBER = 47;
    public static final int ROUTING_NUMBER = 48;
    public static final int BILLING_ACCOUNT_NUM_DIV_ID = 50;
    public static final int PYMT_ALLOCATION_ID = 55;
    public static final int AMOUNT = 57;
    public static final int BILLING_ACCOUNT_NUMBER = 59;
    public static final int DIV_ID = 60;
    public static final int CVV_RESPONSE_CODE = 63;
    public static final int AVS_RESPONSE_CODE = 64;
    public static final int ORIGIN_DEVICE_ID = 69;
    public static final int IP_ADDRESS = 70;
    public static final int DEVICE_FINGERPRINT = 71;
    public static final int PREFERRED_USERNAME = 72;
    public static final int IDENTITY_GUID = 73;

    public static List<ArchivedRecurringTransaction> mapArchivedRecurringTransactionResultToEntityType(List<Object[]> data){
        return data.stream().map(
                result -> {
                    ArchivedRecurringTransaction archivedRecurringTransaction = new ArchivedRecurringTransaction();

                    archivedRecurringTransaction.setTransactionId((nullCheckToString(result[TRANSACTION_ID])));
                    archivedRecurringTransaction.setSourceId((nullCheckToString(result[SOURCE_ID])));
                    archivedRecurringTransaction.setSource((nullCheckToString(result[SOURCE])));
                    if( result[SPM_ID] != null ) archivedRecurringTransaction.setSpmId(((BigDecimal) result[SPM_ID]).toBigInteger().intValue());
                    archivedRecurringTransaction.setPaymentMethod((nullCheckToString(result[PAYMENT_METHOD])));
                    archivedRecurringTransaction.setPaymentType((nullCheckToString(result[PAYMENT_TYPE])));
                    archivedRecurringTransaction.setPaymentMethodType((nullCheckToString(result[PAYMENT_METHOD_TYPE])));
                    archivedRecurringTransaction.setFirstSix((nullCheckToString(result[FIRST_SIX])));
                    archivedRecurringTransaction.setLastFour((nullCheckToString(result[LAST_FOUR])));
                    archivedRecurringTransaction.setExpiryMonth((nullCheckToString(result[EXPIRY_MONTH])));
                    archivedRecurringTransaction.setExpiryYear((nullCheckToString(result[EXPIRY_YEAR])));
                    archivedRecurringTransaction.setHolderName((nullCheckToString(result[HOLDER_NAME])));
                    archivedRecurringTransaction.setPostingStatus((nullCheckToString(result[POSTING_STATUS])));
                    archivedRecurringTransaction.setResponseCode((nullCheckToString(result[RESPONSE_CODE])));
                    archivedRecurringTransaction.setProviderResponseCode((nullCheckToString(result[PROVIDER_RESPONSE_CODE])));
                    archivedRecurringTransaction.setReasonText((nullCheckToString(result[REASON_TEXT])));

                    if( result[RECEIPT_TIMESTAMP] != null ) archivedRecurringTransaction.setReceiptTimestamp(((Timestamp) result[RECEIPT_TIMESTAMP]).toInstant());
                    if( result[TRANSACTION_DATE] != null ) archivedRecurringTransaction.setTransactionDate(((Timestamp) result[TRANSACTION_DATE]).toInstant());
                    if( result[PROCESSED_TIMESTAMP] != null ) archivedRecurringTransaction.setProcessedTimestamp(((Timestamp) result[PROCESSED_TIMESTAMP]).toInstant());

                    if( result[IS_PREPAID] != null ) archivedRecurringTransaction.setIsPrePaid((convertToBoolean(result[IS_PREPAID])));
                    if( result[IS_RELOADABLE_CARD] != null ) archivedRecurringTransaction.setIsReloadableCard((convertToBoolean(result[IS_RELOADABLE_CARD])));
                    if( result[IS_PINLESS_DEBIT] != null ) archivedRecurringTransaction.setIsPinlessDebit((convertToBoolean(result[IS_PINLESS_DEBIT])));

                    archivedRecurringTransaction.setEnhancedProcessing((nullCheckToString(result[ENHANCED_PROCESSING])));

                    archivedRecurringTransaction.setHasReturn((nullCheckToString(result[HAS_RETURN])).equalsIgnoreCase("Y"));
                    if( result[HAS_CHARGEBACK] != null ) archivedRecurringTransaction.setHasChargebacks(((nullCheckToString(result[HAS_CHARGEBACK])).equalsIgnoreCase("Y")));
                    if( result[HAS_REFUND] != null ) archivedRecurringTransaction.setHasRefunds(((nullCheckToString(result[HAS_REFUND])).equalsIgnoreCase("Y")));
                    if( result[HAS_MISAPPLIED] != null ) archivedRecurringTransaction.setHasMisapplied(((nullCheckToString(result[HAS_MISAPPLIED])).equalsIgnoreCase("Y")));

                    archivedRecurringTransaction.setContentFileName((nullCheckToString(result[CONTENT_FILENAME])));

                    archivedRecurringTransaction.setToken((nullCheckToString(result[TOKEN])));
                    archivedRecurringTransaction.setAccountNumber((nullCheckToString(result[ACCOUNT_NUMBER])));
                    archivedRecurringTransaction.setRoutingNumber((nullCheckToString(result[ROUTING_NUMBER])));
                    archivedRecurringTransaction.setAccountNumberSpcDivisionId((nullCheckToString(result[BILLING_ACCOUNT_NUM_DIV_ID])));

                    archivedRecurringTransaction.setAmount((BigDecimal) result[AMOUNT]);
                    archivedRecurringTransaction.setBillingAccountNumber((nullCheckToString(result[BILLING_ACCOUNT_NUMBER])));
                    archivedRecurringTransaction.setDivisionId((nullCheckToString(result[DIV_ID])));

                    archivedRecurringTransaction.setCvvResponseCode((nullCheckToString(result[CVV_RESPONSE_CODE])));
                    archivedRecurringTransaction.setAvsResponseCode((nullCheckToString(result[AVS_RESPONSE_CODE])));

                    return archivedRecurringTransaction;
                }
        ).collect(Collectors.toList());
    }

    public static List<ArchivedFDPOTPRecurringTransaction> mapArchivedPaymentTransactionResultToEntityType(List<Object[]> data){
        long position = 0;
        List<ArchivedFDPOTPRecurringTransaction> results = new ArrayList<ArchivedFDPOTPRecurringTransaction>();

        for (Object[] result : data) {
            ArchivedFDPOTPRecurringTransaction archivedFDPOTPRecurringTransaction = new ArchivedFDPOTPRecurringTransaction();

            archivedFDPOTPRecurringTransaction.setInternal_id(position);
            position++;

            archivedFDPOTPRecurringTransaction.setTransactionId((nullCheckToString(result[TRANSACTION_ID])));
            if( result[PYMT_ALLOCATION_ID] != null )
                archivedFDPOTPRecurringTransaction.setPaymentAllocationId(((BigDecimal) result[PYMT_ALLOCATION_ID]).longValue());
            archivedFDPOTPRecurringTransaction.setProviderRefTransactionId((nullCheckToString(result[PROVIDER_REF_TXN_ID])));
            archivedFDPOTPRecurringTransaction.setStatus((nullCheckToString(result[STATUS])));
            archivedFDPOTPRecurringTransaction.setSourceId((nullCheckToString(result[SOURCE_ID])));
            archivedFDPOTPRecurringTransaction.setSource((nullCheckToString(result[SOURCE])));
            archivedFDPOTPRecurringTransaction.setChannel((nullCheckToString(result[CHANNEL])));
            if (result[SPM_ID] != null)
                archivedFDPOTPRecurringTransaction.setSpmId(((BigDecimal) result[SPM_ID]).toBigInteger().intValue());
            archivedFDPOTPRecurringTransaction.setPaymentMethod((nullCheckToString(result[PAYMENT_METHOD])));
            archivedFDPOTPRecurringTransaction.setPaymentType((nullCheckToString(result[PAYMENT_TYPE])));
            archivedFDPOTPRecurringTransaction.setPaymentMethodType((nullCheckToString(result[PAYMENT_METHOD_TYPE])));
            archivedFDPOTPRecurringTransaction.setFirstSix((nullCheckToString(result[FIRST_SIX])));
            archivedFDPOTPRecurringTransaction.setLastFour((nullCheckToString(result[LAST_FOUR])));
            archivedFDPOTPRecurringTransaction.setExpiryMonth((nullCheckToString(result[EXPIRY_MONTH])));
            archivedFDPOTPRecurringTransaction.setExpiryYear((nullCheckToString(result[EXPIRY_YEAR])));
            archivedFDPOTPRecurringTransaction.setHolderName((nullCheckToString(result[HOLDER_NAME])));
            archivedFDPOTPRecurringTransaction.setPostingStatus((nullCheckToString(result[POSTING_STATUS])));
            archivedFDPOTPRecurringTransaction.setResponseCode((nullCheckToString(result[RESPONSE_CODE])));
            archivedFDPOTPRecurringTransaction.setProviderResponseCode((nullCheckToString(result[PROVIDER_RESPONSE_CODE])));
            archivedFDPOTPRecurringTransaction.setReasonText((nullCheckToString(result[REASON_TEXT])));

            if (result[RECEIPT_TIMESTAMP] != null)
                archivedFDPOTPRecurringTransaction.setReceiptTimestamp(((Timestamp) result[RECEIPT_TIMESTAMP]).toInstant());
            if (result[TRANSACTION_DATE] != null)
                archivedFDPOTPRecurringTransaction.setTransactionDate(((Timestamp) result[TRANSACTION_DATE]).toInstant());
            if (result[PROCESSED_TIMESTAMP] != null)
                archivedFDPOTPRecurringTransaction.setProcessedTimestamp(((Timestamp) result[PROCESSED_TIMESTAMP]).toInstant());

            if (result[IS_PREPAID] != null)
                archivedFDPOTPRecurringTransaction.setIsPrePaid(convertToBoolean(result[IS_PREPAID]));
            if (result[IS_RELOADABLE_CARD] != null)
                archivedFDPOTPRecurringTransaction.setIsReloadableCard(convertToBoolean(result[IS_RELOADABLE_CARD]));
            if (result[IS_PINLESS_DEBIT] != null)
                archivedFDPOTPRecurringTransaction.setIsPinlessDebit(convertToBoolean(result[IS_PINLESS_DEBIT]));

            archivedFDPOTPRecurringTransaction.setEnhancedProcessing(nullCheckToString(result[ENHANCED_PROCESSING]));

            archivedFDPOTPRecurringTransaction.setHasReturn((nullCheckToString(result[HAS_RETURN])).equalsIgnoreCase("Y"));
            if (result[HAS_CHARGEBACK] != null)
                archivedFDPOTPRecurringTransaction.setHasChargebacks((nullCheckToString(result[HAS_CHARGEBACK])).equalsIgnoreCase("Y"));
            if (result[HAS_REFUND] != null)
                archivedFDPOTPRecurringTransaction.setHasRefunds((nullCheckToString(result[HAS_REFUND])).equalsIgnoreCase("Y"));
            if (result[HAS_MISAPPLIED] != null)
                archivedFDPOTPRecurringTransaction.setHasMisapplied((nullCheckToString(result[HAS_MISAPPLIED])).equalsIgnoreCase("Y"));

            archivedFDPOTPRecurringTransaction.setContentFileName((nullCheckToString(result[CONTENT_FILENAME])));

            archivedFDPOTPRecurringTransaction.setToken((nullCheckToString(result[TOKEN])));
            archivedFDPOTPRecurringTransaction.setAccountNumber((nullCheckToString(result[ACCOUNT_NUMBER])));
            archivedFDPOTPRecurringTransaction.setRoutingNumber((nullCheckToString(result[ROUTING_NUMBER])));
            archivedFDPOTPRecurringTransaction.setAccountNumberSpcDivisionId((nullCheckToString(result[BILLING_ACCOUNT_NUM_DIV_ID])));

            archivedFDPOTPRecurringTransaction.setAmount((BigDecimal) result[AMOUNT]);
            archivedFDPOTPRecurringTransaction.setBillingAccountNumber((nullCheckToString(result[BILLING_ACCOUNT_NUMBER])));
            archivedFDPOTPRecurringTransaction.setDivisionId((nullCheckToString(result[DIV_ID])));

            archivedFDPOTPRecurringTransaction.setCvvResponseCode((nullCheckToString(result[CVV_RESPONSE_CODE])));
            archivedFDPOTPRecurringTransaction.setAvsResponseCode((nullCheckToString(result[AVS_RESPONSE_CODE])));

            archivedFDPOTPRecurringTransaction.setOriginDeviceid((nullCheckToString(result[ORIGIN_DEVICE_ID])));
            archivedFDPOTPRecurringTransaction.setIpaddress((nullCheckToString(result[IP_ADDRESS])));
            archivedFDPOTPRecurringTransaction.setDevicefingerprint((nullCheckToString(result[DEVICE_FINGERPRINT])));
            archivedFDPOTPRecurringTransaction.setPreferredusername((nullCheckToString(result[PREFERRED_USERNAME])));
            archivedFDPOTPRecurringTransaction.setIdentityguid((nullCheckToString(result[IDENTITY_GUID])));

            results.add(archivedFDPOTPRecurringTransaction);
        }

        return results;
    }

    public static String nullCheckToString(Object resultValue) {
        if (resultValue == null) {
            return null; // Return null for null values
        }
        return String.valueOf(resultValue); // Default case for unsupported types
    }
    public static boolean convertToBoolean(Object resultValue) {
        if (resultValue == null) {
            return false; // Return false for null values
        }
        if (resultValue instanceof BigDecimal) {
            return ((BigDecimal) resultValue).compareTo(BigDecimal.ZERO) > 0;
        }
        if (resultValue instanceof Number) {
            return BigDecimal.valueOf(((Number) resultValue).longValue()).compareTo(BigDecimal.ZERO) > 0;
        }
       return false; // Default case for unsupported types
    }

    public static List<ArchivedRecurringTransaction> mapGeneralToRecurring(List<ArchivedFDPOTPRecurringTransaction> general){
        return general.stream()
                .filter(item -> Objects.equals(item.getPaymentType(), "RECURRING"))
                .map( item -> {
            ArchivedRecurringTransaction archivedRecurringTransaction = new ArchivedRecurringTransaction();

            archivedRecurringTransaction.setTransactionId(item.getTransactionId());
            archivedRecurringTransaction.setSourceId(item.getSourceId());
            archivedRecurringTransaction.setSource(item.getSource());
            archivedRecurringTransaction.setSpmId(item.getSpmId());
            archivedRecurringTransaction.setPaymentMethod(item.getPaymentMethod());
            archivedRecurringTransaction.setPaymentType(item.getPaymentType());
            archivedRecurringTransaction.setPaymentMethodType(item.getPaymentMethodType());
            archivedRecurringTransaction.setFirstSix(item.getFirstSix());
            archivedRecurringTransaction.setLastFour(item.getLastFour());
            archivedRecurringTransaction.setExpiryMonth(item.getExpiryMonth());
            archivedRecurringTransaction.setExpiryYear(item.getExpiryYear());
            archivedRecurringTransaction.setHolderName(item.getHolderName());
            archivedRecurringTransaction.setPostingStatus(item.getPostingStatus());
            archivedRecurringTransaction.setResponseCode(item.getResponseCode());
            archivedRecurringTransaction.setProviderResponseCode(item.getProviderResponseCode());
            archivedRecurringTransaction.setReasonText(item.getReasonText());

            archivedRecurringTransaction.setReceiptTimestamp(item.getReceiptTimestamp());
            archivedRecurringTransaction.setTransactionDate(item.getTransactionDate());
            archivedRecurringTransaction.setProcessedTimestamp(item.getProcessedTimestamp());

            archivedRecurringTransaction.setIsPrePaid(item.getIsPrePaid());
            archivedRecurringTransaction.setIsReloadableCard(item.getIsReloadableCard());
            archivedRecurringTransaction.setIsPinlessDebit(item.getIsPinlessDebit());

            archivedRecurringTransaction.setEnhancedProcessing(item.getEnhancedProcessing());

            archivedRecurringTransaction.setHasReturn(item.getHasReturn());
            archivedRecurringTransaction.setHasChargebacks(item.getHasChargebacks());
            archivedRecurringTransaction.setHasRefunds(item.getHasRefunds());
            archivedRecurringTransaction.setHasMisapplied(item.getHasMisapplied());

            archivedRecurringTransaction.setContentFileName(item.getContentFileName());

            archivedRecurringTransaction.setToken(item.getToken());
            archivedRecurringTransaction.setAccountNumber(item.getAccountNumber());
            archivedRecurringTransaction.setRoutingNumber(item.getRoutingNumber());
            archivedRecurringTransaction.setAccountNumberSpcDivisionId(item.getAccountNumberSpcDivisionId());

            archivedRecurringTransaction.setAmount(item.getAmount());
            archivedRecurringTransaction.setBillingAccountNumber(item.getBillingAccountNumber());
            archivedRecurringTransaction.setDivisionId(item.getDivisionId());

            archivedRecurringTransaction.setCvvResponseCode(item.getCvvResponseCode());
            archivedRecurringTransaction.setAvsResponseCode(item.getAvsResponseCode());

            return archivedRecurringTransaction;
        }).collect(Collectors.toList());
    }

    public static List<ArchivedFDPOTPTransaction> mapGeneralToOTP(List<ArchivedFDPOTPRecurringTransaction> general){
        return general.stream()
                .filter(item -> !Objects.equals(item.getPaymentType(), "RECURRING"))
                .map( item -> {
            ArchivedFDPOTPTransaction archivedFDPOTPTransaction = new ArchivedFDPOTPTransaction();

            FDPOTPCompositeID fdpotpCompositeID = new FDPOTPCompositeID();
            fdpotpCompositeID.setTransactionId(item.getTransactionId());
            fdpotpCompositeID.setPaymentAllocationId(item.getPaymentAllocationId());

            archivedFDPOTPTransaction.setFdpotpCompositeID(fdpotpCompositeID);

            archivedFDPOTPTransaction.setProviderRefTransactionId(item.getProviderRefTransactionId());
            archivedFDPOTPTransaction.setStatus(item.getStatus());

            archivedFDPOTPTransaction.setSpmId(item.getSpmId());
            archivedFDPOTPTransaction.setPaymentMethod(item.getPaymentMethod());
            archivedFDPOTPTransaction.setPaymentType(item.getPaymentType());
            archivedFDPOTPTransaction.setPaymentMethodType(item.getPaymentMethodType());
            archivedFDPOTPTransaction.setFirstSix(item.getFirstSix());
            archivedFDPOTPTransaction.setLastFour(item.getLastFour());
            archivedFDPOTPTransaction.setExpiryMonth(item.getExpiryMonth());
            archivedFDPOTPTransaction.setExpiryYear(item.getExpiryYear());
            archivedFDPOTPTransaction.setHolderName(item.getHolderName());

            archivedFDPOTPTransaction.setReceiptTimestamp(item.getReceiptTimestamp());
            archivedFDPOTPTransaction.setProcessedTimestamp(item.getProcessedTimestamp());

            archivedFDPOTPTransaction.setIsPrePaid(item.getIsPrePaid());
            archivedFDPOTPTransaction.setIsReloadableCard(item.getIsReloadableCard());
            archivedFDPOTPTransaction.setIsPinlessDebit(item.getIsPinlessDebit());

            archivedFDPOTPTransaction.setEnhancedProcessing(item.getEnhancedProcessing());

            archivedFDPOTPTransaction.setHasReturn(item.getHasReturn());
            archivedFDPOTPTransaction.setHasChargebacks(item.getHasChargebacks());
            archivedFDPOTPTransaction.setHasRefunds(item.getHasRefunds());
            archivedFDPOTPTransaction.setHasMisapplied(item.getHasMisapplied());

            archivedFDPOTPTransaction.setToken(item.getToken());
            archivedFDPOTPTransaction.setAccountNumber(item.getAccountNumber());
            archivedFDPOTPTransaction.setRoutingNumber(item.getRoutingNumber());
            archivedFDPOTPTransaction.setAccountNumberSpcDivisionId(item.getAccountNumberSpcDivisionId());

            archivedFDPOTPTransaction.setAmount(item.getAmount());
            archivedFDPOTPTransaction.setBillingAccountNumber(item.getBillingAccountNumber());
            archivedFDPOTPTransaction.setDivisionId(item.getDivisionId());

            archivedFDPOTPTransaction.setChannel(item.getChannel());

            archivedFDPOTPTransaction.setCvvResponseCode(item.getCvvResponseCode());
            archivedFDPOTPTransaction.setAvsResponseCode(item.getAvsResponseCode());

            archivedFDPOTPTransaction.setOriginDeviceid(item.getOriginDeviceid());
            archivedFDPOTPTransaction.setIpaddress(item.getIpaddress());
            archivedFDPOTPTransaction.setDevicefingerprint(item.getDevicefingerprint());
            archivedFDPOTPTransaction.setPreferredusername(item.getPreferredusername());
            archivedFDPOTPTransaction.setIdentityguid(item.getIdentityguid());

            return archivedFDPOTPTransaction;
        }).collect(Collectors.toList());
    }
}
