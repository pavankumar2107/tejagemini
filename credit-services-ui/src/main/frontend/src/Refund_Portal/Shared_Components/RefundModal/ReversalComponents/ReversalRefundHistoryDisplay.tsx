import * as React from "react";
import { useSelector } from "react-redux";
import { SiteState } from "../../../../Store/Store";
import {
	refundTotalChargebackAmount,
	refundTotalReversibleAmount,
} from "../RefundModalSubComponents/RefundModalUtilities";

export function ReversalRefundHistoryDisplay(): JSX.Element {
	const refundModalData = useSelector((state: SiteState) => state.refundModalData);

	return <div className="well side-by-side-with-bg">
		<p className="mb-0"><strong>Amount Held by
			Chargebacks:</strong> ${(refundTotalChargebackAmount(refundModalData.transaction, refundModalData.refund)).format_money()}
		</p>
		<br />
		<p className="mb-0"><strong>Available to
			Reverse:</strong> ${refundTotalReversibleAmount(refundModalData.transaction, refundModalData.refund).format_money()}
		</p>
	</div>;
}