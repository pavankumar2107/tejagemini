package com.charter.payment.creditservices.ui.backend.api.model.constants;

import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources.CardTypeResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources.NewChargebackRecordCardTypeResource;

public enum CCType {
    MC,
    VISA,
    DISCOVER,
    AMEX,
    CHASENET,
    CHASENET_DEBIT,
    PINLESS_DEBIT;

    public static NewChargebackRecordCardTypeResource toResource(CCType ccType) {
        return NewChargebackRecordCardTypeResource.fromCardTypeResource(CardTypeResource.fromValue(ccType.name()));
    }
}