import { PaymentDepositType, PaymentMethod } from "../../../enums/research";
import { CreditCard, ElectronicFundsTransfer, PaymentMethodInfo } from "research";
import Icon from "../../Shared_Page_Parts/Icon";
import { PaymentDepositTypeTexts } from "../../../enums/research-enum-helper";
import * as React from "react";
import { useEffect } from "react";
import { CreditCardDetails } from "../../Common/PaymentMethods/CreditCardDetails";
import { getPaymentMethodInfoName } from "../../Utilities/PaymentMethodUtils";
import { EFTDetails } from "../../Common/PaymentMethods/EFTDetails";

export type PaymentMethodCellProps = {
	paymentMethod: string;
	paymentMethodInfo: PaymentMethodInfo;
	paymentDepositType: PaymentDepositType;
};

export function PaymentMethodCell(props: PaymentMethodCellProps): JSX.Element {
	const [name, setName] = React.useState<string|undefined>(undefined);
	const [paymentMethod, setPaymentMethod] = React.useState<PaymentMethod>(PaymentMethod[props.paymentMethod as keyof typeof PaymentMethod]);

	useEffect(() => {
		setPaymentMethod(PaymentMethod[props.paymentMethod as keyof typeof PaymentMethod]);
	}, [props.paymentMethod]);

	useEffect(() => {
		setName(getPaymentMethodInfoName(paymentMethod, props.paymentMethodInfo));
	}, [paymentMethod, props.paymentMethodInfo]);

	if (name !== undefined) {
		return (
			<div className="payment-method-td">
				<span>{name}</span>
				{
					// if name is defined, then we know this is either a CC or EFT
					paymentMethod === PaymentMethod.CC
						? <CreditCardDetails cc={props.paymentMethodInfo as CreditCard} />
						: <EFTDetails eft={props.paymentMethodInfo as ElectronicFundsTransfer} />
				}
				<p className="mb-0"><span className="date">{
					props.paymentDepositType == PaymentDepositType.CONDITIONAL_DEPOSIT ? <><Icon name="ki-autopay" colour="#212529" /> </> :
						props.paymentDepositType == PaymentDepositType.DEPOSIT ? <><Icon name="ki-autopay" className="temporary-one-time-icon" colour="#212529" /> </> :
							""
				}
					{Object(PaymentDepositTypeTexts)[props.paymentDepositType]}</span></p>
			</div>
		);
	} else if (paymentMethod == PaymentMethod.CASH) {
		return (
			<div className="payment-method-td">
				<p className="mb-0">{/*<span><Icon name="ki-bank" colour="#353131" /></span> -- TODO: request an icon*/} <span>Cash</span></p>
				<p className="mb-0"><small className="date">{Object(PaymentDepositTypeTexts)[props.paymentDepositType]}</small></p>
			</div>
		);
	} else {
		return <>props.paymentMethod</>;
	}
}