package com.charter.payment.creditservices.ui.backend.bl.service.client.spm.mapper;

import com.charter.payment.common.exception.ValidationException;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.bl.service.client.spm.resources.CardPaymentMethodResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.spm.resources.EFTPaymentMethodResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.spm.resources.PaymentMethodResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource.EFTConditionalDepositResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource.EFTPaymentMethodInstanceResource;
import org.mapstruct.*;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

import static org.springframework.util.ObjectUtils.isEmpty;

@Mapper(
	componentModel = "spring",
	injectionStrategy = InjectionStrategy.CONSTRUCTOR,
	collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
	nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface StoredPaymentMethodServicesMapper {

	default PaymentMethodInfoModel mapPaymentMethodResourceToDomain(PaymentMethodResource resource) {
		if (resource == null) {
			return null;
		} else if (resource instanceof CardPaymentMethodResource) {
			return mapCardPaymentMethodDomainToResource((CardPaymentMethodResource) resource);
		} else if (resource instanceof EFTPaymentMethodResource) {
			return mapEFTPaymentMethodDomainToResource((EFTPaymentMethodResource) resource);
		} else {
			throw new ValidationException("Invalid PaymentMethod from SPM: ", resource.getClass().getSimpleName());
		}
	}

	@Mapping(target = "cardName", source = "cardholderName")
	@Mapping(target = "cardType", source = "cardType")
	@Mapping(target = "cardExpDate", source = "expirationDate")
	@Mapping(target = "cardLastFour", source = "lastFourNumbers")
	@Mapping(target = "cardAuth", ignore = true)
	@Mapping(target = "cardAuthReversal", ignore = true)
	@Mapping(target = "cardChargebacks", ignore = true)
	CreditCardModel mapCardPaymentMethodDomainToResource(CardPaymentMethodResource resource);

	@AfterMapping
	default void afterMapping(@MappingTarget CreditCardModel target, CardPaymentMethodResource source) {
		CreditCardAuthModel auth = new CreditCardAuthModel();
		auth.setAuthToken(source.getCardTokenNumber());
		target.setCardAuth(auth);
	}

	@Mapping(target = "accountHolderName", source = "accountHolderName")
	@Mapping(target = "maskedAccountNumber", ignore = true)
	@Mapping(target = "responseCode", ignore = true)
	@Mapping(target = "EFTReturn", ignore = true)
	ElectronicFundsTransferModel mapEFTPaymentMethodDomainToResource(EFTPaymentMethodResource resource);

	default YearMonth mapStringToYearMonth(String s) {
		return isEmpty(s) ? null : YearMonth.parse(s, DateTimeFormatter.ofPattern("yy-MM"));
	}

	default String mapYearMonthToString(YearMonth ym) {
		return isEmpty(ym) ? null : ym.format(DateTimeFormatter.ofPattern("yy-MM"));
	}

	default YearMonthModel mapStringToYearMonthModel(String s) {
		return isEmpty(s) ? null : YearMonthModel.from(YearMonth.parse(s, DateTimeFormatter.ofPattern("yy-MM")));
	}
}
