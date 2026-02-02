package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest;

import com.charter.payment.bl.common.rest.PaymentRestClientHelper;
import com.charter.payment.bl.common.rest.PaymentRestErrorHelper;
import com.charter.payment.bl.common.rest.annotation.HttpMethod;
import com.charter.payment.bl.common.rest.annotation.RestClient;
import com.charter.payment.bl.common.rest.annotation.RestClientOperation;
import com.charter.payment.common.Service;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.LogType;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentExceptionsStatus;
import com.charter.payment.creditservices.ui.backend.bl.auth.CreditServicesAuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.charter.payment.creditservices.ui.backend.bl.logging.StringToResource;
import com.charter.payment.creditservices.ui.backend.bl.rest.errorhandler.CreditServicesRestErrorHelper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.mapper.CreditsIngestServicesMapper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources.*;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import jakarta.validation.Valid;
import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

@Slf4j
@Component
@RestClient(thisService = Service.CREDIT_SERVICES_UI, clientOf = Service.PE_INGEST)
public class CreditsIngestServicesRestClient implements CreditsIngestServices {
    private final WebClient client;
    private final String resourceName = "credit-services-refunds-api";
    private final CreditsIngestServicesMapper mapper;
    private final CreditServicesAuthenticationHandler authHandler;

    @Autowired
    public CreditsIngestServicesRestClient(
            WebClient.Builder builder,
            CreditServicesUIBackendProperties properties,
            CreditsIngestServicesMapper mapper,
            CreditServicesAuthenticationHandler authHandler
    )
    {
        this.mapper = mapper;
        String creditServicesIngestApiUrl = properties.getCreditServicesIngestApiUrl();
        this.client = builder.baseUrl(creditServicesIngestApiUrl).build();
        this.authHandler = authHandler;
    }

    @Override
    public RefundModel createRefundRequest(String transactionId, User createdBy, RefundModel refundRequest) {
        log.info("\n[Credit Services Ingest Rest Client] [createRefundRequest] (POST)");
        RefundRequestResource refundRequestResource = mapper.mapRefundDomainToResource(refundRequest);
        refundRequestResource.setOriginalDepositTransactionId(transactionId);
        refundRequestResource.setCreatedBy(mapper.mapUserDomainToUserResource(createdBy));

        log.info("\n[Credit Services Ingest Rest Client] [createRefundRequest] (Request): {}", refundRequestResource);

        try {
            ClientResponse response = client.post()
                    .uri("/refunds")
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(refundRequestResource)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Credit Services Ingest Rest Client] [createRefundRequest] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Credit Services Ingest Rest Client] [createRefundRequest] (Raw Response): {}", rawResponse);

                RefundRequestResource resource = StringToResource.convert(rawResponse, RefundRequestResource.class);

                log.info("\n[Credit Services Ingest Rest Client] [createRefundRequest] (Response): COUNT: {}", resource != null ? resource : "(null)");

