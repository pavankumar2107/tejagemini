package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Transaction
 */
@Data
public class CreditCardChargebackAMEXAttributes extends CreditCardChargebackProviderSpecificAttributes {

    private String a_disputeType;
    private String a_reasonText;
    private String a_division;
    private String a_cardmemberName;
    private String a_adjustmentDate;
    private String a_caseType;
    private String a_settlementDate;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
