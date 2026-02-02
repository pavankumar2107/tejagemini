import * as React from "react";
import { Modal, FormControl, Button } from "react-bootstrap";

import Icon from "../../../Common_Components/Shared_Page_Parts/Icon";

import { Allocation, APIResponseStatus } from "../../../interfaces/research";
import { ChargebackTransaction } from "../../../Common_Components/Table/Chargebacks/Research/BaseResearchChargebacksTable"
import { ChargebackRepresentmentStatus } from "../../../enums/research";
import { AbortableResponse } from "../../../Common_Components/Components/Interceptor";
//import { toast } from "react-toastify";
import inline_spinner from "!!raw-loader!../../../Common_Components/Shared_Page_Parts/Assets/Images/rings.svg";

function on_submit_request_completion(submit_button: { element: HTMLButtonElement; original_html: string }): void {
	submit_button.element.classList.remove("submitting");
	submit_button.element.innerHTML = submit_button.original_html;
}

export function submit_chargeback_allocations(chargeback_transaction: ChargebackTransaction, onError: () => void, onSuccess: (chargeback_transaction: ChargebackTransaction) => void, submit_button: { element: HTMLButtonElement; original_html: string }): void {
	fetch(`${BASE_URI}/api/chargebacks/${chargeback_transaction.chargeback.chargebackId}/allocations`, {
		method: "PUT",
		headers: {"content-type": "application/json"},
		body: JSON.stringify(chargeback_transaction.chargeback.allocations)
	})
		.then((response: AbortableResponse) => {
			if (response.abort) {
				// abort (we don't have to do anything because it will resolve a promise with value undefined)
			} else if (response.ok) {
				return response.json();
			} else {
				throw new Error("Non-200 Response Code");
			}
		})
		.then((data: APIResponseStatus) => {
			console.debug("Chargeback allocations result:", data);
			if (data) {
				if (!data.success) {
					on_submit_request_completion(submit_button);
					onError();
				} else {
					onSuccess(chargeback_transaction);
				}
			}
		})
		.catch((error) => {
			on_submit_request_completion(submit_button);
			onError();
		});
}

export function validate_chargeback_allocations(action: ChargebackAllocationModalAction, modal_state: ChargebackAllocationModalState, chargeback_transaction: ChargebackTransaction, props: any, onError: () => void, onSuccess: () => void): boolean {
	if (modal_state.form_has_error) {
		const errArr: number[] = Object.values(modal_state.form_error);
		console.log(errArr);
		if      (errArr.includes(0)) { alert("Please enter only valid numbers."); }
		else if (errArr.includes(1)) { alert("Please limit the value of all chargeback allocations to be less than the orignal payment allocations."); }
		else if (errArr.includes(2)) { alert("Please enter only positive numbers.");} else if (errArr.includes(3)) { alert("Please limit the total value of all chageback allocations to be less than value of the chargeback."); }
		else                         { alert("Please fix the errors displayed before submitting."); }
		return false;
	} else {
		chargeback_transaction.chargeback.allocations = [];

		chargeback_transaction.transaction.paymentTransaction.allocations.forEach(function(original_allocation) {
			const allocation: Allocation = {
				scDivId: original_allocation.scDivId,
				ban: original_allocation.ban,
				amount: modal_state.total_allocated[`${original_allocation.scDivId}-${original_allocation.ban}-${original_allocation.billerInstanceId}`],
				billerInstanceId: original_allocation.billerInstanceId
			};
			chargeback_transaction.chargeback.allocations.push(allocation);
		});

		const chargeback_allocations_totalled = Math.round(chargeback_transaction.chargeback.allocations
			.map(allocation => allocation.amount)
			.reduce((sum, amount): number => sum + amount * 100, 0)) / 100;

		if (chargeback_transaction.chargeback.chargebackAmount != chargeback_allocations_totalled) {
			alert("Please make sure the entire chargeback is allocated before submitting.");
			return false;
		} else if (modal_state.form_has_error) {
			alert("Please make sure to resolve all errors before submitting.");
			return false;
		} else {
			// change from UNALLOCATED -> UNHANDLED
			chargeback_transaction.chargeback.chargebackRepresentment = ChargebackRepresentmentStatus.UNHANDLED;

			const element: HTMLButtonElement = document.getElementById("Submit-Allocations") as HTMLButtonElement;
			const original_html = element.innerHTML;
			element.classList.add("submitting");
			element.innerHTML = inline_spinner;

			const submit_button = {
				element: element,
				original_html: original_html
			};

			action.action(chargeback_transaction, action.onError, action.onSuccess, submit_button);
			return true;
		}
	}
}

