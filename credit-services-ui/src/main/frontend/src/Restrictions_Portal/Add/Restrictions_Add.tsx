import * as React from "react";
import { useHistory } from "react-router-dom";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import "./Restrictions_Add.scss";

import { Container, Row, Col, Form, InputGroup, FormControl, Button, Overlay, Tooltip } from "react-bootstrap";

import { useAuthDataContext } from "../../Common_Components/Authentication/AuthDataProvider";

import { FormState } from "SearchState";

import CreditServicesGlobals from "../../interfaces/global";
import { toast } from "react-toastify";
import { AbortableResponse } from "../../Common_Components/Components/Interceptor";

import { Account, APIResponsePagination, CustomerIdentity, PaymentRestriction, PaymentRestrictionRequest } from "research";
import { PaymentMethod, PaymentRestrictionReason } from "../../enums/research";
import DateRangePicker from "../../Common_Components/Components/DateRangePicker/DateRangePicker";

import Spinner from "../../Common_Components/Shared_Page_Parts/Spinner";
import { PaymentRestrictionReasonTexts } from "../../enums/research-enum-helper";
import { SiteConfig } from "../../Common_Components/SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../Common_Components/SiteConfig/SiteConfigProvider";
import { useState } from "react";

export interface RestrictionsResearchState {
	display_amount_range: boolean;
	display_results: boolean;

	search_query_payment_type_index: number;

	search_query_cc_type_index: number;

	search_query: string;

	sort_field: string;
	sort_order: string;

	search_form: FormState;

	ban: string;
	div_id: string;

	valid_restriction_reason: boolean;
	allowSubmit: boolean;

	results: {
		restrictions: PaymentRestriction[];
		pagination: APIResponsePagination;
	};

	discoveredAccounts: Account[];

	[key: string]: unknown;
}

function addMonths(date: Date, months: number): Date {
	const d = date.getDate();
	date.setMonth(date.getMonth() + +months);
	if (date.getDate() != d) {
		date.setDate(0);
	}
	//dateRangePicker defaults selected date hour to 12, here we are mimicking that
	date.setHours(12, 0, 0, 0);
	return date;
}

