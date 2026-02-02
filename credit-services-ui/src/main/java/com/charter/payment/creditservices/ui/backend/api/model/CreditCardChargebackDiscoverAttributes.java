package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Transaction
 */
@Data
public class CreditCardChargebackDiscoverAttributes extends CreditCardChargebackProviderSpecificAttributes {

    private String d_recordType;
    private String d_caseStatus;
    private String d_store;
    private String d_merchantName;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
