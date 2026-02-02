import {
	Transaction,
	Allocation,
	CreditCard,
	Refund,
	RefundSubmission, Refunds, APIResponseStatus, Reversal,
} from "research";
import {
	PaymentExceptionsStatus,
	RefundReasonCode,
	CompleteReversalStatuses,
	ChargebackResult,
	TransactionStatus, RefundRequestType, RefundMethod,
} from "../../../../enums/research";
import AllocationUtil from "../../../../classes/AllocationUtil";
import * as React from "react";
import SubmitButtonController from "../../../../Common_Components/Utilities/Modals/SubmitButtonController";
import { TransactionClass } from "../../../../classes/Transaction";
import { toBase64 } from "../../Attachments/Attachments";
import { toast } from "react-toastify";
import Icon from "../../../../Common_Components/Shared_Page_Parts/Icon";
import { AbortableResponse, RestErrorHandler } from "../../../../Common_Components/Components/Interceptor";
import { RefundModalFormState } from "../RefundModalFormReducer";
import CreditServicesGlobals from "../../../../interfaces/global";
import inline_spinner from "!!raw-loader!../../../../Common_Components/Shared_Page_Parts/Assets/Images/rings.svg";
import {useAuthDataContext} from "../../../../Common_Components/Authentication/AuthDataProvider";


export function safeRound(value: number): number {
	return(Math.round(value * 100) / 100);
}

export function refundTotalReversedAmount(refund: Refund, allocations?: Allocation[]): number {
	// if the allocations parameter is specified, check only those allocations on the refund

	const refundAllocations = allocations ? allocations : refund.allocations;

	return refundAllocations.reduce((allocSum, alloc) => {
		return allocSum + alloc?.reversals?.reduce((reversalSum, reversal) => {
			return reversalSum + (CompleteReversalStatuses.includes(reversal.status) ? reversal.amount : 0);
		}, 0) || 0;
	}, 0);
}

export function allocationTotalChargebackAmount(allocation: Allocation, transaction: Transaction, excludeWon = true): number {
	const paymentMethodInfo = transaction.paymentTransaction.payment.paymentMethodInfo as CreditCard;
	const payAllocation = {...allocation};

	payAllocation.amount = 0;

	if (Object.prototype.hasOwnProperty.call(paymentMethodInfo, "cardChargebacks") && paymentMethodInfo.cardChargebacks.length) {
		paymentMethodInfo.cardChargebacks.map(chargeback => {
			if (Object.prototype.hasOwnProperty.call(chargeback, "allocations") && chargeback.allocations.length) {
				chargeback.allocations.map(cbAllocation => {
					if (AllocationUtil.equals(payAllocation, cbAllocation) &&
						(excludeWon && chargeback.chargebackResult != ChargebackResult.WON)
					) {
						payAllocation.amount += cbAllocation.amount;
					}
				});
			}
		});
	}

	return payAllocation.amount;
}

export function allocationTotalRefundedAmount(allocation: Allocation, transaction: Transaction): number {
	return Object.keys(transaction.refunds).reduce((sum, key) => {
		const return_val = transaction.refunds[key].allocations.filter(filter_allocation =>
			AllocationUtil.equals(filter_allocation, allocation)
		);

		if (return_val.length > 0) {
			if (transaction.refunds[key].status == PaymentExceptionsStatus.PENDING || transaction.refunds[key].status == PaymentExceptionsStatus.REJECTED) {
				return sum;
			} else {
				return sum + (return_val[0].amount || 0);
			}
		} else {
			return 0;
		}
	}, 0);
}

export function allocationTotalReversibleAmount(allocation: Allocation, transaction: Transaction, refund: Refund, amount = 0): number {
	return (
		allocation.amount -
		allocationTotalChargebackAmount(allocation, transaction) -
		refundTotalReversedAmount(refund) -
		amount
	);
}

