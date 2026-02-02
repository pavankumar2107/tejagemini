import * as React from "react";
import { useEffect, useRef, useState } from "react";
import {
	Alert,
	Button,
	Col,
	Dropdown,
	DropdownButton,
	Form,
	FormControl,
	InputGroup,
	Row,
	ToggleButton,
	ToggleButtonGroup,
} from "react-bootstrap";
import DateRangePicker from "../../../Common_Components/Components/DateRangePicker/DateRangePicker";
import Icon from "../../../Common_Components/Shared_Page_Parts/Icon";
import { SearchPageType } from "./SearchSwapButtons";
import { SiteConfig } from "../../../Common_Components/SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../../Common_Components/SiteConfig/SiteConfigProvider";
import {
	defaultQuickSearchFields,
	FormState,
	ResearchSearchReducer,
} from "./ResearchSearchReducer";
import { Typeahead } from "react-bootstrap-typeahead";
import { IncompleteFailedStatus, PAYMENT_TYPES } from "../../../enums/research";
import MultiselectDropdown from "../../../Common_Components/Components/MultiselectDropdown/MultiselectDropdown";
import { ErrorOverlay } from "./ErrorOverlay";
import { getDateDaysAgo, getDateMonthsAgo } from "../Utilities/DateUtils";

type SearchProps = {
	page: SearchPageType;
	optimized: boolean;
	onSubmit: (formData: FormState, page?: number) => void;
};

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

