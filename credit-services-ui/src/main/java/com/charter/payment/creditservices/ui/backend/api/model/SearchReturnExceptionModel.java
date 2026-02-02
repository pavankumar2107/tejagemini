package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.ExceptionStatus;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import lombok.Data;

@Data
public class SearchReturnExceptionModel {
    private  ExceptionStatus status;
    private DivisionUtility.DivisionQueryDetails divisionQueryDetails;

    public SearchReturnExceptionModel(ExceptionStatus status, DivisionUtility.DivisionQueryDetails divisionQueryDetails) {
        this.status = status;
        this.divisionQueryDetails = divisionQueryDetails;
    }

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
