package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

import java.time.Instant;

/**
 * BatchedEntityResource
 */
@Data
@Validated
@ToString
@AllArgsConstructor
@NoArgsConstructor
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
