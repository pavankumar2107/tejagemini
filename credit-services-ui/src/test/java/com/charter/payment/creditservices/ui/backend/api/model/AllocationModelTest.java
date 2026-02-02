package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.BillerNotificationStatus;
import com.charter.payment.creditservices.ui.backend.api.model.constants.BillerNotificationType;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class AllocationModelTest {

    AllocationModel paymentAllocation;
    AllocationModel chargebackAllocation;

    @Before
    public void initialize()
    {
        paymentAllocation = new AllocationModel();
        chargebackAllocation = new AllocationModel();
    }

    @Test
    public void test_AllocationModel_Equals_Success(){
        paymentAllocation.setScDivId("CMH.002");
        paymentAllocation.setBan("749856201");
        paymentAllocation.setBillerInstanceId("6201");
        paymentAllocation.setBillerNotifications(null);


        BillerNotificationModel billerNotificationModel = new BillerNotificationModel();
        billerNotificationModel.setNotificationType(BillerNotificationType.CHARGEBACK_INITIAL_ADJ);
        billerNotificationModel.setBillerNotificationStatus(BillerNotificationStatus.NOTIFIED);

        chargebackAllocation.setScDivId("CMH.002");
        chargebackAllocation.setBan("749856201");
        chargebackAllocation.setBillerInstanceId("6201");
        chargebackAllocation.setBillerNotifications(Arrays.asList(billerNotificationModel));

        boolean result = paymentAllocation.equals(chargebackAllocation);
        assertThat(result).isTrue();
    }

    @Test
    public void test_AllocationModel_Equals_Failure(){
        paymentAllocation.setScDivId("CMH.002");
        paymentAllocation.setBan("749856201");
        paymentAllocation.setBillerInstanceId("6201");
        paymentAllocation.setBillerNotifications(null);

        chargebackAllocation.setScDivId("CMH.002");
        chargebackAllocation.setBan("749856201");
        chargebackAllocation.setBillerInstanceId(null);
        chargebackAllocation.setBillerNotifications(null);

        boolean result = paymentAllocation.equals(chargebackAllocation);
        assertThat(result).isFalse();
    }
}
