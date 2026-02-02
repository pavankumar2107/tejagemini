package com.charter.payment.creditservices.ui.backend.bl.service.client.paymenthelper.resource;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class AccountSearchResultResource {
    List<AccountResource> spcAccountDivisionList = new ArrayList<>();
}
