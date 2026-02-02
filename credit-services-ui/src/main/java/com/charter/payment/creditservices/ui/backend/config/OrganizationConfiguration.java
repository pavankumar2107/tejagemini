package com.charter.payment.creditservices.ui.backend.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Component
public class OrganizationConfiguration {
    @Data
    public static class OrgConfigs{
        private List<String> portals;
        private BigDecimal refundApprovalThreshold;
    }

    public static final String REFUND_APPROVAL_THRESHOLD_KEY = "credit-services.refunds.approval-threshold";
    public static final String PORTAL_KEY = "credit-services.portals";

    JdbcTemplate jdbcTemplate;

    private final String QUERY_STRING =
            "SELECT PROPERTY_NAME, PROPERTY_VALUE" +
            " FROM SPS_ACCOUNT.SPS_ORGANIZATIONAL_CONFIGURATION soc, SPS_ACCOUNT.SPS_ORGANIZATION so" +
            " WHERE so.ID = soc.ORGANIZATION_ID" +
            " AND so.NAME = ?";

    public OrganizationConfiguration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Cacheable("organization_configurations")
    public OrgConfigs getOrganizationConfigurations(String organizationName) {
        log.info("Retrieving organizational configuration data for caching");
        List<Map<String, Object>> results = jdbcTemplate.queryForList(QUERY_STRING, organizationName);

        Map<String, String> organizationConfiguration = new HashMap<>();

        results.forEach(
                result -> {
                    String propertyName = (String)result.get("PROPERTY_NAME");
                    String propertyValue = (String)result.get("PROPERTY_VALUE");

                    organizationConfiguration.put(propertyName, propertyValue);
                }
        );

        OrgConfigs orgConfigs = new OrgConfigs();
        orgConfigs.setPortals(Arrays.stream(organizationConfiguration.get(PORTAL_KEY).split(",")).toList());
        orgConfigs.setRefundApprovalThreshold(new BigDecimal(organizationConfiguration.get(REFUND_APPROVAL_THRESHOLD_KEY)));

        return orgConfigs;
    }

    @CacheEvict(allEntries = true, cacheNames = { "organization_configurations" })
    // 30 minute delay
    @Scheduled(fixedDelay = 1800000)
    public void cacheEvict() {
    }
}
