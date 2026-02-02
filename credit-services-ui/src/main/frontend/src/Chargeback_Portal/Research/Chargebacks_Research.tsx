import * as React from "react";
import * as moment from "moment";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import "./Chargebacks_Research.scss";
import { useSiteConfigContext } from "../../Common_Components/SiteConfig/SiteConfigProvider";


import {
	Badge,
	Button,
	Col,
	Container,
	Dropdown,
	DropdownButton,
	Form,
	FormControl,
	InputGroup,
	Overlay,
	Row,
	Tooltip,
} from "react-bootstrap";

import "react-day-picker/lib/style.css";
import DateRangePicker from "../../Common_Components/Components/DateRangePicker/DateRangePicker";

import ChargebackAllocationModal, {
	ChargebackAllocationModalAction,
	submit_chargeback_allocations,
	validate_chargeback_allocations,
} from "../Shared_Components/ChargebackAllocationModal/ChargebackAllocationModal";

import { useAuthDataContext } from "../../Common_Components/Authentication/AuthDataProvider";

import {
	APIResponseStatus,
	CreditCardChargeback,
	CreditCardChargebackEvent,
	Transaction,
} from "../../interfaces/research";
import {
	ChargebackEventType,
	ChargebackRepresentmentStatus,
	ChargebackResult,
	ChargebackStatus,
	ReportGenerationStatus,
} from "../../enums/research";
import { ChargebackRepresentmentStatusTexts } from "../../enums/research-enum-helper";

import CreditServicesGlobals from "../../interfaces/global";
import { toast } from "react-toastify";

import { AbortableResponse } from "../../Common_Components/Components/Interceptor";

import inline_spinner from "!!raw-loader!../../Common_Components/Shared_Page_Parts/Assets/Images/rings.svg";
import { ChargebackClass } from "../../classes/Chargeback";
import { TransactionReducer } from "../../Common_Components/Utilities/TransactionReducer";
import { SiteConfig } from "../../Common_Components/SiteConfig/SiteConfigHandler";
import { FormState } from "SearchState";
import {Dispatch, useEffect, useState} from "react";
import {
	BaseResearchChargebacksTable,
	ChargebackTransaction,
	ChargebackTableAction
} from "../../Common_Components/Table/Chargebacks/Research/BaseResearchChargebacksTable";
import { ResearchResponse } from "../../Refund_Portal/Research/Refund.types";

export interface ChargebacksResearchState {
	display_amount_range: boolean;
	display_results: boolean;

	search_query_payment_type_index: number;

	search_query_cc_type_index: number;

	search_query: string;

	display_chargeback_allocation_modal: boolean;
	data_chargeback_allocation_modal: ChargebackTransaction;

	sort_field: string;
	sort_order: string;

	search_form: FormState;
}

export const CC_TYPE: {
	[type: string]: {
		value: string;
	};
} = {
	LAST_4_ONLY: {
		value: "Last 4",
	},
	FIRST_6_AND_LAST_4: {
		value: "First 6 & Last 4",
	},
};

export class ChargebackUtilities {
	public static displayRepresentmentDropdownAndAllowed(_transaction: Transaction, chargeback: CreditCardChargeback): boolean {
		return !ChargebackClass.requiresManualAllocation(chargeback);
	}

	public static disableRepresentmentDropdown(_transaction: Transaction, chargeback: CreditCardChargeback): boolean {
		return chargeback.chargebackStatus === "FINALIZED";
	}

