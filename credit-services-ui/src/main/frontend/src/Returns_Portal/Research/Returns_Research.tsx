import * as React from "react";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import "./Returns_Research.scss";
import { SiteConfig } from "../../Common_Components/SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../Common_Components/SiteConfig/SiteConfigProvider";

import { Container } from "react-bootstrap";

import "react-day-picker/lib/style.css";

import { ElectronicFundsTransfer, Reversal, Transaction } from "research";
import {
	EFTReturnStatus,
	ReportGenerationStatus
} from "../../enums/research";


import "../../Common_Components/Components/MultiselectDropdown/MultiselectDropdown.scss";
import { toast } from "react-toastify";
import { AbortableResponse } from "../../Common_Components/Components/Interceptor";
import ReturnFeeReversalModal, { ReturnFeeReversalModalAction, ReturnFeeReversalModalProps, ReturnFeeReversalModalState } from "../Shared_Components/ReturnFeeReversalModal/ReturnFeeReversalModal";
import { TransactionReducer } from "../../Common_Components/Utilities/TransactionReducer";
import { TransactionClass } from "../../classes/Transaction";
import { FormState } from "SearchState";
import { useState } from "react";
import { ReturnsTransactionTable } from "../../Common_Components/Table/Returns/ReturnsResearchTable";
import { ReturnsSearchForm } from "./ReturnsSearchForm";
import { ReturnsSearchFormState } from "./ReturnsSearchReducer";
import { FailureToast } from "../../Common_Components/Components/Toasts";
import { ResearchResponse } from "../../Refund_Portal/Research/Refund.types";

export interface ReturnsResearchState {
	display_results: boolean;

	data_reversal_modal: Transaction;
	reversal_modal_readonly: boolean;

	search_query_payment_amount_comparator: string;
	search_query_statuses: EFTReturnStatus[];
	search_query: string;

	sort_field: string;
	sort_order: string;

	search_form: FormState;
}

