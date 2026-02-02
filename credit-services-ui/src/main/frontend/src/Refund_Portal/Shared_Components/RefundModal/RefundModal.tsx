import * as React from "react";
import {MouseEvent, useEffect, useState} from "react";

import HandleException from "./HandleException/HandleException";
import HandlePendingApproval from "./HandlePendingApproval/HandlePendingApproval";

import {PaymentExceptionsStatus, RefundReasonCode, ReversalReasonCode, ReversalStatus,} from "../../../enums/research";
import {Button, Col, Modal, Row, Tab, Tabs,} from "react-bootstrap";

import Attachments from "../Attachments/Attachments";
import Logs from "../Logs/Logs";
import LogsAttachmentsProvider, {LogsAttachments,} from "../LogsAttachmentsProvider";

import {useDispatch, useSelector} from "react-redux";
import {SiteState} from "../../../Store/Store";
import {PaymentMethodDetails} from "./PaymentMethodDetails";
import {RefundAllocations} from "./RefundAllocations";
import {RefundModalFormReducer, RefundModalFormState} from "./RefundModalFormReducer";
import {useAuthDataContext} from "../../../Common_Components/Authentication/AuthDataProvider";
import CreditServicesGlobals from "../../../interfaces/global";
import SiteConfigHandler from "../../../Common_Components/SiteConfig/SiteConfigHandler";
import {useSiteConfigContext} from "../../../Common_Components/SiteConfig/SiteConfigProvider";
import {RefundAllocationOnChangeFn, RefundModalHandlers,} from "../../Research/Refund.types";
import {setDisplayRefundModal} from "../../../Store/RefundModalReducer";
import {Refund, Reversal, Transaction} from "research";
import {RegularRefundHistoryDisplay} from "./RefundComponents/RegularRefundHistoryDisplay";
import {ReversalRefundHistoryDisplay} from "./ReversalComponents/ReversalRefundHistoryDisplay";
import {RegularRefundGeneralInfoDisplay} from "./RefundComponents/RegularRefundGeneralInfoDisplay";
import {ReversalRefundGeneralInfoDisplay} from "./ReversalComponents/ReversalRefundGeneralInfoDisplay";
import {RefundReasonCodeAndNotes} from "./RefundComponents/RefundReasonCodeAndNotes";
import {ReversalReasonCodeAndNotes} from "./ReversalComponents/ReversalReasonCodeAndNotes";
import {getSelectedRefundTotalAmount} from "./RefundModalSubComponents/RefundModalUtilities";

export type SubmitHandlerFn = (e: MouseEvent, refundModalState: RefundModalFormState, transaction: Transaction, refund: Refund, isReversal: boolean, reversalObj: Reversal, user: CreditServicesGlobals.User) => Promise<boolean>;

export interface RefundModalProps {
	submitHandler?: SubmitHandlerFn;
}

