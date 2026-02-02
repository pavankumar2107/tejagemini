import * as React from "react";
import { useSelector } from "react-redux";
import { SiteState } from "../../../../Store/Store";
import {
	transactionTotalRefundableAmount,
	transactionTotalRefundedAmount,
} from "../RefundModalSubComponents/RefundModalUtilities";

export function RegularRefundHistoryDisplay(): JSX.Element {
	const refundModalData = useSelector((state: SiteState) => state.refundModalData);

	return <div className="well side-by-side-with-bg">
		<p className="mb-0"><strong>Amount
			Refunded:</strong> ${(transactionTotalRefundedAmount(refundModalData.transaction, true)).format_money()}
		</p>
		<p className="mb-0"><strong>Available to
			Refund:</strong> ${transactionTotalRefundableAmount(refundModalData.transaction).format_money()}
		</p>
	</div>;
}