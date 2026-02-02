import { Allocation, ElectronicFundsTransfer, ElectronicFundsTransferReturn, Transaction } from "research";
import * as React from "react";
import { RefundsAndAllocations } from "../../Components/Exceptions/Returns/RefundsAndAllocations";
import { PaymentDepositType, PaymentMethod } from "../../../enums/research";
import { PermissionCheck, useAuthDataContext } from "../../Authentication/AuthDataProvider";
import { Badge, Button } from "react-bootstrap";
import { RefundStatusColours } from "../../../enums/research-enum-helper";
import { ReturnExpandedDetails } from "../../Components/Exceptions/Returns/ReturnExpandedDetails";
import CreditServicesGlobals from "global";

function getFeeReversalAllocation(EFTReturn?: ElectronicFundsTransferReturn): Allocation | undefined {
	return EFTReturn.allocations.find(s =>
		s.amount == EFTReturn.returnFee &&
		s.reversals != null &&
		s.reversals.length > 0
	);
}

export function ReturnsExpandedInfo({transaction, reversalModalLauncher}: {transaction: Transaction, reversalModalLauncher: (transaction: Transaction, readonly?: boolean) => void}): JSX.Element{
	const {auth_data} = useAuthDataContext();
	const auth: CreditServicesGlobals.User = auth_data.get_user;
	const transactions_expanded = RefundsAndAllocations(transaction.paymentTransaction.allocations, transaction.paymentTransaction.timestamp, transaction.refunds);

	const transaction_info: JSX.Element[] = [];
	const transaction_adjustments: JSX.Element[] = [];

	if (transaction.paymentTransaction.payment.paymentMethodIdentifier == PaymentMethod.EFT) {
		const payment_info: ElectronicFundsTransfer = transaction.paymentTransaction.payment.paymentMethodInfo as ElectronicFundsTransfer;

		if (transaction.paymentTransaction.payment.paymentDepositType == PaymentDepositType.DEPOSIT) {
			transaction_info.push(
				<tr key={`eft-validate-${transaction.paymentTransaction.cpsTransId}`} className="eft-validate-row">
					<td>EFT Deposit</td>
					<td><small className="date">{new Date(transaction.paymentTransaction.timestamp).toUTCDateTimeString()}</small></td>
					<td>${transaction.paymentTransaction.amount.format_number()}</td>
					<td colSpan={4}>

						<div className="eft-validate-flex-container">

							<div className="eft-validate-info mt-0">
								<div>
									<span>Account #:</span> <pre className="mb-0">{payment_info.maskedAccountNumber}</pre>
								</div>
								<div>
									<span>Routing #:</span> <pre className="mb-0">{payment_info.routingNumber}</pre>
								</div>
								<div>
									<span>Response Code:</span> <pre className="mb-0">{payment_info.responseCode}</pre>
								</div>
							</div>
						</div>

					</td>
				</tr>
			);
		}

		if (payment_info.return?.returnFee > 0) {

			const EFTReturn = payment_info.return;

			const reversalAllocation = getFeeReversalAllocation(EFTReturn);

			transaction_adjustments.push(

				<tr key={`eft-return-${transaction.paymentTransaction.cpsTransId}`} className="eft-return-row">
					<td>Return Fee</td>
					<td><small className="date">{new Date(payment_info.return.returnTimestamp).toUTCDateTimeString()}</small></td>
					<td>${payment_info.return.returnFee}</td>
					<td colSpan={2}>

						<div className="eft-return-flex-container">

							<div className="eft-return-info">
								<div>
									<span>Reason:</span>
									<pre className="mb-0">{payment_info.return.returnReasonCode.toString().remove_underscores()}</pre>
								</div>
							</div>

						</div>

					</td>
					<td>
						{
							PermissionCheck.hasFeeReversalPermission(auth) && !reversalAllocation ?
								<Button
									size="sm"
									variant="danger"
									onClick={(): void => reversalModalLauncher(transaction)}
								>Reverse</Button>
								:
								""
						}
					</td>
				</tr>
			);

			if (reversalAllocation) {
				reversalAllocation.reversals.forEach(reversal => {
					transaction_adjustments.push(
						<tr key={`reversal-${reversal.reversalId}`} className="reversal-row" data-reversal-id={reversal.reversalId}>
							<td>Return Fee Reversal<br/>
								({EFTReturn.returnId} / {reversal.reversalId})
							</td>
							<td><small className="date">{new Date(reversal.timestamp).toUTCDateTimeString()}</small></td>
							<td>${reversal.amount}</td>
							<td className="info-field" colSpan={3}>

								<div className="refund-info-flex-container">
									<div className="refund-info mt-0">
										<div>
											<span>Reversal Status:</span> <pre className="mb-0"><Badge variant={Object(RefundStatusColours)[reversal.status]}>{reversal.status?.toString().remove_underscores()}</Badge></pre>
										</div>
										<div>
											<span>Submitted By:</span> <pre className="mb-0">{reversal.submittedBy?.name?.combined_name || "UNKNOWN"} / {reversal.submittedBy?.ID || "UNKNOWN"}</pre>
										</div>
									</div>

									<div className="refund-info notes mt-0">
										<div>
											<span>Notes:</span>
											<pre className="mb-0 pre-wrap"><small>{reversal.notes}</small></pre>
										</div>
									</div>
								</div>

							</td>
						</tr>
					);
				});
			}
		}
	}

	const expanded: JSX.Element[] = [];

	for (const transaction_group_key in transactions_expanded) {
		for (const transaction_key in transactions_expanded[transaction_group_key].original_allocation) {
			expanded.push(transactions_expanded[transaction_group_key].original_allocation[transaction_key]);
		}
	}

	const eftreturn = (transaction.paymentTransaction.payment.paymentMethodInfo as ElectronicFundsTransfer).return;
	console.debug("EFT Return", eftreturn);

	return (
		<div>
			<table className="expanded-table">
				<thead>
				<tr>
					<td>Type</td>
					<td>Date</td>
					<td>Amount</td>

					<td colSpan={4}>Info</td>
				</tr>
				</thead>
				<tbody>
				{transaction_info}
				{transaction_adjustments}
				</tbody>
			</table>

			<p></p>

			<ReturnExpandedDetails eftReturn={eftreturn} expanded={expanded} />
		</div>
	);
}
