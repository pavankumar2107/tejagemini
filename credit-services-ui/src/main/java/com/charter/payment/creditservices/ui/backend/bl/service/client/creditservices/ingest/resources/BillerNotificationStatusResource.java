package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

public enum BillerNotificationStatusResource {
    PENDING_("PENDING"),
    NOTIFIED_("NOTIFIED"),
    WAITING_("WAITING"),
    FAILED_("FAILED"),
    SKIPPED_("SKIPPED");

    private String value;

    BillerNotificationStatusResource(String value) {
        this.value = value;
    }
    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
    public static BillerNotificationStatusResource fromValue(String text) {
        for (BillerNotificationStatusResource b : BillerNotificationStatusResource.values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }
}
