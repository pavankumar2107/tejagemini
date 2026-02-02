package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

import java.util.List;

@Data
public class SearchReturnModel<T> {
    private List<T> records;
    private boolean moreRecordsAreAvailable;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
