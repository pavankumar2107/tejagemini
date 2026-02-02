package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Transaction
 */
@Data
public class CreditCardChargebackChaseAttributes extends CreditCardChargebackProviderSpecificAttributes {

    private String c_bundle;
    private String c_ticketNumber;
    private String c_tokenMethod;
    private String c_authorizationDate;
    private String c_category;
    private String c_statusFlag;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
