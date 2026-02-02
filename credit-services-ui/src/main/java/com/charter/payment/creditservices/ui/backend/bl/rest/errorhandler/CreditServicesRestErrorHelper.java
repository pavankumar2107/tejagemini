package com.charter.payment.creditservices.ui.backend.bl.rest.errorhandler;

import com.charter.payment.creditservices.ui.backend.bl.logging.StringToResource;
import com.charter.payment.rest.common.ErrorResponseResource;
import org.springframework.http.HttpStatusCode;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.charter.payment.rest.common.ErrorResponseType.UNSUCCESSFUL;

public class CreditServicesRestErrorHelper {
    public static RestError handleResponseException(HttpStatusCode httpStatus, String rawResponse, String resourceName) {
        ErrorResponseResource defaultError = new ErrorResponseResource(UNSUCCESSFUL, LocalDateTime.now(), new String[] { rawResponse });
        ErrorResponseResource error = defaultError;
        try {
            error = StringToResource.convert(rawResponse, ErrorResponseResource.class);
        } catch (Exception ex) {
            // suppress, the sentinel value will be maintained
        } finally {
            // double check that error is not null because the conversion could result in a null deserialisation
            if (error == null) {
                error = defaultError;
            }
        }

        if (ObjectUtils.isEmpty(error.getMessages())) {
            error.setMessages(new String[] { error.getMessage() });
        }
        String errorMessage = String.join(",", error.getMessages());

        switch (httpStatus.value()) {
            case 405: // METHOD_NOT_ALLOWED:
                return new RestError(
                        "405 Method Not Allowed (unknown method used)",
                        resourceName,
                        CreditServicesErrorCode.HTTP_METHOD_NOT_ALLOWED);

            case 400: // BAD_REQUEST
                if (
                        Arrays.stream(error.getMessages()).anyMatch(str ->
                            {
                                Matcher m = Pattern.compile("^.+ File with filename .* already exists within datastore$", Pattern.CASE_INSENSITIVE).matcher(str);
                                return m.matches();
                            }
                        )
                ) {
                    return new RestError(
                            errorMessage,
                            resourceName,
                            CreditServicesErrorCode.DUPLICATE_UPLOAD_ERROR);
                } else {
                    return new RestError(
                            String.join(",", error.getMessages()),
                            resourceName,
                            CreditServicesErrorCode.VALIDATION_ERROR);
                }

            case 500: // INTERNAL_SERVER_ERROR
            default:

                if (Arrays.stream(error.getMessages()).anyMatch(str -> str.contains("The following validation issues were found"))) {
                    return new RestError(
                            errorMessage,
                            resourceName,
                            CreditServicesErrorCode.VALIDATION_ERROR);
                }

                return new RestError(
                        errorMessage,
                        resourceName,
                        CreditServicesErrorCode.SYSTEM_ERROR
                        );
        }
    }
}
