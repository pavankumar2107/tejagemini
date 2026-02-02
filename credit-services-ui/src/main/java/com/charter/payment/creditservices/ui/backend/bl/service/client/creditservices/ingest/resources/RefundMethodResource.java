package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

public enum RefundMethodResource {
    ORIGINAL("ORIGINAL"),
    CHECK("CHECK"),
    PREPAID_CARD("PREPAID_CARD"),
    CASH("CASH");

    private String value;

    RefundMethodResource(String value) {
        this.value = value;
    }
    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
    public static RefundMethodResource fromValue(String text) {
        for (RefundMethodResource b : RefundMethodResource.values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }
}
