package com.charter.payment.creditservices.ui.backend.bl.service.client;

import com.charter.payment.creditservices.ui.backend.api.model.EFTReturnReasonCodeModel;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.CreditsQueryServicesRestClient;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static org.springframework.util.ObjectUtils.isEmpty;

/**
 * ReturnReasonCodeService
 * Loads all known ReturnReasons into memory and lazily refreshes the table so long as the minimum coooldown time has been
 * surpassed. "Lazily" meaning that the service waits until it is invoked to refresh the table instead of proactively doing so
 */
@Data
@Slf4j
@Service
public class ReturnReasonCodeService {
    // Autowired
    private final CreditsQueryServicesRestClient queryServices;

    // Configured
    private Duration minimumRefreshCooldown;

    private final Map<String, EFTReturnReasonCodeModel> returnReasons = new ConcurrentHashMap<>();
    private Instant nextRefreshTime;

    @Autowired
    public ReturnReasonCodeService(CreditsQueryServicesRestClient queryServices, CreditServicesUIBackendProperties properties) {
        this.queryServices = queryServices;
        this.minimumRefreshCooldown = properties.getReasonCodeRefreshCooldown();
    }

    public Map<String, EFTReturnReasonCodeModel> getReturnReasons() {
        // Refresh the Return Reasons map if necessary
        refreshReasonsMap(false);
        return returnReasons;
    }

    private synchronized void refreshReasonsMap(boolean forceRefresh) {
        // We have refreshed recently enough
        if (!forceRefresh && !shouldRefresh()) {
            return;
        }

        Map<String, EFTReturnReasonCodeModel> temporaryReasonMap = null;
        try {
            temporaryReasonMap = queryServices.getAllReturnReasons();
        } catch (Exception e) {
            log.error("Failed to refresh ReturnReason map: {}", e.getMessage(), e);
        }

        // Don't overwrite the existing map if nothing was returned
        if (isEmpty(temporaryReasonMap)) {
            log.warn("No ReturnReasons returned from transaction-query... Not overwriting existing map!");
            return;
        }

        // Clear the existing map and place all new values into it, setting the next refresh time
        this.returnReasons.clear();
        this.returnReasons.putAll(temporaryReasonMap);
        this.nextRefreshTime = Instant.now().plus(minimumRefreshCooldown);
    }

    private boolean shouldRefresh() {
        return nextRefreshTime == null || Instant.now().isAfter(nextRefreshTime);
    }
}
