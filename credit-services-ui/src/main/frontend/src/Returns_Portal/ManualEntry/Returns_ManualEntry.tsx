import * as React from "react";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import "./Returns_ManualEntry.scss";

import { Container, Row, Col, Form, InputGroup, Button, Alert } from "react-bootstrap";

import CreditServicesGlobals from "../../interfaces/global";

import DayPickerInput from "react-day-picker/DayPickerInput";
import "react-day-picker/lib/style.css";
import { AbortableResponse } from "../../Common_Components/Components/Interceptor";
import { Transaction, APIResponseStatus, CreditCard, ElectronicFundsTransferReturn } from "research";
import { toast } from "react-toastify";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import Spinner from "../../Common_Components/Shared_Page_Parts/Spinner";
import { SiteConfig } from "../../Common_Components/SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../Common_Components/SiteConfig/SiteConfigProvider";
import { EFTReturnReasonCode, PaymentMethod } from "../../enums/research";

function Returns_ManualEntry(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {

	interface ReturnsManualEntryState {
		original_transaction_date: Date;
		original_transaction_amount: number;
		feeAmount: number;

		show_spinner: boolean;
		has_valid_ot: boolean;
		ot_fail: boolean;
		ot_success: boolean;
		ot_error: boolean;

		deposit_timeout: number;
	}

	const initial_state: ReturnsManualEntryState = {
		original_transaction_date: null,
		original_transaction_amount: null,
		feeAmount: null,

		show_spinner: false,
		has_valid_ot: false,
		ot_fail: false,
		ot_success: false,
		ot_error: false,

		deposit_timeout: null
	};

	const [state, set_state] = React.useState(initial_state);
	const [shouldWaiveFee, setShouldWaiveFee] = React.useState(false);
	const [formSubmitting, setFormSubmitting] = React.useState(false);
	const state_ref = React.useRef(state);
	state_ref.current = state;

	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;

	function resetForm(_event: React.MouseEvent<HTMLButtonElement, MouseEvent>): void {
		const modified_state = { ...state };
		modified_state.original_transaction_amount = null;
		modified_state.original_transaction_date = null;
		modified_state.feeAmount = null;
		modified_state.has_valid_ot = false;
		modified_state.ot_fail = false;
		modified_state.ot_success = false;
		modified_state.ot_error = false;
		set_state(modified_state);

		console.debug("Reset Form", document.querySelectorAll("[class=\"DayPickerInput\"] > input").length);
		document.querySelectorAll("[class=\"DayPickerInput\"] > input").forEach(function (element: HTMLInputElement) {
			//console.debug("Reset Form E1", element);
			element.setAttribute("value", "");
			//console.debug("Reset Form E2", element);
		});
	}

	function original_deposit_transaction_id_changed_action(value: string): void {
		const modified_state = { ...state_ref.current };

		if (!value) {
			modified_state.original_transaction_date = null;
			modified_state.original_transaction_amount = null;
			set_state(modified_state);
			return;
		}

		modified_state.show_spinner = true;
		modified_state.has_valid_ot = false;
		set_state(modified_state);
		
		Promise.all([
			fetch(`${BASE_URI}/api/transactions/${value}`)
				.then((response: AbortableResponse) => {
					if (response.abort) {
						// abort (we don't have to do anything because it will resolve a promise with value undefined)
					} else if (response.ok) {
						return response.json();
					} else {
						throw new Error("Non-200 Response Code");
					}
				}),
				
			fetch(`${BASE_URI}/api/returns/fee/${value}`)
				.then((response: AbortableResponse) => {
					if (response.abort) {
					// abort (we don't have to do anything because it will resolve a promise with value undefined)
					} else if (response.ok) {
						return response.json();
					} else {
						throw new Error("Non-200 Response Code");
					}
				})
		]).then((data: [Transaction, number]) => {

			const transaction = data[0];
			const feeAmount = data[1];

			const modified_state = { ...state_ref.current };
			modified_state.show_spinner = false;

			modified_state.ot_success = false;
			modified_state.ot_fail = true;
			modified_state.ot_error = false;

			if (transaction) {
				console.log("ManualEntry RESPONSE DATA", data);

				if (transaction.paymentTransaction && transaction.paymentTransaction.payment?.paymentMethodIdentifier == PaymentMethod.EFT) {
						modified_state.ot_success = true;
						modified_state.ot_fail = false;
						modified_state.ot_error = false;

						modified_state.has_valid_ot = true;
						modified_state.original_transaction_date = transaction.paymentTransaction.timestamp;
						modified_state.original_transaction_amount = transaction.paymentTransaction.amount;

						modified_state.feeAmount = feeAmount;
				} else {
					if (state.original_transaction_date != null || state.original_transaction_amount != null) {
						modified_state.has_valid_ot = false;
						modified_state.original_transaction_date = null;
						modified_state.original_transaction_amount = null;
						modified_state.feeAmount = null;
					}
				}
			}

			set_state(modified_state);
		}).catch((error: Error) => {
			const modified_state = { ...state_ref.current };
			modified_state.show_spinner = false;
			modified_state.ot_error = true;

			if (error.message == "Unexpected end of JSON input") {
				modified_state.ot_success = false;
				modified_state.ot_fail = true;
				modified_state.ot_error = false;

				modified_state.original_transaction_date = null;
				modified_state.original_transaction_amount = null;
				modified_state.feeAmount = null;
			} else {
				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to get deposit transaction information.</div>
					</div>
					, {
						autoClose: 5000
					}
				);
			}

			if (state.original_transaction_date != null || state.original_transaction_amount != null) {
				modified_state.original_transaction_date = null;
				modified_state.original_transaction_amount = null;
				modified_state.feeAmount = null;
			}

			set_state(modified_state);
		});
	}

	function original_deposit_transaction_id_changed(e: React.FormEvent): void {
		const target: HTMLInputElement = e.target as HTMLInputElement;

		if (state.deposit_timeout) {
			clearTimeout(state.deposit_timeout);
		}

		const modified_state = { ... state };
		modified_state.ot_error = false;
		modified_state.ot_fail = false;
		modified_state.ot_success = false;
		modified_state.has_valid_ot = false;
		modified_state.deposit_timeout = window.setTimeout(function() {
			original_deposit_transaction_id_changed_action(target.value);
		}, 1000);
		set_state(modified_state);
	}

	function on_form_submit(e: React.FormEvent): void {
		e.persist();
		console.debug("Form submitted", e);
		e.preventDefault();

		const spsTransId = (document.querySelector("[name=\"depositTransactionId\"]") as HTMLInputElement).value;
		const reasonCode = (document.querySelector("[name=\"reasonCode\"]") as HTMLInputElement).value as any;
		const returnDate = (document.querySelector("[name=\"returnDate\"]") as HTMLInputElement).value;
		const amount = state.original_transaction_amount;
		const feeAmount = state.feeAmount;

		const eftReturn: Partial<ElectronicFundsTransferReturn> = {
			cpsTransId: spsTransId,
			returnReasonCode: reasonCode,
			returnTimestamp: new Date(returnDate),
			returnAmount: amount,
			returnFee: shouldWaiveFee ? 0 : feeAmount,
			originalTransactionDate: new Date(state.original_transaction_date)
		};

		setFormSubmitting(true);

		fetch(`${BASE_URI}/api/returns/ingest`, {
			method: "POST",
			headers: {
				"Content-Type": "application/json"
			},
			body: JSON.stringify(eftReturn)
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
				if (data) {
					if (!data.success) {
						toast.error(
							<div className="toast-format">
								<Icon name="ki-caution-circle"/> <span>Error!</span>
								<div>Unable to submit return: {data.errorMessage}.</div>
							</div>
							, {
								autoClose: 10000
							}
						);
					} else {
						toast.success(
							<div className="toast-format">
								<Icon name="ki-checkmark"/> <span>Submitted!</span>
								<div>The return has been submitted, please check the Upload History page to see the status of the ingest.</div>
							</div>
							, {
								autoClose: 3000
							}
						);
					}
				}
				setFormSubmitting(false);
			})
			.catch((error) => {
				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to submit return: {error.toString()}.</div>
					</div>
					, {
						autoClose: 10000
					}
				);
				setFormSubmitting(false);
			});
	}

	function onReasonCodeChange(e: React.ChangeEvent<HTMLInputElement>) {
		const value = e.target.value;
		const reasonCode = new EFTReturnReasonCode(value);
		console.debug("Should waive this fee:", value, reasonCode.getShouldWaiveFee());
		setShouldWaiveFee(reasonCode.getShouldWaiveFee());
	}

	return (
		<ContentContainer>

			<div className="well">
				<Container fluid={true}>
					<h2>Manually Enter a Return Record</h2>
					<hr />

					<Form
						onSubmit={on_form_submit}
						className="returns-manual-entry"
						autoComplete="off"
					>
						<Row className="justify-content-center">
							<Col className="mt-3">

								<Form.Group controlId="return-deposit-transaction-id">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="auth-transaction-id-prepend">SPS Transaction ID</InputGroup.Text>
										</InputGroup.Prepend>
										<Spinner className={"input-spinner" + (state.show_spinner ? " show" : "")} />
										<Form.Control

											onChange={original_deposit_transaction_id_changed}
											className={
												!state.show_spinner ? 
													(
														state.ot_error ? "error" :
															state.ot_fail ? "fail" : 
																state.ot_success ? "success" :
																	""
													)
													:
													""
											}

											type="text"
											aria-describedby="auth-transaction-id-prepend"
											name="depositTransactionId"
											placeholder="O123456789"
											required
										/>
									</InputGroup>
								</Form.Group>

								<Form.Group controlId="return-reason-code">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="reason-code">Reason Code</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control as="select"
											onChange={onReasonCodeChange}
											name="reasonCode">
											{
												((): JSX.Element[] => {
													const options: JSX.Element[] = [];

													
													const sorted: any = Object.entries(siteConfig.returns.returnReasons)
														.sort(function(a, b) {
															return a[1].name.localeCompare(b[1].name, undefined, {
																numeric: true,
																sensitivity: "base"
															});
														})
														.reduce((r, [k, v]) => ({ ...r, [k]: v }), {});

													console.debug(sorted);
													for (const key in sorted) {
														const reasonCode = sorted[key];
														options.push(
															<option
																key={reasonCode.name}
																value={reasonCode.name}
															>
																{reasonCode.name} - {reasonCode.value}
															</option>
														);
													}
													return options;
												})()
											}
										</Form.Control>
									</InputGroup>
								</Form.Group>

								<Form.Group controlId="return-response-due-date">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="response-due-date">Return Date</InputGroup.Text>
										</InputGroup.Prepend>
										<DayPickerInput
											inputProps={ { name: "returnDate", required: "required" } }
											placeholder="&#xe900; Click to Choose Date"
											dayPickerProps={{
												disabledDays: { 
													before: state.original_transaction_date && new Date(state.original_transaction_date) || null
												}
											}}
										/>
									</InputGroup>
								</Form.Group>

							</Col>
							
							<Col className="mt-3">

								<Form.Group controlId="return-original-transaction-date">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="original-transaction-date">Original Transaction Date</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											type="text"
											aria-describedby="original-transaction-date"
											//name="original-transaction-date"
											placeholder=""
											value={state.original_transaction_date && new Date(state.original_transaction_date).toUTCDateString() || ""}
											required
											readOnly
										/>
									</InputGroup>
								</Form.Group>

								<Form.Group controlId="return-original-transaction-amount">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="original-transaction-amount">Original Transaction Amount</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											type="text"
											aria-describedby="original-transaction-amount"
											name="amount"
											//name="original-transaction-amount"
											placeholder=""
											value={state.original_transaction_amount && "$" + state.original_transaction_amount.toString() || ""}
											required
											readOnly
										/>
									</InputGroup>
								</Form.Group>

								<Form.Group controlId="return-fee-amount">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="return-fee-amount">Fee Amount</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											type="text"
											aria-describedby="return-fee-amount"
											name="feeAmount"
											//name="original-transaction-amount"
											placeholder=""
											value={state.feeAmount !== null && "$" + state.feeAmount.toString() + (shouldWaiveFee ? " (waived due to the selected reason code)" : "") || ""}
											required
											readOnly
										/>
									</InputGroup>
								</Form.Group>

							</Col>
							
							
						</Row>
						<Row>
							{
								state.ot_fail && 
								<Alert variant="danger" className="m-4">
										The provided SPS Transaction ID is invalid or is not an EFT payment.
								</Alert>
							}
						</Row>
						<Row>
							<Col>
								<Button className={formSubmitting ? "in-progress" : ""} variant="primary" type="submit" disabled={!state.has_valid_ot}>
									Submit
								</Button>
								&nbsp;
								<Button variant="secondary" type="reset" onClick={resetForm}>
									Reset
								</Button>
							</Col>
						</Row>
					</Form>

				</Container>
			</div>

		</ContentContainer>
	);
}
export default Returns_ManualEntry;