package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

public enum CardTypeResource {
    VISA("VISA"),
    MC("MC"),
    DISCOVER("DISCOVER"),
    AMEX("AMEX");

    private String value;

    CardTypeResource(String value) {
        this.value = value;
    }
    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
    public static CardTypeResource fromValue(String text) {
        for (CardTypeResource b : CardTypeResource.values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }
}
