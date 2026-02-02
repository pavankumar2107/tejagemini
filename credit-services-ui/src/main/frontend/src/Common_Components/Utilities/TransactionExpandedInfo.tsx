import * as React from "react";
import { Alert, Badge, Button } from "react-bootstrap";
import {
	Transaction,
	CreditCard,
	Allocation,
	ElectronicFundsTransfer,
	CreditCardChargeback,
	MisappliedPaymentRequest
} from "research";
import { CreditCardExpiry } from "../../classes/common";
import {
	PaymentMethod,
	PaymentExceptionsStatus,
	ChargebackEventType,
	PaymentDepositType,
	ReversalStatus,
	ChargebackResult,
	ArchivedTransactionStatus,
	CompleteReversalStatuses,
} from "../../enums/research";
import { RefundStatusColours } from "../../enums/research-enum-helper";
import { ChargebackClass } from "../../classes/Chargeback";
import { SiteConfig } from "../SiteConfig/SiteConfigHandler";
import AllocationUtil from "../../classes/AllocationUtil";
import { resolveBillerInstanceId } from "./AllocationHelper";
import { CopyableText } from "./CopyableText";
import { RefundModalLauncher } from "../Actions/RefundModalLauncher";
import { PermissionCheck, useAuthDataContext } from "../Authentication/AuthDataProvider";
import CreditServicesGlobals from "../../interfaces/global";
import {
	refundTotalReversedAmount
} from "../../Refund_Portal/Shared_Components/RefundModal/RefundModalSubComponents/RefundModalUtilities";
import { SearchPageType } from "../../Refund_Portal/Shared_Components/Search/SearchSwapButtons";
import {PaymentOriginModal} from "../../Refund_Portal/Shared_Components/PaymentOriginModal/PaymentOriginModal";
import {useSiteConfigContext} from "../SiteConfig/SiteConfigProvider";
import {useHistory} from "react-router-dom";

interface ConvertTransactionProps {
	row: Transaction;
	spsTransId?: string;
	siteConfig?: SiteConfig;
	isArchive?: boolean;
	chargebackSequenceNumber?: string;
	hasPaymentExceptionRetrievalErrors?: boolean;
	retrievalErrors?: Error[];
	canReverseRefund?: boolean;
	searchPageType?: SearchPageType;
}

