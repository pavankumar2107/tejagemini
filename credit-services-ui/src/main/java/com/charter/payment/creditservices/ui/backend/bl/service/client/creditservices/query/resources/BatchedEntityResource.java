package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import java.time.Instant;

/**
 * BatchedEntityResource
 */
@Data
@Validated
public abstract class BatchedEntityResource {

    @JsonProperty("batchId")
    private String batchId;

    @JsonProperty("createdAt")
    private Instant createdAt;

    @JsonProperty("updatedAt")
    private Instant updatedAt;

    @JsonProperty("entityType")
    private BatchedEntityTypeResource entityType;

    @JsonProperty("batchingStatus")
    private BatchedEntityBatchingStatusResource batchingStatus;

    protected BatchedEntityResource(BatchedEntityTypeResource entityType) {
        this.entityType = entityType;
    }
}
