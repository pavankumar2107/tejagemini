import * as React from "react";
import { toast } from "react-toastify";
import { Transaction, Allocation, Reversal, Refund } from "research";
import SubmitButtonController from "../../../../Common_Components/Utilities/Modals/SubmitButtonController";
import { ReversalReasonCode, ReversalStatus } from "../../../../enums/research";
import Icon from "../../../../Common_Components/Shared_Page_Parts/Icon";

import { RefundModalFormState } from "../../RefundModal/RefundModalFormReducer";
import { getSelectedRefundTotalAmount } from "../../RefundModal/RefundModalSubComponents/RefundModalUtilities";

export function isFormValid(refundModalState: RefundModalFormState): boolean {
	let isValid = true;
	const errors: string[] = [];

	if (refundModalState.form_has_error || refundModalState.allocations_have_error) {
		errors.push("• Please fix the errors displayed before submitting.");
	} else {
		const notes: string = refundModalState.form_values.notes;

		if (!notes) {
			errors.push("• Please enter some notes to give context to this reversal request.");
		}

		if (!getSelectedRefundTotalAmount(refundModalState.total_refund_selected_amount)) {
			errors.push("• You must enter a reversal amount greater than $0.");
		}

		if ( !Object.values<string>(ReversalReasonCode).includes(refundModalState.form_values.refund_reason_code as string) ) {
			errors.push("• The Refund Code you selected is not valid.");
		}
	}

	if( errors.length ){
		alert( errors.join("\n") );
		isValid = false;
	}

	return isValid;
}

export const createReversalRequest = async (
	e: React.MouseEvent<HTMLButtonElement>,
	refundModalState: RefundModalFormState,
	transaction: Transaction,
	refund: Refund
): Promise<Transaction> => {
	let returnTransaction: Transaction = undefined;

	if( isFormValid( refundModalState ) ){
		const submitButtonController = new SubmitButtonController(e);

		// get the refund allocations from the user inputs
		const allocations: Allocation[] = [];

		Object.keys(refundModalState.total_refund_selected_amount).forEach(function(element) {
			const regex_result = element.match(/^(.+?)-(.+?)-(.+?)$/);

			const allocation: Allocation = {
				scDivId: regex_result[1],
				ban: regex_result[2],
				amount: refundModalState.total_refund_selected_amount[element],
				billerInstanceId: regex_result[3],
				reversalStatus: refundModalState.approvalRequired ? ReversalStatus.PENDING_APPROVAL : ReversalStatus.PENDING
			};

			allocations.push(allocation);
		});

		const reversal_submission: Reversal = {
			paymentAllocations: allocations,
			reason: refundModalState.form_values.refund_reason_code as ReversalReasonCode,
			notes: refundModalState.form_values.notes,
			needsApproval: refundModalState.approvalRequired
		};

		const formData = new FormData();
		formData.append("reversal", JSON.stringify(reversal_submission));
		refundModalState.logsAttachments.attachments.forEach(attachment => formData.append("attachments", attachment.getFile()));

		try{
			const response = await fetch(`${BASE_URI}/api/refunds/${refund.refundRequestId}/reverse`,
				{
					method: "POST",
					body: formData
				}
			);

			let data: Reversal;
			if (response.ok) {
				data = await response.json();
			} else {
				throw new Error("Non-200 Response Code");
			}

			const created_reversal: Reversal = data;
			created_reversal.amount = reversal_submission.paymentAllocations.reduce((sum, alloc) => sum + alloc.amount, 0);
			if (refundModalState.approvalRequired) {
				created_reversal.status = ReversalStatus.PENDING_APPROVAL;
			} else {
				created_reversal.status = ReversalStatus.SUBMITTED;
			}

			toast.success(
				<div className="toast-format">
					<Icon name="ki-checkmark"/> <span>Success!</span>
					<div>Reversal successfully created.</div>
				</div>
				, {
					autoClose: 3000
				}
			);

			returnTransaction = JSON.parse( JSON.stringify( transaction ) ) as Transaction;
			const refundOfTransaction = returnTransaction.refunds[refund.refundRequestId];

			refundOfTransaction.allocations.forEach(allocation => {
				if (reversal_submission.paymentAllocations.find(s =>
					s.ban == allocation.ban
				)) {
					if (Array.isArray(allocation.reversals)) {
						allocation.reversals.push(created_reversal);
					} else {
						allocation.reversals = [created_reversal];
					}
				}
			});

			submitButtonController.done();
		}catch(error){
			submitButtonController.done();
			// handle errors
			console.error("Failed to submit refund!", error);
			toast.error(
				<div className="toast-format">
					<Icon name="ki-caution-circle"/> <span>Error!</span>
					<div>An unknown error occurred when attempting to submit the refund reversal request. Please try again later.</div>
				</div>
			);
		}
	}

	return returnTransaction;
};
