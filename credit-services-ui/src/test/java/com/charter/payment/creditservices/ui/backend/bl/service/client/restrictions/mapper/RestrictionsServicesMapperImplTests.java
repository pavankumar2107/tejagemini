package com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.mapper;

import com.charter.payment.creditservices.ui.backend.api.model.RestrictionModel;
import com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources.PaymentRestrictionResource;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration( classes = { RestrictionsServicesMapperImpl.class} )
public class RestrictionsServicesMapperImplTests {
    @Autowired
    private RestrictionsServicesMapper mapper;


    @Test
    public void testMapPaymentRestrictionResourceToModel() {
        // Arrange
        PaymentRestrictionResource resource = new PaymentRestrictionResource();
        resource.setId("test-id");

        // Act
        RestrictionModel model = mapper.mapPaymentRestrictionResourceToModel(resource);

        // Assert
        assertThat(model).isNotNull();
        assertThat(model.getRestrictionId()).isEqualTo("test-id");
    }
}
