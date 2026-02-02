import * as React from "react";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";

import {Button, Container, Nav} from "react-bootstrap";

import ReturnModal, { ReturnModalAction, ReturnModalProps, ReturnModalHandlers, ReturnModalState } from "../Shared_Components/ReturnModal/ReturnModal";

import { Transaction, APIResponseContainer, ElectronicFundsTransfer } from "research";
import { Link } from "react-router-dom";

import CreditServicesGlobals from "../../interfaces/global";

import { toast } from "react-toastify";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";

import { useAuthDataContext } from "../../Common_Components/Authentication/AuthDataProvider";
import AuthenticationHandler from "../../Common_Components/Authentication/AuthenticationHandler";

import inline_spinner from "!!raw-loader!../../Common_Components/Shared_Page_Parts/Assets/Images/rings.svg";
import { AbortableResponse } from "../../Common_Components/Components/Interceptor";
import { TransactionReducer } from "../../Common_Components/Utilities/TransactionReducer";
import {useEffect} from "react";
import {
	ReturnExceptionsMassAdjustmentModal
} from "../Shared_Components/ReturnModal/ReturnExceptionsMassAdjustmentModal";
import {ReturnsMassAdjustmentReducer} from "../../Common_Components/Utilities/ReturnsMassAdjustmentReducer";
import {ExceptionStatus} from "../../Refund_Portal/Refunds_Exceptions";
import {
	HandleReturnExceptionsSave,
	HandleReturnExceptionsTableModalSave,
} from "./ReturnsExceptionHandler";
import {FailureToast, SuccessToast} from "../../Common_Components/Components/Toasts";
import SiteConfigHandler, {SiteConfig} from "../../Common_Components/SiteConfig/SiteConfigHandler";
import {useSiteConfigContext} from "../../Common_Components/SiteConfig/SiteConfigProvider";
import { ReturnsExceptionsTable } from "../../Common_Components/Table/Returns/ReturnsExceptionsTable";

