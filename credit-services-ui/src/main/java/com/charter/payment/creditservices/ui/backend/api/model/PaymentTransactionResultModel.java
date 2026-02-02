package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.ResponseCode;
import com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource.PaymentTransactionResultResource;
import lombok.Data;

import java.time.Instant;

@Data
public class PaymentTransactionResultModel {
        private String transactionId;

        private String paymentResultType;

        private ResponseCode responseCode;

        private String providerResponseCode;

        private String providerMessage;

        private String reasonText;

        private Instant timestamp;

        public static PaymentTransactionResultModel fromResource(PaymentTransactionResultResource resource) {
                if (resource == null) {
                        return null;
                }

                PaymentTransactionResultModel result = new PaymentTransactionResultModel();
                result.setTransactionId(resource.getTransactionId());
                result.setPaymentResultType(resource.getPaymentResultType());
                result.setProviderResponseCode(resource.getProviderResponseCode());
                result.setProviderMessage(resource.getProviderMessage());
                result.setReasonText(resource.getReasonText());
                result.setTimestamp(resource.getTimestamp());
                return result;
        }
}