export function allocationTotalReversedAmount(allocation: Allocation, transaction: Transaction): number {
	return Object.values(transaction.refunds).reduce((sum, refund) => {
		const found_alloc: Allocation = refund.allocations.find(alloc =>
			AllocationUtil.equals(alloc, allocation)
		);

		return sum + refundTotalReversedAmount(refund, [found_alloc]);
	}, 0);
}

export function allocationTotalRefundableAmount(allocation: Allocation, transaction: Transaction, amount = 0): number {
	return safeRound(
		allocation.amount -
		allocationTotalRefundedAmount(allocation, transaction) -
		allocationTotalChargebackAmount(allocation, transaction) -
		amount +
		allocationTotalReversedAmount(allocation, transaction)
	);
}

export function transactionTotalReversedAmount(transaction: Transaction): number {
	return Object.values(transaction.refunds).reduce((sum, refund) => {
		return sum + refundTotalReversedAmount(refund);
	}, 0);
}

export function transactionTotalRefundedAmount(transaction: Transaction, subtractReversals = false): number {
	return transaction.paymentTransaction.allocations.reduce(
		(sum, allocation) => {
			return sum +
				allocationTotalRefundedAmount(allocation, transaction) -
				(subtractReversals && allocationTotalReversedAmount(allocation, transaction) || 0);
		},
		0
	);
}

export function transactionTotalChargebackAmount(transaction: Transaction): number {
	let total = 0;
	transaction.paymentTransaction.allocations.map(allocation => {
		total += allocationTotalChargebackAmount(allocation, transaction);
	});
	return total;
}

export function transactionTotalRefundableAmount(transaction: Transaction): number {
	return (
		transaction.paymentTransaction.amount -
		transactionTotalRefundedAmount(transaction) -
		transactionTotalChargebackAmount(transaction) +
		transactionTotalReversedAmount(transaction)
	);
}

export function refundTotalChargebackAmount(transaction: Transaction, refund: Refund): number {
	let total = 0;
	refund.allocations.map(allocation => {
		total += allocationTotalChargebackAmount(allocation, transaction);
	});
	return total;
}

export function refundTotalReversibleAmount(transaction: Transaction, refund: Refund): number {
	return (
		refund.amount -
		refundTotalChargebackAmount(transaction, refund) -
		refundTotalReversedAmount(refund)
	);
}

export function getSelectedRefundTotalAmount(refundAllocations: {[k: string]: number}): number{
	return Object.values(refundAllocations).reduce( (sum, amount) => sum + amount, 0 );
}

function isFormValid(refundModalState: RefundModalFormState): boolean {
	let isValid = true;
	const errors: string[] = [];

	if (refundModalState.form_has_error || refundModalState.allocations_have_error) {
		errors.push("• Please fix the errors displayed before submitting.");
	} else {
		if (!refundModalState.form_values.notes) {
			errors.push("• Please enter some notes to give context to this refund request.");
		}

		if (!getSelectedRefundTotalAmount(refundModalState.total_refund_selected_amount)) {
			errors.push("• You must enter a refund amount greater than $0.");
		}

		if ( !Object.values<string>(RefundReasonCode).includes(refundModalState.form_values.refund_reason_code as string) ) {
			errors.push("• The Refund Code you selected is not valid.");
		}
	}

	if( errors.length ){
		alert( errors.join("\n") );
		isValid = false;
	}

	return isValid;
}