function Returns_Research(): React.ReactElement {
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;
	const initial_state: ReturnsResearchState = {
		display_results: false,

		data_reversal_modal: undefined as Transaction,
		reversal_modal_readonly: false,

		search_query_payment_amount_comparator: "Equals",
		search_query_statuses: [],
		search_query: "",

		sort_field: "",
		sort_order: "",

		search_form: {
			amount: {
				display_name: "amount",
				value: "",
				classNameArr: [],
				errors: [],
				regex: "^[0-9]*([.][0-9]{2})?$",
				focus: false
			},
			amount_to: {
				display_name: "amount",
				value: "",
				classNameArr: [],
				errors: [],
				regex: "^[0-9][0-9]*([.][0-9]{2})?$",
				focus: false
			},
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
			last4: {
				display_name: "last four (4) digits of the credit card",
				value: "",
				classNameArr: [],
				errors: [],
				regex: "^[0-9]{4}$",
				focus: false
			},
			sequence_number: {
				display_name: "return sequence number",
				value: "",
				classNameArr: [],
				errors: [],
				regex: "^[0-9]+$",
				focus: false
			}
		}
	};

	// this is only used to re-render the Failed/Pending State multiselect field
	const [resetCount, setResetCount] = useState(0);

	const [state, set_state] = React.useState(initial_state);
	const [displayReversalModal, setDisplayReversalModal] = React.useState(false);

	const [results, resultsDespatch] = TransactionReducer<Transaction>();
	const [moreResultsAreAvailable, setMoreResultsAreAvailable] = useState(false);
	function exportReturnResults(event: React.MouseEvent<HTMLButtonElement>): void {
		const target = event.currentTarget;

		if (target instanceof HTMLButtonElement) {
			target.classList.add("in-progress");
		}

		function resolve(): void {
			target.classList.remove("in-progress");
		}

		let searchIdentifier: string = null;

		// start report generation
		fetch(`${BASE_URI}/api/returns/export/generate${state.search_query}`)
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
				if (!data) {
					alert("Failed to begin report generation. Please report this.");
					resolve();
					return;
				} else {
					searchIdentifier = data;
								
					// poll for report generation
					if (searchIdentifier != null) {
						const pollingInterval = setInterval(() => {
							fetch(`${BASE_URI}/api/returns/export/status?searchIdentifier=${encodeURIComponent(searchIdentifier)}`)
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
									if (data == ReportGenerationStatus.COMPLETED) {
										
										window.location.href = `${BASE_URI}/api/returns/export?searchIdentifier=${encodeURIComponent(searchIdentifier)}`;

										clearInterval(pollingInterval);
										resolve();
									}
								})
								.catch((error: Error) => {
									console.error("Unable to poll returns search results report generation:", error);
								});
						}, 500);
					} else {
						toast.error(
							<div className="toast-format">
								<Icon name="ki-caution-circle"/> <span>Error!</span>
								<div>Unable to start returns search results report generation.</div>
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
				console.error("Unable to start returns search results report generation:", error);

				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to start returns search results report generation.</div>
					</div>
					, {
						autoClose: 5000
					}
				);

				resolve();
				return;
			});
	}
	
	function do_search(formData: ReturnsSearchFormState): void {
		if( formData.internal.allowed ){
			const search_form = formData.data;

			const modified_state = { ...state };

			const date_range_to = search_form.toDate.value
				? new Date(search_form.toDate.value)
					.toISOString()
					.replace(/T.*/, "")
				: "";

			const date_range_from = search_form.fromDate.value
				? new Date(search_form.fromDate.value)
					.toISOString()
					.replace(/T.*/, "")
				: "";

			const sps_trans_id = search_form.spsTransId.value;

			const statuses = formData.internal.search_query_statuses.value !== "" ? formData.internal.search_query_statuses.value.split(",") : [];

			if(Object.keys(search_form.div_id.value).length != 0){
				const validDivs = [...siteConfig.general.activeDivisionIds, ...siteConfig.general.restrictedDivisionIds];

				if(!validDivs.includes(search_form.div_id.value)){
					alert("This division is not a part of the selected organization");
					return;
				}
			} 

			const reason = (document.getElementById("returnReasons") as HTMLSelectElement).value;

			const div_id_encoded = encodeURIComponent(search_form.div_id.value.trim());
			const ban_encoded = encodeURIComponent(search_form.ban.value.trim());
			const date_range_created_to_encoded = encodeURIComponent(date_range_to.trim());
			const date_range_created_from_encoded = encodeURIComponent(date_range_from.trim());
			const amount_encoded = encodeURIComponent(search_form.amount.value.trim());
			const amount_comparison_encoded = encodeURIComponent(search_form.search_query_payment_amount_comparator.value.trim());
			const amount_to_encoded = encodeURIComponent(search_form.amount_to.value).trim();
			const last4_encoded = encodeURIComponent(search_form.last4.value.trim());
			const sps_trans_id_encoded = encodeURIComponent(sps_trans_id.trim());
			const statuses_encoded = statuses.reduce((statuses: string[], value) => {
				statuses.push(encodeURIComponent(value));
				return statuses;
			}, [] );
			const reason_encoded = encodeURIComponent(reason);

			modified_state.display_results = false;
			set_state(modified_state);

			document.getElementById("search-results-area").classList.add("show");

			let search_query = "";
			let search_path: RequestInfo;
			if (IS_DEV_MODE === "true") {
				search_path = BASE_URI + "/public/returns-research.json";
			} else {
				search_path = BASE_URI + "/api/returns";
			}

			search_query +=
			"?div_id=" + div_id_encoded +
			"&ban=" + ban_encoded +
			"&date_range_created_to=" + date_range_created_to_encoded +
			"&date_range_created_from=" + date_range_created_from_encoded +
			"&amount=" + amount_encoded +
			"&amount_comparison=" + amount_comparison_encoded +
			"&amount_to=" + amount_to_encoded +
			"&last4=" + last4_encoded +
			"&sps_trans_id=" + sps_trans_id_encoded +
			"&reason=" + reason_encoded;

			statuses_encoded.forEach((value: string) => {
				search_query += "&status=" + value;
			});

			fetch(search_path + search_query)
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
					const {records: body, moreRecordsAreAvailable} = data?.body as ResearchResponse<Transaction> ?? {records:null,moreRecordsAreAvailable:false}
					setMoreResultsAreAvailable(moreRecordsAreAvailable);

					resultsDespatch({
						type: "updateAll",
						payload: body
					});

					const modified_state = { ...state };
					modified_state.display_results = true;
					modified_state.search_query = search_query;
					set_state(modified_state);
				}).catch((error) => {
					console.error("Unable to get Returns", error);

					FailureToast("Unable to get returns due to a server error.", 4000);

					const modified_state = { ...state };
					modified_state.display_results = true;
					set_state(modified_state);

					resultsDespatch({
						type: "updateAll",
						payload: []
					});
				});
		}
	}

	function close_reversal_modal(modified_state?: ReturnsResearchState): Promise<boolean> {
		if (modified_state) {
			modified_state = { ... state };
			set_state(modified_state); // trigger the modal
		}

		setDisplayReversalModal(false);

		return new Promise<boolean>((resolve) => {
			resolve(true);
		});
	}

	function launch_reversal_modal(transaction: Transaction, readOnly?: boolean): void {
		const modified_state = { ... state };
		modified_state.data_reversal_modal = transaction;
		
		if (readOnly) {
			modified_state.reversal_modal_readonly = readOnly;
		} else {
			modified_state.reversal_modal_readonly = false;
		}

		setDisplayReversalModal(true); // trigger the modal
		set_state(modified_state);
	}

	function handle_reversal_submission(_event: React.MouseEvent, _state: ReturnFeeReversalModalState, transaction: Transaction, _props: ReturnFeeReversalModalProps, notes: string): Promise<boolean> {	
		return new Promise<boolean>((resolve) => {
			
			const reversal: Reversal = {
				notes: notes
			};

			const payment_info: ElectronicFundsTransfer = transaction.paymentTransaction.payment.paymentMethodInfo as ElectronicFundsTransfer;

			fetch(`${BASE_URI}/api/returns/${payment_info.return.returnId}/fee/reverse`,
				{
					method: "POST",
					headers: {
						"Content-Type": "application/json"
					},
					body: JSON.stringify(reversal)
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
				.then((data) => {
					if (data) {
						const transaction_index = results.transactions.findIndex(s => s.paymentTransaction.cpsTransId == transaction.paymentTransaction.cpsTransId);
						
						const newTransaction = new TransactionClass(results.transactions[transaction_index]);

						resultsDespatch({
							type: "update",
							index: transaction_index,
							payload: newTransaction.add_return_fee_reversal(data).get_transaction()
						});

						close_reversal_modal();

						toast.success(
							<div className="toast-format">
								<Icon name="ki-checkmark" /> <span>Success!</span>
								<div>Return fee reversal submitted.</div>
							</div>
							, {
								autoClose: 2000
							}
						);
						resolve(true);
					}
				})
				.catch((error) => {
					console.error("Unable to get submit reversal:", error);
					toast.error(
						<div className="toast-format">
							<Icon name="ki-caution-circle"/> <span>Error!</span>
							<div>Unable to submit reversal.</div>
						</div>
						, {
							autoClose: 10000
						}
					);
					resolve(false);
				});
			
		});
	}

	const return_fee_reversal_modal_actions: ReturnFeeReversalModalAction[] = [];

	return_fee_reversal_modal_actions.push({
		name: "Cancel-Reversal",
		text: "Cancel",
		colour: "secondary",
		action: close_reversal_modal
	});
	
	return_fee_reversal_modal_actions.push({
		name: "Submit-Reversal",
		text: "Submit",
		colour: "primary",
		action: handle_reversal_submission
	});

	return (
		<ContentContainer>
			<div>
				<Container fluid={true}>
					<h2>Search for returns</h2>
					<hr />

					<ReturnsSearchForm
						onSubmit={do_search}
					/>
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
						(results.transactions && results.transactions.length > 0 ?
							<>
								<button className="btn btn-secondary mb-2" onClick={exportReturnResults}>Export</button>
								<ReturnsTransactionTable
									transactions={results.transactions}
									launchReversalModal={launch_reversal_modal}
								/>
							</>
							: <em>No results found.</em>)
						: <div className="loader">Loading...</div>
				}
			</div>

			<ReturnFeeReversalModal
				transaction={state.data_reversal_modal && state.data_reversal_modal || null}
				show={displayReversalModal}
				
				readOnly={state.reversal_modal_readonly}

				onHide={close_reversal_modal}
				actions={return_fee_reversal_modal_actions}
			/>

		</ContentContainer>
	);
}
export default Returns_Research;
