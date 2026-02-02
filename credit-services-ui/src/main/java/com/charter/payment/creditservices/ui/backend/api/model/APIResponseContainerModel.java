package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class APIResponseContainerModel<T> {
    private T body;
    private int page;
    private int pageSize;
    private int totalResults;
    private boolean hasPrevPage;
    private boolean hasNextPage;
    private int maxPage;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
