import { SiteConfig } from "../../Common_Components/SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../Common_Components/SiteConfig/SiteConfigProvider";
import { useEffect, useRef, useState } from "react";
import * as React from "react";
import { EFTReturnReasonCode, EFTReturnStatus } from "../../enums/research";
import { getDateDaysAgo } from "../../Refund_Portal/Shared_Components/Utilities/DateUtils";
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
} from "react-bootstrap";
import DateRangePicker from "../../Common_Components/Components/DateRangePicker/DateRangePicker";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import { ErrorOverlay } from "../../Refund_Portal/Shared_Components/Search/ErrorOverlay";
import { Typeahead } from "react-bootstrap-typeahead";
import MultiselectDropdown from "../../Common_Components/Components/MultiselectDropdown/MultiselectDropdown";
import {
	MAX_SEARCH_DURATION_WITHOUT_PARAMETERS,
	MAX_SEARCH_DURATION_WITHOUT_QUICK_FIELDS,
	ReturnsSearchFormState,
	ReturnsSearchReducer,
} from "./ReturnsSearchReducer";

type ReturnsSearchFormProps = {
	onSubmit: (formData: ReturnsSearchFormState) => void;
};

export function ReturnsSearchForm(props: ReturnsSearchFormProps): JSX.Element {
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;

	const div_idRef = useRef();
	const banRef = useRef();
	const last4Ref = useRef();
	const amountRef = useRef();
	const amountToRef = useRef();

	const [validDivs, setValidDivs] = React.useState<string[]>([]);
	const [divListDisabled, setDivListDisabled] = useState(false);

	const [selectedFromDate, setSelectedFromDate] = React.useState(
		new Date(
			Date.now() -
				(MAX_SEARCH_DURATION_WITHOUT_PARAMETERS - 1) * 24 * 60 * 60 * 1000
		)
	);

	const [selectedToDate, setSelectedToDate] = React.useState(null);

	const [searchQueryStatuses, setSearchQueryStatuses] = React.useState<
		EFTReturnStatus[]
	>([]);

	const [returnsSearchState, returnsSearchDispatch] = ReturnsSearchReducer();

	// this is only used to re-render the Failed/Pending State multiselect field
	const [resetCount, setResetCount] = useState(0);

	function handleInitialDivValue(): void{
		const divs = [...siteConfig.general.activeDivisionIds, ...siteConfig.general.restrictedDivisionIds];
		returnsSearchDispatch({
			type: "form-update",
			payload: {
				fieldName: "div_id",
				value: divs.length === 1 ? divs[0] : ""
			},
		});

		setDivListDisabled(divs.length <= 1);
		setValidDivs(divs);

		if( div_idRef ){
			(div_idRef.current as HTMLInputElement).value = returnsSearchState.data.div_id.value;
		}
	}

	useEffect(() => {
		returnsSearchDispatch({ type: "reset" });
	}, []);

	useEffect(() => {
		handleInitialDivValue();
	}, [siteConfig.general.activeDivisionIds, siteConfig.general.restrictedDivisionIds]);

	useEffect(() => {
		returnsSearchDispatch({
			type: "form-update",
			payload: {
				fieldName: "toDate",
				value: selectedToDate ? selectedToDate + "" : "",
			},
		});
	}, [selectedToDate]);

	useEffect(() => {
		returnsSearchDispatch({
			type: "form-update",
			payload: {
				fieldName: "fromDate",
				value: selectedFromDate ? selectedFromDate + "" : "",
			},
		});
	}, [selectedFromDate]);

	function changeFocus(
		name: keyof ReturnsSearchFormState["data"],
		focus: boolean
	): void {
		returnsSearchDispatch({
			type: "focus",
			payload: {
				fieldName: name,
				focus,
			},
		});
	}

	function handleKeyUp(e: React.KeyboardEvent<HTMLInputElement>): void {
		if (returnsSearchState.internal.allowed.value && e.key === "Enter") {
			props.onSubmit(returnsSearchState);
		}
	}

	function setSelectedDateDaysAgo(daysAgo: number): void {
		setSelectedFromDate(getDateDaysAgo(daysAgo));
		setSelectedToDate(null);
	}

	function multiSelectCallback(index: number): void {
		const values = Object.values(EFTReturnStatus).filter(
			(_) => _ !== EFTReturnStatus.EXCEPTION
		);

		let statusesState = [...searchQueryStatuses];
		// select all/deselect all
		if (index === -1) {
			if (statusesState.length === values.length) {
				statusesState = [];
			} else {
				statusesState = values;
			}
		} else {
			const status = values[index];

			const index_of_selected = statusesState.indexOf(status);
			if (index_of_selected == -1) {
				statusesState.push(status);
			} else {
				statusesState.splice(index_of_selected, 1);
			}
		}

		returnsSearchDispatch({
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
			{returnsSearchState.internal.isSelectedDateRangeTooLong.value ? (
				<Row className="justify-content-center">
					<Col xl={6}>
						<Alert variant="danger" className="m-4 justify-content-left">
							<Alert.Heading>
								<strong>Please adjust search parameters</strong>
							</Alert.Heading>
							<ul className="mb-0 text-left" style={{ fontSize: ".9rem" }}>
								<li className="mb-2">
									You can search a period of{" "}
									{MAX_SEARCH_DURATION_WITHOUT_PARAMETERS} days with no other
									parameters.
								</li>
								<li className="mb-2">
									When searching without a quick field (BAN, SPS TX ID), the
									maximum date span is{" "}
									{MAX_SEARCH_DURATION_WITHOUT_QUICK_FIELDS} days.
								</li>
								<li>
									If searching more than{" "}
									{MAX_SEARCH_DURATION_WITHOUT_PARAMETERS} days, at least one
									other parameter is required.
								</li>
							</ul>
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
							className="returns-drp returns-drp-issued"
							from={selectedFromDate}
							to={selectedToDate}
							from_text="&#xe900; From Return Created Date"
							to_text="&#xe900; To Return Created Date"
							fromChangeCallback={setSelectedFromDate}
							toChangeCallback={setSelectedToDate}
							durationCallback={(newDurationDays: number): void => {
								returnsSearchDispatch({
									type: "internal-update",
									payload: {
										fieldName: "selectedDurationDays",
										value: newDurationDays,
									},
								});
							}}
						/>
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
								title={returnsSearchState.data.search_query_payment_amount_comparator.value
									.split("-")
									.map((str) => str[0].toUpperCase() + str.substring(1))
									.join(" ")}
								id="transaction_comparison_dropdown"
								name="search_query_payment_amount_comparator"
								className="transaction-amount comparison"
								onSelect={(e: string, a: never): void => {
									returnsSearchDispatch({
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
										returnsSearchState.data
											.search_query_payment_amount_comparator.value === "equals"
									}
								>
									<span>Equals</span>
								</Dropdown.Item>
								<Dropdown.Item
									key={1}
									eventKey="between"
									active={
										returnsSearchState.data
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
										returnsSearchState.data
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
										returnsSearchState.data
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
										returnsSearchState.data
											.search_query_payment_amount_comparator.value ===
										"between"
											? "value-range"
											: ""
									}`}
								>
									<FormControl
										id="transaction-amount-value"
										ref={amountRef}
										className={returnsSearchState.data.amount.classNameArr.join(
											" "
										)}
										value={returnsSearchState.data.amount.value}
										name="amount"
										placeholder="$ Amount"
										type="text"
										onChange={(e): void => {
											returnsSearchDispatch({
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
										data={returnsSearchState.data.amount}
										name="amount"
									/>
								</InputGroup.Append>
								<span
									className={`value-range-divider ${
										returnsSearchState.data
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
										returnsSearchState.data
											.search_query_payment_amount_comparator.value ===
										"between"
											? "value-range"
											: ""
									}`}
								>
									<FormControl
										id="transaction-amount-value-to"
										ref={amountToRef}
										className={returnsSearchState.data.amount_to.classNameArr.join(
											" "
										)}
										value={returnsSearchState.data.amount_to.value}
										name="amount_to"
										placeholder="$ Amount"
										type="text"
										onChange={function (e): void {
											returnsSearchDispatch({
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
										element={amountToRef.current}
										data={returnsSearchState.data.amount_to}
										name="amount-to"
									/>
								</div>
							</span>
						</InputGroup>
					</Col>
				</Row>
			</Form.Group>

			<Row className="justify-content-center">
				<Col xl={4} lg={6}>
					<Form.Group controlId="Div-ID">
						<InputGroup>
							<InputGroup.Prepend>
								<InputGroup.Text>Div. ID</InputGroup.Text>
							</InputGroup.Prepend>
							<Typeahead
								id="divison-id-search-field"
								ref={div_idRef}
								className={returnsSearchState.data.div_id.classNameArr.join(
									" "
								)}
								labelKey="name"
								options={validDivs}
								placeholder="e.g. CHTR.1111"
								onChange={function (selected: string[]): void {
									if( selected.length > 0 ){
										returnsSearchDispatch({
											type: "form-update",
											payload: {
												fieldName: "div_id",
												value: selected[0] ?? "",
											},
										});
									}
								}}
								disabled={divListDisabled}
								selected={[returnsSearchState.data.div_id.value]}
								isInvalid={
									returnsSearchState.data.div_id.errors
										? returnsSearchState.data.div_id.errors.length > 0
										: false
								}
								onInputChange={function (
									_text: string,
									e: React.ChangeEvent<HTMLInputElement>
								): void {
									returnsSearchDispatch({
										type: "form-update",
										payload: {
											fieldName: "div_id",
											value: e.target.value,
										},
									});
								}}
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
								data={returnsSearchState.data.div_id}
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
								className={returnsSearchState.data.ban.classNameArr.join(" ")}
								value={returnsSearchState.data.ban.value}
								name="ban"
								placeholder="e.g. 908432423343"
								type="text"
								minLength={6}
								onChange={function (
									e: React.ChangeEvent<HTMLInputElement>
								): void {
									returnsSearchDispatch({
										type: "form-update",
										payload: {
											fieldName: "ban",
											value: e.target.value,
										},
									});
								}}
								onFocus={function (): void {
									changeFocus("ban", true);
								}}
								onBlur={function (): void {
									changeFocus("ban", false);
								}}
								onKeyUp={handleKeyUp}
							/>
							<ErrorOverlay
								element={banRef.current}
								data={returnsSearchState.data.ban}
								name="ban"
							/>
						</InputGroup>
					</Form.Group>

					<Form.Group controlId="status">
						<InputGroup className="mb-3">
							<InputGroup.Prepend>
								<InputGroup.Text>Status</InputGroup.Text>
							</InputGroup.Prepend>

							<MultiselectDropdown
								key={resetCount}
								values={Object.keys(EFTReturnStatus).filter(function (e) {
									return e !== "EXCEPTION";
								})}
								onSelect={multiSelectCallback}
							/>
						</InputGroup>
					</Form.Group>
				</Col>

				<Col xl={4} lg={6}>
					<Form.Group>
						<InputGroup>
							<InputGroup.Prepend>
								<InputGroup.Text>EFT #</InputGroup.Text>
							</InputGroup.Prepend>

							<InputGroup.Prepend>
								<InputGroup.Text>Last 4</InputGroup.Text>
							</InputGroup.Prepend>

							<FormControl
								ref={last4Ref}
								className={returnsSearchState.data.last4.classNameArr.join(" ")}
								value={returnsSearchState.data.last4.value}
								name="last4"
								id="last4"
								placeholder="1234"
								type="text"
								minLength={4}
								maxLength={4}
								onChange={function (
									e: React.ChangeEvent<HTMLInputElement>
								): void {
									returnsSearchDispatch({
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
								data={returnsSearchState.data.last4}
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
								value={returnsSearchState.data.spsTransId.value}
								onChange={function (
									e: React.ChangeEvent<HTMLInputElement>
								): void {
									returnsSearchDispatch({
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

					<Form.Control
						as="select"
						id="returnReasons"
						onChange={(e: any): void => {
							returnsSearchDispatch({
								type: "internal-update",
								payload: {
									fieldName: "search_query_reasons",
									value: e.currentTarget.value,
								},
							});
						}}
					>
						<option key="ALL" value="">
							All Reasons
						</option>
						{Object.keys(EFTReturnReasonCode.getReasonCodes()).map(
							(value, index) => {
								return (
									<option
										key={index}
										value={
											Object.keys(EFTReturnReasonCode.getReasonCodes())[index]
										}
									>
										{Object.keys(EFTReturnReasonCode.reason_codes)[
											index
										].remove_underscores()}{" "}
										-{" "}
										{Object.values(EFTReturnReasonCode.reason_codes)[index][0]}
									</option>
								);
							}
						)}
					</Form.Control>
				</Col>
			</Row>
			<Row className="justify-content-center">
				<Col xl={4}></Col>

				<Col xl={4}>
					<Row>
						<Col>
							<Button
								variant="danger"
								onClick={(): void => {
									setSelectedToDate(null);
									setSelectedFromDate(
										new Date(Date.now() - (MAX_SEARCH_DURATION_WITHOUT_PARAMETERS - 1) * 24 * 60 * 60 * 1000)
									);

									(
										document.getElementById(
											"returnReasons"
										) as HTMLSelectElement
									).value = "";

									setResetCount((prev) => prev + 1);

									returnsSearchDispatch({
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
								disabled={!returnsSearchState.internal.allowed.value}
								onClick={(): void => {
									props.onSubmit(returnsSearchState);
								}}
								className="full-width"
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
