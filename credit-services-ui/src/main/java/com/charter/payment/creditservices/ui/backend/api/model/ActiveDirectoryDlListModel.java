package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class ActiveDirectoryDlListModel {

    @JsonProperty("dlList")
    private List<String> dlList;

    public ActiveDirectoryDlListModel(List<String> dlList) {
        this.dlList = dlList;
    }

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
