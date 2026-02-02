package com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonCreator;

public enum PermissionList {

    CREDIT_SERVICES_GLOBAL_READ("credit-services.global.read"),
    CREDIT_SERVICES_BLACKLIST_CREATE("credit-services.blacklist.create"),
    CREDIT_SERVICES_BLACKLIST_DISABLE("credit-services.blacklist.disable"),
    CREDIT_SERVICES_CHARGEBACK_CREATE("credit-services.chargeback.create"),
    CREDIT_SERVICES_CHARGEBACK_HANDLE_INQUIRY("credit-services.chargeback.handle-inquiry"),
    CREDIT_SERVICES_CHARGEBACK_HANDLE_MANUAL_ALLOCATION("credit-services.chargeback.handle-manual-allocation"),
    CREDIT_SERVICES_CHARGEBACK_SET_REPRESENTMENT_STATUS("credit-services.chargeback.set-representment-status"),
    CREDIT_SERVICES_RETURNS_CREATE("credit-services.returns.create"),
    CREDIT_SERVICES_RETURNS_HANDLE_EXCEPTION("credit-services.returns.handle-exception"),
    CREDIT_SERVICES_RETURNS_REVERSE_FEE("credit-services.returns.reverse-fee"),
    CREDIT_SERVICES_MISAPPLIED_PAYMENTS_CREATE("credit-services.misapplied-payments.create"),
    CREDIT_SERVICES_MISAPPLIED_PAYMENTS_HANDLE_APPROVAL("credit-services.misapplied-payments.handle-approval"),
    CREDIT_SERVICES_REFUNDS_CREATE("credit-services.refunds.create"),
    CREDIT_SERVICES_REFUNDS_UPDATE("credit-services.refunds.update"),
    CREDIT_SERVICES_REFUNDS_HANDLE_EXCEPTION("credit-services.refunds.handle-exception"),
    CREDIT_SERVICES_REFUNDS_HANDLE_APPROVAL("credit-services.refunds.handle-approval"),
    CREDIT_SERVICES_REFUNDS_HANDLE_REJECTED_APPROVAL("credit-services.refunds.handle-rejected-approval"),
    CREDIT_SERVICES_REFUNDS_FULL_REVERSAL("credit-services.refunds.full-reversal"),
    CREDIT_SERVICES_REFUNDS_PARTIAL_REVERSAL("credit-services.refunds.partial-reversal"),
    CREDIT_SERVICES_RESTRICTIONS_CREATE("credit-services.restrictions.create"),
    CREDIT_SERVICES_RESTRICTIONS_UPDATE("credit-services.restrictions.update"),
    CREDIT_SERVICES_TESTING_TESTER("credit-services.testing.tester");

    public String value;

    PermissionList(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static  com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.PermissionList fromValue(String text) {
        for (com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.PermissionList b : com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.PermissionList.values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }
}