function Returns_Exceptions(_props: CreditServicesGlobals.PageProps<void>): JSX.Element {
	const site_config_data: SiteConfigHandler = useSiteConfigContext();
	const site_config: SiteConfig = site_config_data.get_site_config;

	const [state, set_state] = React.useState({
		display_results: false,

		display_return_modal: false,
		data_return_modal: null as Transaction,
		readonly_return_modal: false,
		handler_return_modal: null as ReturnModalHandlers,
		handler_refund_id_modal: "",

		display_results_set: "UNHANDLED" as ExceptionStatus
	});

	const [results, resultsDispatch] = TransactionReducer<Transaction>();
	const [transIdsForMassApproval, setTransIdsForMassApproval] = React.useState<{[key: string]: boolean}>({});

	const [returnsMassAdjustmentState, returnsMassAdjustmentDispatch] = ReturnsMassAdjustmentReducer();
	/**
	 * Get all checked returns for mass selection
	 */
	function getMassSelectedRows(): string[] {
		const checkboxes: HTMLElement[] = [...document.querySelectorAll("input.mass-return-checkbox:checked")] as HTMLElement[];
		return checkboxes.map(checkbox => checkbox.dataset.returnSpsTransId);
	}

	/**
	 * Resets all the checkboxes and will disable the dropdown selector.
	 */
	function resetReturnsMassAdjustmentState(): void {
		const checkboxes: HTMLElement[] = [...document.querySelectorAll("input.mass-return-checkbox:checked")] as HTMLElement[];

		checkboxes.forEach((checkbox) => {
			(checkbox as HTMLInputElement).checked = false;
		});

		setTransIdsForMassApproval({});
	}

	useEffect(() => {
		resetReturnsMassAdjustmentState();
	}, [state.display_results_set]);

	async function processMassAdjustReturns(comments: string): Promise<void> {
		const successes: number[] = [];
		let failedCount = 0;

		for( const transId of returnsMassAdjustmentState.spsTransIdsForMassAdjustment ) {
			try {
				const transactionIndex = results.transactions.findIndex(s => s.paymentTransaction.cpsTransId == transId);
				const data = await HandleReturnExceptionsSave(
					results.transactions[transactionIndex],
					comments
				);

				successes.push(transactionIndex);

				console.debug(`EXCEPTION UPDATE RESPONSE FOR: ${transId}`, data);
			}catch (e) {
				console.error(`Unable to post exception update for: ${transId}`, e);
				failedCount++;
			}
		}

		if( failedCount > 0 ){
			FailureToast(`Unable to approve exception(s).  Failures: ${failedCount}/${returnsMassAdjustmentState.spsTransIdsForMassAdjustment.length}`);
		}

		if( successes.length > 0 ){
			resultsDispatch({
				type: "removeAll",
				indices: successes
			});
			SuccessToast(`Successfully handled ${successes.length}/${returnsMassAdjustmentState.spsTransIdsForMassAdjustment.length} exception updates`);
		}
	}

	function onMassSelectionChange(transactionId: string): void {
		setTransIdsForMassApproval(prev => {
			const newState = JSON.parse(JSON.stringify(prev));

			if( prev[transactionId] ){
				delete newState[transactionId];
			}else{
				newState[transactionId] = true;
			}

			return newState;
		});
	}

	function onCancelReturnsMassAdjustment(): void {
		console.log("CANCELLING MASS RETURNS OPERATIONS");
		returnsMassAdjustmentDispatch({
			showReturnsMassAdjustmentModal: false
		});
	}

	async function onConfirmReturnsMassAdjustment(comments: string): Promise<void> {
		if (comments.length === 0) {
			alert("You must enter some notes about how this exception was handled.");
		}else if( comments.length > site_config.returns.maxCommentLength ){
			alert("Your notes must be no more than 255 characters.");
		}else{
			console.log("PROCEEDING WIH MASS RETURNS OPERATIONS");
			console.log("Comments: ", comments, " for: ", returnsMassAdjustmentState.spsTransIdsForMassAdjustment);
			await processMassAdjustReturns(comments);
			resetReturnsMassAdjustmentState();
			returnsMassAdjustmentDispatch({
				showReturnsMassAdjustmentModal: false
			});
		}
	}

	const {auth_data} = useAuthDataContext();
	const auth: CreditServicesGlobals.User = auth_data.get_user;

	async function get_results(status = "UNHANDLED"): Promise<APIResponseContainer<Transaction[]>> {
		status = status.toLocaleUpperCase();

		let search_query;
		if (IS_DEV_MODE === "true") {
			search_query = `${BASE_URI}/public/returns-exceptions-${status}.json`;
		} else {
			search_query = `${BASE_URI}/api/returns/exceptions?status=${status}`;
		}

		const response = await fetch(
			search_query
		) as AbortableResponse;

		let results;

		if( !response.abort ) {
			if (response.ok) {
				results = await response.json();
			} else {
				throw new Error("Non-200 Response Code");
			}
		}
			
		return results;
	}

	React.useEffect(() => {
		get_results()
			.then((results) => {
				if (results) {
					const {body, ...pagination} = results;

					resultsDispatch({
						type: "updateAll",
						payload: body,
						pagination: pagination
					});

					const modified_state = { ... state };
					modified_state.display_results = true;
					set_state(modified_state);
				}
			})
			.catch((error) => {
				resultsDispatch({
					type: "updateAll",
					payload: [],
					pagination: null
				});

				const modified_state = { ... state };
				modified_state.display_results = true;
				set_state(modified_state);

				console.error("Unable to get returns exceptions:", error);
				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to get returns exceptions.</div>
					</div>
					, {
						autoClose: 5000
					}
				);
			});
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, []);

	function close_return_modal(): Promise<boolean> {
		const modified_state = { ... state };
		modified_state.display_return_modal = false;
		set_state(modified_state);
		return new Promise<boolean>((resolve, reject) => {
			resolve(true);
		});
	}

	function launch_return_modal(transaction: Transaction): void {
		const EFT = transaction.paymentTransaction.payment.paymentMethodInfo as ElectronicFundsTransfer;
		const eftreturn = EFT.return;
		const exception = eftreturn.exception;

		const modified_state = { ... state };
		modified_state.display_return_modal = true;
		modified_state.data_return_modal = transaction;
		modified_state.readonly_return_modal = exception.handled;
		modified_state.handler_return_modal = ReturnModalHandlers.EXCEPTION;

		set_state(modified_state); // trigger the modal
	}

	function canHandleReturnExceptions(): boolean {
		return auth.permissions.includes("credit-services.returns.handle-exception");
	}

	function handle_modal_save(event: React.FormEvent<HTMLButtonElement>, modal_state: ReturnModalState, transaction: Transaction, modal_props: ReturnModalProps): Promise<boolean> {
		if (!(event.target instanceof HTMLButtonElement)) {
			return;
		}

		const target: HTMLButtonElement = event.target as HTMLButtonElement;

		if (target.children.length > 0) {
			if (target.children[0] instanceof SVGSVGElement) {
				if (target.children[0].outerHTML === inline_spinner) {
					// submission already in progress
					return;
				}
			}
		}

		// make the button show a spinner
		const original_target_inner_html = target.innerHTML;
		target.innerHTML = inline_spinner; // this is inline so that the CSS can change the stroke colour
		target.classList.add("submitting");

		return new Promise<boolean>((resolve, _reject) => {
			HandleReturnExceptionsTableModalSave(state, modal_state, transaction, modal_props, site_config.returns.maxCommentLength)
				.then(
					state => {

						const transaction_index = results.transactions.findIndex(s => s.paymentTransaction.cpsTransId == transaction.paymentTransaction.cpsTransId);

						if( getMassSelectedRows().find( transId =>  transId === results.transactions[transaction_index].paymentTransaction.cpsTransId) ){
							onMassSelectionChange(results.transactions[transaction_index].paymentTransaction.cpsTransId);
						}

						resultsDispatch({
							type: "remove",
							index: transaction_index
						});

						set_state(state);
						target.innerHTML = original_target_inner_html;
						target.classList.remove("submitting");
						
						toast.success(
							<div className="toast-format">
								<Icon name="ki-checkmark" /> <span>Success!</span>
								<div>Return exception successfully handled.</div>
							</div>
							, {
								autoClose: 3000
							}
						);

						resolve(true);
					},
					_error => {
						target.innerHTML = original_target_inner_html;
						target.classList.remove("submitting");
						resolve(false);
					}
				);
		});
	}

	const return_modal_actions: ReturnModalAction[] = [];

	return_modal_actions.push({
		name: "Close-Modal",
		text: "Close",
		colour: "secondary",
		action: close_return_modal
	});
	
	return_modal_actions.push({
		name: "Approve-Return-Exception",
		text: "Approve",
		colour: "primary",
		show: canHandleReturnExceptions,
		action: handle_modal_save
	});

	async function nav_select_handler(selected: ExceptionStatus): Promise<void> {
		const modified_state = { ... state };
		modified_state.display_results = false;
		modified_state.display_results_set = selected;

		set_state(modified_state);

		try {
			const results = await get_results(selected);
			const {body, ...pagination} = results;

			resultsDispatch({
				type: "updateAll",
				payload: body,
				pagination: pagination
			});

			modified_state.display_results = true;
			set_state({...modified_state});
		}catch(error) {
			console.log(error);
			resultsDispatch({
				type: "updateAll",
				payload: [],
				pagination: null
			});

			modified_state.display_results = true;
			set_state({...modified_state});

			console.error("Unable to get returns exceptions:", error);
			toast.error(
				<div className="toast-format">
					<Icon name="ki-caution-circle"/> <span>Error!</span>
					<div>Unable to get returns exceptions.</div>
				</div>
				, {
					autoClose: 5000
				}
			);
		}
	}

	return (
		<>
			<ReturnExceptionsMassAdjustmentModal
				show={returnsMassAdjustmentState.showReturnsMassAdjustmentModal}
				cancellationHandler={onCancelReturnsMassAdjustment}
				confirmationHandler={onConfirmReturnsMassAdjustment}
				maxCommentLength={site_config.returns.maxCommentLength}
			/>

			<ContentContainer>
				<Container fluid={true}>
					<h2 className="d-inline-flex exceptions-title mr-5">Exceptions</h2>

					<Link
						className="btn btn-primary mb-2"
						to={`${BASE_URI}/api/returns/exceptions/export`}
						target="_blank"
						download>
						Export
					</Link>

					<hr />

					<Nav variant="tabs" defaultActiveKey="UNHANDLED" onSelect={nav_select_handler}>
						<Nav.Item>
							<Nav.Link eventKey="UNHANDLED">Unhandled</Nav.Link>
						</Nav.Item>
						<Nav.Item>
							<Nav.Link eventKey="HANDLED">Handled</Nav.Link>
						</Nav.Item>
						<Nav.Item>
							<Nav.Link eventKey="ALL">All</Nav.Link>
						</Nav.Item>
					</Nav>

					<div className="mt-5">
						{
							state.display_results == true ?
								(results && results.transactions && results.transactions.length > 0 ?
									<>
										{
											canHandleReturnExceptions() && state.display_results_set !== ExceptionStatus.HANDLED ?
												<Button
													className="mb-1"
													size="sm"
													onClick={(): void => {
														returnsMassAdjustmentDispatch({
															showReturnsMassAdjustmentModal: true,
															spsTransIdsForMassAdjustment: getMassSelectedRows(),
														});
													}}

													disabled={Object.keys(transIdsForMassApproval).length === 0}
												>Approve all selected?
												</Button>
												: <></>
										}
										<ReturnsExceptionsTable
											transactions={results.transactions}
											launchReturnsModal={launch_return_modal}
											isSupervisor={canHandleReturnExceptions()}
											massSelectChangeHandler={onMassSelectionChange}
											transIdsForMassApproval={Object.keys(transIdsForMassApproval)}
										/>
									</>
									: <em>No results found.</em>
								)
								: <div className="loader">Loading...</div>
						}
					</div>
				</Container>
			</ContentContainer>

			<ReturnModal
				transaction={state.data_return_modal && state.data_return_modal || null}
				show={state.display_return_modal}
				readOnly={
					(!auth.permissions.includes("credit-services.returns.handle-exception"))
					||
					state.data_return_modal && (state.data_return_modal.paymentTransaction.payment.paymentMethodInfo as ElectronicFundsTransfer).return.exception.handled
				}

				handle={state.handler_return_modal}

				onHide={close_return_modal}
				actions={return_modal_actions}
				maxCommentLength={site_config.returns.maxCommentLength}
			/>
		</>
	);
}
export default Returns_Exceptions;