package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ChargebackFileUploadResource {
    private UserResource uploadedBy;
    private String filename;
    private String fileHeaders;
    private List<Map<String, Object>> chargebacks;
}
