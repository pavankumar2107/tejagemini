import { ElectronicFundsTransfer, Transaction } from "research";
import * as React from "react";
import { RefundsAndAllocations } from "../../Components/Exceptions/Returns/RefundsAndAllocations";
import { PaymentDepositType, PaymentMethod } from "../../../enums/research";
import { ReturnExpandedDetails } from "../../Components/Exceptions/Returns/ReturnExpandedDetails";

export function ReturnsExceptionsExpandedInfo({transaction}: {transaction: Transaction}): JSX.Element{
	const transactions_expanded = RefundsAndAllocations(transaction.paymentTransaction.allocations, transaction.paymentTransaction.timestamp, transaction.refunds);

	const transaction_info: JSX.Element[] = [];

	if (transaction.paymentTransaction.payment.paymentMethodIdentifier == PaymentMethod.EFT) {
		const payment_info: ElectronicFundsTransfer = transaction.paymentTransaction.payment.paymentMethodInfo as ElectronicFundsTransfer;

		if (transaction.paymentTransaction.payment.paymentDepositType == PaymentDepositType.DEPOSIT) {
			transaction_info.push(
				<tr key={`eft-validate-${transaction.paymentTransaction.cpsTransId}`} className="eft-validate-row">
					<td>EFT Deposit</td>
					<td><small className="date">{new Date(transaction.paymentTransaction.timestamp).toUTCDateTimeString()}</small></td>
					<td>${transaction.paymentTransaction.amount.format_number()}</td>
					<td colSpan={3}>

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
				</tbody>
			</table>

			<p></p>

			<ReturnExpandedDetails eftReturn={eftreturn} expanded={expanded} />
		</div>
	);
}