export interface ChargebackAllocationModalAction {
	name: string;
	text: string;
	colour: string;
	show?(approval_required: () => boolean): boolean;
	preaction?(action: ChargebackAllocationModalAction, state: any, transaction: ChargebackTransaction, props: any, ...argument_list: unknown[]): boolean;
	action(...argument_list: unknown[]): void;
	onSuccess?(...argument_list: unknown[]): void;
	onError?(...argument_list: unknown[]): void;
}

export interface ChargebackAllocationModalProps {
	chargeback_transaction: ChargebackTransaction;
	show: boolean;
	readOnly?: boolean;
	onHide(): void;
	actions: ChargebackAllocationModalAction[];
}

interface Amounts {
	[key: string]: number;
}

export interface ChargebackAllocationModalState {
	total_allocated: Amounts;
	form_has_error: boolean;
	form_error?: ChargebackAllocationModalError;
}

interface ChargebackAllocationModalError {
	[key: string]: ChargebackAllocationModalErrorMessageType;
}

interface ChargebackAllocationModalErrorMessagesProps {
	error_message_type: ChargebackAllocationModalErrorMessageType;
}

enum ChargebackAllocationModalErrorMessageType {
	NO_ERROR = -1,
	INVALID_NUMBER = 0,
	EXCEEDED_ALLOCATION = 1,
	NEGATIVE_NUMBER = 2,
	EXCEEDED_CHARGEBACK = 3
}

