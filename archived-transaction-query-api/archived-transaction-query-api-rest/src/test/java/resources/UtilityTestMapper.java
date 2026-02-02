package resources;

import com.charter.payment.archive.persist.domain.ArchivedFDPOTPRecurringTransaction;
import com.charter.payment.archive.trans.query.api.resources.transactions.GenericConditionalDepositResource;
import com.charter.payment.archive.trans.query.api.resources.transactions.PaymentTransactionResource;
import org.mapstruct.Mapping;

import java.util.ArrayList;
import java.util.List;

public interface UtilityTestMapper {

    @Mapping(target = "paymentMethod", ignore = true)
    GenericConditionalDepositResource mapArchivedFDPOTPRecurringTransactionToGenericConditionalDepositResource(ArchivedFDPOTPRecurringTransaction source);

    default PaymentTransactionResource mapArchivedTransactionToPaymentTransactionResource(ArchivedFDPOTPRecurringTransaction source) {
        if (source == null) {
            return null;
        }

        if (source instanceof ArchivedFDPOTPRecurringTransaction) {
            return mapArchivedFDPOTPRecurringTransactionToGenericConditionalDepositResource(source);
        } else {
            throw new UnsupportedOperationException("Transaction of type " + source.getClass() + " is not supported!");
        }
    }

    default List<PaymentTransactionResource> mapArchivedFDPOTPRecurringTransactionListToPaymentTransactionResourceList(List<ArchivedFDPOTPRecurringTransaction> sourceList){

        List<PaymentTransactionResource> resourceList = new ArrayList<>();

        for (ArchivedFDPOTPRecurringTransaction source : sourceList)
        {
            if(source!=null) {
                resourceList.add(mapArchivedTransactionToPaymentTransactionResource(source));
            }
        }

        return resourceList;
    }


}
