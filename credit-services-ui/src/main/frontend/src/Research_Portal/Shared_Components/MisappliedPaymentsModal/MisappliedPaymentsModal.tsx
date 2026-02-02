import * as React from "react";
import { Modal, Button, Col, Form, Row, InputGroup } from "react-bootstrap";

import Icon from "../../../Common_Components/Shared_Page_Parts/Icon";

import {
	Account,
	Allocation,
	CreditCard,
	CustomerIdentity,
	ElectronicFundsTransfer, MisappliedPaymentRequest,
	NewMisappliedPaymentRequest,
} from "research";
import { AbortableResponse, RestErrorHandler } from "../../../Common_Components/Components/Interceptor";
import { PaymentMethod } from "../../../enums/research";
import { SiteConfig } from "../../../Common_Components/SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../../Common_Components/SiteConfig/SiteConfigProvider";
import { toast } from "react-toastify";
import { MisappliedPaymentsModalUtilities } from "../Utilities/MisappliedPaymentsModalUtilities";
import { v4 as uuidv4 } from "uuid";

import "./MisappliedPaymentsModal.scss";
import Spinner from "../../../Common_Components/Shared_Page_Parts/Spinner";
import HandlePendingMisappliedApproval from "../../../Refund_Portal/Shared_Components/RefundModal/HandlePendingApproval/HandlePendingMisappliedApproval";
import { useDispatch, useSelector } from "react-redux";
import { SiteState } from "../../../Store/Store";
import SubmitButtonController from "../../../Common_Components/Utilities/Modals/SubmitButtonController";
import produce from "immer";
import { setDisplayMisappliedPaymentModal, updateTransaction } from "../../../Store/MainResearchReducer";
import { useEffect, useState } from "react";

export interface MisappliedPaymentsModalProps {
	fade?: boolean;
	handle_refund_id?: string;
	readOnly?: boolean;
}

enum MisappliedPaymentAllocationExtraInformationType {
	INFO,
	SUCCESS,
	ERROR
}
interface MisappliedPaymentAllocationExtraInformation {
	type: MisappliedPaymentAllocationExtraInformationType;
	message: string;
}

export interface MisappliedPaymentAllocation extends Allocation {
	key: string;
	customerName?: string;
	discoveredAccounts: Account[];
	state?: DynamicInputState;
	extra?: MisappliedPaymentAllocationExtraInformation;
	billingSystem: string;

	[x: string]: unknown; // allow changing of properties using string identifiers
}

enum MisappliedPaymentAllocationType {
	ORIGINAL = "originalAllocations",
	ADDED = "addedAllocations"
}

export enum BillingSystemsRequiringSubAccount {
	ICOMS = "ICOMS",
	FAKE_ICOMS = "FAKE_ICOMS"
}

export interface MisappliedPaymentsModalStateValues {
	tmsTicketNumber?: string;
	comment?: string;
	
	[x: string]: unknown; // allow changing of properties using string identifiers
}

export interface MisappliedPaymentsModalState {
	key: string;
	originalAllocations: MisappliedPaymentAllocation[];
	addedAllocations: MisappliedPaymentAllocation[];
	extra?: MisappliedPaymentAllocationExtraInformation;
	values: MisappliedPaymentsModalStateValues;
	currentExceptionId: string;
}

enum DynamicInputState {
	NONE,
	SPINNER,
	SUCCESS,
	ERROR,
	MULTI
}

type DynamicInputAppenderProps = {
	state?: DynamicInputState;
};

interface AbortableFetch {
	abort(): void;
	ready: Promise<Response>;
}

function abortableFetch(request: RequestInfo, opts?: RequestInit): AbortableFetch {
	const controller = new AbortController();
	const signal = controller.signal;
  
	return {
		abort: (): void => controller.abort(),
		ready: fetch(request, { ...opts, signal })
	};
}