function Restrictions_Add(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;

	const initial_state: RestrictionsResearchState = {
		display_amount_range: false,
		display_results: false,

		search_query_payment_type_index: 0,

		search_query_cc_type_index: 0,

		search_query: "",

		sort_field: "",
		sort_order: "",

		search_form: {
			div_id: {
				display_name: "Div ID",
				value: "",
				classNameArr: [],
				errors: [],
				regex: "^[A-Z]{1,}[.][0-9]{1,}$",
				focus: false
			},
			ban: {
				display_name: "Billing Account Number",
				value: "",
				classNameArr: [],
				errors: [],
				regex: ".",
				focus: false
			}
		},

		ban: "",
		div_id: "",

		valid_restriction_reason: true,
		allowSubmit: false,

		discoveredAccounts: [],

		results: {
			restrictions: [] as PaymentRestriction[],
			pagination: null
		}
	};

	const [state, set_state] = React.useState(initial_state);

	const [selectedFromDate, setSelectedFromDate] = React.useState(addMonths(new Date(), 0));
	const [selectedToDate, setSelectedToDate] = React.useState(addMonths(new Date(), 6));
	const [selectedDurationDays, setSelectedDurationDays] = React.useState(null);

	const banRef = React.useRef();
	const [notes, setNotes] = useState("");

	function add_restriction(_e: never, page = 1): void {
		const submitButton = document.getElementById("add-restriction-btn") as HTMLButtonElement;
		submitButton.classList.add("in-progress");

		const date_range_from_element: HTMLInputElement = document.querySelector(".InputFromTo-from input") as HTMLInputElement;
		const date_range_to_element: HTMLInputElement = document.querySelector(".InputFromTo-to input") as HTMLInputElement;
		const date_range_to = date_range_to_element.value;
		const date_range_from = date_range_from_element.value;
		const reason = (document.getElementById("restriction-reason") as HTMLSelectElement).value;
		const type = (document.getElementById("restriction-type") as HTMLSelectElement).value;
		const ban = state.search_form.ban.value.trim();
		const div_id = Array.prototype.slice.call(document.getElementsByName("divisionId")).find((node: HTMLInputElement) => node.checked).value;
		const notes = (document.getElementById("notes-area") as HTMLTextAreaElement).value?.trim();
		const solo_account_id = state.discoveredAccounts.find((account: Account) => account.divisionID == div_id).soloAccountNumber;

		const restrictionRequest: PaymentRestrictionRequest = {
			paymentRestriction: {
				events: [],
				customerIdentity: {
					billingAccountNumber: ban,
					spectrumCoreDivisionId: div_id,
					soloAccountNumber: solo_account_id
				},
				startDate: new Date(date_range_from),
				endDate: new Date(date_range_to),
				type: type as PaymentMethod,
				reason: reason as PaymentRestrictionReason
			},
			note: notes
		};

		const modified_state = { ...state };
		modified_state.display_results = false;
		set_state(modified_state);

		let search_path = "";
		if (IS_DEV_MODE === "true") {
			search_path = BASE_URI + "/public/restriction-research.json";
		} else {
			search_path = BASE_URI + "/api/restrictions";
		}

		fetch(
			search_path, {
				method: "POST",
				headers: {
					"Content-Type": "application/json"
				},
				body: JSON.stringify(restrictionRequest)
			}
		)
				.then((response: AbortableResponse) => {
					if (response.abort) {
						// abort (we don't have to do anything because it will resolve a promise with value undefined)
					} else if (response.ok) {
						return response.json();
					} else {
						throw new Error("Non-200 Response Code");
					}
				})
				.then((data) => {
					if (data && data.success) {
						toast.success(
							<div className="toast-format">
								<Icon name="ki-checkmark"/> <span>Success!</span>
								<div>Restriction added.</div>
							</div>
							, {
								autoClose: 2000
							}
						);
					} else {
						toast.error(
							<div className="toast-format">
								<Icon name="ki-caution-circle"/> <span>Error!</span>
								<div>Unable to add restriction: {data?.errorMessage || "unknown error"}</div>
							</div>
							, {
								autoClose: 10000
							}
						);
					}
					submitButton.classList.remove("in-progress");
				})
				.catch((error) => {
					const modified_state = { ...state };
					modified_state.display_results = true;
					set_state(modified_state);

					console.error("Unable to add restriction:", error);

					toast.error(
						<div className="toast-format">
							<Icon name="ki-caution-circle"/> <span>Error!</span>
							<div>Unable to add restriction.</div>
						</div>
						, {
							autoClose: 5000
						}
					);
					submitButton.classList.remove("in-progress");
				});
	}

	function changeFocus(name: string, focus: boolean): void {
		const modified_state = { ... state };
		modified_state.search_form[name].focus = focus;
		set_state(modified_state);
	}


	function searchFormChange(e: React.ChangeEvent<HTMLInputElement>): void {
		const target: HTMLInputElement = e.target as HTMLInputElement;
		const value: string = target.value;
		const name: string = target.name;

		const modified_state = { ... state };
		const regex: string = modified_state.search_form[name].regex;

		modified_state.search_form[name].value = value;

		const classNameArr = [];
		if (value.length) { classNameArr.push("not-empty"); }

		if (!RegExp(regex).test(value) && value !== "") {
			classNameArr.push("invalid");
		} else {
			classNameArr.push("valid");
		}

		// debounce for applying css to elements?
		modified_state.search_form[name].classNameArr = classNameArr;
		modified_state.search_form[name].errors = [];
		console.log(modified_state);
		set_state(modified_state);
	}

	function checkForAccount(event: React.ChangeEvent<HTMLInputElement>): void {
		console.debug("i", event.currentTarget.value, event.currentTarget.name);

		const fieldName = event.currentTarget.name;
		const fieldValue = event.currentTarget.value.trim();
		if (fieldName != "ban") {
			return;
		}

		if (fieldValue == state[fieldName]) {
			return;
		}

		const modified_state = { ... state };
		modified_state[fieldName] = fieldValue;

		document.getElementById("account-check-spinner").style.display = "block";
		document.getElementById("account-check-success").style.display = "none";
		document.getElementById("account-check-fail").style.display = "none";
		modified_state.allowSubmit = false;

		const customerIdentity: CustomerIdentity = {
			billingAccountNumber: modified_state.ban,
			spectrumCoreDivisionId: null
		};
	
		fetch(
			BASE_URI + "/api/restrictions/accounts", {
				method: "POST",
				headers: {
					"Content-Type": "application/json"
				},
				body: JSON.stringify(customerIdentity)
			}
		)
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
					const modified_state = { ...state };
					modified_state[fieldName] = fieldValue;
					if (data.length) {
						modified_state.discoveredAccounts = data;
						document.getElementById("account-check-spinner").style.display = "none";
						document.getElementById("account-check-success").style.display = "block";
						document.getElementById("account-check-fail").style.display = "none";
					} else {
						modified_state.discoveredAccounts = [];
						document.getElementById("account-check-spinner").style.display = "none";
						document.getElementById("account-check-success").style.display = "none";
						document.getElementById("account-check-fail").style.display = "block";
						modified_state.allowSubmit = false;
					}
					set_state(modified_state);
				}
			})
			.catch((error) => {
				const modified_state = { ...state };
				modified_state.discoveredAccounts = [];
				modified_state[fieldName] = fieldValue;
				modified_state.allowSubmit = false;
				set_state(modified_state);

				document.getElementById("account-check-spinner").style.display = "none";
				document.getElementById("account-check-success").style.display = "none";
				document.getElementById("account-check-fail").style.display = "none";

				console.error("Unable to check if account exists:", error);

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

		set_state(modified_state);
	}

	function validateSubmit(){
		let valid = true;
		const modified_state = { ... state };

		// Verify a divisionId is selected
		const div_id_selected = Array.prototype.slice.call(document.getElementsByName("divisionId")).find((node: HTMLInputElement) => node.checked);
		if (typeof div_id_selected == "undefined") {
			valid = false;
		}

		// Verify notes field non-blank
		const notes = (document.getElementById("notes-area") as HTMLTextAreaElement).value;
		if(notes?.trim()?.length == 0){
			valid = false;
		}else if( notes.length > siteConfig.restrictions.maxNoteSize){
			valid = false;
		}
		
		// Verify reason is not chargeback if mop EFT
		const restrictionType = (document.getElementById("restriction-type") as HTMLSelectElement).value;
		const restrictionReason = (document.getElementById("restriction-reason") as HTMLSelectElement).value;
		if (restrictionType == PaymentMethod.EFT && restrictionReason == PaymentRestrictionReason.CHARGEBACK_THIRD_IN_6_MONTHS) {
			modified_state.valid_restriction_reason = false;
			valid = false;
		}
		else {
			modified_state.valid_restriction_reason = true;
		}
		

		// Verify any fields in searchForm, ie. ban, contain no errors
		const search_form: FormState = state.search_form;
		const keys: string[] = Object.keys(search_form);
		keys.forEach(key => {
			if (search_form[key].errors.length) {
				valid = false;
			}
		});

		// enable/disable submit button from validation
		modified_state.allowSubmit = valid;
		set_state(modified_state);
	}

	return (
		<>
			<ContentContainer>

				<div>
					<Container fluid={true}>
						<h2>Add restrictions</h2>
						<hr />

						<Form id="research-queries">

							<Row className="justify-content-center">
								<Col xl={8} lg={8}>
									<div className="mb-3">
										<DateRangePicker
											className="add-drp"
											from_text="&#xe900; Start Date"
											to_text="&#xe900; End Date"
											from={selectedFromDate}
											to={selectedToDate}
											extraInstructions={true}
											start_date_limit={new Date()}
											fromChangeCallback={(newDate: Date): void => setSelectedFromDate(newDate)}
											toChangeCallback={(newDate: Date): void => setSelectedToDate(newDate)}
											durationCallback={(newDurationDays: number): void => setSelectedDurationDays(newDurationDays)}
										/>
									</div>
								</Col>
							</Row>

							<Row className="justify-content-center">
								<Col xl={4} lg={6}>

									<Form.Group controlId="DivID">

										<div id="account-check-success" className="account-check success"><Icon name="ki-checkmark" colour="green" /></div>
										<div id="account-check-fail" className="account-check fail"><Icon name="ki-x-alt" colour="red" /></div>
										<div id="account-check-spinner" className="account-check spinner"><Spinner /></div>

										<InputGroup className="mb-3 division-id-selection">
											<InputGroup.Text>Spectrum Core Division ID</InputGroup.Text>
											{
												state.discoveredAccounts.length == 0 && state.ban.length > 0 ?
													<div className="no-accounts-found">
														<em>No accounts found.</em>
													</div>
													:
													""
											}
											{
												state.discoveredAccounts.map(account => {
													return (
														<InputGroup key={account.divisionID}>
															<InputGroup.Radio name="divisionId" onClick={validateSubmit} value={account.divisionID} aria-label={account.divisionID} />
															<InputGroup.Text>{account.divisionID}</InputGroup.Text>
														</InputGroup>
													);
												})
											}
										</InputGroup>
									</Form.Group>

								</Col>

								<Col xl={4} lg={6}>

									<Form.Group controlId="BAN">
										<InputGroup className="mb-3">

											<InputGroup.Prepend>
												<InputGroup.Text>BAN</InputGroup.Text>
											</InputGroup.Prepend>
											<FormControl
												ref={banRef}
												className={state.search_form.ban.classNameArr.join(" ")}
												value={state.search_form.ban.value}
												name="ban"
												placeholder="e.g. 908432423343"
												type="text"
												minLength={6}
												onChange={
													function (e: React.ChangeEvent<HTMLInputElement>): void {
														searchFormChange(e);
														checkForAccount(e);
														validateSubmit();
													}
												}
												onFocus={
													function(e: React.FocusEvent<HTMLInputElement>): void {
														changeFocus("ban", true);
													}
												}
												onBlur={
													function (e: React.FocusEvent<HTMLInputElement>): void {
														changeFocus("ban", false);
													}
												}
											/>
											<Overlay target={banRef.current} show={!!state.search_form.ban.errors.length && state.search_form.ban.focus && !!state.search_form.ban.value.length} placement="top">
												{(props: any): React.ReactElement => (
													<Tooltip id="ban-tooltip" {...props} className="tooltip">
														{state.search_form.ban.errors.join(" ")}
													</Tooltip>
												)}
											</Overlay>

										</InputGroup>
									</Form.Group>

									<Form.Control 
										as="select" 
										id="restriction-type" 
										className="mb-3"
										onChange={validateSubmit}
									>
										{
											Object.keys(PaymentMethod).map((value, index) => {
												if (value == "CASH" || value == "GENERIC") {
													return;
												}
												return (
													<option key={index} value={Object.values(PaymentMethod)[index]}>
														{Object.values(PaymentMethod)[index].remove_underscores()}
													</option>
												);
											}) 
										}
									</Form.Control>

									<Form.Control as="select" id="restriction-reason" onChange={validateSubmit}>
										{
											Object.keys(PaymentRestrictionReason).map((value, index) => {
												if (Object.values(PaymentRestrictionReasonTexts)[index]) {
													return (
														<option key={index} value={Object.values(PaymentRestrictionReason)[index]}>
															{Object.values(PaymentRestrictionReasonTexts)[index].remove_underscores()}
														</option>
													);
												}
											})
										}
									</Form.Control>
									<div hidden={state.valid_restriction_reason} className="invalid-reason-message">You have selected EFT and Chargeback, Chargeback restrictions cannot be applied to EFT Payment Methods.</div>
								</Col>
							</Row>
							
							<Row className="justify-content-center">
								<Col xl={4} lg={6}>
									<div className="mt-2">
										<Form.Control
											id="notes-area"
											as="textarea"
											rows={2}
											placeholder="Notes (Required)"
											maxLength={siteConfig.restrictions.maxNoteSize}
											onChange={(e): void => {setNotes(e.target.value); validateSubmit();}}
										/>
										<span>{notes.length}/{siteConfig.restrictions.maxNoteSize}</span>
									</div>

									<div className="mt-2">
										<Button
											id="add-restriction-btn"
											variant="primary"
											onClick={add_restriction}
											className="full-width"
											disabled={!state.allowSubmit}
										>
											<Icon name="ki-plus" /> Add
										</Button>	
									</div>
								</Col>
							</Row>
						</Form>
					</Container>
				</div>

			</ContentContainer>
		</>
	);
}
export default Restrictions_Add;