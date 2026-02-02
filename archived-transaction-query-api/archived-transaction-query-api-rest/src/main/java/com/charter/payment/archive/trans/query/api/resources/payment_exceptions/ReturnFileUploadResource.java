package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import lombok.Data;
import lombok.ToString;

import java.util.List;
import java.util.Map;

@Data
@ToString
public class ReturnFileUploadResource {
    private UserResource uploadedBy;
    private String filename;
    private List<Map<String, Object>> returns;
}