function ChargebackAllocationModal(
	props: ChargebackAllocationModalProps
): React.ReactElement {
	const transaction_data: ChargebackTransaction = props.chargeback_transaction;

	const initial_state = {
		total_allocated: {} as Amounts,
		form_has_error: false,
		form_error: {} as ChargebackAllocationModalError
	};

	const [state, set_state] = React.useState(initial_state);

	if (transaction_data == undefined) {
		return (
			<></>
		);
	}

	transaction_data.transaction.paymentTransaction.allocations.map(function(allocation: Allocation) {
		initial_state.total_allocated[allocation.scDivId + "-" + allocation.ban + "-" + allocation.billerInstanceId] = 0;
	});

	function modal_hide_handler(): void {
		set_state(initial_state);
		props.onHide();
	}

	function chargeback_total_allocated_amount(custom_state?: ChargebackAllocationModalState): number {
		let this_state: ChargebackAllocationModalState = state;
		if (custom_state) {
			this_state = custom_state;
		}

		return Math.round(Object.keys(this_state.total_allocated).reduce(
			(sum, key) => {
				return sum + (this_state.total_allocated[key] * 100);
			}, 0
		)) / 100;
	}

	function chargeback_total_amount_remaining(): number {
		return Math.round((100*transaction_data.chargeback.chargebackAmount - 100*chargeback_total_allocated_amount())) / 100;
	}

	function update_allocation_selections(e: React.ChangeEvent<HTMLInputElement>): void {
		const target: HTMLInputElement = e.currentTarget;

		let value = parseFloat(target.value);
		const id: string = target.getAttribute("data-billing-id");
		const ban = parseInt(id.split("-")[1]);

		if (target.value == "") {
			value = 0;
		}

		const max_allocatable = parseFloat(target.previousElementSibling.children[1].innerHTML.replace("$", ""));

		// validation:
		// verify that we're within the total allocation amount
		// verify that its a valid number
		// verify that we're within the max for each allocation
		// verify that its not a negative number

		const modified_state = { ... state };
		modified_state.form_has_error = false;

		if (isNaN(value)) {
			modified_state.form_has_error = true;
			modified_state.form_error[id] = ChargebackAllocationModalErrorMessageType.INVALID_NUMBER;
		} else {
			modified_state.total_allocated[id] = value;
		}

		const total_allocated = chargeback_total_allocated_amount(modified_state);
		const total_max_allocatable = transaction_data.chargeback.chargebackAmount;

		if (total_allocated > total_max_allocatable) {
			modified_state.form_has_error = true;
			modified_state.form_error[id] = ChargebackAllocationModalErrorMessageType.EXCEEDED_CHARGEBACK;
		}

		if (value > max_allocatable) {
			modified_state.form_has_error = true;
			modified_state.form_error[id] = ChargebackAllocationModalErrorMessageType.EXCEEDED_ALLOCATION;
		}
		if (value < 0) {
			modified_state.form_has_error = true;
			modified_state.form_error[id] = ChargebackAllocationModalErrorMessageType.NEGATIVE_NUMBER;
		}

		if (!modified_state.form_has_error) {
			modified_state.form_error[id] = ChargebackAllocationModalErrorMessageType.NO_ERROR;
		}
		
		set_state(modified_state);
	}

	console.debug(
		"Allocated Amount", chargeback_total_allocated_amount(),
		"Amount Remaining", chargeback_total_amount_remaining()
	);

	return (
		<Modal show={props.show} onHide={modal_hide_handler}>

			<Modal.Header closeButton>
				<Modal.Title>
					{
						props.readOnly ? <span>View Chargeback Allocations</span> : <span>Allocate Funds on Chargeback</span>
					}
				</Modal.Title>
			</Modal.Header> 

			<Modal.Body className="chargeback-allocation-modal">
				<div>
					<div className="chargeback-allocations-info-container well mb-0">
						<Icon colour="#484848" name="ki-info-circle-f"/>&nbsp;
						Here you must choose how to apply the funds that are being held during the chargeback. There was a single payment which was applied to different billing accounts, but the funds were not able to be automatically allocated. Please allocate the funds to the correct billing accounts below.
					</div>
						
					<div className="chargeback-allocations-title-container well mb-2"><h5 className="mb-0">Chargeback amount: ${transaction_data.chargeback.chargebackAmount}</h5>
						<h5 className="mb-0">Amount allocated: ${chargeback_total_allocated_amount()} <small><em>(${chargeback_total_amount_remaining()} remaining)</em></small></h5>
						<span className="error-messages">
							<small className={Object.values(state.form_error).filter(x => x === 3).length ? "error-message" : ""}>The total amount allocated cannot exceed the chargeback amount.</small>
						</span>
					</div>

					<ol>
						{
							transaction_data.transaction.paymentTransaction.allocations.map(function(allocation: Allocation, index: number) {
								const fullId = `${allocation.scDivId}-${allocation.ban}-${allocation.billerInstanceId}`;
								return (
									<li key={index}>
										<div><strong>DIV-BAN#</strong>{allocation.scDivId}-{allocation.ban}: </div>
										<div>
											<span className="chargeback-transaction-allocated-amount"><span>Payment amount:</span> <span>${allocation.amount}</span></span>
											<FormControl
												className="chargeback-allocated-amount"
												onChange={update_allocation_selections}
												data-billing-id={fullId}
											/>
										</div>

										<span className="error-messages">
											<small className={state.form_error[fullId] === 0 ? "error-message" : ""}>The allocation amount cannot contain invalid characters.</small>
											<small className={state.form_error[fullId] === 1 ? "error-message" : ""}>The allocation amount cannot exceed the chargeback amount.</small>
											<small className={state.form_error[fullId] === 2 ? "error-message" : ""}>The allocation amount cannot be negative.</small>
										</span>

									</li>
								);
							})
						}
					</ol>
				</div>
			</Modal.Body>

			<Modal.Footer>
				{
					props.actions.map(function (action: ChargebackAllocationModalAction, index: number) {
						return (
							<Button
								id={action.name}
								key={index}
								size="sm"
								variant={action.colour as "info" || "info"}
								onClick={(
									(e: React.MouseEvent): void => {
										if (action.preaction) {
											if (action.preaction(action, state, transaction_data, props)) {
												set_state(initial_state);
											}
										} else {
											action.action(state, transaction_data, props);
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
export default ChargebackAllocationModal;