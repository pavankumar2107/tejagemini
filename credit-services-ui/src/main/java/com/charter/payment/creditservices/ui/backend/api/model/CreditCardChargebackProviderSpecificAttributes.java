package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.*;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Transaction
 */
@Data
public class CreditCardChargebackProviderSpecificAttributes {
    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
