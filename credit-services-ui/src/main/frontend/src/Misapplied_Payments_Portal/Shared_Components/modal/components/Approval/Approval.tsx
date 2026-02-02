import * as React from "react";
import { Col, Row, Form } from "react-bootstrap";
import { Allocation, MisappliedPaymentRequest } from "research";
import Icon from "../../../../../Common_Components/Shared_Page_Parts/Icon";
import { ApprovalSelection } from "../../MisappliedPaymentsApprovalModal";

export interface ApprovalProps {
	misappliedPayment: MisappliedPaymentRequest;
    setApprovalSelection(selection: React.SetStateAction<ApprovalSelection>): void;
}

export function Approval(props: ApprovalProps): JSX.Element {
    const {misappliedPayment, setApprovalSelection} = props;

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
								misappliedPayment.allocations.map((allocation: Allocation, index: number) => {
									return (
										<div key={index}>{allocation.scDivId}-{allocation.ban}: <strong>${allocation.amount}</strong></div>
									);
								})
							}
						</div>
						<div className="split-right">
							<div className="option mt-0">
								<input type="radio" id="revise-refund" name="how-to-handle-approval" value="1" onChange={(): void => setApprovalSelection(ApprovalSelection.APPROVED)} />
								<label htmlFor="revise-refund" className="mb-0">
									<div>
										<Icon name="ki-checkmark" />
									</div>
									Approve Request
								</label>
							</div>
							<div className="option">
								<input type="radio" id="cancel-refund" name="how-to-handle-approval" value="2" onChange={(): void => setApprovalSelection(ApprovalSelection.REJECTED)} />
								<label htmlFor="cancel-refund" className="mb-0">
									<div>
										<Icon name="ki-x" />
									</div>
									Reject Request<br />
								</label>
							</div>

						</div>
					</div>

				</Form.Group>
			</div>
		</div>
	);
}