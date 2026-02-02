import * as React from "react";

import "./ReturnFeeReversalModal.scss";

import CreditServicesGlobals from "../../../interfaces/global";
import { Transaction, ElectronicFundsTransfer } from "research";
import { Modal, Button, Form, Badge, FormControl } from "react-bootstrap";

import { useAuthDataContext } from "../../../Common_Components/Authentication/AuthDataProvider";
import AuthenticationHandler from "../../../Common_Components/Authentication/AuthenticationHandler";
import { ReturnStatusColours, ReturnStatusIcons } from "../../../enums/research-enum-helper";
import Icon from "../../../Common_Components/Shared_Page_Parts/Icon";
import {EFTReturnReasonCode} from "../../../enums/research";
import SubmitButtonController from "../../../Common_Components/Utilities/Modals/SubmitButtonController";

export interface ReturnFeeReversalModalProps {
	transaction: Transaction;
	show: boolean;
	readOnly?: boolean;
	onHide(): void;
	actions: ReturnFeeReversalModalAction[];
}

export interface ReturnFeeReversalModalState {
    // empty
}

export interface ReturnFeeReversalModalAction {
	name: string;
	text: string;
	colour: string;
	show?(): boolean;
	preaction?(action: (...argument_list: unknown[]) => Promise<boolean>, event: React.FormEvent<HTMLButtonElement>, state: ReturnFeeReversalModalState, transaction: Transaction, props: ReturnFeeReversalModalProps): Promise<boolean>;
	action(...argument_list: unknown[]): Promise<boolean>;
}

function ReturnFeeReversalModal(
	props: ReturnFeeReversalModalProps
): React.ReactElement {
	const transaction_data: Transaction = props.transaction;

	const initial_state: ReturnFeeReversalModalState = {};

	const [state, set_state] = React.useState(initial_state);

	const {auth_data} = useAuthDataContext();
	const auth: CreditServicesGlobals.User = auth_data.get_user;

	if (transaction_data == undefined) {
		return (
			<></>
		);
	}
    
	function modal_hide_handler(): void {
		set_state(initial_state);

		props.onHide();
	}

	function get_notes(): string {
		const input = document.getElementById("reversal-notes") as HTMLTextAreaElement;
		if (input) {
			return input.value;
		}
		return null;
	}

	const eft: ElectronicFundsTransfer = props.transaction.paymentTransaction.payment.paymentMethodInfo as ElectronicFundsTransfer;
	const eftreturn = eft.return;

	const reasonCode: EFTReturnReasonCode = new EFTReturnReasonCode(eftreturn.returnReasonCode.toString());

	return (
		<Modal show={props.show} onHide={modal_hide_handler}>

			<Modal.Header closeButton>
				<Modal.Title>
					<span>Reverse Return Fee</span>
				</Modal.Title>
			</Modal.Header>

			<Modal.Body className="return-modal-body-container">
				<div className="return-modal-body">

					<h4>Return Information</h4>
					<div className="return-exception-tables-container justify-content-center">
						<div className="return-exception-table">
							<div>
								<span>Return Date</span>
								<span><small>{new Date(eftreturn.returnTimestamp).toUTCDateTimeString()}</small></span>
							</div>
							<div>
								<span>Reason Code</span>
								<span><Badge variant="secondary">{reasonCode.getName()} - <span className="badge-thin">{reasonCode.getValue()}</span></Badge></span>
							</div>
							<div>
								<span>Return Type</span>
								<span>{eftreturn.returnType}</span>
							</div>
						</div>
						<div className="return-exception-table">
							<div>
								<span>Return Status</span>
								<span><Badge variant={Object(ReturnStatusColours)[eftreturn.returnStatus]}><Icon name={`ki-${Object(ReturnStatusIcons)[eftreturn.returnStatus]}`} colour="inherit" /> <span>{eftreturn.returnStatus.remove_underscores()}</span></Badge></span>
							</div>
							<div>
								<span>Return Amount</span>
								<span>${eftreturn.returnAmount.format_number()}</span>
							</div>
							<div>
								<span>Return Fee</span>
								<span>${eftreturn.returnFee.format_number()}</span>
							</div>
						</div>
					</div>

					<div className="mt-4">
						<h4>Fee Information</h4>
						<div><strong>${eftreturn.returnFee}</strong> fee issued due to <strong>{reasonCode.getValue()}</strong></div>
					</div>

					<div className="mt-4">
						<Form.Group controlId="reversal-notes">
							<Form.Label><strong>Notes</strong></Form.Label>
							<Form.Control
								as="textarea"
								rows={2}
								disabled={props.readOnly}
								placeholder="Note here why the reversal is being issued..."
							/>
						</Form.Group>
					</div>

				</div>
			</Modal.Body>

			<Modal.Footer>
				{
					props.actions.map(function (action: ReturnFeeReversalModalAction, index: number) {
						if (action.show) {
							if (!action.show()) {
								return;
							}
						}

						if (props.readOnly) {
							return;
						}

						return (
							<Button
								className={action.name}
								key={index}
								size="sm"
								variant={action.colour as "info" || "info"}
								onClick={(
									(e: React.MouseEvent<HTMLButtonElement>): void => {

										const submitButtonController = new SubmitButtonController(e);

										if (action.preaction) {
											console.debug("ReturnFeeReversalModal pre-action", e, state, transaction_data, props);
											action.preaction(action.action, e, state, transaction_data, props)
												.then((result) => {
													if (result == true) {
														set_state(initial_state);
													} else {
														console.error("preaction promise false");
													}
													submitButtonController.done();
												});
										} else {
											console.debug("ReturnFeeReversalModal action", state, transaction_data, props, get_notes());
											action.action(e, state, transaction_data, props, get_notes())
												.then((result) => {
													if (result == true) {
														set_state(initial_state);
													} else {
														console.error("action promise false");
													}
													submitButtonController.done();
												});
										}

									}
								)}
							>{action.text}</Button>
						);
					})
				}
			</Modal.Footer>

		</Modal>
	);
}
export default ReturnFeeReversalModal;
