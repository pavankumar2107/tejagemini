package com.charter.payment.creditservices.ui.backend.bl.service.client.spm;

import com.charter.payment.creditservices.ui.backend.api.model.AllocationModel;
import com.charter.payment.creditservices.ui.backend.api.model.PaymentMethodInfoModel;

/**
 * StoredPaymentMethodServices
 */
public interface StoredPaymentMethodServices {
    PaymentMethodInfoModel getPaymentMethodById(String spmId, AllocationModel allocation);
}