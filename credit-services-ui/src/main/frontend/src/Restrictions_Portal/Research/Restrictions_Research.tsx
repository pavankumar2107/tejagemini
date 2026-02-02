import * as React from "react";
import * as moment from "moment";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import "./Restrictions_Research.scss";

import { Container, Row, Col, Form, InputGroup, FormControl, Button, Overlay, Tooltip } from "react-bootstrap";

import { FormState } from "SearchState";

import CreditServicesGlobals from "../../interfaces/global";
import { toast } from "react-toastify";
import { AbortableResponse } from "../../Common_Components/Components/Interceptor";

import { APIResponsePagination, PaymentRestriction, PaymentRestrictionRequest } from "research";
import DateRangePicker from "../../Common_Components/Components/DateRangePicker/DateRangePicker";
import { PaymentRestrictionReason, PaymentMethod } from "../../enums/research";

import RestrictionExpireModal, { RestrictionExpireModalAction, RestrictionExpireModalProps, RestrictionExpireModalState } from "../Shared_Components/RestrictionExpireModal/RestrictionExpireModal";
import RestrictionEditModal, { RestrictionEditModalAction } from "../Shared_Components/RestrictionEditModal/RestrictionEditModal";
import { RestrictionsResearchTable } from "../../Common_Components/Table/Restrictions/RestrictionsResearchTable";
import { useAuthDataContext } from "../../Common_Components/Authentication/AuthDataProvider";
import { useHistory } from "react-router-dom";
import { useState } from "react";
import { ResearchResponse } from "../../Refund_Portal/Research/Refund.types";
import {SiteConfig} from "../../Common_Components/SiteConfig/SiteConfigHandler";
import {useSiteConfigContext} from "../../Common_Components/SiteConfig/SiteConfigProvider";

export interface RestrictionsResearchState {
	display_amount_range: boolean;
	display_results: boolean;

	search_query_payment_type_index: number;

	search_query_cc_type_index: number;

	search_query: string;

	sort_field: string;
	sort_order: string;

	search_form: FormState;

	data_restriction_expire_modal: PaymentRestriction;
	display_restriction_expire_modal: boolean;

	data_restriction_edit_modal: PaymentRestriction;
	display_restriction_edit_modal: boolean;

	results: {
		restrictions: PaymentRestriction[];
		pagination: APIResponsePagination;
	};
}

export function validateExpiry(
	_action: RestrictionExpireModalAction,
	state: RestrictionExpireModalState,
	_restriction: PaymentRestriction,
	_props: RestrictionExpireModalProps,
	..._argument_list: unknown[]
): boolean {
	if (!state.day) {
		toast.error(
			<div className="toast-format">
				<Icon name="ki-caution-circle"/> <span>Error!</span>
				<div>You must select an expiry date.</div>
			</div>
			, {
				autoClose: 10000
			}
		);

		return false;
	}
	return undefined; // similar to `resolve()` where this continues execution
}

