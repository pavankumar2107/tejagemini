import * as React from "react";
import { useSelector } from "react-redux";
import { SiteState } from "../../../../Store/Store";
import { PaymentExceptionsStatus } from "../../../../enums/research";
import { OverlayTrigger, Tooltip } from "react-bootstrap";
import { TooltipProps } from "react-bootstrap/Tooltip";
import Icon from "../../../../Common_Components/Shared_Page_Parts/Icon";

export function RegularRefundGeneralInfoDisplay(): JSX.Element {
	const refundModalData = useSelector((state: SiteState) => state.refundModalData);

	function pendingNotYetSubmittedRefundTransactionIdComponent(): React.ReactElement {
		const pendingRefundTooltip = (props: unknown): React.ReactElement => (
			<Tooltip id="pending-refund-transaction-id-tooltip" {...(props as TooltipProps)}>
				The refund transaction will not be submitted until this refund has been approved.
			</Tooltip>
		);

		return <OverlayTrigger
			trigger="hover"
			placement="top"
			delay={{ show: 250, hide: 400 }}
			overlay={pendingRefundTooltip}
		>
			<small className="mb-0">Not yet submitted <Icon name="ki-info-circle" colour="#212529" /></small>
		</OverlayTrigger>;
	}

	function rejectedRefundTransactionIdComponent(): React.ReactElement {
		const rejectedRefundTooltip = (props: unknown): React.ReactElement => (
			<Tooltip id="rejected-refund-transaction-id-tooltip" {...(props as TooltipProps)}>
				The refund was rejected during approval and therefore no refund has been submitted.
			</Tooltip>
		);

		return <OverlayTrigger
			trigger="hover"
			placement="top"
			delay={{ show: 250, hide: 400 }}
			overlay={rejectedRefundTooltip}
		>
			<small className="mb-0">Not submitted <Icon name="ki-info-circle" colour="#212529" /></small>
		</OverlayTrigger>;
	}

	function getRefundTransactionId(): React.ReactElement {
		// this should never be called without a refund, but we are going to handle it for initial states
		if (!refundModalData.refund) {
			return <>N/A</>;
		}

		// handle situations where no refund transction is submitted, these components add a tooltip to explain to the agent why the id is not available
		if (refundModalData.refund.status == PaymentExceptionsStatus.PENDING_APPROVAL) {
			return pendingNotYetSubmittedRefundTransactionIdComponent();
		} else if (refundModalData.refund.status == PaymentExceptionsStatus.REJECTED) {
			return rejectedRefundTransactionIdComponent();
		}

		// again, this should never happen but it will help differentiate display and data errors
		if (!refundModalData.refund.refundAttempts || refundModalData.refund.refundAttempts.length === 0) {
			return <em>unable to locate refund transaction</em>;
		}

		// print all refund transaction ids on this refund
		return <>{refundModalData.refund.refundAttempts?.map(s => s.refundTransactionId).join(", ")}</>;
	}

	return <div className="well side-by-side-with-bg">
		<p className="mb-0">
			<strong>CPS Transaction ID:</strong>{" "}
			{refundModalData.transaction.paymentTransaction
				.cpsTransId || <em>unknown</em>}
		</p>
		<p className="mb-0">
			<strong>Refund Request ID(s):</strong>{" "}
			{refundModalData.refund?.refundRequestId
				? refundModalData.refund.refundRequestId || <em>not yet set</em>
				: Object.keys(
					refundModalData.transaction.refunds
				).join(", ")}
		</p>
		{refundModalData.refund?.refundRequestId && (
			<p className="mb-0">
				<strong>Refund Transaction ID(s):</strong>{" "}
				{getRefundTransactionId()}
			</p>
		)}
		<p className="mb-0">
			<strong>Date:</strong>{" "}
			{new Date(
				refundModalData.transaction.paymentTransaction.timestamp
			).toUTCDateTimeString() || <em>unknown</em>}
		</p>
		<p className="mb-0">
			<strong>Payment Amount:</strong> $
			{refundModalData.transaction.paymentTransaction.amount.format_money() || (
				<em>unknown</em>
			)}
		</p>
	</div>;
}