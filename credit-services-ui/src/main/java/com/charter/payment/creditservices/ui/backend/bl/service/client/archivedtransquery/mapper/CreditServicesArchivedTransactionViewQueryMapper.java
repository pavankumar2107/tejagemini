package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.mapper;

import com.charter.payment.creditservices.ui.backend.api.model.ArchivedTransactionsListViewModel;
import com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource.PaymentTransactionListViewResource;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface CreditServicesArchivedTransactionViewQueryMapper {
    List<ArchivedTransactionsListViewModel> mapPaymentTransactionViewResourceListToArchivedTransactionViewModelList(List<PaymentTransactionListViewResource> resourceList);
    ArchivedTransactionsListViewModel mapPaymentTransactionViewResourceToArchivedTransactionViewModel(PaymentTransactionListViewResource resource);
}
