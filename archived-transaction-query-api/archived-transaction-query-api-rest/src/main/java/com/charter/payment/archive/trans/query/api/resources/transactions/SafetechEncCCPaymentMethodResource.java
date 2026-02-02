package com.charter.payment.archive.trans.query.api.resources.transactions;

import lombok.ToString;

import java.time.YearMonth;

/**
 * SafetechEncCCPaymentMethodResource
 * Because Safetech PMs only have the base info of a CC PM, this class serves as a way to distinguish
 * the type during API communications
 */
@ToString
public class SafetechEncCCPaymentMethodResource extends CreditCardPaymentMethodResource {
    SafetechEncCCPaymentMethodResource(String paymentMethodId, CreditCardTypeResource cardType, YearMonth expDate, String providerName, String cardholderName, String billingZip) {
        super(paymentMethodId, cardType, expDate, providerName, cardholderName, billingZip);
    }
}
