package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;

@Data
public class ReturnFileUploadResource {
    private UserResource uploadedBy;
    private User user;
    private String filename;
    private List<Map<String, Object>> returns;
    @NotEmpty
    private String fileHeaders = null;
    private ReturnSourceResource returnSource;
}
