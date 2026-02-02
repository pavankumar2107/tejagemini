import * as React from 'react';
import {Badge} from "react-bootstrap";
import {RefundStatusColours} from "../../../../enums/research-enum-helper";
import {PaymentExceptionsStatus} from "../../../../enums/research";
import {Allocation, Refunds} from "research";
import {resolveBillerInstanceId} from "../../../Utilities/AllocationHelper";

export type ExpandedTransactions = {
	original_allocation: JSX.Element[];
	refund_allocations: JSX.Element[];
};

export function RefundsAndAllocations(allocations: Allocation[], timestamp: Date, refunds: Refunds): ExpandedTransactions[] {
	const transactions_expanded: ExpandedTransactions[] = [];

	for (const key in allocations) {
		let allocation_refunded = 0;

		const index = transactions_expanded.push({
			original_allocation: [],
			refund_allocations: []
		}) - 1;

		const allocation = allocations[key];

		for (const key in refunds) {
			const refund = refunds[key];
			const amount_refunded_to_alloc = refund.allocations.find(obj => {
				return obj.ban === allocation.ban;
			}).amount;
			if (amount_refunded_to_alloc == 0) {
				continue;
			}

			allocation_refunded += amount_refunded_to_alloc;

			transactions_expanded[index].refund_allocations.push(
				<tr key={`refund-${allocation.scDivId}-${allocation.ban}-${refund.refundRequestId}`}
					className="refund-row">
					<td>Refund</td>
					<td></td>
					<td><small className="date">{new Date(refund.timestamp).toUTCDateTimeString()}</small></td>
					<td>$-{amount_refunded_to_alloc} (${allocation.amount - allocation_refunded})</td>

					<td className="info-field" colSpan={3}>

						<div className="refund-info-flex-container">
							<div className="refund-info mt-0">
								<div>
									<span>Request Type:</span>
									<pre className="mb-0">{refund.requestType.remove_underscores()}</pre>
								</div>
								<div>
									<span>Reason Code:</span>
									<pre className="mb-0">{refund.reasonCode}</pre>
								</div>
								<div>
									<span>Refund Status:</span>
									<pre className="mb-0"><Badge
										variant={Object(RefundStatusColours)[refund.status]}>{refund.status.remove_underscores()}</Badge></pre>
								</div>
								{
									refund.approver ?
										<div>
											<span>Approver:</span>
											<pre className="mb-0">{refund.approver.name.combined_name}</pre>
										</div>
										:
										""
								}
								{
									refund.status == PaymentExceptionsStatus.EXCEPTION ?
										<div className="append-to-prev">
											<pre
												className="mb-0"><small>{refund.exceptions[refund.exceptions.length - 1].refundExceptionMessage}</small></pre>
										</div>
										:
										""
								}
								{
									refund.status == PaymentExceptionsStatus.REJECTED ?
										<div className="append-to-prev">
											<pre
												className="mb-0"><small>{refund.exceptions[refund.exceptions.length - 1].refundExceptionMessage}</small></pre>
										</div>
										:
										""
								}
							</div>

							<div className="refund-info notes mt-0">
								<div>
									<span>Notes:</span>
									<pre className="mb-0 pre-wrap"><small>{refund.notes}</small></pre>
								</div>
							</div>
						</div>
					</td>
				</tr>
			);
		}

		transactions_expanded[index].original_allocation.push(
			<tr key={`alloc-${allocation.scDivId}-${allocation.ban}`} className="original-row">
				<td>Payment Allocation</td>
				<td><small><pre className="mb-0">{allocation.scDivId}-<br />{allocation.ban}<br />@{resolveBillerInstanceId(allocation.billerInstanceId, allocation)}</pre></small></td>
				<td><small className="date">{new Date(timestamp).toUTCDateTimeString()}</small></td>
				<td>${allocation.amount}</td>
			</tr>
		);
	}

	return transactions_expanded;
}