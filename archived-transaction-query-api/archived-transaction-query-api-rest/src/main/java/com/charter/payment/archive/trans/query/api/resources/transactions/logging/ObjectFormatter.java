package com.charter.payment.archive.trans.query.api.resources.transactions.logging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import static java.util.Objects.isNull;

public class ObjectFormatter {
    private static ObjectMapper objectMapper = new ObjectMapper();
    public static void setObjectMapper(ObjectMapper objectMapper) {
        ObjectFormatter.objectMapper = objectMapper;
    }
    public static String formatToJson(Object o) {
        if (isNull(o)) {
            return "{}";
        }
        try {
            return objectMapper.writer().writeValueAsString(o);
        } catch (JsonProcessingException e) {
            return String.format("{\"error\": \"Could not parse object of class %s to JSON\"}",
                    o.getClass().getSimpleName());
        }
    }
}
