package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

/**
 * ElectronicFundsTransferReturn
 */
@Data
public class ElectronicFundsTransferReturnExceptionModel {
    private boolean handled;
    private BasicUserModel handledBy;
    private String handledNotes; //-- notes go into logs

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
