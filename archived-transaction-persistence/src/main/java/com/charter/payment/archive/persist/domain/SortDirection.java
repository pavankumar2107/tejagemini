package com.charter.payment.archive.persist.domain;

public enum SortDirection {
    ASC("ASC"),
    DESC("DESC");

    final String value;

    private SortDirection(String value) {
        this.value = value;
    }

    public String toString() {
        return this.value;
    }
}