function MisappliedPaymentsModal(
	props: MisappliedPaymentsModalProps
): React.ReactElement {
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;

	const mainResearchState = useSelector((state: SiteState) => state.mainResearch);
	const dispatch = useDispatch();

	const[buttonActionName, setButtonActionName] = useState("");
	const[buttonActionText, setButtonActionText] = useState("");
	const[buttonActionColor, setButtonActionColor] = useState("");

	const initial_state: MisappliedPaymentsModalState = {
		key: "",
		originalAllocations: [],
		addedAllocations: [],
		values: {},
		currentExceptionId: props.handle_refund_id,
	};

	const [state, set_state] = React.useState(initial_state);
	
	useEffect(() => {
		if( mainResearchState.selectedTransaction !== undefined ){
			if( mainResearchState.selectedTransaction.paymentTransaction.amount > siteConfig.misapplied.approvalThreshold ){
				setButtonActionName( "Submit-Misapplied-Approval" );
				setButtonActionText( "Submit for Approval" );
				setButtonActionColor( "warning" );
			}else{
				setButtonActionName( "Submit-Misapplied" );
				setButtonActionText( "Submit" );
				setButtonActionColor( "primary" );
			}
		}
	}, [mainResearchState.selectedTransaction, siteConfig.misapplied.approvalThreshold]);

	useEffect(() => {
		const modified_state = { ...initial_state };
		modified_state.originalAllocations = (mainResearchState.selectedTransaction?.paymentTransaction.allocations as MisappliedPaymentAllocation[] || []).map(s => {
			const clone = {...s};
			clone.amount = null;
			return clone;
		});
		set_state(modified_state);
		// eslint-disable-next-line react-hooks/exhaustive-deps
	}, [mainResearchState.selectedTransaction]);

	const maxAllowedCommentSize = siteConfig.misapplied.maxCommentLength;

	if (mainResearchState.selectedTransaction === undefined || !mainResearchState.misapplied.display) {
		return (
			<></>
		);
	}

	let currentFetch: AbortableFetch = null;

	const misappliedPaymentsModalUtilities = new MisappliedPaymentsModalUtilities(state, props, mainResearchState.selectedTransaction, siteConfig);

	function handleDivChange(e: React.MouseEvent<HTMLInputElement>): void {
		const target = e.target as HTMLInputElement;

		const modified_state = { ... state };
		const allocation = modified_state.addedAllocations.find(s => s.key == target.name);
		allocation.state = DynamicInputState.SUCCESS;
		allocation.scDivId = target.value;
		allocation.billingSystem = target.dataset.billingSystem;

		set_state(modified_state);
	}

	function DynamicInputAppender(props: DynamicInputAppenderProps): React.ReactElement {
		let append = <></>;

		switch (props.state) {
			case DynamicInputState.SPINNER:
				append = <Spinner />;
				break;
			case DynamicInputState.SUCCESS:
				append = <Icon name="ki-checkmark" colour="green" />;
				break;
			case DynamicInputState.ERROR:
				append = <Icon name="ki-x-alt" colour="red" />;
				break;
			case DynamicInputState.MULTI:
				append = <Icon name="ki-caution-circle" colour="#1ebeef" />;
				break;
		}

		return (
			<span className="appender">{append}</span>
		);
	}

	function displayDiscoveredCustomers(allocation: MisappliedPaymentAllocation): JSX.Element[] {
		return allocation.discoveredAccounts.map((account, index) => 
			<div className="customer-list-entry" key={"customer-list-" + index}><small>{account.customerName || <em>unknown</em>}</small></div>
		);
	}

	function displayDiscoveredDivisionIds(allocation: MisappliedPaymentAllocation): JSX.Element[] {
		return allocation.discoveredAccounts.map(account => 
			<InputGroup className="nowrap-input-group" key={account.divisionID}>
				<InputGroup.Radio className="division-id-radio-selector" data-billing-system={account.billingSystem} name={allocation.key} onClick={handleDivChange} value={account.divisionID} aria-label={account.divisionID} defaultChecked={allocation.discoveredAccounts.length == 1}/>
				<InputGroup.Text>{account.divisionID}</InputGroup.Text>
			</InputGroup>
		);
	}

	function createExtraSection(extra?: MisappliedPaymentAllocationExtraInformation): JSX.Element {
		if (!extra) {
			return <></>;
		}

		let alertType = "alert-info";
		let extraIcon = <Icon name="ki-info-circle" />;

		switch (extra.type) {
			case MisappliedPaymentAllocationExtraInformationType.ERROR:
				alertType = "alert-danger";
				extraIcon = <Icon name="ki-caution-circle" colour="#721c24" />;
				break;
			case MisappliedPaymentAllocationExtraInformationType.SUCCESS:
				alertType = "alert-success";
				extraIcon = <Icon name="ki-checkmark-circle" />;
				break;
		}

		return <div className={`alert alert-sm ${alertType}`}><span className="alert-icon">{extraIcon}</span> <span className="alert-content">{extra.message}</span></div>;
	}

	function modal_hide_handler(): void {
		set_state(initial_state);
		dispatch(setDisplayMisappliedPaymentModal({display: false}));
	}

	function addNewAllocation(_e: unknown): void {
		const modified_state = { ... state };
		modified_state.addedAllocations.push({
			key: uuidv4()
		} as MisappliedPaymentAllocation); // filthy cast: this overrides the non-nullable fields with nulls
		set_state(modified_state);
	}

	function removeAllocation(_allocation: Allocation, index: number): void {
		const modified_state = { ... state };
		modified_state.addedAllocations.splice(index, 1);
		set_state(modified_state);
	}

	function handleAmountChange(modified_state: MisappliedPaymentsModalState, _index: number, _type: MisappliedPaymentAllocationType): MisappliedPaymentsModalState {
		const paymentAmount = mainResearchState.selectedTransaction.paymentTransaction.amount;
		const totalAllocatedAmount = MisappliedPaymentsModalUtilities.getReallocatedAmount(modified_state);

		if (totalAllocatedAmount > paymentAmount) {
			modified_state.extra = {
				type: MisappliedPaymentAllocationExtraInformationType.ERROR,
				message: "Cannot allocate more funds than are available."
			};
		} else {
			modified_state.extra = null;
		}

		return modified_state;
	}
	
	function handleBANChange(allocation: MisappliedPaymentAllocation): void {
		// fetch the account information for this BAN

		const modified_state = { ... state };
		modified_state.addedAllocations.find(s => s.key == allocation.key).state = DynamicInputState.SPINNER;

		set_state(modified_state);

		const customerIdentity: CustomerIdentity = {
			billingAccountNumber: allocation.ban,
			spectrumCoreDivisionId: null // oddly, this fixes the problem that this is not a nullable field
		};

		if (currentFetch) {
			currentFetch.abort();
		}

		const relevantRadioButtons: HTMLInputElement[] = Array.from(document.querySelectorAll(`input[name='${allocation.key}'].division-id-radio-selector`));
		relevantRadioButtons.forEach(el => {
			el.checked = false;
		});

		currentFetch = abortableFetch(
			BASE_URI + "/api/restrictions/accounts", { // TODO: move this endpoint out of the restrictions controller
				method: "POST",
				headers: {
					"Content-Type": "application/json"
				},
				body: JSON.stringify(customerIdentity)
			}
		);

		currentFetch
			.ready
			.then((response: AbortableResponse) => {
				if (response.abort) {
					// abort (we don't have to do anything because it will resolve a promise with value undefined)
				} else if (response.ok) {
					return response.json();
				} else {
					throw new Error("Non-200 Response Code");
				}
			})
			.then((data: Account[]) => {
				if (data) {
					// update the allocation on the state by uuid (as it is possible for the index to have changed while this async fetch was happening)

					// avoid state update collisions -- set the state directly, then trigger an update by changing the state key
					const relevantAllocation = state.addedAllocations.find(s => s.key == allocation.key);
					const existingBanDivs = [...state.addedAllocations,...state.originalAllocations].map( allocation => {
						return `${allocation.ban}.${allocation.scDivId}`;
					});

					const uniqueNewAccounts = data.filter( (newAccount: Account) => {
						return !existingBanDivs.includes(`${newAccount.accountNumber}.${newAccount.divisionID}`);
					});

					relevantAllocation.discoveredAccounts = uniqueNewAccounts;

					if (uniqueNewAccounts.length == 1) {
						relevantAllocation.state = DynamicInputState.SUCCESS;
						relevantAllocation.scDivId = uniqueNewAccounts[0].divisionID;
						relevantAllocation.billingSystem = uniqueNewAccounts[0].billingSystem;
						relevantAllocation.customerName = uniqueNewAccounts[0].customerName;
					} else if (uniqueNewAccounts.length == 0) {
						relevantAllocation.state = DynamicInputState.ERROR;
						relevantAllocation.scDivId = "";
						relevantAllocation.billingSystem = "";
						relevantAllocation.customerName = "";

						if( data.length > 0 ){
							toast.warn(
								<div className="toast-format">
									<Icon name="ki-caution-circle"/> <span>Warning!</span>
									<div>Account is already listed.</div>
								</div>
								, {
									autoClose: 5000
								}
							);
						}
					} else if (uniqueNewAccounts.length > 1) {
						relevantAllocation.state = DynamicInputState.MULTI;
						relevantAllocation.scDivId = "";
						relevantAllocation.billingSystem = "";
						relevantAllocation.customerName = "";
					}

					const modified_state = { ... state };
					modified_state.key = uuidv4(); // worst case, we get a state collision on the key value, which doesn't matter at all
					set_state(modified_state);
				}
			})
			.catch((_error) => {
				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to check if account exists.</div>
					</div>
					, {
						autoClose: 5000
					}
				);
			});
	}

	function handleAllocationChange(e: React.ChangeEvent<HTMLInputElement>, index: number, type: MisappliedPaymentAllocationType): void {
		const target = e.target as HTMLInputElement;

		const modified_state = { ... state };
		modified_state[type][index][target.name] = target.value.trim();

		if (target.name == "ban") {
			// the BAN has been updated, call out to the API to validate it and grab potential division IDs
			handleBANChange(modified_state[type][index]);
		}

		if (target.name == "amount") {
			handleAmountChange(modified_state, index, type);
		}

		set_state(modified_state);
	}

	function handleValueChange(e: React.MouseEvent<HTMLInputElement>): void {
		const target = e.target as HTMLSelectElement;

		const modified_state = { ... state };
		modified_state.values[target.name] = target.value;

		set_state(modified_state);
	}

	function submitMisappliedPayment(event: React.MouseEvent<HTMLInputElement>): void {
		let confirmation;

		if (event.currentTarget.innerText.toUpperCase() == "CANCEL" || event.currentTarget.innerText.toUpperCase() == "CLOSE") {
			modal_hide_handler(); // allow the cancel to be executed
			return;
		} else {
			if(event.currentTarget.classList.contains("in-progress")){
				return;
			}

			confirmation = window.confirm("Are you sure you want to proceed?");
		}

		if (confirmation) {
			const result = misappliedPaymentsModalUtilities.validateSubmission();
			if ( result.validated ) {
				console.debug("MisappliedPaymentsModal validation", event, mainResearchState.selectedTransaction, props, misappliedPaymentsModalUtilities);

				const submitButtonController = new SubmitButtonController(event);
				const spsTransId = misappliedPaymentsModalUtilities.getTransaction().paymentTransaction.cpsTransId;
				const paymentAllocations = misappliedPaymentsModalUtilities.getCombinedAllocations();
				paymentAllocations.forEach(a => {
					if (!a.amount) a.amount=0;
				});

				const request: NewMisappliedPaymentRequest = {
					originalDepositId: spsTransId,
					paymentAllocations: paymentAllocations,
					needsApproval: misappliedPaymentsModalUtilities.approvalRequired(),
					tmsTicketNumber: misappliedPaymentsModalUtilities.getTmsTicketNumber(),
					comment: misappliedPaymentsModalUtilities.getComment()
				};

				fetch(`${BASE_URI}/api/misapplied-payments`, {
					method: "POST",
					headers: {
						"Content-Type": "application/json"
					},
					body: JSON.stringify(request)
				})
					.then(async (response: AbortableResponse) => {
						if (response.abort) {
							// abort (we don't have to do anything because it will resolve a promise with value undefined)
						} else {
							const data = await response.json();
							if (response.ok) {
								return data;
							} else {
								throw new RestErrorHandler("Non-200 Response Code", data);
							}
						}
					})
					.then((data: MisappliedPaymentRequest) => {
						const transaction = mainResearchState.selectedTransaction;

						const newTransaction = produce(transaction, draft => {
							if (!draft.paymentExceptions.misappliedPayments) {
								draft.paymentExceptions.misappliedPayments = [];
							}

							draft.paymentTransaction.refundable = false;
							draft.paymentExceptions.misappliedPayments.push(data);
							draft.paymentTransaction.allocations = data.allocations.filter(allocation => allocation.amount > 0);
							draft.paymentExceptions.totalPaymentExceptions++;
						});

						dispatch(updateTransaction(newTransaction));

						toast.success(
							<div className="toast-format">
								<Icon name="ki-checkmark"/> <span>Success!</span>
								<div>Misapplied Payment request successfully submitted.</div>
							</div>
							, {
								autoClose: 3000
							}
						);

						dispatch(setDisplayMisappliedPaymentModal({display: false}));
					})
					.catch((error: RestErrorHandler) => {
						// handle errors
						console.error("Failed to submit misapplied payment!", error);

						if (error?.isDefault && error?.isDefault() || error?.getExceptionMessage && !error?.getExceptionMessage()) {
							toast.error(
								<div className="toast-format">
									<Icon name="ki-caution-circle"/> <span>Error!</span>
									<div>An unknown error occurred when attempting to submit the misapplied payment request. Please try again later.</div>
								</div>);
						} else {
							toast.error(
								<div className="toast-format">
									<Icon name="ki-caution-circle"/> <span>Error!</span>
									<div>Failed to submit misapplied payment: {error?.getExceptionMessage && error?.getExceptionMessage() || "Unknown Error"}</div>
								</div>);
						}

						return null;
					}).then((_: never) => {
					submitButtonController.done();
				});
			}else{
				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>{result.result.body}</div>
					</div>
					, {
						autoClose: 5000
					}
				);
			}
		}
	}

	let paymentMethodInfo = <>unknown</>;
	let customerName = "unknown";
	if (mainResearchState.selectedTransaction.paymentTransaction.payment.paymentMethodIdentifier == PaymentMethod.CC) {
		const CC: CreditCard = mainResearchState.selectedTransaction.paymentTransaction.payment.paymentMethodInfo as CreditCard;
		paymentMethodInfo = <>
			CC<br />
			<span>
				<ul>
					<li>Card Type: {CC.cardType}</li>
					<li>Card Token: {CC.cardAuth?.authToken}</li>
				</ul>
			</span>
		</>;
		customerName = CC.cardName?.remove_sensitive_cc_info(CC);
	} else if (mainResearchState.selectedTransaction.paymentTransaction.payment.paymentMethodIdentifier == PaymentMethod.EFT) {
		const EFT: ElectronicFundsTransfer = mainResearchState.selectedTransaction.paymentTransaction.payment.paymentMethodInfo as ElectronicFundsTransfer;
		paymentMethodInfo = <>
			EFT<br />
			<span>
				<ul>
					<li>Account Number: XXXX{EFT.maskedAccountNumber}</li>
					<li>Routing Number: {EFT.routingNumber}</li>
				</ul>
			</span>
		</>;
		customerName = EFT.accountName;
	}
	
	return (
		<Modal show={mainResearchState.misapplied.display} onHide={modal_hide_handler} className={props.fade && "override-fade"}>
			<Modal.Header closeButton>
				<Modal.Title>
					<span>Misapplied Payment</span>
				</Modal.Title>
			</Modal.Header>

			<Modal.Body className="misapplied-payments-modal-body">
				<div>
					<Row className="mt-2">
						<Col className="hide-overflow">
							<h5>Payment Details</h5>

							<div className="well side-by-side-with-bg">
								<p className="mb-0"><strong>SPS Transaction ID:</strong> {mainResearchState.selectedTransaction.paymentTransaction.cpsTransId}</p>
								<p className="mb-0"><strong>Payment Date:</strong> {new Date(mainResearchState.selectedTransaction.paymentTransaction.timestamp).toUTCDateTimeString() || <em>unknown</em>}</p>
								<p className="mb-0"><strong>Payment Amount:</strong> ${mainResearchState.selectedTransaction.paymentTransaction.amount}</p>
								<p className="mb-0"><strong>Payment Method:</strong> {paymentMethodInfo}</p>
							</div>
						</Col>
					</Row>
					<Row className="mt-2">
						<Col className="hide-overflow">
							<h5>Allocations</h5>

							{createExtraSection(state.extra)}

							<table className="misapplied-payments-reallocation-table">
								<thead>
									<tr>
										<th>Customer</th>
										<th>Div ID</th>
										<th>BAN</th>
										<th>SubAcct</th>
										<th>Current<br />Amount</th>
										<th>Desired<br />Amount</th>
										<th><Button className="btn btn-primary btn-sm misapplied-payment-action-button" disabled={props.readOnly} onClick={addNewAllocation}><Icon name="ki-plus" /></Button></th>
									</tr>
								</thead>
								{
									state.originalAllocations.map((allocation, index) => 
										<tr key={"misapplied-table-row-" + allocation.ban + allocation.scDivId}>
											<td><small>{customerName}</small></td>
											<td>{allocation.scDivId}</td>
											<td>{allocation.ban}</td>
											<td></td>
											<td>
												${mainResearchState.selectedTransaction.paymentTransaction.allocations[index].amount.format_money()}
											</td>
											<td>
												<Form.Control
													name="amount"
													className="misapplied-reallocation-input amount"
													placeholder="0.00"
													value={state.originalAllocations[index].amount && state.originalAllocations[index].amount+""}
													onChange={(e: React.ChangeEvent<HTMLInputElement>): void => handleAllocationChange(e, index, MisappliedPaymentAllocationType.ORIGINAL)}
													disabled={props.readOnly}
												/>
											</td>
											<td></td>
										</tr>
									)
								}
								{
									state.addedAllocations.map((allocation, index) => 
										<>
											<tr key={allocation.key}>
												<td>
													{
														allocation.discoveredAccounts &&
														displayDiscoveredCustomers(allocation)
													}
												</td>
												<td>
													{
														allocation.discoveredAccounts &&
														displayDiscoveredDivisionIds(allocation)
													}
												</td>
												<td>
													<Form.Group className="dynamic-input">
														<Form.Control
															name="ban"
															className="misapplied-reallocation-input ban"
															placeholder="BAN"
															value={state.addedAllocations[index].ban}
															onChange={(e: React.ChangeEvent<HTMLInputElement>): void => handleAllocationChange(e, index, MisappliedPaymentAllocationType.ADDED)}
														/>
														<DynamicInputAppender  state={state.addedAllocations[index].state} />
													</Form.Group>
												</td>
												<td>
													{
														Object.values(BillingSystemsRequiringSubAccount).includes(allocation.billingSystem as BillingSystemsRequiringSubAccount) ? 
															<Form.Control
																name="subAccountNumber"
																className="misapplied-reallocation-input subAccountNumber"
																value={state.addedAllocations[index].subAccountNumber && state.addedAllocations[index].subAccountNumber || ""}
																onChange={(e: React.ChangeEvent<HTMLInputElement>): void => handleAllocationChange(e, index, MisappliedPaymentAllocationType.ADDED)}
															/>
															:
															""
													}
												</td>
												<td></td>
												<td>
													<Form.Control
														name="amount"
														className="misapplied-reallocation-input amount"
														placeholder="0.00"
														value={state.addedAllocations[index].amount && state.addedAllocations[index].amount+""}
														onChange={(e: React.ChangeEvent<HTMLInputElement>): void => handleAllocationChange(e, index, MisappliedPaymentAllocationType.ADDED)}
													/>
												</td>
												<td><Button className="btn btn-danger btn-sm misapplied-payment-action-button" onClick={(): void => removeAllocation(allocation, index)}><Icon name="ki-minus" /></Button></td>
											</tr>
											{
												allocation.extra &&
												<tr className="misapplied-payment-reallocation-extra">
													<td colSpan={7}>{createExtraSection(allocation.extra)}</td>
												</tr>
											}
										</>
									)
								}
							</table>
						</Col>
					</Row>
					<Row className="mt-5">
						<Col className="hide-overflow">
							<div>
								<Form.Group
									controlId="tms-ticket-number"
									onChange={handleValueChange}
								>
									<Form.Label><strong>TMS Ticket #</strong> <em><small className="required-field">(required)</small></em></Form.Label>
									<Form.Control name="tmsTicketNumber" disabled={props.readOnly}/>
								</Form.Group>
							</div>
							<div>
								<Form.Group
									controlId="misapplied-payment-comments"
									onChange={handleValueChange}
								>
									<Form.Label><strong>Comments</strong> <em><small>(optional)</small></em></Form.Label>
									<Form.Control
										as="textarea"
										rows={2}
										name="comment"
										maxLength={maxAllowedCommentSize}
										disabled={props.readOnly}
									/>
									<p>{(state.values["comment"] ?? "").length}/{maxAllowedCommentSize}</p>
								</Form.Group>
							</div>
						</Col>
					</Row>
					{
						mainResearchState.selectedTransaction.paymentExceptions.misappliedPayments != null
							&& mainResearchState.selectedTransaction.paymentExceptions.misappliedPayments[0].approvedBy == null
							&& mainResearchState.selectedTransaction.paymentTransaction.amount >= siteConfig.misapplied.approvalThreshold
								? <HandlePendingMisappliedApproval misappliedPayment={
										mainResearchState.selectedTransaction.paymentExceptions.misappliedPayments[0]
									} />
								: ""
					}
				</div>
			</Modal.Body>

			<Modal.Footer>
				<Button
					className="Cancel-Misapplied"
					size="sm"
					variant="secondary"
					onClick={(): void => {
						dispatch(setDisplayMisappliedPaymentModal({display: false}));
					}}
				>Cancel</Button>

				<Button
					className={buttonActionName}
					size="sm"
					variant={buttonActionColor}
					onClick={submitMisappliedPayment}
				>{buttonActionText}</Button>
			</Modal.Footer>

		</Modal>
	);
}
export default MisappliedPaymentsModal;