export function ResearchSearchForm(props: SearchProps): JSX.Element {
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;

	const amountRef = useRef();
	const amount_toRef = useRef();
	const div_idRef = useRef();
	const banRef = useRef();
	const cc_first6Ref = useRef();
	const last4Ref = useRef();

	const [validDivs, setValidDivs] = React.useState<string[]>([]);
	const [divListDisabled, setDivListDisabled] = useState(false);

	const [searchQueryCCTypeIndex, setSearchQueryCCTypeIndex] = useState(0);

	const [selectedFromDate, setSelectedFromDate] = React.useState(null);
	const [selectedToDate, setSelectedToDate] = React.useState(null);
	const [searchQueryStatuses, setSearchQueryStatuses] = React.useState<
		IncompleteFailedStatus[]
	>([]);

	const [researchSearchState, researchSearchDispatch] = ResearchSearchReducer();

	// this is only used to re-render the Failed/Pending State multiselect field
	const [resetCount, setResetCount] = useState(0);

	function handleInitialDivValue(): void{
		const divs = [...siteConfig.general.activeDivisionIds, ...siteConfig.general.restrictedDivisionIds];
		researchSearchDispatch({
			type: "form-update",
			payload: {
				fieldName: "div_id",
				value: divs.length === 1 ? divs[0] : ""
			},
		});

		setDivListDisabled(divs.length <= 1);
		setValidDivs(divs);

		if( div_idRef ){
			(div_idRef.current as HTMLInputElement).value = researchSearchState.data.div_id.value;
		}
	}

	useEffect(() => {
		researchSearchDispatch({ type: "reset" });
	}, []);

	useEffect(() => {
		handleInitialDivValue();
	}, [siteConfig.general.activeDivisionIds, siteConfig.general.restrictedDivisionIds]);

	useEffect(() => {
		researchSearchDispatch({
			type: "form-update",
			payload: {
				fieldName: "toDate",
				value: selectedToDate ? selectedToDate + "" : "",
			},
		});
	}, [selectedToDate]);

	useEffect(() => {
		researchSearchDispatch({
			type: "internal-update",
			payload: {
				fieldName: "formType",
				value: props.page,
			},
		});

		if (props.page === SearchPageType.ARCHIVE || (props.optimized && props.page === SearchPageType.RECENT)) {
			researchSearchDispatch({
				type: "internal-update",
				payload: {
					fieldName: "quickSearchFields",
					value: [...defaultQuickSearchFields, "ban"],
				},
			});
		} else {
			researchSearchDispatch({
				type: "internal-update",
				payload: {
					fieldName: "quickSearchFields",
					value: [...defaultQuickSearchFields],
				},
			});
		}
	}, [props.page]);

	useEffect(() => {
		researchSearchDispatch({
			type: "internal-update",
			payload: {
				fieldName: "optimized",
				value: props.optimized,
			},
		});
	}, []);

	useEffect(() => {
		researchSearchDispatch({
			type: "form-update",
			payload: {
				fieldName: "fromDate",
				value: selectedFromDate ? selectedFromDate + "" : "",
			},
		});
	}, [selectedFromDate]);

	function changeFocus(name: keyof FormState["data"], focus: boolean): void {
		researchSearchDispatch({
			type: "focus",
			payload: {
				fieldName: name,
				focus,
			},
		});

		if (!focus && researchSearchState.data[name].errors) {
			console.debug(
				`Validation issue in field: ${name}: "`,
				researchSearchState.data[name].errors
			);
		}
	}

	function handleKeyUp(e: React.KeyboardEvent<HTMLInputElement>): void {
		if (researchSearchState.internal.allowed.value && e.key === "Enter") {
			props.onSubmit(researchSearchState);
		}
	}

	function setSelectedDateDaysAgo(daysAgo: number): void {
		setSelectedFromDate(getDateDaysAgo(daysAgo));
		setSelectedToDate(null);
	}

	function multiSelectCallback(index: number): void {
		const values = Object.values(IncompleteFailedStatus);

		let statusesState = [...searchQueryStatuses];
		// select all/deselect all
		if (index === -1) {
			if (statusesState.length === values.length) {
				statusesState = [];
			} else {
				statusesState = Object.values(IncompleteFailedStatus);
			}
		} else {
			const status: IncompleteFailedStatus = values[index];

			const index_of_selected = statusesState.indexOf(status);
			if (index_of_selected == -1) {
				statusesState.push(status);
			} else {
				statusesState.splice(index_of_selected, 1);
			}
		}

		researchSearchDispatch({
			type: "internal-update",
			payload: {
				fieldName: "search_query_statuses",
				value: statusesState.join(","),
			},
		});
		setSearchQueryStatuses(statusesState);
	}

	return (
		<Form id="research-queries">
			{researchSearchState.internal.isSelectedDateRangeTooLong.value ? (
				<Row className="justify-content-center">
					<Col xl={6}>
						<Alert variant="danger" className="m-4 justify-content-left">
							<Alert.Heading>
								<strong>Please adjust search parameters</strong>
							</Alert.Heading>
							<p className="mb-0">
								When searching without a quick field, the maximum date span is
								30 days.
							</p>
						</Alert>
					</Col>
				</Row>
			) : (
				<></>
			)}
			<Form.Group controlId="DateRangePicker">
				<Row>
					<Col xl={9} lg={12}>
						<small>
							<em>
								Note: to de-select a date, please click on the date again in the
								date picker
							</em>
						</small>
					</Col>
				</Row>
				<Row className="justify-content-center">
					<Col xl={6} lg={12}>
						<DateRangePicker
							from={selectedFromDate}
							to={selectedToDate}
							from_text="&#xe900; From Date"
							to_text="&#xe900; To Date"
							fromChangeCallback={setSelectedFromDate}
							toChangeCallback={setSelectedToDate}
							durationCallback={(newDurationDays: number): void => {
								researchSearchDispatch({
									type: "internal-update",
									payload: {
										fieldName: "selectedDurationDays",
										value: newDurationDays,
									},
								});
							}}
							disable_before={
								props.page === SearchPageType.RECENT && !props.optimized
									? getDateMonthsAgo(
											siteConfig.general.transactionResearchMonthsLimit
										)
									: undefined
							}
						/>
						{props.page === SearchPageType.RECENT ? (
							<Row className="justify-content-center">
								<Col xl={4}>
									<Button
										variant={
											(selectedFromDate?.toString() ===
												getDateDaysAgo(7).toString() &&
												"primary") ||
											"outline-primary"
										}
										onClick={(): void => setSelectedDateDaysAgo(7)}
										className="full-width"
									>
										<Icon name="ki-calendar" /> Last 7 days
									</Button>
								</Col>
								<Col xl={4}>
									<Button
										variant={
											(selectedFromDate?.toString() ===
												getDateDaysAgo(14).toString() &&
												"primary") ||
											"outline-primary"
										}
										onClick={(): void => setSelectedDateDaysAgo(14)}
										className="full-width"
									>
										<Icon name="ki-calendar" /> Last 14 days
									</Button>
								</Col>
								<Col xl={4}>
									<Button
										variant={
											(selectedFromDate?.toString() ===
												getDateDaysAgo(30).toString() &&
												"primary") ||
											"outline-primary"
										}
										onClick={(): void => setSelectedDateDaysAgo(30)}
										className="full-width"
									>
										<Icon name="ki-calendar" /> Last 30 days
									</Button>
								</Col>
								<hr />
							</Row>
						) : (
							<></>
						)}
					</Col>
				</Row>
			</Form.Group>
			<Form.Group>
				<Row className="justify-content-center">
					<Col className="transaction-amounts-sq" xl={6} lg={12}>
						<InputGroup>
							<DropdownButton
								as={InputGroup.Prepend}
								variant="outline-secondary"
								title={researchSearchState.data.search_query_payment_amount_comparator.value
									.split("-")
									.map((str) => str[0].toUpperCase() + str.substring(1))
									.join(" ")}
								id="transaction_comparison_dropdown"
								name="search_query_payment_amount_comparator"
								className="transaction-amount comparison"
								onSelect={(e: string, a: never): void => {
									researchSearchDispatch({
										type: "form-update",
										payload: {
											fieldName: "search_query_payment_amount_comparator",
											value: e,
										},
									});
								}}
							>
								{/*TODO: Make an array and  map over it*/}
								<Dropdown.Item
									key={0}
									eventKey="equals"
									active={
										researchSearchState.data
											.search_query_payment_amount_comparator.value === "equals"
									}
								>
									<span>Equals</span>
								</Dropdown.Item>
								<Dropdown.Item
									key={1}
									eventKey="between"
									active={
										researchSearchState.data
											.search_query_payment_amount_comparator.value ===
										"between"
									}
								>
									<span>Between</span>
								</Dropdown.Item>
								<Dropdown.Item
									key={2}
									eventKey="greater-than"
									active={
										researchSearchState.data
											.search_query_payment_amount_comparator.value ===
										"greater-than"
									}
								>
									<span>Greater Than</span>
								</Dropdown.Item>
								<Dropdown.Item
									key={3}
									eventKey="less-than"
									active={
										researchSearchState.data
											.search_query_payment_amount_comparator.value ===
										"less-than"
									}
								>
									<span>Less Than</span>
								</Dropdown.Item>
							</DropdownButton>
							<span className="transaction-amount-append-container">
								<InputGroup.Append
									className={`transaction-amount value ${
										researchSearchState.data
											.search_query_payment_amount_comparator.value ===
										"between"
											? "value-range"
											: ""
									}`}
								>
									<FormControl
										id="transaction-amount-value"
										ref={amountRef}
										className={researchSearchState.data.amount.classNameArr.join(
											" "
										)}
										value={researchSearchState.data.amount.value}
										name="amount"
										placeholder="$ Amount"
										type="text"
										onChange={(e): void => {
											researchSearchDispatch({
												type: "form-update",
												payload: {
													fieldName: "amount",
													value: e.target.value,
												},
											});
										}}
										onFocus={(): void => {
											changeFocus("amount", true);
										}}
										onBlur={(): void => {
											changeFocus("amount", false);
										}}
										onKeyUp={handleKeyUp}
									/>
									<ErrorOverlay
										element={amountRef.current}
										data={researchSearchState.data.amount}
										name="amount"
									/>
								</InputGroup.Append>
								<span
									className={`value-range-divider ${
										researchSearchState.data
											.search_query_payment_amount_comparator.value ===
										"between"
											? "value-range"
											: ""
									}`}
								>
									{" "}
									—{" "}
								</span>
								<div
									className={`transaction-amount value-to ${
										researchSearchState.data
											.search_query_payment_amount_comparator.value ===
										"between"
											? "value-range"
											: ""
									}`}
								>
									<FormControl
										id="transaction-amount-value-to"
										ref={amount_toRef}
										className={researchSearchState.data.amount_to.classNameArr.join(
											" "
										)}
										value={researchSearchState.data.amount_to.value}
										name="amount_to"
										placeholder="$ Amount"
										type="text"
										onChange={function (e): void {
											researchSearchDispatch({
												type: "form-update",
												payload: {
													fieldName: "amount_to",
													value: e.target.value,
												},
											});
										}}
										onFocus={function (): void {
											changeFocus("amount_to", true);
										}}
										onBlur={function (): void {
											changeFocus("amount_to", false);
										}}
										onKeyUp={handleKeyUp}
									/>
									<ErrorOverlay
										element={amount_toRef.current}
										data={researchSearchState.data.amount_to}
										name="amount-to"
									/>
								</div>
							</span>
						</InputGroup>
					</Col>
				</Row>
			</Form.Group>
			<Row className="justify-content-center">
				<Col xl={3} lg={6} className="div-ban-sq">
					<Form.Group controlId="Div-ID">
						<InputGroup>
							<InputGroup.Prepend>
								<InputGroup.Text>Div. ID</InputGroup.Text>
							</InputGroup.Prepend>
							<Typeahead
								id="divison-id-search-field"
								ref={div_idRef}
								className={researchSearchState.data.div_id.classNameArr.join(
									" "
								)}
								labelKey="name"
								options={validDivs}
								placeholder="e.g. CHTR.1111"
								selected={[researchSearchState.data.div_id.value]}
								onChange={function (selected: string[]): void {
									if( selected.length > 0 ){
										researchSearchDispatch({
											type: "form-update",
											payload: {
												fieldName: "div_id",
												value: selected[0],
											},
										});
									}
								}}
								isInvalid={
									researchSearchState.data.div_id.errors
										? researchSearchState.data.div_id.errors.length > 0
										: false
								}
								onInputChange={function (
									_text: string,
									e: React.ChangeEvent<HTMLInputElement>
								): void {
									researchSearchDispatch({
										type: "form-update",
										payload: {
											fieldName: "div_id",
											value: e.target.value,
										},
									});
								}}
								disabled={divListDisabled}
								onFocus={function (): void {
									changeFocus("div_id", true);
								}}
								onBlur={function (): void {
									changeFocus("div_id", false);
								}}
								emptyLabel="Division ID not marked as active, but may still exist"
								inputProps={{
									id: "divison-id-search-field-input",
									name: "div_id",
									onKeyUp: handleKeyUp,
								}}
							/>
							<ErrorOverlay
								element={div_idRef.current}
								data={researchSearchState.data.div_id}
								name="div-id"
							/>
						</InputGroup>
					</Form.Group>
					<Form.Group controlId="BAN">
						<InputGroup>
							<InputGroup.Prepend>
								<InputGroup.Text>BAN</InputGroup.Text>
							</InputGroup.Prepend>
							<FormControl
								ref={banRef}
								className={researchSearchState.data.ban.classNameArr.join(" ")}
								value={researchSearchState.data.ban.value}
								name="ban"
								placeholder="e.g. 908432423343"
								type="text"
								minLength={6}
								onChange={function (
									e: React.ChangeEvent<HTMLInputElement>
								): void {
									researchSearchDispatch({
										type: "form-update",
										payload: {
											fieldName: "ban",
											value: e.target.value,
										},
									});
								}}
								onFocus={function (
									e: React.FocusEvent<HTMLInputElement>
								): void {
									changeFocus("ban", true);
								}}
								onBlur={function (e: React.FocusEvent<HTMLInputElement>): void {
									changeFocus("ban", false);
								}}
								onKeyUp={handleKeyUp}
							/>
							<ErrorOverlay
								element={banRef.current}
								data={researchSearchState.data.ban}
								name="ban"
							/>
						</InputGroup>
					</Form.Group>
					<Form.Group controlId="providerRefTransId">
						<InputGroup className="mb-3">
							<InputGroup.Prepend>
								<InputGroup.Text>Provider Ref TX ID</InputGroup.Text>
							</InputGroup.Prepend>

							<FormControl
								name="providerRefTransId"
								placeholder="e.g. T12345"
								type="text"
								value={researchSearchState.data.providerRefTransId.value}
								onChange={function (e): void {
									researchSearchDispatch({
										type: "form-update",
										payload: {
											fieldName: "providerRefTransId",
											value: e.target.value,
										},
									});
								}}
							/>
						</InputGroup>
					</Form.Group>

					<Form.Group controlId="refundTransactionId">
						<InputGroup className="mb-3">
							<InputGroup.Prepend>
								<InputGroup.Text>Refund TX ID</InputGroup.Text>
							</InputGroup.Prepend>

							<FormControl
								name="refundTransactionId"
								placeholder="e.g. R12345"
								value={researchSearchState.data.refundTransactionId.value}
								type="text"
								onChange={function (e): void {
									researchSearchDispatch({
										type: "form-update",
										payload: {
											fieldName: "refundTransactionId",
											value: e.target.value,
										},
									});
								}}
							/>
						</InputGroup>
					</Form.Group>

					{props.page === SearchPageType.FAILED_PENDING ? (
						<Form.Group controlId="status">
							<InputGroup className="mb-3">
								<InputGroup.Prepend>
									<InputGroup.Text>Status</InputGroup.Text>
								</InputGroup.Prepend>

								<MultiselectDropdown
									key={resetCount}
									values={["PENDING", "FAILED", "CANCELLED"]}
									onSelect={multiSelectCallback}
								/>
							</InputGroup>
						</Form.Group>
					) : (
						<></>
					)}
				</Col>
				<Col xl={3} lg={6} className="deposits-sq">
					<Form.Group controlId="PaymentType">
						<ToggleButtonGroup
							type="radio"
							className="d-flex"
							name="PaymentType"
							aria-label="Payment Type"
							value={researchSearchState.data.search_query_payment_type.value}
							onChange={(e: string): void => {
								researchSearchDispatch({
									type: "form-update",
									payload: {
										fieldName: "search_query_payment_type",
										value: e,
									},
								});

								researchSearchDispatch({
									type: "form-update",
									payload: {
										fieldName: "cc_first6",
										value: "",
									},
								});
							}}
						>
							<ToggleButton type="radio" variant="light" value="all" name="all">
								All
							</ToggleButton>
							{Object.keys(PAYMENT_TYPES).map((payment_type, index) => (
								<ToggleButton
									type="radio"
									variant="light"
									value={PAYMENT_TYPES[payment_type].id}
									name={PAYMENT_TYPES[payment_type].id}
									key={index}
								>
									<Icon
										name={PAYMENT_TYPES[payment_type].icon}
										colour="black"
									/>
									&nbsp;
									<span>{PAYMENT_TYPES[payment_type].value}</span>
								</ToggleButton>
							))}
						</ToggleButtonGroup>
					</Form.Group>

					{(props.page !== SearchPageType.RECENT || props.optimized) ? (
						<Form.Group controlId="PaymentCadence">
							<ToggleButtonGroup
								type="radio"
								className="d-flex"
								name="PaymentCadence"
								aria-label="Payment Cadence"
								value={
									researchSearchState.data.search_query_transaction_type.value
								}
								onChange={(e: string): void => {
									researchSearchDispatch({
										type: "form-update",
										payload: {
											fieldName: "search_query_transaction_type",
											value: e,
										},
									});
								}}
							>
								<ToggleButton
									type="radio"
									variant="light"
									value="all"
									name="all"
								>
									All
								</ToggleButton>

								<ToggleButton
									type="radio"
									variant="light"
									value="fdp_otp"
									name="fdp_otp"
								>
									FDP/OTP
								</ToggleButton>

								<ToggleButton
									type="radio"
									variant="light"
									value="recurring"
									name="recurring"
								>
									Recurring
								</ToggleButton>
							</ToggleButtonGroup>
						</Form.Group>
					) : (
						<></>
					)}

					<Form.Group>
						<InputGroup>
							<InputGroup.Prepend>
								{researchSearchState.data.search_query_payment_type.value ===
								"cc" ? (
									<DropdownButton
										as={InputGroup.Prepend}
										variant="outline-secondary"
										title={
											CC_TYPE[Object.keys(CC_TYPE)[searchQueryCCTypeIndex]]
												.value
										}
										id="cc_type_dropdown"
										onSelect={(e: string): void => {
											setSearchQueryCCTypeIndex(parseInt(e));

											researchSearchDispatch({
												type: "form-update",
												payload: {
													fieldName: "cc_first6",
													value: "",
												},
											});
										}}
									>
										<Dropdown.Item
											key={0}
											eventKey={"0"}
											active={searchQueryCCTypeIndex == 0}
										>
											<span>Last 4</span>
										</Dropdown.Item>
										<Dropdown.Item
											key={1}
											eventKey={"1"}
											active={searchQueryCCTypeIndex == 1}
										>
											<span>First 6 &amp; Last 4</span>
										</Dropdown.Item>
									</DropdownButton>
								) : (
									<InputGroup.Text>Last 4</InputGroup.Text>
								)}
							</InputGroup.Prepend>

							{researchSearchState.data.search_query_payment_type.value ==
								"cc" && searchQueryCCTypeIndex == 1 ? (
								<>
									<FormControl
										ref={cc_first6Ref}
										className={researchSearchState.data.cc_first6.classNameArr.join(
											" "
										)}
										name="cc_first6"
										id="cc_first6"
										value={researchSearchState.data.cc_first6.value}
										placeholder="123456"
										type="text"
										minLength={6}
										maxLength={6}
										onChange={function (e): void {
											researchSearchDispatch({
												type: "form-update",
												payload: {
													fieldName: "cc_first6",
													value: e.target.value,
												},
											});
										}}
										onFocus={function (): void {
											changeFocus("cc_first6", true);
										}}
										onBlur={function (): void {
											changeFocus("cc_first6", false);
										}}
										onKeyUp={handleKeyUp}
									/>
									<ErrorOverlay
										element={cc_first6Ref.current}
										data={researchSearchState.data.cc_first6}
										name="cc-first6"
									/>
								</>
							) : (
								""
							)}
							<FormControl
								ref={last4Ref}
								className={researchSearchState.data.last4.classNameArr.join(
									" "
								)}
								value={researchSearchState.data.last4.value}
								name="last4"
								id="last4"
								placeholder="1234"
								type="text"
								minLength={4}
								maxLength={4}
								onChange={function (
									e: React.ChangeEvent<HTMLInputElement>
								): void {
									researchSearchDispatch({
										type: "form-update",
										payload: {
											fieldName: "last4",
											value: e.target.value,
										},
									});
								}}
								onFocus={function (): void {
									changeFocus("last4", true);
								}}
								onBlur={function (): void {
									changeFocus("last4", false);
								}}
								onKeyUp={handleKeyUp}
							/>
							<ErrorOverlay
								element={last4Ref.current}
								data={researchSearchState.data.last4}
								name="last4"
							/>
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
								value={researchSearchState.data.spsTransId.value}
								onChange={function (
									e: React.ChangeEvent<HTMLInputElement>
								): void {
									researchSearchDispatch({
										type: "form-update",
										payload: {
											fieldName: "spsTransId",
											value: e.target.value,
										},
									});
								}}
							/>
						</InputGroup>
					</Form.Group>

					<Row>
						<Col>
							<Button
								variant="danger"
								onClick={(): void => {
									setSelectedToDate("");
									setSelectedFromDate("");

									setSearchQueryStatuses([]);

									setResetCount((prev) => prev + 1);

									researchSearchDispatch({
										type: "reset"
									});

									handleInitialDivValue();
								}}
								className="full-width"
							>
								<Icon name="ki-refresh" /> Reset
							</Button>
						</Col>

						<Col>
							<Button
								variant="primary"
								onClick={(): void => {
									props.onSubmit(researchSearchState);
								}}
								className="full-width"
								disabled={!researchSearchState.internal.allowed.value}
							>
								<Icon name="ki-search" /> Search
							</Button>
						</Col>
					</Row>
				</Col>
			</Row>
		</Form>
	);
}