                return mapper.mapRefundResourceToDomain(resource);
            } else {
                log.error("\n[Credit Services Ingest Rest Client] [createRefundRequest] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public RefundModel updateRefundRequest(String transactionId, RefundModel refundRequest) {
        log.info("\n[Credit Services Ingest Rest Client] [updateRefundRequest] (PUT): {}, {}", transactionId, refundRequest);
        RefundRequestResource refundRequestResource = mapper.mapRefundDomainToResource(refundRequest);
        refundRequestResource.setOriginalDepositTransactionId(transactionId);

        log.info("\n[Credit Services Ingest Rest Client] [updateRefundRequest] (Request): {}", refundRequestResource);

        try {
            ClientResponse response = client.put()
                    .uri("/refunds")
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(refundRequestResource)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Credit Services Ingest Rest Client] [updateRefundRequest] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Credit Services Ingest Rest Client] [updateRefundRequest] (Raw Response): {}", rawResponse);

                if (response.statusCode().is2xxSuccessful()) {
                    RefundRequestUpdateResource resource = StringToResource.convert(rawResponse, RefundRequestUpdateResource.class);

                    log.info("\n[Credit Services Ingest Rest Client] [updateRefundRequest] (Response): {}", resource != null ? resource : "(null)");

                    return mapper.mapRefundRequestUpdateResourceToDomainRefund(resource);
                } else {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }
            } else {
                log.error("\n[Credit Services Ingest Rest Client] [updateRefundRequest] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public RefundModel submitRefundRequest(String transactionId, String refundRequestId, RefundSubmissionModel refundRequest) {
        log.info("\n[Credit Services Ingest Rest Client] [submitRefundRequest] (POST): {}, {}, {}", transactionId, refundRequestId, refundRequest);
        RefundRequestResource refundRequestResource = mapper.mapRefundSubmissionDomainToResource(refundRequest);
        refundRequestResource.setOriginalDepositTransactionId(transactionId);
        refundRequestResource.setCreatedBy(mapper.mapUserDomainToUserResource(this.authHandler.getCurrentUser()));

        log.info("\n[Credit Services Ingest Rest Client] [submitRefundRequest] (Request): {}", refundRequestResource);

        try {
            ClientResponse response = client.post()
                    .uri("/refunds", refundRequestId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(refundRequestResource)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Credit Services Ingest Rest Client] [submitRefundRequest] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Credit Services Ingest Rest Client] [submitRefundRequest] (Raw Response): {}", rawResponse);

                if (response.statusCode().is2xxSuccessful()) {
                    RefundAttemptResource resource = StringToResource.convert(rawResponse, RefundAttemptResource.class);

                    log.info("\n[Credit Services Ingest Rest Client] [submitRefundRequest] (Response): {}", resource != null ? resource : "(null)");

                    if (resource == null) {
                        return null;
                    }

                    if (resource.getStatus() != null) {
                        refundRequest.setStatus(mapper.mapRefundAttemptStatusToRefundStatus(resource.getStatus()));
                    }
                    return refundRequest;
                } else {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }
            } else {
                log.error("\n[Credit Services Ingest Rest Client] [submitRefundRequest] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public AttachmentModel uploadAttachment(String refundRequestId, AttachmentUploadModel attachment) {
        AttachmentNewResource attachmentNewResource = mapper.mapAttachmentUploadModelToAttachmentNewResource(attachment);
        attachmentNewResource.setRefundRequestId(refundRequestId);
        attachmentNewResource.setAssociatedEntityId(attachment.getAssociatedEntityId());
        attachmentNewResource.setUploadedBy(mapper.mapUserDomainToUserResource(authHandler.getCurrentUser()));

        try {
            AttachmentResource resource = client.put()
                    .uri("/refunds/attachments")
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(attachmentNewResource)
                    .retrieve()
                    .bodyToMono(AttachmentResource.class)
                    .block();

            AttachmentModel createdAttachment = mapper.mapAttachmentResourceToAttachmentModel(resource);
            createdAttachment.setRefundRequestId(refundRequestId);
            createdAttachment.setComments("");
            createdAttachment.setUploader(mapper.mapUserToBasicUserModel(authHandler.getCurrentUser()));

            return createdAttachment;
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public LogModel editAttachmentComment(String refundRequestId, String attachmentId, String comment) {
        AttachmentUpdateResource attachmentUpdate = new AttachmentUpdateResource();
        attachmentUpdate.setRefundRequestId(refundRequestId);
        attachmentUpdate.setAttachmentId(attachmentId);
        attachmentUpdate.setComments(comment);

        log.info("\n[Credit Services Ingest Rest Client] [editAttachmentComment] (PATCH): {}", attachmentUpdate);

        try {
            AttachmentUpdateResource response = client.patch()
                    .uri("/refunds/attachments/{attachmentId}", attachmentId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(attachmentUpdate)
                    .retrieve()
                    .bodyToMono(AttachmentUpdateResource.class)
                    .block();


            log.info("\n[Credit Services Ingest Rest Client] [editAttachmentComment] (Response): {}", response);

            if (response != null) {
                LogModel log = new LogModel();
                log.setRefundRequestId(refundRequestId);
                log.setUser(mapper.mapUserToBasicUserModel(authHandler.getCurrentUser()));
                log.setType(LogType.STATUS_CHANGE);
                log.setNotes(
                        "Updated comment for attachment #" + attachmentId + " (" + response.getFilename() + ")\n" +
                                "Previous comment: \"" + response.getPreviousComment() + "\".\n" +
                                "New comment: \"" + response.getComments() + "\"."
                );

                return this.addRefundRequestLog(refundRequestId, log);
            } else {
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public LogModel addRefundRequestLog(String refundRequestId, @Valid LogModel logEntry) {
        if (ObjectUtils.isEmpty(logEntry.getUser()) || ObjectUtils.isEmpty(logEntry.getUser().getUserId())) {
            logEntry.setUser(mapper.mapUserToBasicUserModel(authHandler.getCurrentUser()));
        }

        log.info("\n[Credit Services Ingest Rest Client] [addRefundRequestLog] (PUT): {}", logEntry);

        NewRequestLogResource refundRequestLog = mapper.mapLogModelToRequestLogNewResource(logEntry);
        refundRequestLog.setRefundRequestId(refundRequestId);

        log.info("\n[Credit Services Ingest Rest Client] [addRefundRequestLog] (Mapped PUT): {}", refundRequestLog);

        try {
            RequestLogResource resource = client.put()
                    .uri("/refunds/logs")
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(refundRequestLog)
                    .retrieve()
                    .bodyToMono(RequestLogResource.class)
                    .block();

            log.info("\n[Credit Services Ingest Rest Client] [addRefundRequestLog] (Response): {}", resource);

            LogModel createdLog = mapper.mapRequestLogResourceToLogModel(resource);
            createdLog.setRefundRequestId(refundRequestId);

            return createdLog;
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public LogModel addRefundRequestLog(String refundRequestId, LogType type, String notes) {
        LogModel log = new LogModel();
        log.setRefundRequestId(refundRequestId);
        log.setUser(mapper.mapUserToBasicUserModel(authHandler.getCurrentUser()));
        log.setType(LogType.STATUS_CHANGE);
        log.setNotes(notes);

        return this.addRefundRequestLog(refundRequestId, log);
    }

    @Override
    public boolean handleRefundException(String refundRequestId, boolean handled, boolean markAsUndeliverable, String notes) {

        if (!handled && !markAsUndeliverable) {
            LogModel log = new LogModel();
            log.setRefundRequestId(refundRequestId);
            log.setUser(mapper.mapUserToBasicUserModel(authHandler.getCurrentUser()));
            log.setType(LogType.EXCEPTION_HANDLING);
            log.setNotes(
                    "Working on handling refund exception: \"" + notes + "\"."
            );

            this.addRefundRequestLog(refundRequestId, log);
            return true;
        }

        RefundRequestResource refundRequestResource = new RefundRequestResource();
        refundRequestResource.setRefundRequestId(refundRequestId);
        if (markAsUndeliverable) {
            refundRequestResource.setStatus(PaymentExceptionStatusResource.COMPLETE_ERROR);

            LogModel log = new LogModel();
            log.setNotes(notes);
            NewRequestLogResource refundRequestLog = mapper.mapLogModelToRequestLogNewResource(log);
            refundRequestResource.setLogs(Collections.singletonList(refundRequestLog));
        } else {
            refundRequestResource.setStatus(PaymentExceptionStatusResource.COMPLETE);
        }
        refundRequestResource.setHandledExternally(true);
        refundRequestResource.setResolved(true);
        refundRequestResource.setProcessedTimestamp(Instant.now());

        try {
            RefundRequestResource resource = client.put()
                    .uri("/refunds")
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(refundRequestResource)
                    .retrieve()
                    .bodyToMono(RefundRequestResource.class)
                    .block();


            LogModel log = new LogModel();
            log.setRefundRequestId(refundRequestId);
            log.setUser(mapper.mapUserToBasicUserModel(authHandler.getCurrentUser()));
            
            if (handled) {
                log.setType(LogType.EXCEPTION_HANDLING);
                log.setNotes(
                        "Handled Refund Exception Externally: \"" + notes + "\"."
                );
            } else if (markAsUndeliverable) {
                log.setType(LogType.EXCEPTION_HANDLING);
                log.setNotes(
                        "Refund undeliverable: \"" + notes + "\"."
                );
            }

            this.addRefundRequestLog(refundRequestId, log);

            return true;
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public boolean handleRefundApproval(String refundRequestId, boolean approved, String notes) {
        RefundRequestUpdateResource refundRequestUpdateResource = new RefundRequestUpdateResource();
        refundRequestUpdateResource.setRefundRequestId(refundRequestId);

        if (approved) {
            refundRequestUpdateResource.setStatus(PaymentExceptionStatusResource.APPROVED);
        } else {
            refundRequestUpdateResource.setStatus(PaymentExceptionStatusResource.REJECTED);
        }
        refundRequestUpdateResource.setApprovedBy(mapper.mapUserDomainToUserResource(authHandler.getCurrentUser()));
        refundRequestUpdateResource.setApprovalTimestamp(Instant.now());

        try {
            RefundRequestResource resource = client.put()
                    .uri("/refunds")
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(refundRequestUpdateResource)
                    .retrieve()
                    .bodyToMono(RefundRequestResource.class)
                    .block();

            if (approved) {
                LogModel log = new LogModel();
                log.setRefundRequestId(refundRequestId);
                log.setUser(mapper.mapUserToBasicUserModel(authHandler.getCurrentUser()));
                log.setType(LogType.APPROVAL_ACCEPTED);
                log.setNotes(
                        "Refund Approval (APPROVED): \"" + notes + "\"."
                );

                this.addRefundRequestLog(refundRequestId, log);
            } else {
                LogModel log = new LogModel();
                log.setRefundRequestId(refundRequestId);
                log.setUser(mapper.mapUserToBasicUserModel(authHandler.getCurrentUser()));
                log.setType(LogType.APPROVAL_REJECTED);
                log.setNotes(
                        "Refund Approval (REJECTED): \"" + notes + "\"."
                );

                this.addRefundRequestLog(refundRequestId, log);
            }

            return true;
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }


    @Override
    public boolean handleRefundRevision(String refundRequestId, RefundModel refund) {
        RefundRequestUpdateResource refundRequestUpdateResource = new RefundRequestUpdateResource();
        refundRequestUpdateResource.setRefundRequestId(refundRequestId);

        if (refund.getStatus() == PaymentExceptionsStatus.PENDING_APPROVAL) {
            refundRequestUpdateResource.setStatus(mapper.mapRefundStatusToPaymentExceptionsStatusResource(refund.getStatus()));
            //refundRequestUpdateResource.setNotes(refund.getNotes());
            refundRequestUpdateResource.setPaymentAllocations(mapper.mapAllocationsDomainToResource(refund.getAllocations()));
            refundRequestUpdateResource.setAmount(refund.getAmount());
        } else {
            refundRequestUpdateResource.setStatus(PaymentExceptionStatusResource.CANCELLED);
        }

        try {
            RefundRequestResource resource = client.put()
                    .uri("/refunds")
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders())
                    )
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(refundRequestUpdateResource)
                    .retrieve()
                    .bodyToMono(RefundRequestResource.class)
                    .block();

            log.info("TEST: " + resource);

            // TODO: add prior allocations and notes to log
            if (refund.getStatus() == PaymentExceptionsStatus.PENDING_APPROVAL) {
                LogModel log = new LogModel();
                log.setRefundRequestId(refundRequestId);
                log.setUser(mapper.mapUserToBasicUserModel(authHandler.getCurrentUser()));
                log.setType(LogType.STATUS_CHANGE);
                log.setNotes(
                        "Refund REVISED due to approval rejection: " + refund.getNotes()
                );

                this.addRefundRequestLog(refundRequestId, log);
            } else {
                LogModel log = new LogModel();
                log.setRefundRequestId(refundRequestId);
                log.setUser(mapper.mapUserToBasicUserModel(authHandler.getCurrentUser()));
                log.setType(LogType.STATUS_CHANGE);
                log.setNotes(
                        "Refund Abandoned."
                );

                this.addRefundRequestLog(refundRequestId, log);
            }

            return true;
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public boolean deleteRefundRequest(String refundRequestId) {

        try {
            RefundRequestResource resource = client.delete()
                    .uri("/refunds/{refundRequestId}", refundRequestId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(RefundRequestResource.class)
                    .block();

            log.info("[Payment Exceptions Ingest API] [deleteRefundRequest] (Response): " + resource);

            return true;
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public boolean updateChargebackAllocations(String chargebackId, List<AllocationModel> allocations) {
        log.info("[Payment Exceptions Ingest API] [updateChargebackAllocations] (PUT): " + chargebackId + " {}", allocations);

        ChargebackRecordResource cb = new ChargebackRecordResource();
        cb.setChargebackId(chargebackId);
        cb.setPaymentAllocations(new HashSet<>(this.mapper.mapAllocationsDomainToResource(allocations)));

        try {
            ChargebackRecordResource resource = client.put()
                    .uri("/chargebacks/{chargebackId}", chargebackId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders())
                    )
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(cb)
                    .retrieve()
                    .bodyToMono(ChargebackRecordResource.class)
                    .block();

            log.info("[Payment Exceptions Ingest API] [updateChargebackAllocations] (Response): " + resource);

            return true;
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public CreditCardChargebackModel updateChargeback(CreditCardChargebackModel chargeback) {

        log.info("\n[Credit Services Ingest Rest Client] [updateChargeback] (PUT): {}", chargeback);
        ChargebackRecordUpdateResource chargebackRecordResource = mapper.mapChargebackModelToUpdateResource(chargeback);
        chargebackRecordResource.setUpdatedBy(this.mapper.mapUserDomainToUserResource(authHandler.getCurrentUser()));

        log.info("\n[Credit Services Ingest Rest Client] [updateChargeback] (Mapped PUT): {}", chargebackRecordResource);

        try {
            ClientResponse response = client.put()
                    .uri("/chargebacks/{chargebackId}", chargeback.getChargebackId())
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(chargebackRecordResource)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Credit Services Ingest Rest Client] [updateChargeback] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Credit Services Ingest Rest Client] [updateChargeback] (Raw Response): {}", response.toEntity(String.class));

                if (response.statusCode().is2xxSuccessful()) {
                    ChargebackRecordResource resource = StringToResource.convert(rawResponse, ChargebackRecordResource.class);
                    log.info("\n[Credit Services Ingest Rest Client] [updateChargeback] (Response): {}", resource);
                    CreditCardChargebackModel chargebackModel = mapper.mapChargebackRecordResourceToDomain(resource);
                    log.info("\n[Credit Services Ingest Rest Client] [updateChargeback] (Mapped Response): {}", chargebackModel);

                    return chargebackModel;
                } else {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }
            } else {
                log.error("\n[Credit Services Ingest Rest Client] [uploadChargebackFile] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public boolean deleteInquiry(String chargebackId) {

        log.info("\n[Credit Services Ingest Rest Client] [deleteInquiry] (DELETE): {}", chargebackId);

        try {
            ClientResponse response = client.delete()
                    .uri("/chargebacks/{chargebackId}", chargebackId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Credit Services Ingest Rest Client] [deleteInquiry] (Raw Response): {}", response.toEntity(String.class));

                if (response != null) {
                    log.info("\n[Credit Services Ingest Rest Client] [deleteInquiry] (Status Code): {}", response.statusCode());
                    String rawResponse = response.bodyToMono(String.class).block();
                    log.info("\n[Credit Services Ingest Rest Client] [deleteInquiry] (Raw Response): {}", rawResponse);

                    if (response.statusCode().is2xxSuccessful()) {
                        ChargebackRecordResource resource = StringToResource.convert(rawResponse, ChargebackRecordResource.class);

                        log.info("\n[Credit Services Ingest Rest Client] [deleteInquiry] (Response): COUNT: {}", resource != null ? resource : "(null)");

                        return true;
                    } else {
                        throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                    }
                } else {
                    log.error("\n[Credit Services Ingest Rest Client] [deleteInquiry] (ERROR): Response was null");
                    return false;
                }

            } else {
                return false;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public boolean uploadChargebackFile(NewChargebackFileModel chargebackFile) {

        log.info("\n [Credit Services Ingest Rest Client] [uploadChargebackFile] (POST): {}", chargebackFile);

        ChargebackFileUploadResource chargebackFileUploadResource = new ChargebackFileUploadResource();
        chargebackFileUploadResource.setUploadedBy(this.mapper.mapUserDomainToUserResource(chargebackFile.getUploadedBy()));
        chargebackFileUploadResource.setFilename(chargebackFile.getFilename());
        chargebackFileUploadResource.setFileHeaders(chargebackFile.getFileHeaders());
        chargebackFileUploadResource.setChargebacks(chargebackFile.getChargebacks());

        try {
            ClientResponse response = client.post()
                    .uri("/chargebacks")
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(chargebackFileUploadResource)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Credit Services Ingest Rest Client] [uploadChargebackFile] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Credit Services Ingest Rest Client] [uploadChargebackFile] (Raw Response): {}", rawResponse);

                if (response.statusCode().is2xxSuccessful()) {
                    ChargebackFileResource resource = StringToResource.convert(rawResponse, ChargebackFileResource.class);

                    log.info("\n[Credit Services Ingest Rest Client] [uploadChargebackFile] (Response): {}", resource);

                    return true;
                } else {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }
            } else {
                log.error("\n[Credit Services Ingest Rest Client] [uploadChargebackFile] (ERROR): Response was null");
                return false;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public boolean handleReturnException(String transactionId, User user, boolean markAsHandled, String notes) {
        log.info("\n[Credit Services Ingest Rest Client] [handleReturnException] (POST)");
        ReturnRecordResource returnRecord = new ReturnRecordResource();
        returnRecord.setOriginalDepositTransactionId(transactionId);
        returnRecord.setApproved(true);
        returnRecord.setApprovedBy(mapper.mapUserDomainToUserResource(user));
        returnRecord.setNotes(notes);

        log.info("\n[Credit Services Ingest Rest Client] [handleReturnException] (Request): {}", returnRecord);

        try {
            ClientResponse response = client.post()
                    .uri("/returns/approveException")
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(returnRecord)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Credit Services Ingest Rest Client] [handleReturnException] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Credit Services Ingest Rest Client] [handleReturnException] (Raw Response): {}", rawResponse);

                if (response.statusCode() == HttpStatus.CREATED) {
                    ReturnRecordResource resource = StringToResource.convert(rawResponse, ReturnRecordResource.class);

                    log.info("\n[Credit Services Ingest Rest Client] [handleReturnException] (Response): {}", resource != null ? resource : "(null)");

                    return true;
                } else {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }
            } else {
                log.error("\n[Credit Services Ingest Rest Client] [handleReturnException] (ERROR): Response was null");
                return false;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public boolean uploadReturnFile(ReturnFileUploadResource returnFileUploadResource) {
        log.info("\n[Credit Services Ingest Rest Client] [uploadReturnFile] (POST): {}", returnFileUploadResource.getFilename());

        returnFileUploadResource.setUploadedBy(this.mapper.mapUserDomainToUserResource(returnFileUploadResource.getUser()));

        try {
            ClientResponse response = client.post()
                    .uri("/returns")
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(returnFileUploadResource)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Credit Services Ingest Rest Client] [uploadReturnFile] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Credit Services Ingest Rest Client] [uploadReturnFile] (Raw Response): {}", rawResponse);

                if (response.statusCode().is2xxSuccessful()) {
                    ReturnFileResource resource = StringToResource.convert(rawResponse, ReturnFileResource.class);

                    log.info("\n[Credit Services Ingest Rest Client] [uploadReturnFile] (Response): COUNT: {}", resource != null ? resource : "(null)");

                    return true;
                } else {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }
            } else {
                log.error("\n[Credit Services Ingest Rest Client] [uploadReturnFile] (ERROR): Response was null");
                return false;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public boolean uploadRefundFile(NewRefundFileModel refundFile) {
        log.info("\n[Credit Services Ingest Rest Client] [uploadRefundFile] (POST): {}", refundFile.getFilename());

        RefundFileUploadResource refundFileUploadResource = new RefundFileUploadResource();
        refundFileUploadResource.setUploadedBy(this.mapper.mapUserDomainToUserResource(refundFile.getUploadedBy()));
        refundFileUploadResource.setFilename(refundFile.getFilename());
        refundFileUploadResource.setFileHeaders(refundFile.getFileHeaders());
        refundFileUploadResource.setRefunds(this.mapper.mapRefundDomainsToResources(refundFile.getRefunds()));

        try {
            ClientResponse response = client.post()
                    .uri("/refunds/file")
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(refundFileUploadResource)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Credit Services Ingest Rest Client] [uploadRefundFile] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Credit Services Ingest Rest Client] [uploadRefundFile] (Raw Response): {}", rawResponse);

                if (response.statusCode().is2xxSuccessful()) {
                    ReturnFileResource resource = StringToResource.convert(rawResponse, ReturnFileResource.class);

                    log.info("\n[Credit Services Ingest Rest Client] [uploadRefundFile] (Response): COUNT: {}", resource != null ? resource : "(null)");

                    return true;
                } else {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }
            } else {
                log.error("\n[Credit Services Ingest Rest Client] [uploadRefundFile] (ERROR): Response was null");
                return false;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public RefundReversalModel submitRefundReversalRequest(RefundReversalModel reversal, String refundRequestId) {
        log.info("\n[Credit Services Ingest Rest Client] [submitRefundReversalRequest] (POST)");
        RefundReversalResource refundReversalResource = mapper.mapRefundReversalDomainToResource(reversal);
        refundReversalResource.setSubmittedBy(mapper.mapUserDomainToUserResource(authHandler.getCurrentUser()));

        log.info("\n[Credit Services Ingest Rest Client] [submitRefundReversalRequest] (Request): {}", refundReversalResource);

        try {
            ClientResponse response = client.post()
                    .uri("/refunds/{refundRequestId}/reverse", refundRequestId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(refundReversalResource)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Credit Services Ingest Rest Client] [submitRefundReversalRequest] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Credit Services Ingest Rest Client] [submitRefundReversalRequest] (Raw Response): {}", rawResponse);

                RefundReversalResource resource = StringToResource.convert(rawResponse, RefundReversalResource.class);

                log.info("\n[Credit Services Ingest Rest Client] [submitRefundReversalRequest] (Response): COUNT: {}", resource != null ? resource : "(null)");

                return mapper.mapRefundReversalResourceToDomain(resource);
            } else {
                log.error("\n[Credit Services Ingest Rest Client] [submitRefundReversalRequest] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public ReturnFeeReversalModel submitReturnFeeReversalRequest(ReturnFeeReversalModel reversal, String returnId) {
        log.info("\n[Credit Services Ingest Rest Client] [submitReturnFeeReversalRequest] (POST)");
        ReturnFeeReversalResource returnFeeReversalResource = mapper.mapReturnFeeReversalDomainToResource(reversal);
        returnFeeReversalResource.setSubmittedBy(mapper.mapUserDomainToUserResource(authHandler.getCurrentUser()));

        log.info("\n[Credit Services Ingest Rest Client] [submitReturnFeeReversalRequest] (Request): {}", returnFeeReversalResource);

        try {
            ClientResponse response = client.post()
                    .uri("/returns/{returnId}/fee/reverse", returnId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(returnFeeReversalResource)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Credit Services Ingest Rest Client] [submitReturnFeeReversalRequest] (Status Code): {}",
                        response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Credit Services Ingest Rest Client] [submitReturnFeeReversalRequest] (Raw Response): {}", rawResponse);

                // EPS-9531: Handle non-2xx response codes without attempting to serialize into resource object
                if (!response.statusCode().is2xxSuccessful()) {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }
                ReturnFeeReversalResource resource = StringToResource.convert(rawResponse, ReturnFeeReversalResource.class);

                log.info("\n[Credit Services Ingest Rest Client] [submitReturnFeeReversalRequest] (Response): COUNT: {}", resource != null ? resource : "(null)");

                return mapper.mapReturnFeeReversalResourceToDomain(resource);
            } else {
                log.error("\n[Credit Services Ingest Rest Client] [submitReturnFeeReversalRequest] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public RefundReversalModel approveRefundReversalRequest(RefundReversalModel reversal, String refundRequestId, String notes, boolean approved) {
        log.info("\n[Credit Services Ingest Rest Client] [approveRefundReversalRequest] (POST)");

        log.info("\n[Credit Services Ingest Rest Client] [approveRefundReversalRequest] (Request): {}", reversal);

        String action = "approveReversal";
        String notatedAction = "APPROVED";
        LogType logType = LogType.APPROVAL_ACCEPTED;
        if (!approved) {
            action = "rejectReversal";
            notatedAction = "REJECTED";
            logType = LogType.APPROVAL_REJECTED;
        }

        RefundReversalResource reversalResource = mapper.mapRefundReversalDomainToResource(reversal);

        try {
            ClientResponse response = client.post()
                    .uri("/refunds/{refundRequestId}/{action}", refundRequestId, action)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(reversalResource)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Credit Services Ingest Rest Client] [approveRefundReversalRequest] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Credit Services Ingest Rest Client] [approveRefundReversalRequest] (Raw Response): {}", rawResponse);

                RefundReversalResource resource = StringToResource.convert(rawResponse, RefundReversalResource.class);

                log.info("\n[Credit Services Ingest Rest Client] [approveRefundReversalRequest] (Response): COUNT: {}", resource != null ? resource : "(null)");

                this.addRefundRequestLog(refundRequestId, logType, "Refund Reversal Request: " + notatedAction + ", " + notes);

                return mapper.mapRefundReversalResourceToDomain(resource);
            } else {
                log.error("\n[Credit Services Ingest Rest Client] [approveRefundReversalRequest] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    @RestClientOperation(httpMethod = HttpMethod.POST, endpoint = "/misapplied-payments", description = "Re-allocated misapplied payment (request={request})")
    public MisappliedPaymentRequestModel submitNewMisappliedPaymentRequest(NewMisappliedPaymentRequestModel request) {

        NewMisappliedPaymentRequestResource requestResource = mapper.mapMisappliedPaymentRequestToResource(request);
        requestResource.setCreatedBy(mapper.mapUserDomainToUserResource(authHandler.getCurrentUser()));

        // FIXME: There are no misapplied reasons right now, and "dummy" values are breaking things
        requestResource.setReason(null);

        try {
            ClientResponse response = client.post()
                    .uri("/misapplied-payments")
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .syncBody(requestResource)
                    .exchange()
                    .block();

            if (response != null) {
                String rawResponse = response.bodyToMono(String.class).block();
                if (!response.statusCode().is2xxSuccessful()) {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }

                MisappliedPaymentRequestResource resource = StringToResource.convert(rawResponse, MisappliedPaymentRequestResource.class);

                return mapper.mapMisappliedPaymentRequestResourceToDomain(resource);
            } else {
                log.error("\n[Credit Services Ingest Rest Client] [submitNewMisappliedPaymentRequest] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public boolean handleMisappliedPaymentApproval(String requestId, boolean approved) {
        MisappliedPaymentUpdateResource updateResource = new MisappliedPaymentUpdateResource();

        updateResource.setApprovedBy(mapper.mapUserDomainToUserResource(authHandler.getCurrentUser()));
        updateResource.setApproved(approved);

        try {
            client.put()
                    .uri("/misapplied-payments/{id}", requestId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .bodyValue(updateResource)
                    .retrieve()
                    .bodyToMono(MisappliedPaymentRequestResource.class)
                    .block();

            return true;
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }
}
