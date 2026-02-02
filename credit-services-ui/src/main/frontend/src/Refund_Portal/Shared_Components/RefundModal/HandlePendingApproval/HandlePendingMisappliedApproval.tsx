import * as React from "react";
import { Form } from "react-bootstrap";

import Icon from "../../../../Common_Components/Shared_Page_Parts/Icon";

import { useAuthDataContext } from "../../../../Common_Components/Authentication/AuthDataProvider";

import CreditServicesGlobals from "../../../../interfaces/global";

import "./HandlePendingApproval.scss";
import { PaymentExceptionsStatus } from "../../../../enums/research";
import { Allocation, MisappliedPaymentRequest } from "../../../../interfaces/research";

function HandlePendingApproval(
	props: {
		misappliedPayment: MisappliedPaymentRequest;
	}
): JSX.Element {
	const {auth_data} = useAuthDataContext();

	//const [state, set_state] = React.useState({});

	function handle_radio_change(e: any): void {
		console.log("empty function");
	}

	const has_mp_pending_approval = props.misappliedPayment.status == PaymentExceptionsStatus.PENDING_APPROVAL;
	if (
		has_mp_pending_approval && (
			(!auth_data.get_user.permissions.includes("credit-services.misapplied-payments.handle-approval")) ||
			props.misappliedPayment.createdBy.ID == auth_data.get_user.ID
		) || !has_mp_pending_approval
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
							<p><strong>New Allocations</strong></p>
							{
								props.misappliedPayment.allocations.map((allocation: Allocation, index: number) => {
									return (
										<div key={index}>{allocation.scDivId}-{allocation.ban}: <strong>${allocation.amount}</strong></div>
									);
								})
							}
						</div>
						<div className="split-right">
							<div className="option mt-0">
								<input type="radio" id="revise-refund" name="how-to-handle-approval" value="1" onChange={handle_radio_change} />
								<label htmlFor="revise-refund" className="mb-0">
									<div>
										<Icon name="ki-checkmark" />
									</div>
									Approve Request
								</label>
							</div>
							<div className="option">
								<input type="radio" id="cancel-refund" name="how-to-handle-approval" value="2" onChange={handle_radio_change} />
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