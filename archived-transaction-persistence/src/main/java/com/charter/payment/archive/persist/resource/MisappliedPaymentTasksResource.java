package com.charter.payment.archive.persist.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ToString
public class MisappliedPaymentTasksResource {

    @JsonProperty("originalDepositTransId")
    private String originalDepositTransId;

    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    @JsonProperty("ticketNumber")
    private String ticketNumber;

    @JsonProperty("amount")
    private BigDecimal amount;

    @JsonProperty("approvedBy")
    private String approvedBy;

    @JsonProperty("status")
    private String status;

    @JsonProperty("userId")
    private String userId;

    @JsonProperty("purgeFlag")
    private Boolean purgeFlag;

    @JsonProperty("dataSource")
    private String dataSource;

    @JsonProperty("exceptionId")
    private String exceptionId;

    @JsonProperty("totalAmount")
    private BigDecimal totalAmount;
}