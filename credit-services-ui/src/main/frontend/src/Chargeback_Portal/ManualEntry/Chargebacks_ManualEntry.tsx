import * as React from "react";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import "./Chargebacks_ManualEntry.scss";

import { Container, Row, Col, Form, InputGroup, Button, Alert } from "react-bootstrap";

import CreditServicesGlobals from "../../interfaces/global";
import { AmexChargebackAttributes, ChaseChargebackAttributes, DiscoverChargebackAttributes } from "../../classes/ProviderSpecificAttributes";
import { ChargebackVendorReasonCodes, CreditCardType, CreditCardChargebackSource } from "../../enums/research";

import DayPickerInput from "react-day-picker/DayPickerInput";
import "react-day-picker/lib/style.css";
import { AbortableResponse } from "../../Common_Components/Components/Interceptor";
import { Transaction, APIResponseStatus, CreditCard } from "research";
import { toast } from "react-toastify";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import Spinner from "../../Common_Components/Shared_Page_Parts/Spinner";
import { SiteConfig } from "../../Common_Components/SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../Common_Components/SiteConfig/SiteConfigProvider";

function Chargebacks_ManualEntry(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {

	interface ChargebacksManualEntryState {
		selected_source: CreditCardChargebackSource;
		selected_card_type: CreditCardType;

		attributes_left_side: React.ReactElement[];
		attributes_right_side: React.ReactElement[];

		original_transaction_date: Date;
		original_transaction_amount: number;
		original_transaction_card_token: string;

		show_spinner: boolean;
		has_valid_ot: boolean;
		ot_fail: boolean;
		ot_success: boolean;
		ot_error: boolean;

		auth_timeout: number;
	}

	const initial_state: ChargebacksManualEntryState = {
		selected_source: CreditCardChargebackSource[Object.keys(CreditCardChargebackSource)[0] as CreditCardChargebackSource],
		selected_card_type: CreditCardType[Object.keys(CreditCardType)[0] as CreditCardType],

		attributes_left_side: [],
		attributes_right_side: [],

		original_transaction_date: null,
		original_transaction_amount: null,
		original_transaction_card_token: null,

		show_spinner: false,
		has_valid_ot: false,
		ot_fail: false,
		ot_success: false,
		ot_error: false,

		auth_timeout: null
	};

	const [display_attributes, set_display_attributes] = React.useState(false);

	const [state, set_state] = React.useState(initial_state);
	const state_ref = React.useRef(state);
	state_ref.current = state;

	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;

	function resetForm(_event: React.MouseEvent<HTMLButtonElement, MouseEvent>): void {
		const modified_state = { ...state };
		modified_state.original_transaction_amount = null;
		modified_state.original_transaction_date = null;
		modified_state.original_transaction_card_token = null;
		modified_state.has_valid_ot = false;
		modified_state.ot_fail = false;
		modified_state.ot_success = false;
		modified_state.ot_error = false;
		set_state(modified_state);
		/*
		console.debug("Reset Form", document.querySelectorAll("[class=\"DayPickerInput\"] > input").length);
		document.querySelectorAll("[class=\"DayPickerInput\"] > input").forEach(function (element: HTMLInputElement) {
			console.debug("Reset Form E1", element);
			element.setAttribute("value", "");
			console.debug("Reset Form E2", element);
		});
		*/
	}

	function update_provider_specific_attributes(provider_name: string): void {

		const left_side: React.ReactElement[] = [];
		const right_side: React.ReactElement[] = [];

		let keys: string[] = [];
		if (provider_name == "AMEX") {
			const amex = new AmexChargebackAttributes();
			keys = Object.getOwnPropertyNames(new AmexChargebackAttributes());
		} else if (provider_name == "DISCOVER") {
			keys = Object.getOwnPropertyNames(new DiscoverChargebackAttributes());
		} else if (provider_name == "CHASE") {
			keys = Object.getOwnPropertyNames(new ChaseChargebackAttributes());
		}

		const total = keys.length;

		const limit_left_side = Math.ceil(total/2);
		//const limit_right_side = Math.floor(total/2);

		let i = 0;
		for (const attribute in keys) {

			const attribute_name = keys[attribute];
			const attribute_name_normalised = attribute_name.charAt(0).toUpperCase() + attribute_name.slice(1).replace(/([A-Z])/g, " $1");

			const element = (
				<Form.Group key={`chargeback-provider-specific-object-${i}`} controlId={`chargeback-${attribute_name}`}>
					<InputGroup>
						<InputGroup.Prepend>
							<InputGroup.Text id={attribute_name}>{attribute_name_normalised}</InputGroup.Text>
						</InputGroup.Prepend>
						{
							/Date$/.test(attribute_name) ?
								<DayPickerInput placeholder="&#xe900; Click to Choose Date" />
								:
								<Form.Control
									type="text"
									aria-describedby={attribute_name}
									name={`${provider_name.charAt(0).toLowerCase()}_${attribute_name}`}
									placeholder=""
								/>
						}
					</InputGroup>
				</Form.Group>
			);

			if (i < limit_left_side) {
				left_side.push(element);
			} else {
				right_side.push(element);
			}

			i++;
		}

		const modified_state = { ...state };
		modified_state.selected_source = provider_name as CreditCardChargebackSource;
		modified_state.attributes_left_side = left_side;
		modified_state.attributes_right_side = right_side;
		set_state(modified_state);
	}

	function source_changed(e: React.FormEvent): void {
		const target: HTMLSelectElement = e.target as HTMLSelectElement;

		update_provider_specific_attributes(target.value);
	}

	function card_type_changed(e: React.FormEvent): void {
		e.persist();
		console.log("card_type_changed", e);
		const target: HTMLSelectElement = e.target as HTMLSelectElement;
		console.log(target.value);

		const modified_state = { ...state };
		modified_state.selected_card_type = target.value as CreditCardType;
		set_state(modified_state);
	}

	function original_auth_transaction_id_changed_action(value: string): void {
		const modified_state = { ...state_ref.current };

		if (!value) {
			modified_state.original_transaction_date = null;
			modified_state.original_transaction_amount = null;
			modified_state.original_transaction_card_token = null;
			set_state(modified_state);
			return;
		}

		modified_state.show_spinner = true;
		modified_state.has_valid_ot = false;
		set_state(modified_state);

		const authTransactionDetailsRequest = fetch(`${BASE_URI}/api/transactions/auth/${value}`)
			.then((response: AbortableResponse) => {
				if (response.abort) {
					// abort (we don't have to do anything because it will resolve a promise with value undefined)
				}else if (response.ok) {
					return response.json();
				}
			}).catch(error => {return undefined;})

		const depositTransactionDetailsRequest = fetch(`${BASE_URI}/api/transactions/${value}`)
			.then((response: AbortableResponse) => {
				if (response.abort) {
					// abort (we don't have to do anything because it will resolve a promise with value undefined)
				}else if (response.ok) {
					return response.json();
				}
			}).catch(error => {return undefined;})

		Promise.all([authTransactionDetailsRequest, depositTransactionDetailsRequest])
			.then(([authTransactionData, depositTransactionData]: Transaction[]) => {

				const modified_state = { ...state_ref.current };
				modified_state.show_spinner = false;

				modified_state.ot_success = false;
				modified_state.ot_fail = true;
				modified_state.ot_error = false;

				if (authTransactionData) {
					console.log("ManualEntry RESPONSE DATA", authTransactionData);

					if (authTransactionData.paymentTransaction) {
						modified_state.ot_success = true;
						modified_state.ot_fail = false;
						modified_state.ot_error = false;

						const payment_info: CreditCard = authTransactionData.paymentTransaction.payment?.paymentMethodInfo as CreditCard;

						modified_state.has_valid_ot = true;
						modified_state.original_transaction_date = authTransactionData.paymentTransaction.timestamp;
						modified_state.original_transaction_amount = authTransactionData.paymentTransaction.amount;
						modified_state.original_transaction_card_token = payment_info?.cardAuth?.authToken;
					} else {
						if (state.original_transaction_date != null || state.original_transaction_amount != null) {
							modified_state.has_valid_ot = false;
							modified_state.original_transaction_date = null;
							modified_state.original_transaction_amount = null;
							modified_state.original_transaction_card_token = null;
						}
					}
				}
				else if (depositTransactionData) {
					console.log("ManualEntry RESPONSE DATA", depositTransactionData);

					if (depositTransactionData.paymentTransaction) {
						modified_state.ot_success = true;
						modified_state.ot_fail = false;
						modified_state.ot_error = false;

						const payment_info: CreditCard = depositTransactionData.paymentTransaction.payment?.paymentMethodInfo as CreditCard;

						modified_state.has_valid_ot = true;
						modified_state.original_transaction_date = depositTransactionData.paymentTransaction.timestamp;
						modified_state.original_transaction_amount = depositTransactionData.paymentTransaction.amount;
						modified_state.original_transaction_card_token = payment_info?.cardAuth?.authToken;
					} else {
						if (state.original_transaction_date != null || state.original_transaction_amount != null) {
							modified_state.has_valid_ot = false;
							modified_state.original_transaction_date = null;
							modified_state.original_transaction_amount = null;
							modified_state.original_transaction_card_token = null;
						}
					}
				}
				else {
					throw new Error("Unable to get auth transaction information.");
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
				} else {
					toast.error(
						<div className="toast-format">
							<Icon name="ki-caution-circle" /> <span>Error!</span>
							<div>Unable to get auth transaction information.</div>
						</div>
						, {
							autoClose: 5000
						}
					);
				}

				if (state.original_transaction_date != null || state.original_transaction_amount != null) {
					modified_state.original_transaction_date = null;
					modified_state.original_transaction_amount = null;
				}

				set_state(modified_state);
			});
	}

	function original_auth_transaction_id_changed(e: React.FormEvent): void {
		const target: HTMLInputElement = e.target as HTMLInputElement;

		if (state.auth_timeout) {
			clearTimeout(state.auth_timeout);
		}

		const modified_state = { ... state };
		modified_state.ot_error = false;
		modified_state.ot_fail = false;
		modified_state.ot_success = false;
		modified_state.auth_timeout = window.setTimeout(function() {
			original_auth_transaction_id_changed_action(target.value);
		}, 1000);
		set_state(modified_state);
	}

	function on_form_submit(e: React.FormEvent): void {

		const modified_state = { ... state};
		modified_state.has_valid_ot = false;
		set_state(modified_state);

		e.persist();
		console.debug("Form submitted", e);
		e.preventDefault();

		const target: HTMLFormElement = e.target as HTMLFormElement;
		const keys = Object.keys(target);

		const form_obj: {
			[x: string]: string;
		} = {};

		for (const key in keys) {
			console.log("KEY", key);
			console.debug(target[key] instanceof HTMLElement);

			if (target[key] instanceof HTMLInputElement || target[key] instanceof HTMLSelectElement) {

				let form_element: HTMLInputElement | HTMLSelectElement;
				if (target[key] instanceof HTMLInputElement) {
					form_element = target[key] as HTMLInputElement;
				} else if (target[key] instanceof HTMLSelectElement) {
					form_element = target[key] as HTMLSelectElement;
				}

				const form_key = form_element.getAttribute("name");
				const form_val = form_element.value;

				if (form_key != null) {
					form_obj[form_key] = form_val;
				}
			}
		}

		console.debug("Form post ready", form_obj);

		fetch(`${BASE_URI}/api/chargebacks`, {
			method: "POST",
			headers: {
				"Content-Type": "application/x-www-form-urlencoded"
			},
			body: Object.keys(form_obj).map(key => key + "=" + form_obj[key]).join("&")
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
						const modified_state = { ... state};
						modified_state.has_valid_ot = true;
						set_state(modified_state);
						toast.error(
							<div className="toast-format">
								<Icon name="ki-caution-circle"/> <span>Error!</span>
								<div>Unable to submit chargeback: {data.errorMessage}.</div>
							</div>
							, {
								autoClose: 10000
							}
						);
					} else {
						document.getElementById("cb-manualentry-reset-btn").click();
						toast.success(
							<div className="toast-format">
								<Icon name="ki-checkmark"/> <span>Success!</span>
								<div>Chargeback created.</div>
							</div>
							, {
								autoClose: 3000
							}
						);
          				
					}
				}
			})
			.catch((error) => {
				const modified_state = { ... state};
				modified_state.has_valid_ot = true;
				set_state(modified_state);
				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to submit chargeback: {error.toString()}.</div>
					</div>
					, {
						autoClose: 10000
					}
				);
			});

	}

	React.useEffect(() => {
		update_provider_specific_attributes(initial_state.selected_source);
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, []);

	return (
		<ContentContainer>

			<div className="well">
				<Container fluid={true}>
					<h2>Manually Enter a Chargeback Record</h2>
					<hr />

					<Form
						onSubmit={on_form_submit}
						className="chargebacks-manual-entry"
					>
						<Row className="justify-content-center">
							<Col className="mt-3">
								
								<Form.Group controlId="chargeback-source">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="source-prepend">Source</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control as="select"
											onChange={source_changed}
											name="source">
											{
												((): JSX.Element[] => {
													const options: JSX.Element[] = [];
													for (const chargeback_source in CreditCardChargebackSource) {
														options.push(
															<option
																key={chargeback_source}
																value={chargeback_source}
															>
																{chargeback_source}
															</option>
														);
													}
													return options;
												})()
											}
										</Form.Control>
									</InputGroup>
								</Form.Group>

								<Form.Group controlId="chargeback-auth-transaction-id">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="auth-transaction-id-prepend">Auth Transaction ID</InputGroup.Text>
										</InputGroup.Prepend>
										<Spinner className={"input-spinner" + (state.show_spinner ? " show" : "")} />
										<Form.Control

											onChange={original_auth_transaction_id_changed}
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
											name="authTransactionId"
											placeholder="123456789"
											required
										/>
									</InputGroup>
								</Form.Group>

								<Form.Group controlId="chargeback-card-token">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="card-token">Card #/Token</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											type="text"
											aria-describedby="card-token"
											name="cardToken"
											placeholder="(Masked) representation of the credit card number"
											value={state.original_transaction_card_token && state.original_transaction_card_token}
											required
										/>
									</InputGroup>
								</Form.Group>

								<Form.Group controlId="chargeback-card-type">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="card-type">Card Type</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control as="select"
											onChange={card_type_changed}
											name="cardType">
											{
												((): JSX.Element[] => {
													const options: JSX.Element[] = [];
													for (const card_type in CreditCardType) {
														options.push(
															<option
																key={card_type}
																value={card_type}
															>
																{CreditCardType[card_type as CreditCardType] /* if the compiler can't figure this cast implicity... i'm almost speechless that it can't work out that an enum, which can only be indexed by strings, is indexed by strings */}
															</option>
														);
													}
													return options;
												})()
											}
										</Form.Control>
									</InputGroup>
								</Form.Group>

								<Form.Group controlId="chargeback-reason-code">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="reason-code">Reason Code</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control as="select"
											name="vendorReasonCode">
											{
												((): JSX.Element[] => {
													const options: JSX.Element[] = [];
													for (const chargeback_vendor_reason_code in ChargebackVendorReasonCodes) {
														if (ChargebackVendorReasonCodes[chargeback_vendor_reason_code].vendor.toUpperCase() === state.selected_card_type.toUpperCase()) {
															options.push(
																<option
																	key={chargeback_vendor_reason_code}
																	value={chargeback_vendor_reason_code}
																>
																	{ChargebackVendorReasonCodes[chargeback_vendor_reason_code].reasonCode} - {ChargebackVendorReasonCodes[chargeback_vendor_reason_code].description}
																</option>
															);
														}
													}
													return options;
												})()
											}
										</Form.Control>
									</InputGroup>
								</Form.Group>

								<Form.Group controlId="chargeback-chargeback-date">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="chargeback-date">Chargeback Date</InputGroup.Text>
										</InputGroup.Prepend>
										<DayPickerInput inputProps={ { name: "chargebackDate" } } placeholder="&#xe900; Click to Choose Date" />
									</InputGroup>
								</Form.Group>

								<Form.Group controlId="chargeback-chargeback-amount">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="chargeback-amount">Chargeback Amount</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											type="text"
											aria-describedby="chargeback-amount"
											name="chargebackAmount"
											placeholder="Chargeback amount"
											required
										/>
									</InputGroup>
								</Form.Group>

							</Col>
							<Col className="mt-3">

								<Form.Group controlId="chargeback-response-due-date">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="response-due-date">Response Due Date</InputGroup.Text>
										</InputGroup.Prepend>
										<DayPickerInput inputProps={ { name: "responseDueDate" } } placeholder="&#xe900; Click to Choose Date" />
									</InputGroup>
								</Form.Group>

								<Form.Group controlId="chargeback-original-transaction-date">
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

								<Form.Group controlId="chargeback-original-transaction-amount">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="original-transaction-amount">Original Transaction Amount</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											type="text"
											aria-describedby="original-transaction-amount"
											//name="original-transaction-amount"
											placeholder=""
											value={state.original_transaction_amount && "$" + state.original_transaction_amount.toString() || ""}
											required
											readOnly
										/>
									</InputGroup>
								</Form.Group>

								<Form.Group controlId="chargeback-sequence-number">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="sequence-number">Sequence Number</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											type="text"
											aria-describedby="sequence-number"
											name="sequenceNumber"
											placeholder=""
											required
										/>
									</InputGroup>
								</Form.Group>

								<Form.Group controlId="chargeback-sequence-number">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="sequence-number">Is Inquiry?</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control as="select"
											name="isInquiry">
											<option value="false">No</option>
											<option value="true">Yes</option>
										</Form.Control>
									</InputGroup>
								</Form.Group>

								<Form.Group controlId="chargeback-td-number">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="td-number">TD Number</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											type="text"
											aria-describedby="td-number"
											name="TDNumber"
											placeholder=""
											required
										/>
									</InputGroup>
								</Form.Group>

								<Form.Group controlId="chargeback-agent-name">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="agent-name">Agent Name</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											type="text"
											aria-describedby="agent-name"
											name="agentName"
											placeholder=""
											required
										/>
									</InputGroup>
								</Form.Group>

							</Col>
							
							
						</Row>
						<hr />
						<Row>
							<h4 className="mb-0">Provider-specific Attributes <small><em>(optional)</em></small></h4>
							<button type="button" className="btn btn-sm btn-light ml-2" onClick={(_event: React.MouseEvent): void => set_display_attributes(!display_attributes)}>show/hide</button>
						</Row>
						<div style={{ display: display_attributes ? "block" : "none" }}>
							<Row className="attributes-section">
								<Col>
									{state.attributes_left_side}
								</Col>
								<Col>
									{state.attributes_right_side}
								</Col>
							</Row>
						</div>
						<Row>
							{
								state.ot_fail && 
								<Alert variant="danger" className="m-4">
										The provided Auth Transaction ID is invalid.
								</Alert>
							}
						</Row>
						<Row>
							<Col>
								<Button variant="primary" type="submit" disabled={!state.has_valid_ot}>
									Submit
								</Button>
								&nbsp;
								<Button variant="secondary" id="cb-manualentry-reset-btn" type="reset" onClick={resetForm}>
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
export default Chargebacks_ManualEntry;
