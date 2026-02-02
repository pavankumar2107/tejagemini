package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

public enum BillerNotificationTypeResource {
    REFUND_ADJ("ADJUSTMENT", "REFUND"),
    FAILED_REFUND_ADJ("FAILURE", "REFUND"),
    REFUND_REVERSAL_ADJ("ADJUSTMENT", "REFUND_REV"),

    CHARGEBACK_INITIAL_ADJ("ADJUSTMENT", "CHARGEBACK_INITIAL"),
    FAILED_CHARGEBACK_INITIAL_ADJ("FAILURE", "CHARGEBACK_INITIAL"),
    CHARGEBACK_WIN_ADJ("ADJUSTMENT", "CHARGEBACK_REPR_WON"),
    FAILED_CHARGEBACK_WON_ADJ("FAILURE", "CHARGEBACK_REPR_WON"),
    CHARGEBACK_LOSS_ADJ("ADJUSTMENT", "CHARGEBACK_REPR_LOSS"),
    FAILED_CHARGEBACK_LOSS_ADJ("FAILURE", "CHARGEBACK_REPR_LOSS"),

    RETURN_ADJ("ADJUSTMENT", "EFT_RETURN"),
    FAILED_RETURN_ADJ("FAILURE", "EFT_RETURN"),
    RETURN_ADJ_FEE("ADJUSTMENT", "EFT_RETURN_FEE"),
    RETURN_FEE_REVERSAL_ADJ("ADJUSTMENT", "EFT_RETURN_FEE_REV");

    private final String notificationType, adjustmentType;
    BillerNotificationTypeResource(String notificationType, String adjustmentType) {
        this.notificationType = notificationType;
        this.adjustmentType = adjustmentType;
    }
}
