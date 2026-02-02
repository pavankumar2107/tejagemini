package com.charter.payment.creditservices.ui.backend.bl.logging;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class StringToResource {
    public static <T> T convert(String raw, Class<?> convertTo) {
        try {
            ObjectMapper om = new ObjectMapper();
            om.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            om.registerModule(new JavaTimeModule());
            if(raw == null) {
                return null;
            }
            @SuppressWarnings("unchecked")
            T t = (T) om.readValue(raw, convertTo);
            return t;
        } catch (IOException ex) {
            // TODO: this isn't really a WebClient exception, but if I left this as an unmappable BodyToMono it
            //  would throw a WebClient exception I believe...
            throw new WebClientResponseException(
                "Unable to deserialize string to resource (" + convertTo + "): " + ex.getMessage(),
                500,
                "JSON Deserialization Error",
                null,
                raw.getBytes(),
                StandardCharsets.UTF_8
            );
        }
    }
}