export function ConvertTransaction(props: ConvertTransactionProps): JSX.Element {
	const {auth_data} = useAuthDataContext();
	const auth: CreditServicesGlobals.User = auth_data.get_user;

	const { row, spsTransId, siteConfig, isArchive, chargebackSequenceNumber, hasPaymentExceptionRetrievalErrors, retrievalErrors, searchPageType } = props;
	const paymentOrigin = row?.paymentTransaction?.paymentOrigin;
	const hasPaymentOrigin =  paymentOrigin != null ? Object.keys(paymentOrigin??[]).length !== 0 : false;

	const [showPaymentOriginModal, setShowPaymentOriginInfo] = React.useState(false);
	const isTransactionExternal = (row.paymentTransaction.payment.channel === "XSTOREPOS") || (row.paymentTransaction.payment.channel === "SPSXSTORE");
	const featureFlagEnabled = siteConfig === null ? useSiteConfigContext().get_site_config.general.featureFlag : siteConfig.general.featureFlag;
	const history = useHistory();

	const onPaymentOriginModalClose = () => setShowPaymentOriginInfo(false);
	const onPaymentOriginModalOpen = () => setShowPaymentOriginInfo(true);

	function viewRelatedPayments(transaction: Transaction): void {
		console.debug("Viewing related payments for:", transaction.paymentTransaction.cpsTransId);
		if(featureFlagEnabled){
			history.push(`${BASE_URI.fixLocalBaseUri()}/related-payments-optimized/${transaction.paymentTransaction.cpsTransId}`);
		}
		else {
			window.open(`${BASE_URI.fixLocalBaseUri()}/related-payments/${transaction.paymentTransaction.cpsTransId}`, "_blank");
		}
	}

	function viewRelatedArchivedPayments(transaction: Transaction): void {
		console.debug("Viewing related archived payments for:", transaction.paymentTransaction.cpsTransId);

		var failed_pending : boolean = false;
		failed_pending = window.location.href.includes('research/incomplete') ? true : (window.location.href.includes('research/archived') ? false: (determineFailedPendingFlag()))

        window.open(
            `${BASE_URI.fixLocalBaseUri()}/archived/related-payments/${transaction.paymentTransaction.cpsTransId}?failed-pending=${failed_pending}`, "_blank");
	}

	function determineFailedPendingFlag() : boolean{
		const urlParams = new URLSearchParams(window.location.search)
    	const failed_pending_param = urlParams.get('failed-pending');

		return (failed_pending_param === 'true');
	}

	function negativeSign(amount: string): string{
		if(amount.includes("-")){
			return ""
		}
		else {
			return "-"
		}
	}

	function amountFormat(allocationAmount: number, totalMisappliedAmount: number): number{
		if(allocationAmount < 0){
			if(allocationAmount === totalMisappliedAmount){
				return 0
			}
			else{
				return allocationAmount;
			}
		}
		else {
			return allocationAmount;
		}
	}

	const successCode = "SUCCESS";
	const transaction_info: JSX.Element[] = []; // blue info section (cc auth, eft deposit)
	const transaction_adjustments: JSX.Element[] = []; // allocations and corresponding refunds and allocated chargebacks
	const misapplied_payment_info: JSX.Element[] = []; // misapplied allocations that are no longer on the payment
	const transactions_expanded: { // red section (withdrawals, unallocated chargebacks, auth reversals)
		original_allocation: JSX.Element[];
		refund_allocations: JSX.Element[];
		chargeback_allocations: JSX.Element[];
	}[] = [];

	let total_refunded = 0;

	let payment_info: CreditCard;
	if (row.paymentTransaction.payment.paymentMethodIdentifier == PaymentMethod.CC) {
		payment_info = row.paymentTransaction.payment.paymentMethodInfo as CreditCard;
	}

	let infoSection = <>
		{
				<Button className="btn btn-primary btn-sm" onClick={(): void => viewRelatedPayments(row)}>View Related Payments</Button>
		}
	</>;


	let paymentOriginSection = <>
		{
			hasPaymentOrigin &&
				<Button
					className="btn btn-primary btn-sm"
					style={{display: "block", marginTop: "5px"}}
					onClick={onPaymentOriginModalOpen}>
					Payment Origin Info
				</Button>

		}
	</>

	if(isArchive){
		if(!isTransactionExternal){
			infoSection = <>{<Button className="btn btn-primary btn-sm" onClick={(): void => viewRelatedArchivedPayments(row)}> View Related Payments</Button>}</>;
		}
		else {
			infoSection = <></>;
		}
	}

	for (const key in row.paymentTransaction.allocations) {
		let allocation_refunded = 0;
		const index = transactions_expanded.push({
			original_allocation: [] as JSX.Element[],
			refund_allocations: [] as JSX.Element[],
			chargeback_allocations: [] as JSX.Element[],
		}) - 1;

		const allocation = row.paymentTransaction.allocations[key];

		for (const key in row.refunds) {
			const refund = row.refunds[key];
			const refund_allocation = refund.allocations.find(obj => { return obj.ban === allocation.ban; });
			let amount_refunded_to_alloc;

			try {
				amount_refunded_to_alloc = refund_allocation.amount;
			} catch (error) {
				amount_refunded_to_alloc = null;
			}
			if (amount_refunded_to_alloc == 0 || amount_refunded_to_alloc == undefined) {
				continue;
			}

			if (amount_refunded_to_alloc && refund.status != PaymentExceptionsStatus.REJECTED && refund.status != PaymentExceptionsStatus.PENDING) {
				total_refunded += amount_refunded_to_alloc;
				allocation_refunded += amount_refunded_to_alloc;
			}

			transactions_expanded[index].refund_allocations.push(
				<tr key={`refund-${allocation.scDivId}-${allocation.ban}-${resolveBillerInstanceId(allocation.billerInstanceId, allocation)}-${index}-${key}`} className="refund-row" data-refund-id={refund.refundRequestId}>
					<td>Refund</td>
					<td>
						<div><small>Payment Exception ID:</small></div>
						<div>{refund.refundRequestId}</div>
						<div><small>Refund Transaction IDs:</small></div>
						<div></div>{refund?.refundAttempts?.map(s => s.refundTransactionId).join(", ")}
					</td>
					<td><small className="date">{new Date(refund.timestamp).toUTCDateTimeString()}</small></td>
					{
						amount_refunded_to_alloc ?
							<td>$-{amount_refunded_to_alloc.format_money()} (${Math.round(((
								allocation.amount -
								allocation_refunded
							) + Number.EPSILON) * 100) / 100})</td>
							:
							<td><Alert variant="danger"><p className="mb-0"><strong>Unknown refund amount!</strong></p><p>Mismatched allocations.</p></Alert></td>
					}
					<td className="info-field" colSpan={3}>

						<div className="refund-info-flex-container">
							<div className="refund-info mt-0">
								<div>
									<span>Request Type:</span> <pre className="mb-0">{refund.requestType && refund.requestType?.remove_underscores() || "UNKNOWN"}</pre>
								</div>
								<div>
									<span>Reason Code:</span> <pre className="mb-0"><Badge variant="secondary">{refund.reasonCode?.remove_underscores()}</Badge></pre>
								</div>
								<div>
									<span>Refund Status:</span> <pre className="mb-0"><Badge variant={Object(RefundStatusColours)[refund.status]}>{refund.status.remove_underscores()}</Badge></pre>
								</div>
								{
									refund.approver ?
										<div>
											<span>Approver:</span> <pre className="mb-0">{refund.approver.name.combined_name}</pre>
										</div>
										:
										""
								}
								{
									refund.status == PaymentExceptionsStatus.EXCEPTION && refund.exceptions?.length > 0 ?
										<div className="append-to-prev">
											<pre className="mb-0"><small>{refund.exceptions[refund.exceptions.length-1].refundExceptionMessage}</small></pre>
										</div>
										:
										""
								}
								{
									refund.status == PaymentExceptionsStatus.REJECTED && refund.rejections?.length > 0 ?
										<div className="append-to-prev">
											<pre className="mb-0"><small>{refund.rejections[refund.rejections.length-1].refundRejectionMessage}</small></pre>
										</div>
										:
										""
								}
							</div>

							<div className="refund-info notes mt-0">
								<div>
									<span>Notes:</span>
									<pre className="mb-0 pre-wrap"><small>{refund.notes}</small></pre>
								</div>
							</div>
						</div>

					</td>
					<td>
						<RefundModalLauncher
							isArchive={isArchive}
							transaction={row}
							refund={refund}
							readOnly={true}
							variant="info"
							handlerRefundModal={null}
						/>
						{
							!isArchive && (PermissionCheck.hasRefundFullReversalPermission(auth) || PermissionCheck.hasRefundPartialReversalPermission(auth)) &&
							refund.status === PaymentExceptionsStatus.COMPLETE &&
							refund_allocation.amount > refund_allocation.reversals?.reduce((sum, reversal) => sum + reversal.amount, 0) &&
							refund_allocation.reversals?.find(s => !CompleteReversalStatuses.includes(s.status)) == undefined &&
							!(!PermissionCheck.hasRefundPartialReversalPermission(auth) && refundTotalReversedAmount(refund) > 0) ?
						<RefundModalLauncher
							classes="ml-1"
							transaction={row}
							refund={refund}
							readOnly={false}
							reversal={true}
						/> : <></>
						}
					</td>
				</tr>
			);

			refund_allocation?.reversals?.forEach(reversal => {
				// if the reversal was rejected, we should not adjust the running total
				if (reversal.status != ReversalStatus.REJECTED) {
					total_refunded -= reversal.amount;
					allocation_refunded -= reversal.amount;
				}

				transactions_expanded[index].refund_allocations.push(
					<tr key={`reversal-${reversal.reversalId}`} className="reversal-row" data-reversal-id={reversal.reversalId}>
						<td>Refund Reversal</td>
						<td>{refund.refundRequestId} / {reversal.reversalId}</td>
						<td><small className="date">{new Date().toUTCDateTimeString()}</small></td>
						<td>${reversal.amount.format_money()} (${Math.round(((allocation.amount - allocation_refunded) + Number.EPSILON) * 100) / 100})</td>
						<td className="info-field" colSpan={3}>

							<div className="refund-info-flex-container">
								<div className="refund-info mt-0">
									<div>
										<span>Reason Code:</span> <pre className="mb-0">{reversal.reason?.remove_underscores()}</pre>
									</div>
									<div>
										<span>Reversal Status:</span> <pre className="mb-0"><Badge variant={Object(RefundStatusColours)[reversal.status]}>{reversal.status?.toString().remove_underscores()}</Badge></pre>
									</div>
								</div>

								<div className="refund-info notes mt-0">
									<div>
										<span>Notes:</span>
										<pre className="mb-0 pre-wrap"><small>{reversal.notes}</small></pre>
									</div>
								</div>
							</div>

						</td>
						<td>
							<RefundModalLauncher
								isArchive={isArchive}
								transaction={row}
								refund={refund}
								reversal={true}
								reversalId={reversal.reversalId}
								readOnly={true}
								variant="info"
								handlerRefundModal={null}
							/>
						</td>
					</tr>
				);
			}
			);
		}

		transactions_expanded[index].original_allocation.push(
			<tr key={`alloc-${allocation.scDivId}-${allocation.ban}`} className="original-row">
				<td>Payment Allocation</td>
				<td><small><pre className="mb-0">{allocation.scDivId}-<br />{allocation.ban}<br />@{resolveBillerInstanceId(allocation.billerInstanceId, allocation)}</pre></small></td>
				<td><small className="date">{new Date(row.paymentTransaction.timestamp).toUTCDateTimeString()}</small></td>
				<td>${allocation.amount.format_money()}</td>
				<td colSpan={4}></td>
			</tr>
		);

		if (row.paymentTransaction.payment.paymentMethodIdentifier == PaymentMethod.CC) {
			let retrievedChargebacks: CreditCardChargeback[];
			if(featureFlagEnabled) {
				retrievedChargebacks = (row as any).chargebacks;
			}
			else {
				retrievedChargebacks = isArchive?row.paymentExceptions.chargebacks: payment_info.cardChargebacks;
			}
			retrievedChargebacks?.forEach(function (chargeback, chargebackIndex) {

				if (chargebackSequenceNumber && chargeback?.sequenceNumber !== chargebackSequenceNumber) {
					return;
				}

				if (!ChargebackClass.requiresManualAllocation(chargeback)) {

					chargeback.allocations.forEach(function(chargebackAllocation, chargebackAllocationIndex) {
						if (AllocationUtil.equals(allocation, chargebackAllocation)) {

							transactions_expanded[index].chargeback_allocations.push(

								<tr key={`chargeback-${row.paymentTransaction.cpsTransId}-${chargeback.chargebackId}-${chargebackIndex}-${chargebackAllocationIndex}`} className="chargeback-row">
									<td>Chargeback</td>
									<td></td>
									<td><small className="date">{new Date(chargeback.chargebackInitiatedDate || chargeback.chargebackDate).toUTCDateTimeString()}</small></td>
									<td>{chargeback?.chargebackResult == ChargebackResult.WON && "-"}${(featureFlagEnabled ? chargebackAllocation.originalAmount : chargebackAllocation.amount)?.format_money()}</td>
									<td colSpan={4}>

										<div className="chargeback-flex-container">
											{
												((): JSX.Element[] => {
													const events: JSX.Element[] = [];

													chargeback.events?.forEach(function (event, event_index) {
														if (event.chargebackEventType == ChargebackEventType.RECEIVED) {
															events.push(
																<div key={`chargeback-event-${event_index}`} className="chargeback-event initial">
																	<div>
																		<span>Status:</span>
																		<span><pre className="mb-0">{event.chargebackEventType?.replace(/_/g, " ")}</pre></span>
																	</div>

																	<div>
																		<span>Response Due By:</span>
																		<span><pre className="mb-0">{new Date(chargeback.responseDueDate).toUTCDateTimeString()}</pre></span>
																	</div>

																	<div>
																		<span>Reason:</span>
																		<span><pre className="mb-0">{chargeback.reasonCode.replace(/_/g, " ")}</pre></span>
																	</div>
																</div>
															);
														} else {
															events.push(
																<div key={`chargeback-event-${event_index}`} className="chargeback-event">
																	<div>
																		<span>Status:</span>
																		<span><pre className="mb-0">{event.chargebackEventType?.replace(/_/g, " ")} {event?.updatedBy && ` (by ${event.updatedBy?.name?.combined_name} / ${event.updatedBy?.ID})`}</pre></span>
																	</div>
																	<div>
																		<span>{new Date(event.chargebackEventTimestamp).toUTCDateTimeString()}</span>
																	</div>
																</div>
															);
														}
													});

													return events;
												})()
											}
										</div>

									</td>
								</tr>
							);
						}
					});
				}
			});
		}
	}

	const misappliedPayments: MisappliedPaymentRequest[] = featureFlagEnabled ? (row as any).misappliedPayments : row.paymentExceptions.misappliedPayments;
	misappliedPayments?.forEach((mp, index) => {
		const mpt = {misappliedPayment: mp, transaction: row};

		misapplied_payment_info.push(
			<tr key={`mp-${mp.originalTransId}-${index}`} className="misapplied-row" data-refund-id={mp.exceptionId}>
				<td>Misapplied Payments</td>
				<td>
					<div><strong>Reallocations:</strong></div>
					<small><pre className="mb-0">
						{
							mpt.misappliedPayment.allocations.map((allocation: Allocation) => {
								return `${allocation.scDivId}-\n${allocation.ban}: $${amountFormat(allocation.amount, mpt.misappliedPayment.amount)}`;
							}).join("\n\n")
						}
					</pre></small>
				</td>
				<td><small className="date">{new Date(mp.createdAt).toUTCDateTimeString()}</small></td>
				<td>${negativeSign(mpt.misappliedPayment.amount.format_money())}{mpt.misappliedPayment.amount.format_money()}</td>

				<td className="info-field" colSpan={3}>

					<div className="refund-info-flex-container">
						<div className="refund-info mt-0">
							<div>
								<span>Status:</span>
								<pre className="mb-0"><Badge variant={Object(RefundStatusColours)[mp.status]}>{mp.status}</Badge></pre>
							</div>
							<div>
								<span>Notes:</span>
								<pre className="mb-0"><small>{mp.notes != null ? mp.notes : "n/a"}</small></pre>
							</div>
						</div>
					</div>
				</td>
				<td colSpan={1}></td>
			</tr>
		);
	});

	// CC auth, EFT validate, CASH payment (TODO), Chargebacks
	if (row.paymentTransaction.payment.paymentMethodIdentifier == PaymentMethod.CC) {

		if (row.paymentTransaction.payment.paymentDepositType == PaymentDepositType.DEPOSIT) {
			transaction_info.push(
				<tr key={`cc-auth-${row.paymentTransaction.cpsTransId}`} className="cc-auth-row">
					<td>CC Auth</td>
					<td></td>
					<td><small className="date">{new Date(row.paymentTransaction.timestamp).toUTCDateTimeString()}</small></td>
					<td>${row.paymentTransaction.amount.format_money()}</td>
					<td colSpan={3}>

						<div className="cc-auth-flex-container" style={{color: "white"}}>
							<div className="mr-2">
								<div>
									<div className="payment-method-info cc-auth">
										<strong>{payment_info.cardType}</strong> ending in <strong>{payment_info.cardLastFour}</strong>, expires <strong>{new CreditCardExpiry(payment_info.cardExpDate).format_expiry()}</strong>
									</div>
								</div>

								<div className="cc-auth-info mt-1">
									{!isArchive && <div>
										<span>Auth code:</span> <pre className="mb-0">{payment_info.cardAuth.authCode}</pre>
									</div>}
									<div className="text-white">
										<span>Auth token:</span> <CopyableText displayIcon={true} text={payment_info.cardAuth.authToken} />
									</div>
								</div>
							</div>

							{
								((): JSX.Element => {
									if ((row.paymentTransaction.payment?.result?.reasonText) && (!row.paymentTransaction.payment?.result?.providerResponseCode.includes(successCode))) {
										return <div className="cc-auth-info mt-1">
											<span>Failure Reason:</span> <pre className="mb-0">{row.paymentTransaction.payment?.result?.reasonText} ({row.paymentTransaction.payment?.result?.providerResponseCode || "N/A"})</pre>
										</div>;
									} else if (row.paymentTransaction.status == ArchivedTransactionStatus.COMPLETE_ERROR.toString() && row.paymentTransaction.payment.paymentDepositType == PaymentDepositType.DEPOSIT) {
										return <div className="cc-auth-info cc-auth-info-auto-width">
											<span>Failure Reason:</span> <small className="text-white p-1"><em>We do not have a failure reason in the database for this payment, however, failed OTP CC payments are usually due to an authorization failure.</em></small>
										</div>;
									}
								})()
							}

							{!isArchive && <div className="cc-auth-info mt-0">
								<div>
									<span>TX:</span> <pre className="mb-0">{payment_info.cardAuth.responseCode}</pre>
								</div>
								<div>
									<span>AVS:</span> <pre className="mb-0">{payment_info.cardAuth?.AVSResponseCode?.remove_underscores()}</pre>
								</div>
								<div>
									<span>CVV:</span> <pre className="mb-0">{payment_info.cardAuth?.CVVResponseCode?.remove_underscores()}</pre>
								</div>
							</div>}
						</div>

					</td>
					<td>
						{infoSection}
						{paymentOriginSection}
						<PaymentOriginModal
							display={showPaymentOriginModal}
							transaction={row}
							onClose={onPaymentOriginModalClose}>
						</PaymentOriginModal>
					</td>
				</tr>
			);
		} else {
			transaction_info.push(
				<tr key={`cc-auth-${row.paymentTransaction.cpsTransId}`} className="cc-auth-row">
					<td>CC SPM Info</td>
					<td></td>
					<td><small className="date">{new Date(row.paymentTransaction.timestamp).toUTCDateTimeString()}</small></td>
					<td>${row.paymentTransaction.amount.format_money()}</td>
					<td colSpan={3}>

						<div className="cc-auth-flex-container">
							<div className="mr-2">
								<div>
									<div className="payment-method-info cc-auth">
										<strong>{payment_info.cardType}</strong> ending in <strong>{payment_info.cardLastFour}</strong>, expires <strong>{new CreditCardExpiry(payment_info.cardExpDate).format_expiry()}</strong>
									</div>
								</div>

								<div className="cc-auth-info mt-1">
									{!isArchive && <div>
										<span>Auth code:</span> <pre className="mb-0">{payment_info.cardAuth.authCode}</pre>
									</div>}
									<div className="text-white">
										<span>Auth token:</span> {payment_info.cardAuth.authToken ? <CopyableText displayIcon={true} text={payment_info.cardAuth.authToken} /> : <pre>N/A</pre>}
									</div>
									{ ((row.paymentTransaction.payment?.result?.reasonText) && (!row.paymentTransaction.payment?.result?.providerResponseCode.includes(successCode))) &&
										<div>
											<span>Failure Reason:</span> <pre className="mb-0">{row.paymentTransaction.payment?.result?.reasonText} ({row.paymentTransaction.payment?.result?.providerResponseCode || "N/A"})</pre>
										</div>
									}
								</div>
							</div>
						</div>

					</td>
					<td>
						{infoSection}
						{paymentOriginSection}
						<PaymentOriginModal
							display={showPaymentOriginModal}
							transaction={row}
							onClose={onPaymentOriginModalClose}>
						</PaymentOriginModal>
					</td>
				</tr>
			);
		}

		if (payment_info.cardAuthReversal) {
			transaction_adjustments.push(

				<tr key={`cc-auth-reversal-${row.paymentTransaction.cpsTransId}`} className="cc-auth-reversal-row">
					<td>CC Auth Reversal</td>
					<td></td>
					<td><small className="date">{new Date(payment_info.cardAuthReversal.authReversalTimestamp).toUTCDateTimeString()}</small></td>
					<td>${payment_info.cardAuthReversal.authReversalAmount.format_money()}</td>
					<td colSpan={4}>
						{/* no info to display? */}
					</td>
				</tr>
			);
		}

		payment_info.cardChargebacks.forEach(function (element, index) {

			if (ChargebackClass.requiresManualAllocation(element)) {

				transaction_adjustments.push(

					<tr key={`chargeback-${row.paymentTransaction.cpsTransId}-${index}`} className="chargeback-row">
						<td>Chargeback</td>
						<td></td>
						<td><small className="date">{new Date(element.chargebackInitiatedDate).toUTCDateTimeString()}</small></td>
						<td>${element.chargebackAmount.format_money()}</td>
						<td colSpan={4}>

							<div className="chargeback-flex-container">
								{
									((): JSX.Element[] => {
										const events: JSX.Element[] = [];

										element.events.forEach(function (event, event_index) {
											if (event.chargebackEventType == ChargebackEventType.RECEIVED) {
												events.push(
													<div key={`chargeback-event-${event_index}`} className="chargeback-event initial">
														<div>
															<span>Status:</span>
															<span><pre className="mb-0">{event.chargebackEventType.replace(/_/g, " ")}</pre></span>
														</div>

														<div>
															<span>Response Due By:</span>
															<span><pre className="mb-0">{new Date(element.responseDueDate).toUTCDateTimeString()}</pre></span>
														</div>

														<div>
															<span>Reason:</span>
															<span><pre className="mb-0">{element.reasonCode.replace(/_/g, " ")}</pre></span>
														</div>
													</div>
												);
											} else {
												events.push(
													<div key={`chargeback-event-${event_index}`} className="chargeback-event">
														<div>
															<span>Status:</span>
															<span><pre className="mb-0">{event.chargebackEventType.replace(/_/g, " ")}</pre></span>
														</div>
														<div>
															<span>{new Date(event.chargebackEventTimestamp).toUTCDateTimeString()}</span>
														</div>
													</div>
												);
											}
										});

										return events;
									})()
								}
							</div>

						</td>
					</tr>
				);

			}
		});

	} else if (row.paymentTransaction.payment.paymentMethodIdentifier == PaymentMethod.EFT) {
		const payment_info: ElectronicFundsTransfer = row.paymentTransaction.payment.paymentMethodInfo as ElectronicFundsTransfer;

		transaction_info.push(
			<tr key={`eft-validate-${row.paymentTransaction.cpsTransId}`} className="eft-validate-row">
				<td>EFT Deposit</td>
				<td></td>
				<td><small className="date">{new Date(row.paymentTransaction.timestamp).toUTCDateTimeString()}</small></td>
				<td>${row.paymentTransaction.amount.format_money()}</td>
				<td colSpan={3}>

					<div className="eft-validate-flex-container">

						<div className="eft-validate-info mt-0">
							<div>
								<span>Account #:</span> <pre className="mb-0">{payment_info.maskedAccountNumber?.length == 4 && "..."}{payment_info.maskedAccountNumber}</pre>
							</div>
							<div>
								<span>Routing #:</span> <pre className="mb-0">{payment_info.routingNumber || "Unknown"}</pre>
							</div>
							<div>
								<span>Response Code:</span> <pre className="mb-0">{payment_info.responseCode}</pre>
							</div>
							{
								((): JSX.Element => {
									if ((row.paymentTransaction.payment?.result?.reasonText) && (!row.paymentTransaction.payment?.result?.providerResponseCode.includes(successCode))) {
										return <div>
											<span>Failure Reason:</span> <pre className="mb-0">{row.paymentTransaction.payment?.result?.reasonText} ({row.paymentTransaction.payment?.result?.providerResponseCode || "N/A"})</pre>
										</div>;
									} else if (row.paymentTransaction.status == ArchivedTransactionStatus.COMPLETE_ERROR.toString() && row.paymentTransaction.payment.paymentDepositType == PaymentDepositType.DEPOSIT) {
										return <div>
											<span>Failure Reason:</span> <small className="text-white p-1"><em>We do not have a failure reason in the database for this payment, however, failed OTP EFT payments are usually due to an invalid account number.</em></small>
										</div>;
									}
								})()
							}
						</div>
					</div>

				</td>
				<td>
					{infoSection}
					{paymentOriginSection}
					<PaymentOriginModal
						display={showPaymentOriginModal}
						transaction={row}
						onClose={onPaymentOriginModalClose}>
					</PaymentOriginModal>
				</td>
			</tr>
		);

		if (payment_info.return || (row as any).returns != null) {
			const returnPe = featureFlagEnabled ? (row as any).returns : payment_info.return;
			transaction_adjustments.push(

				<tr key={`eft-return-${row.paymentTransaction.cpsTransId}`} className="eft-return-row">
					<td>EFT Return</td>
					<td></td>
					<td><small className="date">{new Date(returnPe.returnTimestamp).toUTCDateTimeString()}</small></td>
					<td>${returnPe.returnAmount}</td>
					<td colSpan={4}>

						<div className="eft-return-flex-container">

							<div className="eft-return-info">
								<div>
									<span>Reason Code:</span>
									<pre className="mb-0">{returnPe.returnReasonCode.toString().remove_underscores()}</pre>
								</div>

								<div>
									<span>Fee:</span>
									<pre className="mb-0">${returnPe.returnFee}</pre>
								</div>
							</div>

						</div>

					</td>
				</tr>
			);
		}
	}

	const summary = (
		<>
			<tr className="empty-row"></tr>
			<tr className="summary-row">
				<td colSpan={8}>Total refunded: ${total_refunded.format_money()} ({(total_refunded / row.paymentTransaction.amount * 100).toFixed(2)}%)</td>
			</tr>
		</>
	);

	const expanded: JSX.Element[] = [];

	for (const transaction_key in transaction_info) {
		expanded.push(transaction_info[transaction_key]);
	}

	for (const transaction_key in transaction_adjustments) {
		expanded.push(transaction_adjustments[transaction_key]);
	}

	for (const key in misapplied_payment_info) {
		expanded.push(misapplied_payment_info[key]);
	}

	for (const transaction_group_key in transactions_expanded) {
		for (const transaction_key in transactions_expanded[transaction_group_key].original_allocation) {
			expanded.push(transactions_expanded[transaction_group_key].original_allocation[transaction_key]);
		}

		const keys = Object.keys(transactions_expanded[transaction_group_key].refund_allocations);
		for (let i = keys.length - 1; i >= 0; i--) {
			expanded.push(transactions_expanded[transaction_group_key].refund_allocations[i]);
		}

		const keys1 = Object.keys(transactions_expanded[transaction_group_key].chargeback_allocations);
		for (let i = keys1.length - 1; i >= 0; i--) {
			expanded.push(transactions_expanded[transaction_group_key].chargeback_allocations[i]);
		}
	}

	return (
		<div>
			<table className="expanded-table">
				<thead>
					<tr>
						<td>Type</td>
						<td>Div ID-BAN-Biller</td>
						<td>Date</td>
						<td>Amount</td>

						<td colSpan={3}>Info</td>
						<td>Actions</td>
					</tr>
				</thead>
				<tbody>
					{expanded}
					{summary}
					{hasPaymentExceptionRetrievalErrors &&
						<Alert variant="danger" className="m-4">
							<Alert.Heading>An error occurred</Alert.Heading>
							<p>Unable to retrieve payment exception information:</p>
							{retrievalErrors.map((s, i) => <p key={i}>{s.message}</p>)}
						</Alert>
					}
				</tbody>
			</table>
		</div>
	);
}