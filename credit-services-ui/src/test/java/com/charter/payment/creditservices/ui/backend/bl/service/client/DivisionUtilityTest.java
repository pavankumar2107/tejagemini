package com.charter.payment.creditservices.ui.backend.bl.service.client;

import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.OrganizationDivisions;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.*;

import static org.mockito.Mockito.when;

@SpringBootTest
@RunWith(SpringRunner.class)
@ComponentScan(basePackageClasses = {
        DivisionUtility.class
})
public class DivisionUtilityTest {
    @MockBean
    private OrganizationDivisions organizationDivisions;
    @MockBean
    JdbcTemplate jdbcTemplate;
    @Autowired
    private DivisionUtility divisionUtility;

    Map<String, List<String>> data = new HashMap<>();

    @Before
    public void setup(){
        data.put("Core", List.of("1", "2", "3"));
        data.put("Reach", List.of("4", "5"));
    }

    @Test
    public void getDivisionQueryDetailsForOrganization_properlyCalculatesInversion() {
        when(organizationDivisions.getOrganizationDivisions(null)).thenReturn(data);

        DivisionUtility.DivisionQueryDetails results = divisionUtility.getDivisionQueryDetailsForOrganization("Core");

        assert(results.invert);
        assert results.divisions.size() == 2;
        assert results.divisions.containsAll(data.get("Reach"));
    }

    @Test
    public void getDivisionQueryDetailsForOrganization_properlyCalculatesNonInversion() {
        when(organizationDivisions.getOrganizationDivisions(null)).thenReturn(data);

        DivisionUtility.DivisionQueryDetails results = divisionUtility.getDivisionQueryDetailsForOrganization("Reach");

        assert(!results.invert);
        assert results.divisions.size() == 2;
        assert results.divisions.containsAll(data.get("Reach"));
    }
}
