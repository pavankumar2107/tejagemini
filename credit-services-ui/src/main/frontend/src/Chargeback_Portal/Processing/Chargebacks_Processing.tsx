import * as React from "react";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import "./Chargebacks_Processing.scss";

import { Container, Row, Col, Nav, Badge } from "react-bootstrap";

import CreditServicesGlobals from "../../interfaces/global";

import ChargebackAllocationModal, { validate_chargeback_allocations, submit_chargeback_allocations, ChargebackAllocationModalAction } from "../Shared_Components/ChargebackAllocationModal/ChargebackAllocationModal";
import {Transaction, CreditCardChargeback, APIResponseContainer, APIResponseBody} from "research";
import { ChargebackStatus } from "../../enums/research";

import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import { toast } from "react-toastify";
import { AbortableResponse } from "../../Common_Components/Components/Interceptor";
import { ChargebackUtilities } from "../Research/Chargebacks_Research";
import { ChargebackClass } from "../../classes/Chargeback";
import { TransactionReducer } from "../../Common_Components/Utilities/TransactionReducer";
import AuthenticationHandler from "../../Common_Components/Authentication/AuthenticationHandler";
import { useAuthDataContext } from "../../Common_Components/Authentication/AuthDataProvider";
import {
	BaseResearchChargebacksTable, ChargebackTransaction, ChargebackTableAction
} from "../../Common_Components/Table/Chargebacks/Research/BaseResearchChargebacksTable";
import {useRef, useState} from "react";
import {
	transactionTotalChargebackAmount
} from "../../Refund_Portal/Shared_Components/RefundModal/RefundModalSubComponents/RefundModalUtilities";

interface ChargebacksProcessingState {
	display_results: boolean;
	display_chargeback_allocation_modal: boolean;
	data_chargeback_allocation_modal: ChargebackTransaction;
	sort_field: string;
	sort_order: string;
}