export const createRefundRequest = async (
	e: React.MouseEvent<HTMLButtonElement>,
	refundModalState: RefundModalFormState,
	transaction: Transaction,
	refund: Refund
): Promise<Transaction> => {
	const actionName = e.currentTarget.innerText.toLowerCase();
	let returnTransaction: Transaction = undefined;

	if( isFormValid(refundModalState) ){
		const confirmation = window.confirm(`Are you sure you want to ${actionName}?`);

		if( confirmation ){
			const submitButtonController = new SubmitButtonController(e);
			const transactionClass = new TransactionClass(transaction, true);
			const totalNewlyRefundedAmount = getSelectedRefundTotalAmount(refundModalState.total_refund_selected_amount);

			const allocations: Allocation[] = [];
			Object.keys(refundModalState.total_refund_selected_amount).forEach(function(element) {
				const regex_result = element.match(/^(.+?)-(.+?)-(.+?)$/);

				const allocation: Allocation = {
					scDivId: regex_result[1],
					ban: regex_result[2],
					amount: refundModalState.total_refund_selected_amount[element],
					billerInstanceId: regex_result[3]
				};

				if (allocation.amount > 0) {
					allocations.push(allocation);
				}
			});

			const transactionStatus = TransactionStatus.REFUND_IN_PROGRESS;

			// convert logs and attachments from their class representation to base objects
			const logs = refundModalState.logsAttachments.logs.map(log => log.log);
			const attachments = refundModalState.logsAttachments.attachments.map(attachment => attachment.attachment);

			let attachmentDataArray: string[];
			try{
				attachmentDataArray = await Promise.all(refundModalState.logsAttachments.attachments.map(attachment => toBase64(attachment.getFile())));
			}catch(e){
				console.error("Failed to convert attached files to base 64");

				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>An error occurred while attempting to attach files.</div>
					</div>
				);

				submitButtonController.done();

				throw e;
			}

			const refund_submission: RefundSubmission = {
				refundRequestId: refund?.refundRequestId ?? "",
				timestamp: null,
				assignedTo: null,
				status: null,
				requestType: RefundRequestType.UNKNOWN,

				refundMethod: RefundMethod.ORIGINAL,

				transactionId: transaction.paymentTransaction.cpsTransId,
				amount: totalNewlyRefundedAmount,
				allocations: allocations,
				reasonCode: refundModalState.form_values.refund_reason_code as RefundReasonCode,
				notes: refundModalState.form_values.notes,
				logs: logs,
				attachments: attachments,
				attachmentData: attachmentDataArray
			};

			try{
				const response = await fetch(`${BASE_URI}/api/transactions/${transaction.paymentTransaction.cpsTransId}/refunds`,
					{
						method: "POST",
						headers: {
							"Content-Type": "application/json"
						},
						body: JSON.stringify(refund_submission)
					}
				);

				if ((response as AbortableResponse).abort) {
					submitButtonController.done();
				} else {
					const data = await response.json();

					if (response.ok) {
						const createdRefund = data.body;

						const refundsObject: Refunds = {
							[createdRefund.refundRequestId]: createdRefund
						};

						transactionClass.transaction.paymentTransaction.status = transactionStatus;
						transactionClass.add_refund(refundsObject);
						transactionClass.set_refundable(false);

						toast.success(
							<div className="toast-format">
								<Icon name="ki-checkmark"/> <span>Success!</span>
								<div>Refund successfully submitted.</div>
							</div>
							, {
								autoClose: 3000
							}
						);

						submitButtonController.done();
						returnTransaction = transactionClass.transaction;
					} else {
						throw new RestErrorHandler("Non-200 Response Code", data);
					}
				}
			} catch(error){
				// handle errors
				console.error("Failed to submit refund!", error);
				submitButtonController.done();

				if (!error.message) {
					toast.error(
						<div className="toast-format">
							<Icon name="ki-caution-circle"/> <span>Error!</span>
							<div>An unknown error occurred when attempting to submit the refund request. Please try again later.</div>
						</div>);
				} else {
					toast.error(
						<div className="toast-format">
							<Icon name="ki-caution-circle"/> <span>Error!</span>
							<div>Failed to submit refund: {error.message}</div>
						</div>);
				}
			}
		}
	}

	return returnTransaction;
};

