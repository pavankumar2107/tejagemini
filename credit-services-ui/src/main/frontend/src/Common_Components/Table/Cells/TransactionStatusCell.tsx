import * as React from "react";
import { useEffect, useState } from "react";
import { ArchivedPaymentExceptions, CreditCard, CreditCardChargeback, Transaction } from "research";
import { ChargebackStatus, PaymentExceptionsStatus, PaymentMethod } from "../../../enums/research";
import { Badge } from "react-bootstrap";
import { TransactionStatusColours, TransactionStatusIcons } from "../../../enums/research-enum-helper";
import Icon from "../../Shared_Page_Parts/Icon";

export type TransactionStatusCellProps = {
	transaction: Transaction;
	hasArchivedPaymentExceptions?: ArchivedPaymentExceptions;
};

export function TransactionStatusCell({ transaction, hasArchivedPaymentExceptions }: TransactionStatusCellProps): JSX.Element {
	const [hasChargeback, setHasChargeback] = React.useState(false);
	const [chargebackInProgress, setChargebackInProgress] = React.useState(false);
	const [paymentMethod, setPaymentMethod] = React.useState<PaymentMethod>(PaymentMethod[transaction.paymentTransaction.payment.paymentMethodIdentifier as keyof typeof PaymentMethod]);

	const [hasRefundException, setHasRefundException] = useState(Object.values(transaction.refunds).some(s => s.exceptions?.length > 0));
	const [hasActiveRefundException, setHasActiveRefundException] = useState(Object.values(transaction.refunds).some(s => s.status == PaymentExceptionsStatus.EXCEPTION));

	const [statusPrefix, setStatusPrefix] = useState<JSX.Element|undefined>();

	useEffect(() => {
		setPaymentMethod(PaymentMethod[transaction.paymentTransaction.payment.paymentMethodIdentifier as keyof typeof PaymentMethod]);
	}, [transaction.paymentTransaction.payment.paymentMethodIdentifier]);

	useEffect(() => {
		if( paymentMethod === PaymentMethod.CC ){
			
			//Code block to set chargeback status in Archvied tab
			if(hasArchivedPaymentExceptions?.hasChargebacks){
				let archived_chargeback_in_progress = false;
				transaction.paymentExceptions.chargebacks.forEach(function (element: CreditCardChargeback) {
					if (element.chargebackStatus != ChargebackStatus.FINALIZED) {
						archived_chargeback_in_progress = true;
					}
				});
				setHasChargeback(hasArchivedPaymentExceptions.hasChargebacks);
				setChargebackInProgress( archived_chargeback_in_progress );
			}
			else{//Code block to set chargeback status in Recent tab
				const cc = transaction.paymentTransaction.payment.paymentMethodInfo as CreditCard;
				setHasChargeback(cc.cardChargebacks.length > 0 );
				setChargebackInProgress( cc.cardChargebacks.some( chargeback => chargeback.chargebackStatus !== ChargebackStatus.FINALIZED ));
			}
		}else{
			setHasChargeback(false);
			setChargebackInProgress(false);
		}
	}, [paymentMethod, transaction.paymentTransaction.payment.paymentMethodInfo]);

	useEffect(() => {
		if( hasActiveRefundException === false ){
			if( hasRefundException ){
				setStatusPrefix(<Badge className="stacked-status" variant="dark">REFUND EXCEPTION<br />RESOLVED</Badge>);
			}else if(hasChargeback){
				if(chargebackInProgress){
					setStatusPrefix(<Badge className="stacked-status" variant="danger">CHARGEBACK IN PROGRESS</Badge>);
				}else{
					setStatusPrefix(<Badge className="stacked-status" variant="dark">CHARGEBACK RESOLVED</Badge>);
				}
			}
		}else{
			setStatusPrefix(undefined);
		}
	}, [hasChargeback, chargebackInProgress, hasActiveRefundException, hasRefundException]);

	return <>
		{
			hasActiveRefundException
				? (
					<div className="transaction-status-td">
						<Badge className="stacked-status" variant="danger">UNHANDLED REFUND<br />EXCEPTION</Badge>
					</div>
				)
				: <div className="transaction-status-td">
					{
						statusPrefix
					}
					<Badge variant={Object(TransactionStatusColours)[transaction.paymentTransaction.status]}><Icon
						name={`ki-${Object(TransactionStatusIcons)[transaction.paymentTransaction.status]}`} colour="inherit" />
						<span>{transaction.paymentTransaction.status.remove_underscores()}</span></Badge>
				</div>
		}
	</>;
}