	private static update_representment_dropdown(e: string, chargeback: CreditCardChargeback, _site_config: SiteConfig, state: any, set_state: Function, processing: boolean, resultsDispatch: Dispatch<unknown>): Promise<void> {
		const element: HTMLButtonElement = document.getElementById(`representment_status_button-${chargeback.chargebackId}`) as HTMLButtonElement;
		const original_html = element.innerHTML;
		element.innerHTML = inline_spinner;

		const new_state: string = Object(ChargebackRepresentmentStatus)[e];

		return fetch(`${BASE_URI}/api/chargebacks/${chargeback.chargebackId}/representment?representmentStatus=${new_state}`,
			{
				method: "PATCH"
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
				element.innerHTML = original_html;

				if (data) {
					if (data.success == true) {
						chargeback.chargebackRepresentment = Object(ChargebackRepresentmentStatus)[e];
						if (chargeback.chargebackRepresentment == ChargebackRepresentmentStatus.CHALLENGED) {
							chargeback.chargebackStatus = ChargebackStatus.REPRESENTMENT;
						} else if (chargeback.chargebackRepresentment == ChargebackRepresentmentStatus.ACCEPTED) {
							chargeback.chargebackResult = ChargebackResult.LOST;
							chargeback.chargebackStatus = ChargebackStatus.FINALIZED;
						}

						chargeback.events.push({
							chargebackEventType: chargeback.chargebackRepresentment == ChargebackRepresentmentStatus.CHALLENGED ? ChargebackEventType.CHALLENGED : ChargebackEventType.ACCEPTED,
							chargebackEventTimestamp: new Date(),
							amount: chargeback.chargebackAmount
						});
						
						const modified_state = { ... state };
						set_state(modified_state);

						if(processing){
							resultsDispatch({
								type: "remove",
								index: state.results.transactions.findIndex((transaction: ChargebackTransaction)  => transaction.chargeback.chargebackId === chargeback.chargebackId)
							});
						}

						toast.success(
							<div className="toast-format">
								<Icon name="ki-checkmark"/> <span>Success!</span>
								<div>Chargeback representment successfully updated.</div>
							</div>
							, {
								autoClose: 3000
							}
						);
					} else {
						throw data.errorMessage;
					}
				}
			})
			.catch((error) => {
				element.innerHTML = original_html;

				console.error("Unable to update chargeback response status:", error);

				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to update chargeback response status: {String(error)}</div>
					</div>
					, {
						autoClose: 2000
					}
				);
			});
	}

	public static mostRecentEvent(chargeback: CreditCardChargeback): CreditCardChargebackEvent {
		chargeback.events.sort(function(a, b) {
			// Turn your strings into dates, and then subtract them
			// to get a value that is either negative, positive, or zero.
			return Number(new Date(b.chargebackEventTimestamp)) - Number(new Date(a.chargebackEventTimestamp));
		});
		return chargeback.events[0];
	}

	public static isWithinChangeTimeLimit(chargeback: CreditCardChargeback, chargebackAllowSubsequentStatusChangeThresholdSeconds: number): boolean {
		const mostRecentEvent = ChargebackUtilities.mostRecentEvent(chargeback);
		
		if (!mostRecentEvent) {
			return true;
		}

		const mostRecentTimestamp = moment(mostRecentEvent.chargebackEventTimestamp).utc();
		const now = moment().utc();
		const timeDiff = now.diff(mostRecentTimestamp);
		const duration = moment.duration(timeDiff);
		const adjustedTimeDiff = duration.asSeconds();
		
		if ((window as any).OVERRIDE_IS_DEV_MODE === true) {
			console.debug("RepresentmentDropdown DEBUG event timestamp:", mostRecentTimestamp.toDate());
			console.debug("RepresentmentDropdown DEBUG now:", now.toDate());
			console.debug("RepresentmentDropdown DEBUG string of last event:", mostRecentEvent.chargebackEventTimestamp);
			console.debug("RepresentmentDropdown DEBUG timeDiff raw:", duration);
			console.debug("RepresentmentDropdown DEBUG timeDiff adjusted (seconds):", adjustedTimeDiff);
			console.debug(`RepresentmentDropdown DEBUG timeDiff human readable: ${duration.minutes()}m ${duration.seconds()}s:`);
			console.debug("RepresentmentDropdown DEBUG timeDiff should be smaller than:", chargebackAllowSubsequentStatusChangeThresholdSeconds);
		}

		return adjustedTimeDiff < chargebackAllowSubsequentStatusChangeThresholdSeconds;
	}


	public static representmentDropdown(_transaction: Transaction, chargeback: CreditCardChargeback, site_config: SiteConfig, resultsDispatch: Dispatch<unknown>, processing?: boolean, onActionCompleteCallback?: (data: unknown) => void, state?: unknown, set_state?: Function): React.ReactElement {

		let responseStatus = <></>;
		let dropdown = <></>;

		if (chargeback.chargebackStatus == ChargebackStatus.FINALIZED) {
			responseStatus = (
				<div className="transaction-status-td">
					<Badge className="stacked-status" variant="dark">Response Status</Badge>
					<Badge variant="secondary">{chargeback.chargebackRepresentment.remove_underscores()}</Badge>
				</div>
			);
		}

		const redecisionableStatus = [ChargebackRepresentmentStatus.CHALLENGED, ChargebackRepresentmentStatus.ACCEPTED]
			.includes(chargeback.chargebackRepresentment);
		const isWithinChangeTimeLimit = ChargebackUtilities.isWithinChangeTimeLimit(chargeback, site_config.chargebacks.chargebackAllowSubsequentStatusChangeThresholdSeconds);

		if ( (redecisionableStatus && isWithinChangeTimeLimit) || chargeback.chargebackStatus == ChargebackStatus.RESPONSE_NEEDED ) {
			dropdown = (
				<DropdownButton
					title={
						Object(ChargebackRepresentmentStatusTexts)[chargeback.chargebackRepresentment]
					}
					size="sm"
					id={`representment_status_button-${chargeback.chargebackId}`}
					onSelect={(e: string): void => {
						const checked = (document.querySelector(`[data-chargeback-id="${chargeback.chargebackId}"]`) as HTMLInputElement)?.checked;

						ChargebackUtilities.update_representment_dropdown(e, chargeback, site_config, state, set_state, processing, resultsDispatch)
							.then(_ => onActionCompleteCallback && onActionCompleteCallback(checked));
					}}
					disabled={!isWithinChangeTimeLimit && chargeback.chargebackRepresentment != ChargebackRepresentmentStatus.UNHANDLED}
				>
					<Dropdown.Item key={0} eventKey="UNHANDLED" active={ chargeback.chargebackRepresentment == ChargebackRepresentmentStatus.UNHANDLED }> <span>Challenge?</span></Dropdown.Item>
					<Dropdown.Item key={1} eventKey="CHALLENGED" active={ chargeback.chargebackRepresentment == ChargebackRepresentmentStatus.CHALLENGED }> <span>Challenge</span></Dropdown.Item>
					<Dropdown.Item key={2} eventKey="ACCEPTED" active={ chargeback.chargebackRepresentment == ChargebackRepresentmentStatus.ACCEPTED }> <span>Accept</span></Dropdown.Item>
				</DropdownButton>
			);
		}

		console.debug("RepresentmentDropdown DEBUG:", chargeback.chargebackId, isWithinChangeTimeLimit);

		return <>{responseStatus}{dropdown}</>;
	}
}

