import * as React from "react";

import "./ReturnModal.scss";

import CreditServicesGlobals from "../../../interfaces/global";
import { Transaction, ElectronicFundsTransfer } from "research";
import { Modal, Button, Form, Badge } from "react-bootstrap";

import { useAuthDataContext } from "../../../Common_Components/Authentication/AuthDataProvider";
import AuthenticationHandler from "../../../Common_Components/Authentication/AuthenticationHandler";
import { ReturnStatusColours, ReturnStatusIcons } from "../../../enums/research-enum-helper";
import Icon from "../../../Common_Components/Shared_Page_Parts/Icon";
import {EFTReturnReasonCode, EFTReturnSource} from "../../../enums/research";
import {useState} from "react";

export interface ReturnModalProps {
	transaction: Transaction;
	show: boolean;
	readOnly?: boolean;
	handle?: ReturnModalHandlers;
	onHide(): void;
	actions: ReturnModalAction[];
	maxCommentLength: number;
}

export enum ReturnModalHandlers {
	EXCEPTION = "EXCEPTION"
}

export interface ReturnModalState {
    // empty
}

export interface ReturnModalAction {
	name: string;
	text: string;
	colour: string;
	show?(): boolean;
	preaction?(action: (...argument_list: unknown[]) => Promise<boolean>, event: React.FormEvent<HTMLButtonElement>, state: ReturnModalState, transaction: Transaction, props: ReturnModalProps): Promise<boolean>;
	action(...argument_list: unknown[]): Promise<boolean>;
}

function ReturnModal(
	props: ReturnModalProps
): React.ReactElement {
	const transaction_data: Transaction = props.transaction;

	const [commentLength, setCommentLength] = useState(0);

	const initial_state: ReturnModalState = {};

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
		setCommentLength(0);

		props.onHide();
	}

	const eft: ElectronicFundsTransfer = props.transaction.paymentTransaction.payment.paymentMethodInfo as ElectronicFundsTransfer;
	const eftreturn = eft.return;

	const reasonCode: EFTReturnReasonCode = new EFTReturnReasonCode(eftreturn.returnReasonCode.toString());

	return (
		<Modal show={props.show} onHide={modal_hide_handler}>

			<Modal.Header closeButton>
				<Modal.Title>
					<span>View Return Details</span>
				</Modal.Title>
			</Modal.Header>

			<Modal.Body className="return-modal-body-container">
				<div className="return-modal-body">
					<div className="return-exception-tables-container">
						<div className="return-exception-table">
							<div>
								<span>Return Date</span>
								<span>{new Date(eftreturn.returnTimestamp).toUTCDateTimeString()}</span>
							</div>
							<div>
								<span>Reason Code</span>
								<span><Badge variant="secondary">{reasonCode.getName()} - <span className="badge-thin">{reasonCode.getValue()}</span></Badge></span>
							</div>
							<div>
								<span>Return Type</span>
								<span>{eftreturn.returnType}</span>
							</div>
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

						<div className="return-exception-events-table">
							<table className="expanded-table">
								<thead>
									<tr>
										<th>Timestamp</th>
										<th>Status</th>
										<th>Source</th>
										<th>Reason Code</th>
										<th>Amount Collected</th>
										<th>Fee Collected</th>
									</tr>
								</thead>
								<tbody>
									{
										eftreturn.events ? eftreturn.events.map((returnEvent, index) => {

											const returnSource: EFTReturnSource = new EFTReturnSource(returnEvent.returnSource.toString());
											const returnReasonCode: EFTReturnReasonCode = new EFTReturnReasonCode(returnEvent.returnReason.toString());

											return (
												<tr key={index}>
													<td><small>{new Date(returnEvent.returnEventTimestamp).toUTCDateString()},<br />{new Date(returnEvent.returnEventTimestamp).toUTCTimeString()}</small></td>
													<td><Badge variant="secondary">{returnEvent.returnStatus.remove_underscores()}</Badge></td>
													<td><Badge variant="secondary">{returnSource.getName().remove_underscores()}</Badge></td>
													<td><Badge variant="secondary">{returnReasonCode.getName()} - {returnReasonCode.getValue()}</Badge></td>
													<td>${(returnEvent.feeAmountCollected && returnEvent.feeAmountCollected || 0).format_number()}</td>
													<td>${(returnEvent.returnAmountCollected && returnEvent.returnAmountCollected || 0).format_number()}</td>
												</tr>
											);
										}) : <em>No return events.</em>
									}
								</tbody>
							</table>
						</div>
					</div>

					{
						(auth.permissions.includes("credit-services.returns.handle-exception")) ?
							<>
								<hr />
								<div>
									<h2>Handle Return Exception</h2>

									<div>
										<Form.Group controlId="return-notes">
											<Form.Label><strong>Notes</strong></Form.Label>
											<Form.Control
												as="textarea"
												rows={2}
												maxLength={props.maxCommentLength}
												onChange={(event): void => {setCommentLength(event.target.value.length);}}
												placeholder="Enter notes on return exception handling..."
												defaultValue={eftreturn.exception && eftreturn.exception.handledNotes || ""}
												disabled={props.readOnly}
											/>
											{
												!props.readOnly
													? <p>{commentLength}/{props.maxCommentLength}</p>
													: <></>
											}
										</Form.Group>
									</div>
								</div>
							</>
							:
							""
					}
				</div>
			</Modal.Body>

			<Modal.Footer>
				{
					props.actions.map(function (action: ReturnModalAction, index: number) {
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
										if (action.preaction) {
											console.debug("ReturnModal pre-action", e, state, transaction_data, props);
											action.preaction(action.action, e, state, transaction_data, props)
												.then((result) => {
													if (result == true) {
														set_state(initial_state);
													} else {
														console.error("preaction promise false");
													}
												});
										} else {
											console.debug("ReturnModal action", state, transaction_data, props);
											action.action(e, state, transaction_data, props)
												.then((result) => {
													if (result == true) {
														setCommentLength(0);
														set_state(initial_state);
													} else {
														console.error("action promise false");
													}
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
export default ReturnModal;
