package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

import java.time.YearMonth;

@Data
public class YearMonthModel {
    private Integer month;
    private Integer year;

    public static YearMonthModel from(YearMonth yearMonth) {
        if (yearMonth == null) {
            return null;
        }
        YearMonthModel model = new YearMonthModel();
        model.setMonth(yearMonth.getMonthValue());
        model.setYear(yearMonth.getYear());
        return model;
    }

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
