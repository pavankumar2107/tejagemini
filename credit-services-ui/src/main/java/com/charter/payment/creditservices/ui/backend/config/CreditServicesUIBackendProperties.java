package com.charter.payment.creditservices.ui.backend.config;

import com.charter.payment.creditservices.ui.backend.api.model.NewMisappliedPaymentRequestModel;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * CreditServicesUIBackendProperties
 */
@Data
@Validated
@ConfigurationProperties(prefix = "credit-services-backend")
public class CreditServicesUIBackendProperties {
    private Boolean enableTestUser = false;
    private Boolean allowAuthOverrides = false;
    private List<String> pNumberAuthOverrides = new ArrayList<>();
    private List<String> authenticationAgentDls = new ArrayList<>();
    private List<String> authenticationSpecialistDls = new ArrayList<>();
    private List<String> authenticationSeniorSpecialistDls = new ArrayList<>();
    private List<String> authenticationSupervisorDls = new ArrayList<>();
    private List<String> authenticationSupportDls = new ArrayList<>();

    public void setAuthenticationAgentDls(List<String> dls) {
        this.authenticationAgentDls = dls.stream().map(String::toLowerCase).collect(Collectors.toList());
    }
    public void setAuthenticationSpecialistDls(List<String> dls) {
        this.authenticationSpecialistDls = dls.stream().map(String::toLowerCase).collect(Collectors.toList());
    }
    public void setAuthenticationSeniorSpecialistDls(List<String> dls) {
        this.authenticationSeniorSpecialistDls = dls.stream().map(String::toLowerCase).collect(Collectors.toList());
    }
    public void setAuthenticationSupervisorDls(List<String> dls) {
        this.authenticationSupervisorDls = dls.stream().map(String::toLowerCase).collect(Collectors.toList());
    }
    public void setAuthenticationSupportDls(List<String> dls) {
        this.authenticationSupportDls = dls.stream().map(String::toLowerCase).collect(Collectors.toList());
    }

    private Integer nonSecurePort;

    @Positive
    private Integer transactionResearchMonthsLimit = 7;

    @NotBlank
    private String transQueryApiUrl;
    @NotBlank
    private String creditServicesIngestApiUrl;
    @NotBlank
    private String creditServicesQueryApiUrl;
    @NotBlank
    private String restrictionsApiUrl;
    @NotBlank
    private String paymentHelperApiUrl;
    @NotBlank
    private String storedPaymentMethodsApiUrl;
    @NotBlank
    private String archivedTransQueryApiUrl;
    @NotBlank
    private String archivedTransQueryApiViewUrl;

    @NotBlank
    private String authEncryptionKey;

    @NotEmpty
    private List<String> restrictionExpiryUpdateReasons;

    @Positive
    private Integer restrictionsMaxNoteLength = 255;

    @NotEmpty
    private List<String> oauth2SslCiphers;

    @NotEmpty
    private String reportGenerationBasePath = "/tmp/reports/";

    @NotEmpty
    private String reportGenerationTemporaryFileSuffix = ".generating";

    // this property cannot be set by using spring.codec.max-in-memory-size because the WebClient instance is re-created when setting custom SSL ciphers in the configuration
    @Positive
    private Integer maxWebClientBufferSize = 20971520; // 20 MB

    // The max page size for the research tab on the UI
    @Positive
    private Integer maxPageSize = 250;

    // this controls whether the UI validation is enforced which restricts entry of non-numeric information to the BAN field
    private Boolean allowNonNumericBANs = false;

    private String creditServicesBackendBaseUri = "";

    private String creditServicesBackendBaseRedirectUri = "";
    public void setCreditServicesBackendBaseRedirectUri(String creditServicesBackendBaseRedirectUri) {
        this.creditServicesBackendBaseRedirectUri = creditServicesBackendBaseRedirectUri.replaceAll("/$", "");
    }

    @NotEmpty
    private String oauth2AuthorizationRedirectUri;

    @Positive
    private Integer multiEndpointRequestChunkSize = 50;

    @Positive
    private BigDecimal misappliedPaymentApprovalThreshold = new BigDecimal(10_000);

    @Positive
    private Integer misappliedPaymentMaxCommentLength = 1000;

    private Pagination pagination;

    @NotNull
    private Duration reasonCodeRefreshCooldown = Duration.ofSeconds(30);

    @Positive
    private Integer expectedRefundFileKeys = 7;

    @NotNull
    @Positive
    private Integer chargebackAllowSubsequentStatusChangeThresholdSeconds = 300;

    @Data
    @Validated
    public static class Pagination {
        @Positive
        private Integer defaultPageSize = 50;
    }

    private String eftReturnFileHeaders = "TransactionNumber|SPSTransactionId|ReasonCode|Type|Amount|CustomerName|StatusFlag|SequenceNumber|TransactionDivision|ECPReturnDate|TransactionDate";

    @Positive
    private Integer returnsMaxCommentLength = 255;
    @Positive
    private Integer refundsMaxNoteSize = 2047;

    private Boolean isLowerEnv = false;
}
