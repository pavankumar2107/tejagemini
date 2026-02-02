package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

public enum RefundTypeResource {
    VALUE("VALUE"),
    UNKNOWN("UNKNOWN");

    private String value;

    RefundTypeResource(String value) {
        this.value = value;
    }
    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
    public static RefundTypeResource fromValue(String text) {
        for (RefundTypeResource b : RefundTypeResource.values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }
}
