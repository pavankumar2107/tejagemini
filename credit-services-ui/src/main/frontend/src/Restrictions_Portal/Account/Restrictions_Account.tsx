import * as React from "react";
import { Link, useHistory } from "react-router-dom";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import "./Restrictions_Account.scss";

import { Container, Button } from "react-bootstrap";

import { useAuthDataContext } from "../../Common_Components/Authentication/AuthDataProvider";

import { FormState } from "SearchState";

// util
import CreditServicesGlobals from "../../interfaces/global";
import { toast } from "react-toastify";
import { AbortableResponse } from "../../Common_Components/Components/Interceptor";

import { APIResponsePagination, PaymentRestriction } from "research";
import RestrictionAccountTable, { RestrictionAccountTableAction } from "../Shared_Components/RestrictionAccountTable/RestrictionAccountTable";
import RestrictionExpireModal, { RestrictionExpireModalAction } from "../Shared_Components/RestrictionExpireModal/RestrictionExpireModal";
import RestrictionEditModal from "../Shared_Components/RestrictionEditModal/RestrictionEditModal";
import { validateExpiry } from "../Research/Restrictions_Research";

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

interface Params {
    ban: string;
}

function Restrictions_Account(props: CreditServicesGlobals.PageProps<Params>): React.ReactElement {
	const {auth_data} = useAuthDataContext();
	const history = useHistory();

	const ban = props.match.params.ban;

	const initial_state: RestrictionsResearchState = {
		display_amount_range: false,
		display_results: false,

		search_query_payment_type_index: 0,
		search_query_cc_type_index: 0,
		search_query: "",

		sort_field: "",
		sort_order: "",

		search_form: {
			ban: {
				display_name: "Billing Account Number",
				value: "",
				classNameArr: [],
				errors: [],
				regex: "^[0-9]{2,}$",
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

	const banRef = React.useRef();


	function do_search(ban: string): void {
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

		search_query = "?ban=" + ban;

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
					modified_state.results.restrictions = body;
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

	React.useEffect(() => {
		do_search(ban);
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, []);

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
				case "ban":
					if (!RegExp("^[0-9]*$").test(value)) {
						errors.push("The Billing Account Number must contain only numbers.");
					} else if (!RegExp(regex).test(value)) {
						errors.push("The Billing Account Number must be at least three (3) digits.");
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

	function launchRestrictionExpireModal(_event: React.MouseEvent, restriction: PaymentRestriction, ...argument_list: unknown[]): void {
		const modified_state = { ... state };
		modified_state.display_restriction_expire_modal = true;
		modified_state.data_restriction_expire_modal = restriction;

		set_state(modified_state); // trigger the modal
	}

	function launchRestrictionEditModal(_event: React.MouseEvent, restriction: PaymentRestriction, ...argument_list: unknown[]): void {
		const modified_state = { ... state };
		modified_state.display_restriction_edit_modal = true;
		modified_state.data_restriction_edit_modal = restriction;

		set_state(modified_state); // trigger the modal
	}

	function showRestrictionExpire(restriction: PaymentRestriction): boolean {
		const expiry_date = new Date(restriction.endDate);
		const expired = (new Date(expiry_date.getTime() - new Date().getTime()).getTime()) > 0;

		return expired;
	}

	const restriction_account_table_actions: RestrictionAccountTableAction[] = [];

	restriction_account_table_actions.push({
		name: "Expire-Restriction",
		text: "Expire",
		colour: "danger",
		preaction: showRestrictionExpire,
		action: launchRestrictionExpireModal
	});

	restriction_account_table_actions.push({
		name: "Edit-Restriction",
		text: "Add Note",
		colour: "info",
		action: launchRestrictionEditModal
	});

	const restriction_expire_modal_actions: RestrictionExpireModalAction[] = [];
	
	restriction_expire_modal_actions.push({
		name: "Submit-Expire-Restriction",
		text: "Expire",
		colour: "danger",
		preaction: validateExpiry,
		action: closeRestrictionExpireModal
	});

	restriction_expire_modal_actions.push({
		name: "Close-Expire-Restriction",
		text: "Close",
		colour: "secondary",
		action: closeRestrictionExpireModal
	});

	const restriction_edit_modal_actions: RestrictionExpireModalAction[] = [];
	
	restriction_edit_modal_actions.push({
		name: "Submit-Add-Edit-Restriction",
		text: "Add",
		colour: "primary",
		action: closeRestrictionEditModal
	});

	restriction_edit_modal_actions.push({
		name: "Close-Edit-Restriction",
		text: "Close",
		colour: "secondary",
		action: closeRestrictionEditModal
	});

	return (
		<>
			<ContentContainer>

				<div>
					<Container fluid={true}>
						<h2>Restrictions Account</h2>
						<hr />

						<div><Link to="/restrictions/research"><Button size="sm" variant="secondary"><Icon name="ki-arrow-left" /> Back</Button></Link></div>
						<div className="account-prop-info"><strong>BAN: </strong><pre className="mb-0">{ban}</pre></div>
					</Container>
				</div>

				<div id="search-results-area" className="mt-5 well">
					{
						state.display_results == true ?
							(state.results && state.results.restrictions.length > 0 ?
								<>
									<RestrictionAccountTable
										id="search-results-table"
										results={state.results}
										actions={restriction_account_table_actions}
									/>
								</>
								: <em>No results found.</em>)
							: <div className="loader">Loading...</div>
					}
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
export default Restrictions_Account;