function RefundModal(
	props: RefundModalProps
): React.ReactElement {
	const refundModalData = useSelector((state: SiteState) => state.refundModalData);
	const dispatch = useDispatch();
	const [refundModalState, refundModalDispatch] = RefundModalFormReducer();

	const {auth_data} = useAuthDataContext();
	const auth: CreditServicesGlobals.User = auth_data.get_user;

	const siteConfigHandler: SiteConfigHandler = useSiteConfigContext();
	const siteConfig = siteConfigHandler.get_site_config;

	const [displayActionButton, setDisplayActionButton] = useState(false);
	const [actionText, setActionText] = useState("");
	const [submitBtnVariant, setSubmitBtnVariant] = useState("primary");

	const refund = refundModalData.refund;
	const isArchive = refundModalData.isArchive;

	useEffect( () => {
		if( refundModalData.transaction ){
			refundModalDispatch({
				type: "initializeForm",
				payload: {
					allocations: refundModalData.transaction.paymentTransaction.allocations,
					readOnly: refundModalData.readOnly
				}
			});
		}
		// eslint-disable-next-line react-hooks/exhaustive-deps
	}, [refundModalData.transaction]);

	useEffect( () => {
		if( refundModalState.total_refund_selected_amount ){
			if( refundModalData.readOnly ){
				if(
					refundModalData.handlerRefundModal
					&& refund
					&& (refund.status !== PaymentExceptionsStatus.COMPLETE || refundModalData.reversal)
					&& ((
							(getSelectedRefundTotalAmount(refundModalState.total_refund_selected_amount) >= siteConfig.refunds.approvalThreshold)
						&& refundModalData.handlerRefundModal === RefundModalHandlers.PENDING_APPROVAL
						&& auth.permissions.includes("credit-services.refunds.handle-approval")
						&& ((refund.assignedTo.ID !== auth.ID) || (auth.canApproveOwnRefund))
						//Users can only approve their own refund if this permission is set in one of the LOWER environments (local, dev, sit, qa)
					) || (
						refundModalData.handlerRefundModal == RefundModalHandlers.EXCEPTION
					))
				){
					setDisplayActionButton(true);
					setActionText("Save");
					setSubmitBtnVariant("primary");
				}else{
					setDisplayActionButton( false );
				}
			}else if( refundModalState.approvalRequired || (refund != null && refund.status === PaymentExceptionsStatus.PENDING_APPROVAL) || 
			(refundModalData.reversal && refundModalData.reversalObj?.status === ReversalStatus.PENDING_APPROVAL) ){
				setDisplayActionButton(true);
				setActionText("Submit for Approval");
				setSubmitBtnVariant("warning");
			}else{
				setDisplayActionButton(true);
				setActionText("Submit");
				setSubmitBtnVariant("primary");
			}
		}
	}, [refundModalData.readOnly, refundModalState.approvalRequired, refundModalState.total_refund_selected_amount, refundModalData.handlerRefundModal, siteConfig.refunds.approvalThreshold, refund, auth.roles, auth.permissions, auth.ID]);

	function modal_hide_handler(): void {
		refundModalDispatch({type: "reset"});
		dispatch(setDisplayRefundModal({display: false}));
		// TODO: follow up modal
	}

	function onNotesUpdateHandler(notes: string): void{
		refundModalDispatch({
			type: "updateNotes",
			payload: notes,
		});
	}

	if (refundModalData.transaction === undefined) {
		return (
			<></>
		);
	}

	const allocationChangeHandler: RefundAllocationOnChangeFn = (billingId: string, amount: number, isValid: boolean, approvalRequired: boolean): void => {
		refundModalDispatch({
			type: "updateAllocation",
			payload: {
				billingId,
				amount,
				areAllocationsValid: isValid,
				approvalRequired
			}
		});
	};

	return (
		<Modal show={refundModalData.display} onHide={modal_hide_handler}>
			<Modal.Header closeButton>
				<Modal.Title>
					<span>
						{refundModalData.reversal ? (
							<span>Refund Reversal</span>
						) : refundModalData.readOnly ? (
							(refund?.refundRequestId && <span>View Refund</span>) || (
								<span>View Transaction</span>
							)
						) : (
							<span>Create Refund Request</span>
						)}
					</span>
				</Modal.Title>
			</Modal.Header>

			<Modal.Body className="refund-modal-body-container">
				<div className="refund-modal-body">
					<LogsAttachmentsProvider
						onChangeCallback={(value: LogsAttachments): void =>
							refundModalDispatch({
								type: "updateLogsAttachments",
								payload: value,
							})
						}
					>
						<Tabs defaultActiveKey="refund" id="refund-modal-tabs">
							<Tab
								eventKey="refund"
								title={refundModalData.reversal ? "Reversal" : "Refund"}
								className="refund-modal-tab"
							>
								<Row>
									<Col className="hide-overflow">
										<h4>General Info</h4>

										{
											refundModalData.reversal
												? <ReversalRefundGeneralInfoDisplay />
												: <RegularRefundGeneralInfoDisplay />
										}
									</Col>
									<Col className="hide-overflow">
										<h4>Refund History</h4>

										{refundModalData.reversal ? (
											<ReversalRefundHistoryDisplay />
										) : (
											<RegularRefundHistoryDisplay />
										)}
									</Col>
								</Row>

								<hr />

								<Row>
									<Col className="hide-overflow">
										<RefundAllocations
											onChange={allocationChangeHandler}
											readOnly={refundModalData.readOnly}
										/>
									</Col>
									<Col className="hide-overflow">
										<PaymentMethodDetails />
									</Col>
								</Row>

								{refundModalData.readOnly && !refund?.refundRequestId ? (
									""
								) : !refundModalData.reversal ? (
									<RefundReasonCodeAndNotes
										onReasonCodeChange={(
											refundReason: RefundReasonCode
										): void => {
											refundModalDispatch({
												type: "updateReasonCode",
												payload: refundReason,
											});
										}}
										onNotesChange={onNotesUpdateHandler}
									/>
								) : (
									<ReversalReasonCodeAndNotes
										onReasonCodeChange={(
											reversalReason: ReversalReasonCode
										): void => {
											refundModalDispatch({
												type: "updateReasonCode",
												payload: reversalReason,
											});
										}}
										onNotesChange={onNotesUpdateHandler}
									/>
								)}

								{refundModalData.handlerRefundModal ===
								RefundModalHandlers.PENDING_APPROVAL ? (
									<HandlePendingApproval refund={refund} />
								) : (
									""
								)}

								{refundModalData.handlerRefundModal ===
								RefundModalHandlers.EXCEPTION ? (
									<HandleException
										exception={refund && refund.exceptions?.slice(-1).pop()}
									/>
								) : (
									""
								)}
							</Tab>
							{!isArchive && <Tab eventKey="logs" title="Logs" className="refund-modal-tab">
								<Logs
									readOnly={refundModalData.readOnly || refundModalData.reversal}
									transaction_id={
										refundModalData.transaction.paymentTransaction.cpsTransId
									}
									refund_request_id={refund?.refundRequestId}
								/>
							</Tab>}
							{!isArchive && <Tab
								eventKey="attachments"
								title="Attachments"
								className="refund-modal-tab"
							>
								<Attachments
									readOnly={refundModalData.readOnly}
									transaction_id={
										refundModalData.transaction.paymentTransaction.cpsTransId
									}
									refund_request_id={refund?.refundRequestId}
								/>
							</Tab>}
						</Tabs>
					</LogsAttachmentsProvider>
				</div>
			</Modal.Body>

			<Modal.Footer>
				{displayActionButton ? (
					<>
						<Button
							className="Cancel-Refund"
							size="sm"
							variant="secondary"
							onClick={(): void => {
								const confirmation = window.confirm(
									"Are you sure you want to cancel?"
								);

								if (confirmation) {
									modal_hide_handler();
								}
							}}
						>
							Cancel
						</Button>
						<Button
							className="refund-action-button"
							size="sm"
							variant={submitBtnVariant}
							onClick={async (
								e: React.MouseEvent<HTMLButtonElement>
							): Promise<void> => {
								try{
									const hide = await props.submitHandler(
										e,
										refundModalState,
										refundModalData.transaction,
										refund,
										refundModalData.reversal,
										refundModalData.reversalObj,
										auth
									);

									if( hide ){
										modal_hide_handler();
									}
								// eslint-disable-next-line no-empty
								}catch(_e){}
							}}
						>
							{actionText}
						</Button>
					</>
				) : (
					<></>
				)}
			</Modal.Footer>
		</Modal>
	);
}
export default RefundModal;
