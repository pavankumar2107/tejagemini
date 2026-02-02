package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.APIResponseErrorCode;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class APIResponseStatusModel {
    public static APIResponseStatusModel SUCCESS = APIResponseStatusModel.builder().success(true).build();

    public boolean success;
    public APIResponseErrorCode errorCode;
    public String errorMessage;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