function Chargebacks_Research(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {
	const {auth_data} = useAuthDataContext();
	const canRepresent = auth_data.get_user.permissions.includes("credit-services.chargeback.set-representment-status");
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;

	const [validDivs, setValidDivs] = useState<string[]>([]);
	const [moreResultsAreAvailable, setMoreResultsAreAvailable] = useState(false);

	const initial_state: ChargebacksResearchState = {
		display_amount_range: false,
		display_results: false,

		search_query_payment_type_index: 0,

		search_query_cc_type_index: 0,

		search_query: "",

		display_chargeback_allocation_modal: false,
		data_chargeback_allocation_modal: undefined as ChargebackTransaction,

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
			},
			cc_first6: {
				display_name: "first six (6) digits of the credit card",
				value: "",
				classNameArr: [],
				errors: [],
				regex: "^[0-9]{6}$",
				focus: false
			},
			last4: {
				display_name: "last four (4) digits of the credit card",
				value: "",
				classNameArr: [],
				errors: [],
				regex: "^[0-9]{4}$",
				focus: false
			},
			sequence_number: {
				display_name: "sequence number",
				value: "",
				classNameArr: [],
				errors: [],
				regex: "^[0-9A-Za-z-]{6,}$",
				focus: false
			}
		}
	};
	
	const [state, set_state] = React.useState(initial_state);

	const [selectedFromDate, setSelectedFromDate] = React.useState(null);
	const [selectedToDate, setSelectedToDate] = React.useState(null);
	const [selectedDurationDays, setSelectedDurationDays] = React.useState(null);

	const [results, resultsDispatch] = TransactionReducer<ChargebackTransaction>();

	const div_idRef = React.useRef();
	const banRef = React.useRef();
	const cc_first6Ref = React.useRef();
	const last4Ref = React.useRef();
	const sequence_numberRef = React.useRef();

	function handleInitialDivValue(modifiedState?: ChargebacksResearchState): void{
		const divs = [...siteConfig.general.activeDivisionIds, ...siteConfig.general.restrictedDivisionIds];
		setValidDivs(divs);

		const modified_state = modifiedState ? JSON.parse(JSON.stringify(modifiedState)) : JSON.parse(JSON.stringify(state));
		modified_state.search_form.div_id.value = divs.length === 1 ? divs[0] : "";
		set_state(modified_state);

		if( div_idRef ){
			(div_idRef.current as HTMLInputElement).value = divs.length === 1 ? divs[0] : "";
		}
	}

	useEffect(() => {
		handleInitialDivValue();
	}, [siteConfig.general.activeDivisionIds, siteConfig.general.restrictedDivisionIds]);

	if (window.location.hash && window.location.hash.length > 1) {
		const hash = window.location.hash;
		window.location.hash = "";

		const modified_state = { ... state };
		modified_state.search_form.div_id.value = "CHTR.1111";
		modified_state.search_form.ban.value = "8612309122";
		set_state(modified_state);
	}

	function exportChargebackResults(event: React.MouseEvent<HTMLButtonElement>): void {
		const target = event.currentTarget;

		if (target instanceof HTMLButtonElement) {
			target.classList.add("in-progress");
		}

		function resolve(): void {
			target.classList.remove("in-progress");
		}

		let searchIdentifier: string = null;

		// start report generation
		fetch(`${BASE_URI}/api/chargebacks/export/generate${state.search_query}`)
			.then((response: AbortableResponse) => {
				if (response.abort) {
					// abort (we don't have to do anything because it will resolve a promise with value undefined)
				} else if (response.ok) {
					return response.text();//response.json();
				} else {
					throw new Error("Non-200 Response Code");
				}
			})
			.then((data) => {
				console.debug("Awaiting generation for", data);
				if (!data) {
					alert("Failed to begin report generation. Please report this.");
					resolve();
					return;
				} else {
					searchIdentifier = data;
								
					// poll for report generation
					if (searchIdentifier != null) {
						const pollingInterval = setInterval(() => {
							fetch(`${BASE_URI}/api/chargebacks/export/status?searchIdentifier=${encodeURIComponent(searchIdentifier)}`)
								.then((response: AbortableResponse) => {
									if (response.abort) {
										// abort (we don't have to do anything because it will resolve a promise with value undefined)
									} else if (response.ok) {
										return response.json();
									} else {
										throw new Error("Non-200 Response Code");
									}
								})
								.then((data: ReportGenerationStatus) => {
									console.log("Polling result", data);
									if (data == ReportGenerationStatus.COMPLETED) {
										
										window.location.href = `${BASE_URI}/api/chargebacks/export?searchIdentifier=${encodeURIComponent(searchIdentifier)}`;

										clearInterval(pollingInterval);
										resolve();
									}
								})
								.catch((error: Error) => {
									console.error("Unable to poll chargebacks search results report generation:", error);
								});
						}, 500);
					} else {
						toast.error(
							<div className="toast-format">
								<Icon name="ki-caution-circle"/> <span>Error!</span>
								<div>Unable to start chargebacks search results report generation.</div>
							</div>
							, {
								autoClose: 5000
							}
						);

						resolve();
					}
				}
			})
			.catch((error: Error) => {
				console.error("Unable to start chargebacks search results report generation:", error);

				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to start chargebacks search results report generation.</div>
					</div>
					, {
						autoClose: 5000
					}
				);

				resolve();
				return;
			});
	}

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

		if(Object.keys(search_form.div_id.value).length != 0){

			if(!validDivs.includes(search_form.div_id.value)){
				alert("This division is not a part of the selected organization");
				return;
			}
		}

		if (!valid) {
			set_state(modified_state);
		} else if (valid) {
			// get data from forms
			const date_range_to_element: HTMLInputElement = document.querySelector(".InputFromTo-to input") as HTMLInputElement;
			const date_range_from_element: HTMLInputElement = document.querySelector(".InputFromTo-from input") as HTMLInputElement;
			const date_range_to = date_range_to_element.value;
			const date_range_from = date_range_from_element.value;

			const sps_trans_id_element: HTMLInputElement= document.getElementById("spsTransId") as HTMLInputElement;
			const sps_trans_id = sps_trans_id_element.value;

			const provider_ref_tx_id_element: HTMLInputElement = document.getElementById("providerRefTxId") as HTMLInputElement;
			const provider_ref_tx_id = provider_ref_tx_id_element.value;

			const div_id_encoded = encodeURIComponent(state.search_form.div_id.value.trim());
			const ban_encoded = encodeURIComponent(state.search_form.ban.value.trim());
			const sequence_number_encoded = encodeURIComponent(state.search_form.sequence_number.value.trim());
			const date_range_to_encoded = encodeURIComponent(date_range_to.trim());
			const date_range_from_encoded = encodeURIComponent(date_range_from.trim());
			const cc_first6_encoded = encodeURIComponent(state.search_form.cc_first6.value.trim());
			const last4_encoded = encodeURIComponent(state.search_form.last4.value.trim());
			const sps_trans_id_encoded = encodeURIComponent(sps_trans_id.trim());
			const provider_ref_tx_id_encoded = encodeURIComponent(provider_ref_tx_id.trim());

			const modified_state = { ...state };
			modified_state.display_results = false;
			set_state(modified_state);

			document.getElementById("search-results-area").classList.add("show");

			let search_query = "";
			let search_path = "";
			if (IS_DEV_MODE === "true") {
				search_path = BASE_URI + "/public/chargebacks-research.json";
			} else {
				search_path = BASE_URI + "/api/chargebacks";
			}

			search_query = "?div_id=" + div_id_encoded +
				"&ban=" + ban_encoded +
				"&sps_trans_id=" + sps_trans_id_encoded +
				"&sequence_number=" + sequence_number_encoded +
				"&date_range_to=" + date_range_to_encoded +
				"&date_range_from=" + date_range_from_encoded +
				"&first6=" + cc_first6_encoded +
				"&last4=" + last4_encoded +
				"&provider_ref_trans_id=" + provider_ref_tx_id_encoded //+
			//"&sort_by=" + sort_by_encoded +
			//"&sort_direction=" + sort_direction_encoded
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
						const {records: body, moreRecordsAreAvailable} = data?.body as ResearchResponse<ChargebackTransaction> ?? {records:null,moreRecordsAreAvailable:false}
						setMoreResultsAreAvailable(moreRecordsAreAvailable);
						resultsDispatch({
							type: "updateAll",
							payload: body
						});

						const modified_state = { ...state };
						modified_state.display_results = true;
						modified_state.search_query = search_query;
						set_state(modified_state);
					}
				})
				.catch((error) => {
					resultsDispatch({
						type: "empty",
						payload: null
					});
					
					const modified_state = { ...state };
					modified_state.display_results = true;
					set_state(modified_state);

					console.error("Unable to get chargebacks:", error);

					toast.error(
						<div className="toast-format">
							<Icon name="ki-caution-circle"/> <span>Error!</span>
							<div>Unable to get chargebacks.</div>
						</div>
						, {
							autoClose: 5000
						}
					);
				});
		}
	}

	function onSortChange(field: string, order: string): void {
		console.debug("SORT CHANGED");

		const modified_state = { ... state };
		modified_state.sort_field = field;
		modified_state.sort_order = order;
		set_state(modified_state);
	}

	function onPageChange(page: number): void {
		do_search(null as never, page);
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
		const display_name: string = modified_state.search_form[name].display_name;
		const regex: string = modified_state.search_form[name].regex;

		modified_state.search_form[name].value = value;

		const classNameArr = [];
		if (value.length) { classNameArr.push("not-empty"); }

		const errors = [];

		if (value !== "") {
			switch (name) {
				case "div_id":
					if (RegExp("[a-z]{1,}").test(value)) {
						errors.push("The letters in the Div ID must be uppercase.");
					} else if (!RegExp("[.]").test(value)) {
						errors.push("The Div ID must contain exactly one (1) period.");
					} else if (RegExp("[.].*[.]").test(value)) {
						errors.push("The Div ID must contain only one (1) period.");
					} else if (!RegExp(regex).test(value)) {
						errors.push("The Div ID must contain only letters, followed by a period, followed by numbers.");
					}
					break;
				case "last4":
					if (!RegExp(regex).test(value)) {
						errors.push("The field must contain exactly four (4) numbers");
					}
					break;
				case "sequence_number":
					if (!RegExp(regex).test(value)) {
						errors.push("The sequence number must be at least 6 characters and can only include numbers, alphabetic characters and dashes.");
					}
					break;
				default:
					console.log("Error: field not validated.");
					break;
			}
		}

		if (!RegExp(regex).test(value) && value !== "") {
			classNameArr.push("invalid");
		} else {
			classNameArr.push("valid");
		}

		// debounce for applying css to elements?
		modified_state.search_form[name].classNameArr = classNameArr;
		modified_state.search_form[name].errors = errors;
		console.log(modified_state);
		set_state(modified_state);
	}

	function close_chargeback_allocation_modal(): void {
		const modified_state = { ... state };
		modified_state.display_chargeback_allocation_modal = false;
		set_state(modified_state);
	}
	
	function on_chargeback_allocation_modal_submission_success(): void {
		close_chargeback_allocation_modal();
		toast.success(
			<div className="toast-format">
				<Icon name="ki-checkmark"/> <span>Success!</span>
				<div>Chargeback allocated.</div>
			</div>
			, {
				autoClose: 5000
			}
		);
	}

	function on_chargeback_allocation_modal_submission_error(): void {
		toast.error(
			<div className="toast-format">
				<Icon name="ki-caution-circle"/> <span>Error!</span>
				<div>Unable to allocate chargeback.</div>
			</div>
			, {
				autoClose: 5000
			}
		);
	}

	const chargeback_allocation_modal_actions: ChargebackAllocationModalAction[] = [];

	chargeback_allocation_modal_actions.push({
		name: "Cancel-Refund",
		text: "Cancel",
		colour: "secondary",
		action: close_chargeback_allocation_modal
	});
	
	chargeback_allocation_modal_actions.push({
		name: "Submit-Allocations",
		text: "Submit",
		colour: "primary",
		preaction: validate_chargeback_allocations,
		action: submit_chargeback_allocations,
		onError: on_chargeback_allocation_modal_submission_error,
		onSuccess: on_chargeback_allocation_modal_submission_success
	});

	function manually_allocate_funds(e: React.MouseEvent, chargeback_transaction: ChargebackTransaction, readOnly?: boolean): void {
		const modified_state = { ... state };
		modified_state.display_chargeback_allocation_modal = true;
		modified_state.data_chargeback_allocation_modal = chargeback_transaction;

		set_state(modified_state); // trigger the modal
	}

	function display_only_when_allocation_needed_and_allowed(_transaction: Transaction, chargeback: CreditCardChargeback): boolean {
		return auth_data.get_user.permissions.includes("credit-services.chargeback.handle-manual-allocation") && ChargebackClass.requiresManualAllocation(chargeback);
	}

	const chargeback_table_actions: ChargebackTableAction[] = [];

	chargeback_table_actions.push({
		name: "Allocate-Funds",
		text: "Allocate",
		colour: "primary",
		action: manually_allocate_funds,
		preaction: display_only_when_allocation_needed_and_allowed
	});

	chargeback_table_actions.push({
		name: "Representment",
		text: "Representment",
		colour: "primary",
		action: null,
		preaction: (...args) => auth_data.get_user.permissions.includes("credit-services.chargeback.set-representment-status") && ChargebackUtilities.displayRepresentmentDropdownAndAllowed(...args),
		component: ChargebackUtilities.representmentDropdown,
		disabled: ChargebackUtilities.disableRepresentmentDropdown
	});

	return (
		<>
			<ContentContainer>
				<div>
					<Container fluid={true}>
						<h2>Search for chargebacks</h2>
						<hr />

						<Form id="research-queries">
							<Form.Group controlId="DateRangePicker">
								<Row className="justify-content-center">
									<Col xl={8} lg={12}>
										<DateRangePicker className="chargebacks-drp"
											from={selectedFromDate}
											to={selectedToDate} 
											from_text="&#xe900; From Chargeback Date" 
											to_text="&#xe900; To Chargeback Date" 
											setFromCallback={setSelectedFromDate}
											fromChangeCallback={(newDate: Date): void => setSelectedFromDate(newDate)}
											toChangeCallback={(newDate: Date): void => setSelectedToDate(newDate)}
											durationCallback={(newDurationDays: number): void => setSelectedDurationDays(newDurationDays)}
										/>
									</Col>
								</Row>
							</Form.Group>

							<Form.Group className="mb-2">
							</Form.Group>

							<Row className="justify-content-center"> 
								<Col xl={4} lg={6}>
									<Form.Group controlId="Div-ID">
										<InputGroup>
											<InputGroup.Prepend>
												<InputGroup.Text>Div. ID</InputGroup.Text>
											</InputGroup.Prepend>

											<FormControl
												ref={div_idRef}
												className={state.search_form.div_id.classNameArr.join(" ")}
												value={state.search_form.div_id.value}
												disabled= {validDivs.length === 1}
												name="div_id"
												placeholder="e.g. CHTR.1111"
												type="text"
												onChange={
													function (e: React.ChangeEvent<HTMLInputElement>): void {
														searchFormChange(e);
													}
												}
												onFocus={
													function(e: React.FocusEvent<HTMLInputElement>): void {
														changeFocus("div_id", true);
													}
												}
												onBlur={
													function (e: React.FocusEvent<HTMLInputElement>): void {
														changeFocus("div_id", false);
													}
												}
												onKeyUp={handleKeyUp}
											/>
											<Overlay target={div_idRef.current} show={!!state.search_form.div_id.errors.length && state.search_form.div_id.focus && !!state.search_form.div_id.value.length} placement="top">
												{(props: any): React.ReactElement => (
													<Tooltip id="div-id-tooltip" {...props} className="tooltip">
														{state.search_form.div_id.errors.join(" ")}
													</Tooltip>
												)}
											</Overlay>
										</InputGroup>
									</Form.Group>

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
												onKeyUp={handleKeyUp}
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
									<Form.Group controlId="spsTransId">
										<InputGroup className="mb-3">

											<InputGroup.Prepend>
												<InputGroup.Text>SPS TX ID</InputGroup.Text>
											</InputGroup.Prepend>

											<FormControl
												name="spsTransId"
												placeholder="e.g. O12345"
												type="text"
											/>

										</InputGroup>
									</Form.Group>
								</Col>

								<Col xl={4} lg={6}>
									<Form.Group>
										<InputGroup>

											<InputGroup.Prepend>
												<InputGroup.Text>CC #</InputGroup.Text>
											</InputGroup.Prepend>

										
											<DropdownButton
												as={InputGroup.Prepend}
												variant="outline-secondary"
												title={CC_TYPE[Object.keys(CC_TYPE)[state.search_query_cc_type_index]].value}
												id="cc_type_dropdown"
												onSelect={(e: string): void => {
													const modified_state = {...state};
													modified_state.search_query_cc_type_index = parseInt(e);
													set_state(modified_state);
												}}
											>
												<Dropdown.Item key={0} eventKey={"0"} active={state.search_query_cc_type_index == 0}><span>Last 4</span></Dropdown.Item>
												<Dropdown.Item key={1} eventKey={"1"} active={state.search_query_cc_type_index == 1}><span>First 6 &amp; Last 4</span></Dropdown.Item>
											</DropdownButton>

											{
												state.search_query_cc_type_index == 1 ?
													<>
														<FormControl
															ref={cc_first6Ref}
															className={state.search_form.cc_first6.classNameArr.join(" ")}
															name="cc_first6"
															id="cc_first6"
															value={state.search_form.cc_first6.value}
															placeholder="123456"
															type="text"
															minLength={6}
															maxLength={6}
															onChange={
																function (e: React.ChangeEvent<HTMLInputElement>): void {
																	searchFormChange(e);
																}
															}
															onFocus={
																function(e: React.FocusEvent<HTMLInputElement>): void {
																	changeFocus("cc_first6", true);
																}
															}
															onBlur={
																function (e: React.FocusEvent<HTMLInputElement>): void {
																	changeFocus("cc_first6", false);
																}
															}
															onKeyUp={handleKeyUp}
														/>
														<Overlay target={cc_first6Ref.current} show={!!state.search_form.cc_first6.errors.length && state.search_form.cc_first6.focus && !!state.search_form.cc_first6.value.length} placement="top">
															{(props: any): React.ReactElement => (
																<Tooltip id="cc-first6-tooltip" {...props} className="tooltip">
																	{state.search_form.cc_first6.errors.join(" ")}
																</Tooltip>
															)}
														</Overlay>
													</>
													:
													""
											}

											<FormControl
												ref={last4Ref}
												className={state.search_form.last4.classNameArr.join(" ")}
												value={state.search_form.last4.value}
												name="last4"
												id="last4"
												placeholder="1234"
												type="text"
												minLength={4}
												maxLength={4}
												onChange={
													function (e: React.ChangeEvent<HTMLInputElement>): void {
														searchFormChange(e);
													}
												}
												onFocus={
													function(e: React.FocusEvent<HTMLInputElement>): void {
														changeFocus("last4", true);
													}
												}
												onBlur={
													function (e: React.FocusEvent<HTMLInputElement>): void {
														changeFocus("last4", false);
													}
												}
												onKeyUp={handleKeyUp}
											/>
											<Overlay target={last4Ref.current} show={!!state.search_form.last4.errors.length && state.search_form.last4.focus && !!state.search_form.last4.value.length} placement="top">
												{(props: any): React.ReactElement => (
													<Tooltip id="last4-tooltip" {...props} className="tooltip">
														{state.search_form.last4.errors.join(" ")}
													</Tooltip>
												)}
											</Overlay>

										</InputGroup>
									</Form.Group>

									<Form.Group controlId="sequence_number">
										<InputGroup className="mb-3">

											<InputGroup.Prepend>
												<InputGroup.Text>Sequence Number</InputGroup.Text>
											</InputGroup.Prepend>

											<FormControl
												ref={sequence_numberRef}
												className={state.search_form.sequence_number.classNameArr.join(" ")}
												value={state.search_form.sequence_number.value}
												name="sequence_number"
												placeholder="e.g. 908432423343"
												type="text"
												minLength={6}
												onChange={
													function (e: React.ChangeEvent<HTMLInputElement>): void {
														searchFormChange(e);
													}
												}
												onFocus={
													function(e: React.FocusEvent<HTMLInputElement>): void {
														changeFocus("sequence_number", true);
													}
												}
												onBlur={
													function (e: React.FocusEvent<HTMLInputElement>): void {
														changeFocus("sequence_number", false);
													}
												}
												onKeyUp={handleKeyUp}
											/>
											<Overlay target={sequence_numberRef.current} show={!!state.search_form.sequence_number.errors.length && state.search_form.sequence_number.focus && !!state.search_form.sequence_number.value.length} placement="top">
												{(props: any): React.ReactElement => (
													<Tooltip id="sequence_number-tooltip" {...props} className="tooltip">
														{state.search_form.sequence_number.errors.join(" ")}
													</Tooltip>
												)}
											</Overlay>

										</InputGroup>
									</Form.Group>

									<Form.Group controlId="providerRefTxId">
										<InputGroup className="mb-3">

											<InputGroup.Prepend>
												<InputGroup.Text>Provider Ref TX ID</InputGroup.Text>
											</InputGroup.Prepend>

											<FormControl
												name="providerRefTxId"
												placeholder="e.g. T12345"
												type="text"
											/>

										</InputGroup>
									</Form.Group>
								</Col>
							</Row>
							<Row className="justify-content-center">
								<Col />
								<Col>
									<Row>
										<Col xl={4} lg={6}>
											<Button
												variant="danger"
												onClick={(): void => {
													setSelectedToDate("");
													setSelectedFromDate("");
													const modified_state = {
														...state,
														search_form: {...initial_state.search_form}
													} as ChargebacksResearchState;
													set_state(modified_state);
													(document.getElementById("spsTransId") as HTMLInputElement).value = "";
													(document.getElementById("providerRefTxId") as HTMLInputElement).value = "";
													
													handleInitialDivValue(modified_state);
												}}
												className="full-width"
											>
												<Icon name="ki-refresh" /> Reset
											</Button>
										</Col>
										<Col xl={4} lg={6}>
												<Button variant="primary" onClick={do_search} className="full-width"><Icon name="ki-search" /> Search</Button>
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
						{results.transactions.length} results. To view the
						additional results, please refine your search.
					</p>
				</div>
				<div id="search-results-area" className="mt-5 well">
					{
						state.display_results == true ?
							(results && results.transactions.length > 0 ?
								<>
									<button className="btn btn-secondary" onClick={exportChargebackResults}>Export</button>
									<BaseResearchChargebacksTable
										chargebackTransactions={results.transactions}
										actions = {chargeback_table_actions}
										resultsDispatch={resultsDispatch}
										dispatchAction="update"
										canRepresent={canRepresent}
										showMassAdjustButton={true}
										processing={false}
									/>
								</>
								: <em>No results found.</em>)
							: <div className="loader">Loading...</div>
					}
				</div>

			</ContentContainer>
			
			<ChargebackAllocationModal
				chargeback_transaction={state.data_chargeback_allocation_modal}
				show={state.display_chargeback_allocation_modal}
				onHide={close_chargeback_allocation_modal}
				actions={chargeback_allocation_modal_actions}
			/>
		</>
	);
}
export default Chargebacks_Research;