export async function handlePendingApprovalResponse(
	e: React.MouseEvent<HTMLButtonElement>,
	_refundModalState: RefundModalFormState,
	transaction: Transaction,
	refund: Refund,
	isReversal: boolean,
	reversalObj: Reversal,
	user: CreditServicesGlobals.User
): Promise<Transaction> {
	function beforeReturningRestoreButton(original_target_inner_html: string, target?: HTMLButtonElement): void {
		if( target ){
			target.innerHTML = original_target_inner_html;
			target.classList.remove("submitting");
		}
	}
	let returnTransaction = transaction;

	let target: HTMLButtonElement;
	let original_target_inner_html: string;

	try{
		if (!(e.target instanceof HTMLButtonElement)) {
			const element: HTMLElement = e.target as HTMLElement;
			if (typeof element.classList != "undefined" && element.parentElement.classList.contains("submitting")) {
				throw new CreditServicesGlobals.InternalError("submission already in progress", CreditServicesGlobals.InternalErrorCode.ACTION_ALREADY_IN_PROGRESS);
			} else {
				throw new Error("unrecognized target element");
			}
		}

		const target = e.target as HTMLButtonElement;

		if (target.children.length > 0) {
			if (target.children[0] instanceof SVGSVGElement) {
				if (target.children[0].outerHTML === inline_spinner) {
					// submission already in progress
					throw new CreditServicesGlobals.InternalError("submission already in progress", CreditServicesGlobals.InternalErrorCode.ACTION_ALREADY_IN_PROGRESS);
				}
			}
		}

		// make the button show a spinner
		original_target_inner_html = target.innerHTML;
		target.innerHTML = inline_spinner; // this is inline so that the CSS can change the stroke colour
		target.classList.add("submitting");

		const approve_checkbox: HTMLInputElement = document.querySelector(".handle-approval input[type='radio'][value='1']") as HTMLInputElement;
		const notes_element:  HTMLTextAreaElement = document.getElementById("choose-how-to-handle-refund-approval") as HTMLTextAreaElement;

		let response;

		if(isReversal){
			const reversal_submission: Reversal = {
				paymentAllocations: transaction.paymentTransaction.allocations,
				reason: reversalObj.reason,
				notes: reversalObj.notes,
				needsApproval: reversalObj.needsApproval,
				approvedBy: user,
				submittedBy: reversalObj.submittedBy,
				timestamp: reversalObj.timestamp,
				reversalId: reversalObj.reversalId
			};
			response = await fetch(`${BASE_URI}/api/refunds/${refund.refundRequestId}/approveReversal`,
				{
					method: "POST",
					headers: {
						"Content-Type": `application/json`,
						"approved": approve_checkbox.checked.toString()
					},
					body: JSON.stringify(reversal_submission)
				});
		}
		else {
			response =  await fetch(`${BASE_URI}/api/refunds/${refund.refundRequestId}/approvals`,
				{
					method: "PUT",
					headers: {
						"Content-Type": "application/json"
					},
					body: JSON.stringify({
						approved: approve_checkbox.checked,
						notes: notes_element.value
					})
				}
			);
		}
		let data: APIResponseStatus;
		if ((response as AbortableResponse).abort) {
			returnTransaction = undefined;
		} else if (response.ok) {
			data = await response.json();

			if (data) {
				if(isReversal){
					data.success = true;
				}
				if (data.success) {
					toast.success(
						<div className="toast-format">
							<Icon name="ki-checkmark"/> <span>Success!</span>
							<div>Approval decision recorded successfully.</div>
						</div>
						, {
							autoClose: 3000
						}
					);

					beforeReturningRestoreButton(original_target_inner_html, target);
				} else {
					toast.error(
						<div className="toast-format">
							<Icon name="ki-caution-circle"/> <span>Error!</span>
							<div>Unable to update approval.</div>
						</div>
						, {
							autoClose: 5000
						}
					);

					beforeReturningRestoreButton(original_target_inner_html, target);
					throw new Error(data.errorMessage);
				}
			}
		} else {
			throw new Error("Non-200 Response Code");
		}
	}catch( error ){
		console.error("Unable to post approval decision update.");
		console.log(error)

		toast.error(
			<div className="toast-format">
				<Icon name="ki-caution-circle"/> <span>Error!</span>
				<div>Unable to update approval decision.</div>
			</div>
			, {
				autoClose: 5000
			}
		);

		beforeReturningRestoreButton(original_target_inner_html, target);
		throw error;
	}

	return returnTransaction;
}
