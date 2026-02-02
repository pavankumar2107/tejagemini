package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

public enum RequestLogTypeResource {
    NOTE("NOTE"),
    STATUS_CHANGE("STATUS_CHANGE"),
    APPROVAL_REJECTED("APPROVAL_REJECTED"),
    APPROVAL_ACCEPTED("APPROVAL_ACCEPTED"),
    EXCEPTION_HANDLING("EXCEPTION_HANDLING");

    private String value;

    RequestLogTypeResource(String value) {
        this.value = value;
    }
    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
    public static RequestLogTypeResource fromValue(String text) {
        for (RequestLogTypeResource b : RequestLogTypeResource.values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }
}
