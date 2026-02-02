package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

public enum AccountTypeResource {
    CHECKING("CHECKING"),
    SAVINGS("SAVINGS"),
    COMMERCIAL("COMMERCIAL");

    private String value;

    AccountTypeResource(String value) {
        this.value = value;
    }
    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
    public static AccountTypeResource fromValue(String text) {
        for (AccountTypeResource b : AccountTypeResource.values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }
}
