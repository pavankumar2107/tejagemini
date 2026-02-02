import {
	CreditCard,
	ElectronicFundsTransfer,
	PaymentMethodInfo,
} from "research";
import { PaymentMethod } from "../../enums/research";

export function getPaymentMethodInfoName(
	paymentMethod: PaymentMethod,
	paymentMethodInfo: PaymentMethodInfo
): string | undefined {
	return paymentMethod === PaymentMethod.CC
		? (paymentMethodInfo as CreditCard).cardName ?? "".remove_sensitive_cc_info(
				paymentMethodInfo as CreditCard
			)
		: paymentMethod === PaymentMethod.EFT
			? (paymentMethodInfo as ElectronicFundsTransfer).accountName
			: undefined;
}
