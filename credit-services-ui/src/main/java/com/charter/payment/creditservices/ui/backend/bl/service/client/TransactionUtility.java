package com.charter.payment.creditservices.ui.backend.bl.service.client;

import com.charter.payment.creditservices.ui.backend.api.model.TransactionModel;

import java.util.List;
import java.util.stream.Collectors;

public class TransactionUtility {
    public static boolean validateRetrievedTransaction(TransactionModel transaction, DivisionUtility.DivisionQueryDetails divisionQueryDetails){
        List<String> retrievedSpcDivIds = transaction.getPaymentTransaction().getAllocations()
                .stream().map(alloc -> alloc.getScDivId()).collect(Collectors.toList());

        boolean isValidTrans = true;

        for(String div : retrievedSpcDivIds){
            if(divisionQueryDetails.invert){ //If invert is true, then retrieved divs should not be in divQueryDetails.divisions
                if(divisionQueryDetails.divisions.contains(div)){
                    isValidTrans = false;
                    break;
                }
            }
            else{ //If invert is false, then retrieved divs should be in divQueryDetails.divisions
                if(!divisionQueryDetails.divisions.contains(div)){
                    isValidTrans = false;
                    break;
                }
            }
        }

        return isValidTrans;
    }
}
