package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

public enum PaymentExceptionStatusResource {
    ABANDONED("ABANDONED"),
    PENDING("PENDING"),
    PENDING_APPROVAL("PENDING_APPROVAL"),
    SUBMITTED("SUBMITTED"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    COMPLETE("COMPLETE"),
    COMPLETED_EXTERNALLY("COMPLETED_EXTERNALLY"),
    CANCELLED("CANCELLED"),
    EXCEPTION("EXCEPTION"),
    COMPLETE_ERROR("COMPLETE_ERROR");

    private String value;

    PaymentExceptionStatusResource(String value) {
        this.value = value;
    }
    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
    public static PaymentExceptionStatusResource fromValue(String text) {
        for (PaymentExceptionStatusResource b : PaymentExceptionStatusResource.values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }
}
