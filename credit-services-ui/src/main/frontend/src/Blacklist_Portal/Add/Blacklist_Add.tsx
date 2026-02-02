import * as React from "react";
import { Button, Col, Container, Form, InputGroup, Row } from "react-bootstrap";
import "react-day-picker/lib/style.css";
import { toast } from "react-toastify";
import { APIResponseStatus } from "research";
import { AbortableResponse } from "../../Common_Components/Components/Interceptor";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import { BlacklistedPaymentMethodType, BlacklistReturnReasonCode } from "../../enums/research";
import CreditServicesGlobals from "../../interfaces/global";
import "./Blacklist_Add.scss";

function Blacklist_Add(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {

	interface BlacklistAddState {
		selected_payment_method_type: BlacklistedPaymentMethodType;
		selected_return_reason_code: BlacklistReturnReasonCode;
	}

	const initial_state: BlacklistAddState = {
		selected_payment_method_type: BlacklistedPaymentMethodType[Object.keys(BlacklistedPaymentMethodType)[0] as BlacklistedPaymentMethodType],
		selected_return_reason_code: BlacklistReturnReasonCode[Object.keys(BlacklistReturnReasonCode)[0] as BlacklistReturnReasonCode],
	};

	const [state, set_state] = React.useState(initial_state);
	const state_ref = React.useRef(state);
	state_ref.current = state;

	function payment_method_type_changed(e: React.FormEvent): void {
		const target: HTMLSelectElement = e.target as HTMLSelectElement;

		const modified_state = { ...state };
		modified_state.selected_payment_method_type = target.value as BlacklistedPaymentMethodType;
		set_state(modified_state);
	}

	function return_reason_code_changed(e: React.FormEvent): void {
		const target: HTMLSelectElement = e.target as HTMLSelectElement;

		const modified_state = { ...state };
		modified_state.selected_return_reason_code = target.value as BlacklistReturnReasonCode;
		set_state(modified_state);
	}

	function reset_form(e: HTMLFormElement): void {
		const keys = Object.keys(e);
		for (const key in keys) {
			if (e[key] instanceof HTMLInputElement) {
				const form_element = e[key] as HTMLInputElement;
				form_element.value = form_element.defaultValue;
			}
		}
		const modified_state = { ...state };
		modified_state.selected_return_reason_code = BlacklistReturnReasonCode[Object.keys(BlacklistReturnReasonCode)[0] as BlacklistReturnReasonCode];
		modified_state.selected_payment_method_type = BlacklistedPaymentMethodType[Object.keys(BlacklistedPaymentMethodType)[0] as BlacklistedPaymentMethodType];
		set_state(modified_state);
	}

	function on_form_submit(e: React.FormEvent): void {
		e.preventDefault();

		const target: HTMLFormElement = e.target as HTMLFormElement;
		const keys = Object.keys(target);

		const form_obj: {
			[x: string]: string;
		} = {};

		for (const key in keys) {
			if (target[key] instanceof HTMLInputElement || target[key] instanceof HTMLSelectElement) {

				let form_element: HTMLInputElement | HTMLSelectElement;
				if (target[key] instanceof HTMLInputElement) {
					form_element = target[key] as HTMLInputElement;
				} else if (target[key] instanceof HTMLSelectElement) {
					form_element = target[key] as HTMLSelectElement;
				}

				const form_key = form_element.getAttribute("name");
				const form_val = form_element.value.trim();

				if (form_key != null && form_val != "") {
					form_obj[form_key] = form_val;
				}
			}
		}

		form_obj["creationEventType"] = "MANUAL";

		// determine which endpoint to hit based on wether we got an spsTransId or the pm type
		let uri: string;
		if (form_obj["spsTransId"]) {
			uri = "";
		} else if (state.selected_payment_method_type == BlacklistedPaymentMethodType.CC) {
			uri = "credit-card";
		} else {
			uri = "eft";
		}

		fetch(`${BASE_URI}/api/blacklist/${uri}`, {
			method: "POST",
			headers: {
				"Content-Type": "application/json"
			},
			body: JSON.stringify(form_obj)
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
								<Icon name="ki-caution-circle" /> <span>Error!</span>
								<div>Unable to submit blacklisted payment method: {data.errorMessage}.</div>
							</div>
							, {
								autoClose: 10000
							}
						);
					} else {
						reset_form(target);
						toast.success(
							<div className="toast-format">
								<Icon name="ki-checkmark" /> <span>Success!</span>
								<div>Blacklisted Payment Method created.</div>
							</div>
							, {
								autoClose: 3000
							}
						);
					}
				}
			})
			.catch((error) => {
				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle" /> <span>Error!</span>
						<div>Unable to submit blacklisted payment method: {error.toString()}.</div>
					</div>
					, {
						autoClose: 10000
					}
				);
			});
	}

	return (
		<ContentContainer>

			<div className="well">
				<Container fluid={true}>
					<h2>Add Blacklisted Payment Method</h2>
					<hr />

					<Form
						onSubmit={on_form_submit}
						className="blacklist-manual-entry"
					>
						<Row>
							<Col className="mt-3">
								<Form.Group controlId="sps-trans-id">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="sps-trans-id-prepend">Sps Transaction Id</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											type="text"
											aria-describedby="sps-trans-id"
											name="spsTransId"
											placeholder="e.g. O12345"
										/>
									</InputGroup>
								</Form.Group>
							</Col>
							<Col className="mt-3">
								<Form.Group controlId="note">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="note-prepend">Notes</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											type="text"
											aria-describedby="note"
											name="note"
											placeholder="e.g. note"
										/>
									</InputGroup>
								</Form.Group>
							</Col>
							
						</Row>
						<Row>
							<Col className="mt-3">
								<Form.Group controlId="blacklist-return-reason-code">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="blacklist-return-reason-code">Reason Code</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control as="select"
											onChange={return_reason_code_changed}
											name="returnReasonCode">
											{
												((): JSX.Element[] => {
													const options: JSX.Element[] = [];
													for (const return_reason_code in BlacklistReturnReasonCode) {
														options.push(
															<option
																key={return_reason_code}
																value={return_reason_code}
															>
																{BlacklistReturnReasonCode[return_reason_code as BlacklistReturnReasonCode]}
															</option>
														);
													}
													return options;
												})()
											}
										</Form.Control>
									</InputGroup>
								</Form.Group>
							</Col>
							<Col></Col>
						</Row>
						<Row>
							<Col className="mt-3">
								<Button variant="primary" type="submit">
									Submit
								</Button>
								&nbsp;
							</Col>
						</Row>
						<hr />
						<Row>
							<h3 className="ml-3">Manual Input (if no Sps Transaction Id)</h3>
						</Row>
						<hr />
						<Row>
							<h4 className="ml-3">Required</h4>
						</Row>
						<Row className="justify-content-center">
							<Col className="mt-3">
								<Form.Group controlId="payment-method-type">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="payment-method-type">Payment Method Type</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control as="select"
											onChange={payment_method_type_changed}
											name="paymentMethodType">
											{
												((): JSX.Element[] => {
													const options: JSX.Element[] = [];
													for (const payment_method_type in BlacklistedPaymentMethodType) {
														options.push(
															<option
																key={payment_method_type}
																value={payment_method_type}
															>
																{BlacklistedPaymentMethodType[payment_method_type as BlacklistedPaymentMethodType]}
															</option>
														);
													}
													return options;
												})()
											}
										</Form.Control>
									</InputGroup>
								</Form.Group>
							</Col>
							<Col></Col>
						</Row>
						<Row>
							<Col className="mt-3">
								{state.selected_payment_method_type == BlacklistedPaymentMethodType.EFT ?
									<Form.Group controlId="blacklist-account-number">
										<InputGroup>
											<InputGroup.Prepend>
												<InputGroup.Text id="account-number">Account Number</InputGroup.Text>
											</InputGroup.Prepend>
											<Form.Control
												type="text"
												aria-describedby="account-number"
												name="accountNumber"
												placeholder=""
											/>
										</InputGroup>
									</Form.Group>
									: null}
								{state.selected_payment_method_type == BlacklistedPaymentMethodType.CC ?
									<Form.Group controlId="blacklist-token">
										<InputGroup>
											<InputGroup.Prepend>
												<InputGroup.Text id="token">Token</InputGroup.Text>
											</InputGroup.Prepend>
											<Form.Control
												type="text"
												aria-describedby="token"
												name="token"
												placeholder=""
											/>
										</InputGroup>
									</Form.Group>
									: null}
							</Col>
							<Col className="mt-3">
								{state.selected_payment_method_type == BlacklistedPaymentMethodType.EFT ?
									<Form.Group controlId="blacklist-routing-number">
										<InputGroup>
											<InputGroup.Prepend>
												<InputGroup.Text id="routing-number">Routing Number</InputGroup.Text>
											</InputGroup.Prepend>
											<Form.Control
												type="text"
												aria-describedby="routing-number"
												name="routingNumber"
												placeholder=""
											/>
										</InputGroup>
									</Form.Group>
									: null}
							</Col>
						</Row>
						<Row>
							<Col className="mt-3">
								{state.selected_payment_method_type == BlacklistedPaymentMethodType.EFT ?
									<Form.Group controlId="blacklist-return-reason-code">
										<InputGroup>
											<InputGroup.Prepend>
												<InputGroup.Text id="blacklist-return-reason-code">Reason Code</InputGroup.Text>
											</InputGroup.Prepend>
											<Form.Control as="select"
												onChange={return_reason_code_changed}
												name="returnReasonCode">
												{
													((): JSX.Element[] => {
														const options: JSX.Element[] = [];
														for (const return_reason_code in BlacklistReturnReasonCode) {
															options.push(
																<option
																	key={return_reason_code}
																	value={return_reason_code}
																>
																	{BlacklistReturnReasonCode[return_reason_code as BlacklistReturnReasonCode]}
																</option>
															);
														}
														return options;
													})()
												}
											</Form.Control>
										</InputGroup>
									</Form.Group>
									: null}
							</Col>
							<Col></Col>
						</Row>
						<hr />
						<Row>
							<h4 className="ml-3">Optional</h4>
						</Row>
						<Row className="justify-content-center">
							<Col className="mt-3">
								<Form.Group controlId="divId">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="div-id-prepend">Spectrum Div Id</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											type="text"
											aria-describedby="div-id"
											name="spectrumCoreDivisionId"
											placeholder="e.g. CHTR.11111"
										/>
									</InputGroup>
								</Form.Group>
							</Col>
							<Col className="mt-3">
								<Form.Group controlId="ban">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="ban-prepend">Billing Account Number</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											type="text"
											aria-describedby="ban"
											name="billingAccountNumber"
											placeholder="e.g. 123456789"
										/>
									</InputGroup>
								</Form.Group>
							</Col>
						</Row>
						<Row>
							<Col className="mt-3">
								<Form.Group controlId="note">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="note-prepend">Notes</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											type="text"
											aria-describedby="note"
											name="note"
											placeholder="e.g. note"
										/>
									</InputGroup>
								</Form.Group>
							</Col>
							<Col></Col>
						</Row>
						<Row>
							<Col className="mt-3">
								<Button variant="primary" type="submit">
									Submit
								</Button>
								&nbsp;
							</Col>
						</Row>
					</Form>

				</Container>
			</div>

		</ContentContainer>
	);
}
export default Blacklist_Add;