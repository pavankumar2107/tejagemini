package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ReturnFileUploadResource {
    private UserResource uploadedBy;
    private String filename;
    private List<Map<String, Object>> returns;
}
