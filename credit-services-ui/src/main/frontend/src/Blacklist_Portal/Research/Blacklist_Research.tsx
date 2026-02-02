import * as React from "react";
import { Button, Col, Container, Form, InputGroup, Row } from "react-bootstrap";
import "react-day-picker/lib/style.css";
import { toast } from "react-toastify";
import { APIResponsePagination, BlacklistedCreditCard, BlacklistedEFT, BlacklistedPaymentMethod, CustomPage } from "research";
import DateRangePicker from "../../Common_Components/Components/DateRangePicker/DateRangePicker";
import { AbortableResponse } from "../../Common_Components/Components/Interceptor";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import { BlacklistedPaymentMethodType, BlacklistReturnReasonCode, BlacklistStatus } from "../../enums/research";
import CreditServicesGlobals from "../../interfaces/global";
import "./Blacklist_Research.scss";
import {SiteConfig} from "../../Common_Components/SiteConfig/SiteConfigHandler";
import {useSiteConfigContext} from "../../Common_Components/SiteConfig/SiteConfigProvider";
import { useEffect, useRef, useState } from "react";
import {BlacklistPaymentMethodTable} from "../../Common_Components/Table/Blacklist/Research/BlacklistResearchTable";

function Blacklist_Research(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {
	const formRef = React.useRef();
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;
	interface BlacklistResearchState {
		selected_payment_method_type: BlacklistedPaymentMethodType;
		returned_payment_method_type: BlacklistedPaymentMethodType;
		selected_return_reason_code: BlacklistReturnReasonCode;
		selected_blacklist_status: BlacklistStatus;
		selected_div_id: string;
		display_results: boolean;
		results: CustomPage;
		current_page: number;
		last_search: string;
		pagination: APIResponsePagination;
	}

	const initial_state: BlacklistResearchState = {
		selected_payment_method_type: BlacklistedPaymentMethodType[Object.keys(BlacklistedPaymentMethodType)[0] as BlacklistedPaymentMethodType],
		returned_payment_method_type: BlacklistedPaymentMethodType[Object.keys(BlacklistedPaymentMethodType)[0] as BlacklistedPaymentMethodType],
		selected_return_reason_code: BlacklistReturnReasonCode[Object.keys(BlacklistReturnReasonCode)[0] as BlacklistReturnReasonCode],
		selected_blacklist_status: BlacklistStatus[Object.keys(BlacklistStatus)[0] as BlacklistStatus],
		display_results: false,
		current_page: 0,
		results: {
			content: [] as BlacklistedPaymentMethod[],
			pageable: null,
			moreResultsAreAvailable: false,
		},
		pagination: null,
		last_search: "",
		selected_div_id: ""
	};

	const [validDivs, setValidDivs] = useState<string[]>([]);
	const [state, set_state] = React.useState(initial_state);
	const state_ref = React.useRef(state);
	state_ref.current = state;

	const div_idRef = useRef(null);

	const [selectedFromDate, setSelectedFromDate] = React.useState(null);
	const [selectedToDate, setSelectedToDate] = React.useState(null);
	const [selectedDurationDays, setSelectedDurationDays] = React.useState(null);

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

	function blacklist_status_changed(e: React.FormEvent): void {
		const target: HTMLSelectElement = e.target as HTMLSelectElement;

		const modified_state = { ...state };
		modified_state.selected_blacklist_status = target.value as BlacklistStatus;
		set_state(modified_state);
	}

	function div_id_changed(e: React.FormEvent): void {
		const target: HTMLInputElement = e.target as HTMLInputElement;

		const modified_state = { ...state };
		modified_state.selected_div_id = target.value;
		set_state(modified_state);
	}

	function handleInitialDivValue(): void{
		const divs = [...siteConfig.general.activeDivisionIds, ...siteConfig.general.restrictedDivisionIds];
		setValidDivs(divs);

		const modified_state = JSON.parse(JSON.stringify(state));
		modified_state.selected_div_id = divs.length === 1 ? divs[0] : "";
		set_state(modified_state);

		if( div_idRef ){
			(div_idRef.current as HTMLInputElement).value = divs.length === 1 ? divs[0] : "";
		}
	}

	useEffect(() => {
		handleInitialDivValue();
	}, [siteConfig.general.activeDivisionIds, siteConfig.general.restrictedDivisionIds]);

	function reset_form(e: HTMLFormElement): void {
		setSelectedToDate("");
		setSelectedFromDate("");

		(document.querySelector("select#payment-method-type") as HTMLSelectElement).value = initial_state.selected_payment_method_type;
		(document.querySelector("select#blacklist-status") as HTMLSelectElement).value = initial_state.selected_blacklist_status;

		const keys = Object.keys(e);
		for (const key in keys) {
			if (e[key] instanceof HTMLInputElement) {
				const form_element = e[key] as HTMLInputElement;
				form_element.value = form_element.defaultValue;
			}
		}

		const modified_state = {
			...initial_state,
			selected_div_id: state.selected_div_id,
			pagination: state.pagination,
			results: state.results,
			display_results: state.display_results,
			current_page: state.current_page,
			last_search: state.last_search
		} as BlacklistResearchState;
		set_state(modified_state);
	}

	function onSortChange(): void {
		// empty for now
	}

	function do_get(url: string, page = 1): void {
		console.log(url);

		let search = url;
		if (IS_DEV_MODE === "true") {
			search = BASE_URI + "/public/blacklist.json?a=1";
		}

		fetch(search + "&page_number=" + String(page - 1))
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
					modified_state.results.pageable = data.pageable;
					modified_state.returned_payment_method_type = state.selected_payment_method_type;
					if (state.selected_payment_method_type == BlacklistedPaymentMethodType.CC)
						modified_state.results.content = data.content as BlacklistedCreditCard[];
					else 
						modified_state.results.content = data.content as BlacklistedEFT[];
					modified_state.results.moreResultsAreAvailable = data.moreRecordsAreAvailable;
					modified_state.display_results = true;
					modified_state.pagination = {
						page: data.pageable.pageNumber + 1,
						pageSize: data.pageable.pageSize,
						totalResults: data.pageable.totalPages * data.pageable.pageSize,
						hasPrevPage: data.pageable.pageNumber > 0,
						hasNextPage: data.pageable.pageNumber < data.pageable.totalPages - 1,
						maxPage: data.pageable.totalPages
					} as APIResponsePagination;
					console.info(data);
					modified_state.last_search = url;
					(document.querySelector("select#payment-method-type") as HTMLSelectElement).value = modified_state.selected_payment_method_type;
					(document.querySelector("select#blacklist-status") as HTMLSelectElement).value = modified_state.selected_blacklist_status;
					set_state(modified_state);
				}
			})
			.catch((error) => {
				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle" /> <span>Error!</span>
						<div>Unable to search blacklisted payment methods: {error.toString()}.</div>
					</div>
					, {
						autoClose: 10000
					}
				);
			});
	}

	function on_form_submit(e: React.FormEvent): void {
		console.debug("Form submitted", e);
		e.preventDefault();

		document.getElementById("search-results-area").classList.add("show");

		const date_range_to_element: HTMLInputElement = document.querySelector(".InputFromTo-to input") as HTMLInputElement;
		const date_range_from_element: HTMLInputElement = document.querySelector(".InputFromTo-from input") as HTMLInputElement;
		const date_range_to = date_range_to_element.value;
		const date_range_from = date_range_from_element.value;
		const date_range_to_encoded = encodeURIComponent(date_range_to);
		const date_range_from_encoded = encodeURIComponent(date_range_from);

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
				//Check if selected div id is in the list of restricted or active div IDs
				if(state.selected_div_id.length !== 0){
					if(!validDivs.includes(state.selected_div_id)){
						alert("This division is not a part of the selected organization.");
						return;
					}
				}

				if (form_key != null) {
					form_obj[form_key] = form_val;
				}
			}
		}

		if (form_obj["status"] == BlacklistStatus.BOTH) {
			form_obj["status"] = "";
		}

		if (date_range_from_encoded) {
			form_obj["date_range_from"] = date_range_from_encoded;
		}

		if (date_range_to_encoded) {
			form_obj["date_range_to"] = date_range_to_encoded;
		}

		form_obj["page_size"] = String(10);

		const pm_type = state.selected_payment_method_type == BlacklistedPaymentMethodType.CC ? "credit-card" : "eft";

		console.debug("Form post ready", form_obj);

		const search_query = "?" + Object.keys(form_obj)
			.filter(key => form_obj[key] != null && form_obj[key] != "")
			.map(key => key + "=" + form_obj[key])
			.join("&");
		const full_url = `${BASE_URI}/api/blacklist/${pm_type}` + search_query;

		do_get(full_url);

		//reset_form(target);
	}
  
	function onPageChange(page: number): void {
		console.log("Page change:", page);
		do_get(state.last_search, page);
	}

	return (
		<ContentContainer>

			<div className="well">
				<Container fluid={true}>
					<h2>Search Blacklisted Payment Methods</h2>
					<hr />

					<Form ref={formRef} onSubmit={on_form_submit} className="blacklist-manual-entry">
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
							<Col className="mt-3">
								<Form.Group controlId="DateRangePicker">
									<DateRangePicker className="blacklist-drp" 
										from={selectedFromDate}
										to={selectedToDate}
										from_text="&#xe900; From Date"
										to_text="&#xe900; To Date"
										fromChangeCallback={(newDate: Date): void => setSelectedFromDate(newDate)}
										toChangeCallback={(newDate: Date): void => setSelectedToDate(newDate)}
										durationCallback={(newDurationDays: number): void => setSelectedDurationDays(newDurationDays)}
										/>
								</Form.Group>
							</Col>
						</Row>
						<Row className="justify-content-center">
							<Col className="mt-3">
								<Form.Group controlId="blacklist-status">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="blacklist-status">Status</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control as="select"
											onChange={blacklist_status_changed}
											name="status">
											{
												((): JSX.Element[] => {
													const options: JSX.Element[] = [];
													for (const blacklist_status in BlacklistStatus) {
														options.push(
															<option
																key={blacklist_status}
																value={blacklist_status}
															>
																{BlacklistStatus[blacklist_status as BlacklistStatus]}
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
							<Col className="mt-3">
								<Form.Group controlId="sps-trans-id">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="sps-trans-id-prepend">Sps Transaction Id</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											type="text"
											aria-describedby="sps-trans-id"
											name="sps_trans_id"
											placeholder="e.g. O12345"
										/>
									</InputGroup>
								</Form.Group>
							</Col>
						</Row>
						<Row className="justify-content-center">
							<Col className="mt-3">
								<Form.Group controlId="divId">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="div-id-prepend">Spectrum Div Id</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											ref={div_idRef}
											type="text"
											aria-describedby="div-id"
											name="div_id"
											placeholder="e.g. CHTR.11111"
											readOnly={validDivs.length === 1}
											value={state.selected_div_id}
											onChange={div_id_changed}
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
											name="ban"
											placeholder="e.g. 123456789"
										/>
									</InputGroup>
								</Form.Group>
							</Col>
						</Row>
						<Row className="justify-content-center">
							<Col className="mt-3">
								<Form.Group controlId="createdBy">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="created-by-prepend">Created By</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											type="text"
											aria-describedby="created-by"
											name="created_by"
											placeholder="e.g. P1000001"
										/>
									</InputGroup>
								</Form.Group>
							</Col>
							<Col className="mt-3">
								<Form.Group controlId="disabled">
									<InputGroup>
										<InputGroup.Prepend>
											<InputGroup.Text id="disabled-by-prepend">Disabled By</InputGroup.Text>
										</InputGroup.Prepend>
										<Form.Control
											type="text"
											aria-describedby="disabled-by"
											name="disabled_by"
											placeholder="e.g. P1000001"
										/>
									</InputGroup>
								</Form.Group>
							</Col>
						</Row>
						{state.selected_payment_method_type == BlacklistedPaymentMethodType.EFT ?
							<Row>
								<Col className="mt-3">
									<Form.Group controlId="blacklist-account-number">
										<InputGroup>
											<InputGroup.Prepend>
												<InputGroup.Text id="account-number">Account Number</InputGroup.Text>
											</InputGroup.Prepend>
											<Form.Control
												type="text"
												aria-describedby="account-number"
												name="account_number"
												placeholder=""
											/>
										</InputGroup>
									</Form.Group>
								</Col>
								<Col className="mt-3">
									<Form.Group controlId="blacklist-routing-number">
										<InputGroup>
											<InputGroup.Prepend>
												<InputGroup.Text id="routing-number">Routing Number</InputGroup.Text>
											</InputGroup.Prepend>
											<Form.Control
												type="text"
												aria-describedby="routing-number"
												name="routing_number"
												placeholder=""
											/>
										</InputGroup>
									</Form.Group>
								</Col>
							</Row>
							: null}
						<Row className="justify-content-center">
							{state.selected_payment_method_type == BlacklistedPaymentMethodType.CC ?
								<Col className="mt-3">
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
								</Col>
								: null}
							{state.selected_payment_method_type == BlacklistedPaymentMethodType.EFT ?
								<Col className="mt-3">
									<Form.Group controlId="blacklist-return-reason-code">
										<InputGroup>
											<InputGroup.Prepend>
												<InputGroup.Text id="blacklist-return-reason-code">Reason Code</InputGroup.Text>
											</InputGroup.Prepend>
											<Form.Control as="select"
												onChange={return_reason_code_changed}
												name="return_reason_code">
												{
													((): JSX.Element[] => {
														const options: JSX.Element[] = [];
														options.push(<option key="ALL" value="">ALL</option>);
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
								: null}
							<Col className="mt-3">
								<Row>
									<Col className="full-width">
										<Button
											className="full-width"
											variant="danger"
											type="button"
											onClick={(): void => {
												reset_form(formRef.current);
												handleInitialDivValue();
											}}
										>
											<Icon name="ki-refresh" /> Reset
										</Button>
									</Col>
									<Col className="full-width">
										<Button className="full-width" variant="primary" type="submit">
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
					className={"well mt-3" + (state.results.moreResultsAreAvailable ? "" : " d-none")}
				>
					<p className="text-center font-weight-bold h4">
						Your search returned more than the allowed{" "}
						{state.results.content.length} results. To view the
						additional results, please refine your search.
					</p>
				</div>
			<div id="search-results-area" className="mt-5 well">
				{
					state.display_results == true ?
						(state.results && state.results.content.length > 0 ?
							<>
								<BlacklistPaymentMethodTable
									blacklistPaymentMethods={state.results.content}
									blacklist_type={state.returned_payment_method_type}

								/>
							</>
							: <em>No results found.</em>)
						: <div className="loader">Loading...</div>
				}
			</div>

		</ContentContainer>
	);
}
export default Blacklist_Research;