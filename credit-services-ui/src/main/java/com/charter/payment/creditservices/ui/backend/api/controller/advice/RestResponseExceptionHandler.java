package com.charter.payment.creditservices.ui.backend.api.controller.advice;

import com.charter.payment.creditservices.ui.backend.bl.rest.errorhandler.CreditServicesErrorCode;
import com.charter.payment.creditservices.ui.backend.bl.rest.errorhandler.RestError;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Optional;

@RestControllerAdvice
public class RestResponseExceptionHandler {
    @ExceptionHandler(RestError.class)
    public ResponseEntity<RestError> handleResourceNotFound(RestError ex) {
        if (Optional.ofNullable(ex.getErrorCode()).map(CreditServicesErrorCode::getAllowPropagationToEndUser).orElse(false)) {
            return new ResponseEntity<>(ex, ex.getErrorCode().getResponseStatus());
        } else {
            return new ResponseEntity<>(RestError.getDefault(ex.getResourceName()), ex.getErrorCode().getResponseStatus());
        }
    }
}