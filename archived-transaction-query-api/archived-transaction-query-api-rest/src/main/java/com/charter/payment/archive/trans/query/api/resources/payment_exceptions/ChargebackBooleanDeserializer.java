package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

import static org.springframework.util.ObjectUtils.isEmpty;

/**
 * ChargebackBooleanDeserializer
 */
public class ChargebackBooleanDeserializer extends JsonDeserializer<Boolean> {
    @Override
    public Boolean deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JsonProcessingException {
        String text = jsonParser.getText();
        if (isEmpty(text))
            return null;
        if (text.equalsIgnoreCase("Y"))
            return true;
        if (text.equalsIgnoreCase("N"))
            return false;

        throw new IllegalArgumentException("Invalid argument for ChargebackBoolean: " + text);
    }
}
