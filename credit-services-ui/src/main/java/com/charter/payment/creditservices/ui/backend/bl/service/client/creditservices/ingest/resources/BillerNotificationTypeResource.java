package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

public enum BillerNotificationTypeResource {
    NEW_("NEW"),
    CANCEL_("CANCEL"),
    SETTLEMENT_("SETTLEMENT"),
    FAILURE_("FAILURE");

    private String value;

    BillerNotificationTypeResource(String value) {
        this.value = value;
    }
    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
    public static BillerNotificationTypeResource fromValue(String text) {
        for (BillerNotificationTypeResource b : BillerNotificationTypeResource.values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }
}