function Chargebacks_Processing(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {
	const {auth_data} = useAuthDataContext();
	const canRepresent = auth_data.get_user.permissions.includes("credit-services.chargeback.set-representment-status");
	const [moreResultsAvailable, setMoreResultsAvailable] = useState(false);
	const [unallocatedCount, setUnallocatedCount] = useState(0);
	const abortControllerRef = useRef<AbortController>(null);
	const [selectedTab, setSelectedTab] = useState("all");

	const initial_state: ChargebacksProcessingState = {

		display_results: false,

		display_chargeback_allocation_modal: false,
		data_chargeback_allocation_modal: undefined as ChargebackTransaction,

		sort_field: "",
		sort_order: "",

	};
	
	const [results, resultsDispatch] = TransactionReducer<ChargebackTransaction>();

	const [state, set_state] = React.useState(initial_state);

	function getUnallocatedCount(): void {
		const COUNT_URL = IS_DEV_MODE === "true"
			? "/public/chargeback-processing-unallocated-count.json"
			: `${BASE_URI}/api/chargebacks/unallocated/count`
		;

		fetch(COUNT_URL)
			.then((response: AbortableResponse) => {
				if (response.abort) {
					// abort (we don't have to do anything because it will resolve a promise with value undefined)
				} else if (response.ok) {
					return response.json();
				} else {
					throw new Error("Non-200 Response Code");
				}
			})
			.then((data: number) => {
				if (data != null) {
					let modified_state = {...state};
					setUnallocatedCount(data);
					set_state(modified_state);
				}
			});
	}

	function get_results(status = "ALL", page = 1, signal?: AbortSignal): Promise<{
		api_response: APIResponseBody<ChargebackTransaction>;
	}> {
		status = status.toLocaleUpperCase();

		return new Promise<{
			api_response: APIResponseBody<ChargebackTransaction>;
		}>((resolve, reject) => {

			const track_results: {
				api_response: APIResponseBody<ChargebackTransaction>;
			} = {
				api_response: null
			};

			if(signal.aborted){
				return Promise.reject("SIGNAL ABORTED")
			}

			fetch(
				IS_DEV_MODE === "true" ?
					status === "ALL" ?
						"/public/chargebacks-processing.json"
						:
						"/public/chargebacks-processing-unallocated.json"
					:
					status === "ALL" ?
						`${BASE_URI}/api/chargebacks?status=${ChargebackStatus.RESPONSE_NEEDED}`
						:
						`${BASE_URI}/api/chargebacks?allocated=false`
			, {signal})
				.then((response: AbortableResponse) => {
					if (response.abort) {
						// abort (we don't have to do anything because it will resolve a promise with value undefined)
					} else if (response.ok) {
						return response.json();
					} else {
						throw new Error("Non-200 Response Code");
					}
				})
				.then((data: APIResponseContainer<APIResponseBody<ChargebackTransaction>>) => {
					if (data != null) {
						track_results.api_response = data.body;
						resolve(track_results);
					}
				})
				.catch((error) => {
					reject(error);
				});

		});
	}

	React.useEffect(() => {
		getUnallocatedCount();
	}, [])

	React.useEffect(() => {
		if(abortControllerRef.current){
			abortControllerRef.current.abort();
		}

		const newAbortController = new AbortController();
		abortControllerRef.current = newAbortController;
		const signal = newAbortController.signal;
		get_results(selectedTab,1, signal)
			.then((results) => {
				if (results) {
					const modified_state = { ...state };
					var allRecords = results.api_response.records;
					const moreRecordsAreAvailable = results.api_response.moreRecordsAreAvailable;
					const records = selectedTab === "all" ? allRecords.filter(record => !record.chargeback.manualAllocationRequired) : allRecords;
					resultsDispatch({
						type: "updateAll",
						payload: records,
						pagination: {
							page: 1,
							pageSize: records.length >= 50 ? 50 : records.length,
							totalResults: records.length,
							hasPrevPage: false,
							hasNextPage: records.length > 50,
							maxPage: records.length / 50
						}
					});

					modified_state.display_results = true;
					setMoreResultsAvailable(moreRecordsAreAvailable);
					set_state(modified_state);
				}
			})
			.catch((error) => {
				if(error.name != 'AbortError'){
					const modified_state = { ...state };
					modified_state.display_results = true;
					set_state(modified_state);

					resultsDispatch({
						type: "empty",
						payload: null
					});

					console.error("Unable to get chargebacks (processing):", error);
					toast.error(
						<div className="toast-format">
							<Icon name="ki-caution-circle"/> <span>Error!</span>
							<div>Unable to get chargebacks.</div>
						</div>
						, {
							autoClose: 5000
						}
					);
				}
			});
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, [selectedTab]);


	function close_chargeback_allocation_modal(): void {
		const modified_state = { ... state };
		modified_state.display_chargeback_allocation_modal = false;
		set_state(modified_state);
	}

	function on_chargeback_allocation_modal_submission_success(chargebackTransaction: ChargebackTransaction): void {
		close_chargeback_allocation_modal();
		resultsDispatch({
			type: "updateNoIndex",
			payload: chargebackTransaction
		});
		const modified_state = { ...state };
		modified_state.display_results = true;
		modified_state.display_chargeback_allocation_modal = false;
		set_state(modified_state);
		const countBeforeSuccess = unallocatedCount;
		setUnallocatedCount(countBeforeSuccess - 1);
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
		preaction: (...args) => canRepresent && ChargebackUtilities.displayRepresentmentDropdownAndAllowed(...args),
		component: ChargebackUtilities.representmentDropdown,
		disabled: ChargebackUtilities.disableRepresentmentDropdown
	});

	function nav_select_handler(selected: string): void {
		const modified_state = { ... state };
		modified_state.display_results = false;
		setSelectedTab(selected);
		set_state(modified_state);
	}

	return (
		<>
			<ContentContainer>

				<Container fluid={true}>
					<h2>Currently in-progress chargebacks</h2>
					<hr />

					<Nav variant="tabs" defaultActiveKey="all" onSelect={nav_select_handler}>
						<Nav.Item>
							<Nav.Link eventKey="all">All</Nav.Link>
						</Nav.Item>
						<Nav.Item>
							<Nav.Link eventKey="unallocated">
								Unallocated {
									unallocatedCount > 0 ?
										<Badge pill variant="danger">{unallocatedCount}</Badge>
										:
										""
								}
							</Nav.Link>
						</Nav.Item>
					</Nav>
					<div
						id="more-results-available-notification"
						className={"well mt-3" + (moreResultsAvailable ? "" : " d-none")}
					>
						<p className="text-center font-weight-bold h4">
							Your search returned more than the allowed{" "}
							{results.transactions.length} results.
						</p>
					</div>

					<Row className="justify-content-center">
						<Col className="mt-3">
							{
								state.display_results == true ?
									(results.transactions && results.transactions.length > 0 ?
										<BaseResearchChargebacksTable
											chargebackTransactions={results.transactions}
											actions={chargeback_table_actions}
											resultsDispatch={resultsDispatch}
											dispatchAction={"removeAll"}
											canRepresent={canRepresent}
											showMassAdjustButton={selectedTab != "unallocated"}
											processing={true}
										/>
										: <em>No results found.</em>)
									: <div className="loader">Loading...</div>
							}
						</Col>
					</Row>

				</Container>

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
export default Chargebacks_Processing;