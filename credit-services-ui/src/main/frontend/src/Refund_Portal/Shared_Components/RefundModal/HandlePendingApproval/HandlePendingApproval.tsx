import * as React from "react";
import { Form } from "react-bootstrap";

import Icon from "../../../../Common_Components/Shared_Page_Parts/Icon";

import { Refund, Allocation } from "research";

import { useAuthDataContext } from "../../../../Common_Components/Authentication/AuthDataProvider";

import CreditServicesGlobals from "../../../../interfaces/global";

import "./HandlePendingApproval.scss";
import { PaymentExceptionsStatus, ReversalStatus } from "../../../../enums/research";
import { resolveBillerInstanceId } from "../../../../Common_Components/Utilities/AllocationHelper";
import { useSelector } from "react-redux";
import { SiteState } from "../../../../Store/Store";

function HandlePendingApproval(
	props: {
		refund: Refund;
	}
): JSX.Element {
	const reversal = useSelector((state: SiteState) => state.refundModalData).reversal;
	const {auth_data} = useAuthDataContext();

	const has_refund_pending_approval = props.refund.status == PaymentExceptionsStatus.PENDING_APPROVAL;

	const reversals_pending_approval = props.refund.allocations.map(s => 
		s.reversals?.find(x => 
			x.status == ReversalStatus.PENDING_APPROVAL
		)
	); // fortunately, we can only have one pending approval at a time on a single refund reversal so finding the first occurance is comprehensive
	const reversal_pending_approval = reversals_pending_approval && reversals_pending_approval.length > 0 ? reversals_pending_approval[0] : undefined;


	const has_reversal_pending_approval = reversal_pending_approval != undefined;


	if (
		has_refund_pending_approval && (
			(!auth_data.get_user.permissions.includes("credit-services.refunds.handle-approval"))||
			(props.refund.assignedTo.ID == auth_data.get_user.ID && !auth_data.get_user.canApproveOwnRefund)
		)
		||
		has_reversal_pending_approval && (
			(!auth_data.get_user.permissions.includes("credit-services.refunds.handle-approval"))||
			(reversal_pending_approval.submittedBy.ID == auth_data.get_user.ID && !auth_data.get_user.canApproveOwnRefund)
		)
		||
		(!has_refund_pending_approval && !has_reversal_pending_approval)
	) {
		return <></>;
	}

	return (
		<div className="handle-approval refund-approval">
			<div className="refund-handler mt-2">
				<h3>Approve or Deny Request</h3>
				<hr />

				<Form.Group className="mb-1 options-container" controlId="choose-how-to-handle-refund-approval">
					<div className="split">
						<div className="split-left">
							<p><strong>{reversal ? "Reversal" : "Refund"} Allocations</strong></p>
							{
								props.refund.allocations.map((allocation: Allocation, index: number) => {
									return (
										<div key={index}>{allocation.scDivId}-{allocation.ban} @{resolveBillerInstanceId(allocation.billerInstanceId, allocation)}: <strong>${reversal && reversal_pending_approval ? reversal_pending_approval.amount : allocation.amount}</strong></div>
									);
								})
							}
						</div>
						<div className="split-right">
							<div className="option mt-0">
								<input type="radio" id="revise-refund" name="how-to-handle-approval" value="1" />
								<label htmlFor="revise-refund" className="mb-0">
									<div>
										<Icon name="ki-checkmark" />
									</div>
									Approve Request
								</label>
							</div>
							<div className="option">
								<input type="radio" id="cancel-refund" name="how-to-handle-approval" value="2" />
								<label htmlFor="cancel-refund" className="mb-0">
									<div>
										<Icon name="ki-x" />
									</div>
									Reject Request<br />
									<small>the agent can revise the request</small>
								</label>
							</div>

						</div>
					</div>

					<Form.Control as="textarea" rows={2} className="mt-3" placeholder="Add notes regarding your descision making..." />

				</Form.Group>
			</div>
		</div>
	);
}

export default HandlePendingApproval;