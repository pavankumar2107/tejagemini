import {PaymentDepositType, PaymentMethod} from "../../../enums/research";
import {CreditCard, OptimizedTransaction, Payment} from "research";
import * as React from "react";
import { useEffect, useState } from "react";
import { CopyableText } from "../../Utilities/CopyableText";

export type SPSTransactionIDCellProps = {
	paymentTransaction?: Payment;
	transactionIdSet?: TransactionIdSet;
}

export type TransactionIdSet = {
	spsTransactionId: string;
	providerRefId?: string;
};

export function getTransactionIds(paymentTransaction: Payment): TransactionIdSet {
	const spsTransactionId = paymentTransaction.cpsTransId;
	let providerRefId: string | undefined;

	if (
		paymentTransaction.payment.paymentMethodIdentifier == PaymentMethod.CC &&
		paymentTransaction.payment.paymentDepositType == PaymentDepositType.DEPOSIT
	) {
		const CC: CreditCard = paymentTransaction.payment.paymentMethodInfo as CreditCard;
		providerRefId = CC.cardAuth.authTransId;
	}
	
	return {
		spsTransactionId,
		providerRefId,
	};
}

export function SPSTransactionIDCell(props: SPSTransactionIDCellProps): JSX.Element {
	const [extra, setExtra] = useState(<></>);
	const [spsTransactionId, setSpstransactionId] = useState("");

	const payment = props.transactionIdSet ? undefined : props.paymentTransaction.payment;

	useEffect(() => {	
		if( props.transactionIdSet ){
			setSpstransactionId( props.transactionIdSet.spsTransactionId );
		
			if( props.transactionIdSet.providerRefId ){
				setExtra(
					<small>
						<br />(<CopyableText text={props.transactionIdSet.providerRefId} />)
					</small>
				);
			}
		}else{
			setSpstransactionId( props.paymentTransaction.cpsTransId );
		
			if (
				payment.paymentMethodIdentifier == PaymentMethod.CC &&
				payment.paymentDepositType == PaymentDepositType.DEPOSIT
			) {
				const CC: CreditCard = payment.paymentMethodInfo as CreditCard;
				setExtra(
					<small>
						<br />(<CopyableText text={CC.cardAuth.authTransId} />)
					</small>
				);
			}
		}
	}, [payment, props.transactionIdSet]);

	return (
		<>
			<CopyableText text={spsTransactionId} />
			{extra}
		</>
	);
}