function Restrictions_Research(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {
	const {auth_data} = useAuthDataContext();
	const history = useHistory();
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;
	const validDivs = [...siteConfig.general.restrictedDivisionIds, ...siteConfig.general.activeDivisionIds];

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
				value: (validDivs.length > 1? "" : validDivs[0]),
				classNameArr: [],
				errors: [],
				regex: "^[A-Z]{1,}[.][0-9]{1,}$",
				focus: false,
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

		data_restriction_expire_modal: undefined as PaymentRestriction,
		display_restriction_expire_modal: false,

		data_restriction_edit_modal: undefined as PaymentRestriction,
		display_restriction_edit_modal: false,

		results: {
			restrictions: [] as PaymentRestriction[],
			pagination: null
		}
	};

	const [state, set_state] = React.useState(initial_state);

	const [selectedFromDate, setSelectedFromDate] = React.useState(null);
	const [selectedToDate, setSelectedToDate] = React.useState(null);
	const [selectedDurationDays, setSelectedDurationDays] = React.useState(null);

	const div_idRef = React.useRef();
	const banRef = React.useRef();

	const [moreResultsAreAvailable, setMoreResultsAreAvailable] = useState(false);
	
	function do_search(_e: never, page = 1): void {

		let valid = true;
		const search_form: FormState = state.search_form;
		const keys: string[] = Object.keys(search_form);

		const modified_state = { ...state };

		keys.forEach(key => {
			if (search_form[key].errors.length) {
				valid = false;
				modified_state.search_form[key].classNameArr.push("shake");
			}
		});

		if (!valid) {
			set_state(modified_state);
		} else if (valid) {

			const date_range_from_element: HTMLInputElement = document.querySelector(".InputFromTo-from input") as HTMLInputElement;
			const date_range_to_element: HTMLInputElement = document.querySelector(".InputFromTo-to input") as HTMLInputElement;
			const date_range_to = date_range_to_element.value;
			const date_range_from = date_range_from_element.value;

			const reason = (document.getElementById("restrictionReasons") as HTMLSelectElement).value;
			const type = (document.getElementById("paymentMethodType") as HTMLSelectElement).value;

			const ban_encoded = encodeURIComponent(state.search_form.ban.value.trim());
			const div_id_encoded = encodeURIComponent(state.search_form.div_id.value);
			const date_range_to_encoded = encodeURIComponent(date_range_to);
			const date_range_from_encoded = encodeURIComponent(date_range_from);
			const reason_encoded = encodeURIComponent(reason);
			const type_encoded = encodeURIComponent(type);

			if (search_form.div_id.value.length !== 0) {
				if(!validDivs.includes(search_form.div_id.value)){
					alert("This division is not a part of the selected organization")
					return;
				}
			}


			const modified_state = { ...state };
			modified_state.display_results = false;
			set_state(modified_state);

			document.getElementById("search-results-area").classList.add("show");

			let search_query = "";
			let search_path = "";
			if (IS_DEV_MODE === "true") {
				search_path = BASE_URI + "/public/restriction-research.json";
			} else {
				search_path = BASE_URI + "/api/restrictions";
			}

			search_query = "?page=" + page +
				"&ban=" + ban_encoded +
				"&div_id=" + div_id_encoded +
				"&date_range_to=" + date_range_to_encoded +
				"&date_range_from=" + date_range_from_encoded +
				"&reason=" + reason_encoded +
				"&type=" + type_encoded
			;

			fetch(
				search_path + search_query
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
					if (data) {
						const modified_state = { ...state };
						const {body, ...pagination} = data;

						const { records: restrictions, moreRecordsAreAvailable } = data?.body as ResearchResponse<PaymentRestriction> ?? {records: null, moreRecordsAreAvailable: false};

						setMoreResultsAreAvailable(moreRecordsAreAvailable);

						modified_state.results.restrictions = restrictions;
						modified_state.results.pagination = pagination;
						modified_state.display_results = true;
						modified_state.search_query = search_query;
						set_state(modified_state);
					}
				})
				.catch((error) => {
					const modified_state = { ...state };
					modified_state.display_results = true;
					set_state(modified_state);

					console.error("Unable to get restrictions:", error);

					toast.error(
						<div className="toast-format">
							<Icon name="ki-caution-circle"/> <span>Error!</span>
							<div>Unable to get restrictions.</div>
						</div>
						, {
							autoClose: 5000
						}
					);
				});
		}
	}

	function changeFocus(name: string, focus: boolean): void {
		const modified_state = { ... state };
		modified_state.search_form[name].focus = focus;
		set_state(modified_state);
	}

	function handleKeyUp(e: React.KeyboardEvent<HTMLInputElement>): void {
		if (e.key === "Enter") {
			do_search(null as never);
		}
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
	
	function closeRestrictionExpireModal(): void {
		const modified_state = { ... state };
		modified_state.display_restriction_expire_modal = false;
		set_state(modified_state);
	}

	function closeRestrictionEditModal(): void {
		const modified_state = { ... state };
		modified_state.display_restriction_edit_modal = false;
		set_state(modified_state);
	}

	function closeRestrictionModals(): void {
		const modified_state = { ... state };
		modified_state.display_restriction_expire_modal = false;
		modified_state.display_restriction_edit_modal = false;
		set_state(modified_state);
	}

	function launchRestrictionExpireModal(restriction: PaymentRestriction): void {
		const modified_state = { ... state };
		modified_state.display_restriction_expire_modal = true;
		modified_state.data_restriction_expire_modal = restriction;

		set_state(modified_state);
	}

	function launchRestrictionEditModal(restriction: PaymentRestriction): void {
		const modified_state = { ... state };
		modified_state.display_restriction_edit_modal = true;
		modified_state.data_restriction_edit_modal = restriction;

		set_state(modified_state);
	}

	function handleModalSubmit(_state: unknown, restriction: PaymentRestriction, _props: any, note: string, endDate?: string): void {
		
		const restrictionUpdate: PaymentRestrictionRequest = {};
		restrictionUpdate.paymentRestriction = { ... restriction };
		restrictionUpdate.paymentRestriction.events = []; // don't send event log when updating restrictions

		if(note?.trim()?.length > 0){
			restrictionUpdate.note = note?.trim();
		} else {
			alert("Note field cannot be empty for restriction update.");
			return;
		}

		if( endDate && new Date(endDate) < new Date(restriction.startDate) ){
			alert( "End date cannot be earlier than the start date" );
			return;
		}
		
		if (endDate) {
			restrictionUpdate.paymentRestriction.endDate = new Date(endDate);
			restrictionUpdate.note = note.remove_underscores().replace("mm/dd/yy", moment(endDate).format("MM/DD/YY"));
		} else {
			restrictionUpdate.paymentRestriction.endDate = null;
			restrictionUpdate.note = note.remove_underscores();
		}
		

		const submitButton = document.querySelector(".modal-footer > button[id^='Submit-']") as HTMLButtonElement;
		submitButton.classList.add("in-progress");

		fetch(
			BASE_URI + `/api/restrictions/${restriction.restrictionId}`, {
				method: "PUT",
				headers: {
					"Content-Type": "application/json"
				},
				body: JSON.stringify(restrictionUpdate)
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
			.then((data: PaymentRestriction) => {
				if (data) {
					const modified_state = { ...state };
					const index = modified_state.results.restrictions.findIndex(s => s.restrictionId == restriction.restrictionId);
					modified_state.results.restrictions[index] = data;
					set_state(modified_state);
					closeRestrictionModals();
				}
				submitButton.classList.remove("in-progress");
			})
			.catch((error) => {
				console.error("Unable to update restriction:", error);

				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to update restriction.</div>
					</div>
					, {
						autoClose: 5000
					}
				);

				submitButton.classList.remove("in-progress");
			});
	}

	const restriction_expire_modal_actions: RestrictionExpireModalAction[] = [];

	restriction_expire_modal_actions.push({
		name: "Submit-Expire-Restriction",
		text: "Submit",
		colour: "primary",
		preaction: validateExpiry,
		action: handleModalSubmit
	});

	restriction_expire_modal_actions.push({
		name: "Close-Expire-Restriction",
		text: "Close",
		colour: "secondary",
		action: closeRestrictionExpireModal,
	});

	const restriction_edit_modal_actions: RestrictionEditModalAction[] = [];

	restriction_edit_modal_actions.push({
		name: "Submit-Add-Edit-Restriction",
		text: "Add",
		colour: "primary",
		action: handleModalSubmit,
	});

	restriction_edit_modal_actions.push({
		name: "Close-Edit-Restriction",
		text: "Close",
		colour: "secondary",
		action: closeRestrictionEditModal,
	});

	return (
		<>
			<ContentContainer>
				<div>
					<Container fluid={true}>
						<h2>Search for restrictions</h2>
						<hr />

						<Form id="research-queries">
							<Row className="justify-content-center">
								<Col xl={8} lg={8}>
									<div className="mb-3">
										<DateRangePicker
											className="add-drp"
											from={selectedFromDate}
											to={selectedToDate}
											from_text="&#xe900; Expires After"
											to_text="&#xe900; Expires Before"
											fromChangeCallback={(newDate: Date): void =>
												setSelectedFromDate(newDate)
											}
											toChangeCallback={(newDate: Date): void =>
												setSelectedToDate(newDate)
											}
											durationCallback={(newDurationDays: number): void =>
												setSelectedDurationDays(newDurationDays)
											}
										/>
									</div>
								</Col>
							</Row>

							<Row className="justify-content-center">
								<Col xl={4} lg={6}>
									<Form.Group controlId="DivID">
										<InputGroup className="mb-3">
											<InputGroup.Prepend>
												<InputGroup.Text>Div ID</InputGroup.Text>
											</InputGroup.Prepend>

											<FormControl
												ref={div_idRef}
												className={state.search_form.div_id.classNameArr.join(
													" "
												)}
												value={validDivs.length === 1 ? validDivs[0] : state.search_form.div_id.value}
												name="div_id"
												placeholder="e.g. CHTR.1111"
												type="text"
												readOnly={validDivs.length === 1}
												onChange={function (
													e: React.ChangeEvent<HTMLInputElement>
												): void {
													searchFormChange(e);
												}}
												onFocus={function (
													e: React.FocusEvent<HTMLInputElement>
												): void {
													changeFocus("div_id", true);
												}}
												onBlur={function (
													e: React.FocusEvent<HTMLInputElement>
												): void {
													changeFocus("div_id", false);
												}}
												onKeyUp={handleKeyUp}
											/>
											<Overlay
												target={div_idRef.current}
												show={
													!!state.search_form.div_id.errors.length &&
													state.search_form.div_id.focus &&
													!!state.search_form.div_id.value.length
												}
												placement="top"
											>
												{(props: any): React.ReactElement => (
													<Tooltip
														id="div-id-tooltip"
														{...props}
														className="tooltip"
													>
														{state.search_form.div_id.errors.join(" ")}
													</Tooltip>
												)}
											</Overlay>
										</InputGroup>
									</Form.Group>

									<Form.Control as="select" id="restrictionReasons">
										<option key="ALL" value="ALL">
											All Reasons
										</option>
										{Object.keys(PaymentRestrictionReason).map(
											(value, index) => {
												return (
													<option
														key={index}
														value={
															Object.values(PaymentRestrictionReason)[index]
														}
													>
														{Object.values(PaymentRestrictionReason)[
															index
														].remove_underscores()}
													</option>
												);
											}
										)}
									</Form.Control>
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
												onChange={function (
													e: React.ChangeEvent<HTMLInputElement>
												): void {
													searchFormChange(e);
												}}
												onFocus={function (
													e: React.FocusEvent<HTMLInputElement>
												): void {
													changeFocus("ban", true);
												}}
												onBlur={function (
													e: React.FocusEvent<HTMLInputElement>
												): void {
													changeFocus("ban", false);
												}}
												onKeyUp={handleKeyUp}
											/>
											<Overlay
												target={banRef.current}
												show={
													!!state.search_form.ban.errors.length &&
													state.search_form.ban.focus &&
													!!state.search_form.ban.value.length
												}
												placement="top"
											>
												{(props: any): React.ReactElement => (
													<Tooltip
														id="ban-tooltip"
														{...props}
														className="tooltip"
													>
														{state.search_form.ban.errors.join(" ")}
													</Tooltip>
												)}
											</Overlay>
										</InputGroup>
									</Form.Group>

									<Form.Control as="select" id="paymentMethodType">
										<option key="ALL" value="ALL">
											All Payment Methods
										</option>
										{Object.keys(PaymentMethod).map((value, index) => {
											if (value == "CASH" || value == "GENERIC") {
												return;
											}
											return (
												<option
													key={index}
													value={Object.values(PaymentMethod)[index]}
												>
													{Object.values(PaymentMethod)[
														index
													].remove_underscores()}
												</option>
											);
										})}
									</Form.Control>
								</Col>
							</Row>

							<Row className="justify-content-center mt-2">
								<Col />
								<Col>
									<Row>
										<Col xl={4} lg={6}>
											<Button
												variant="danger"
												onClick={(): void => {
													setSelectedToDate("");
													setSelectedFromDate("");

													(
														document.getElementById(
															"restrictionReasons"
														) as HTMLSelectElement
													).value = "ALL";
													(
														document.getElementById(
															"paymentMethodType"
														) as HTMLSelectElement
													).value = "ALL";

													set_state({
														...state,
														search_form: { ...initial_state.search_form },
													});
												}}
												className="full-width"
											>
												<Icon name="ki-refresh" /> Reset
											</Button>
										</Col>
										<Col xl={4} lg={6}>
											<Button
												variant="primary"
												onClick={do_search}
												className="full-width"
											>
												<Icon name="ki-search" /> Search
											</Button>
										</Col>
									</Row>
								</Col>
							</Row>
						</Form>
					</Container>
				</div>

				<div
					id="more-results-available-notification"
					className={"well mt-3" + (moreResultsAreAvailable ? "" : " d-none")}
				>
					<p className="text-center font-weight-bold h4">
						Your search returned more than the allowed{" "}
						{state.results.restrictions.length} results. To view the
						additional results, please refine your search.
					</p>
				</div>

				<div id="search-results-area" className="mt-5 well">
					{state.display_results == true ? (
						state.results && state.results.restrictions.length > 0 ? (
							<>
								<RestrictionsResearchTable
									restrictions={state.results.restrictions}
									editExpiryLauncher={launchRestrictionExpireModal}
									addNoteLauncher={launchRestrictionEditModal}
								/>
							</>
						) : (
							<em>No results found.</em>
						)
					) : (
						<div className="loader">Loading...</div>
					)}
				</div>
			</ContentContainer>

			<RestrictionExpireModal
				restriction={state.data_restriction_expire_modal}
				show={state.display_restriction_expire_modal}
				onHide={closeRestrictionExpireModal}
				actions={restriction_expire_modal_actions}
			/>

			<RestrictionEditModal
				restriction={state.data_restriction_edit_modal}
				show={state.display_restriction_edit_modal}
				onHide={closeRestrictionEditModal}
				actions={restriction_edit_modal_actions}
			/>
		</>
	);
}
export default Restrictions_Research;