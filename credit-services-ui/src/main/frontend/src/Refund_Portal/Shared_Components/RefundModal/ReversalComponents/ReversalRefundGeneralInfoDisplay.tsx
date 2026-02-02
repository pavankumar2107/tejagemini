import * as React from "react";
import { useSelector } from "react-redux";
import { SiteState } from "../../../../Store/Store";

export function ReversalRefundGeneralInfoDisplay(): JSX.Element {
	const refundModalData = useSelector((state: SiteState) => state.refundModalData);

	return <div className="well side-by-side-with-bg">
		<p className="mb-0"><strong>Refund Request ID:</strong> {refundModalData.refund.refundRequestId}</p>
		<p className="mb-0"><strong>Reversal ID:</strong> {refundModalData.reversalId ?? "N/A"}
		</p>
		<p className="mb-0"><strong>Date:</strong> {new Date(refundModalData.refund.timestamp).toUTCDateTimeString() ||
					<em>unknown</em>}</p>
		<p className="mb-0"><strong>Refund Amount:</strong> ${(refundModalData.refund.amount).format_money() || <em>unknown</em>}</p>
	</div>;
}