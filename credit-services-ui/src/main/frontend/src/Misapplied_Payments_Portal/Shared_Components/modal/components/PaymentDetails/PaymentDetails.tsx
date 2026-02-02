import * as React from "react";
import { Col, Row } from "react-bootstrap";
import { CreditCard, ElectronicFundsTransfer } from "research";

export interface PaymentDetailsProps {
    cpsTransId: string;
    timestamp: Date;
    amount: number;
    card?: CreditCard;
    eft?: ElectronicFundsTransfer;
}

export function PaymentDetails(props: PaymentDetailsProps): JSX.Element {
	const {cpsTransId, timestamp, amount} = props;

	let paymentMethodInfo, customerName;

	if (props.card) {
		paymentMethodInfo = <>
			CC<br />
			<span>
				<ul>
					<li>Account Holder: {props.card.cardName?.remove_sensitive_cc_info(props.card)}</li>
					<li>Card Type: {props.card.cardType}</li>
					<li>Card Token: {props.card.cardAuth?.authToken}</li>
				</ul>
			</span>
		</>;
		customerName = props.card.cardName?.remove_sensitive_cc_info(props.card);
	} else if (props.eft) {
		paymentMethodInfo = <>
			EFT<br />
			<span>
				<ul>
					<li>Account Holder: {props.eft.accountName}</li>
					<li>Account Number: XXXX{props.eft.maskedAccountNumber}</li>
					<li>Routing Number: {props.eft.routingNumber}</li>
				</ul>
			</span>
		</>;
		customerName = props.eft.accountName;
	}

	return (
		<Row className="mt-2">
			<Col className="hide-overflow">
				<h5>Payment Details</h5>
				<div className="well side-by-side-with-bg">
					<p className="mb-0"><strong>SPS Transaction ID:</strong> {cpsTransId}</p>
					<p className="mb-0"><strong>Payment Date:</strong> {new Date(timestamp).toUTCDateTimeString() || <em>unknown</em>}</p>
					<p className="mb-0"><strong>Payment Amount:</strong> ${amount}</p>
					<p className="mb-0"><strong>Payment Method:</strong> {paymentMethodInfo}</p>
				</div>
			</Col>
		</Row>
	)
}