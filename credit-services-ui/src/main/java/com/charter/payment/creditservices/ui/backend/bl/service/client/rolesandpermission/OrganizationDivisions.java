package com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class OrganizationDivisions {
    JdbcTemplate jdbcTemplate;

    private final String QUERY_STRING =
            "SELECT so.NAME, sdil.SPC_DVSN_ID DIVISION" +
            " FROM SPS_ACCOUNT.SPS_ORGANIZATION so, SPS_ACCOUNT.SPC_DVSN_ID_LKP sdil" +
            " WHERE so.ID = sdil.ORGANIZATION_ID";

    public OrganizationDivisions(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Cacheable("organizations_divisions")
    public Map<String, List<String>> getOrganizationDivisions(String organizationName) {
        log.info("Retrieving organizational/division data for caching");
        List<Map<String, Object>> results = jdbcTemplate.queryForList(QUERY_STRING);

        Map<String, List<String>> organizationDivisions = new HashMap<>();
        Map<String, List<String>> rtv;

        results.forEach(
                result -> {
                    String organization = (String)result.get("NAME");
                    if( !organizationDivisions.containsKey(organization) ) {
                        organizationDivisions.put(organization, new ArrayList<>());
                    }

                    organizationDivisions.get(organization).add((String) result.get("DIVISION"));
                }
        );

        if( organizationName != null ){
            rtv = new HashMap<>();
            rtv.put(organizationName, organizationDivisions.get(organizationName));
        }else{
            rtv = organizationDivisions;
        }

        return rtv;
    }

    @CacheEvict(allEntries = true, cacheNames = { "organizations_divisions" })
    // 30 minute delay
    @Scheduled(fixedDelay = 1800000)
    public void cacheEvict() {
    }
}
