import {TimestampDetails} from "../../TableColumnHelper.types";
import {
    ApprovalType,
    ApprovalWrapper
} from "../../../../Refund_Portal/Shared_Components/RefundTable/PendingApprovalRefundTable";
import {RefundTransaction} from "../../../../Refund_Portal/Research/Refund.types";
import {Allocation, Refund} from "research";
import {PendingApprovalsStatus} from "../../../../Refund_Portal/Refunds_Pending_Approvals";
import {getTransactionIds, TransactionIdSet} from "../../Cells/SPSTransactionIDCell";
import {RefundApprovalStatusBadge} from "./RefundApprovalStatusBadge";

export type RefundApprovalTableData = {
    approvalType?: ApprovalType;
    divisionId: string[];
    billingAccountNumbers: string[];
    transactionIds: TransactionIdSet;
    timestamp: TimestampDetails;
    assignedTo: string;
    transactionAmount: string;
    refundAmount: string;
    reversalAmount: string;
    approvedRejectedBy: string;
    status: string;
    refundTransaction: RefundTransaction;
    approval: ApprovalWrapper;
    requestedStatus: PendingApprovalsStatus;
}

export function mapRefundApprovalToData(
    approval: ApprovalWrapper,
    requestedStatus: PendingApprovalsStatus
): RefundApprovalTableData {
    const approvalType = approval.approvalType;
    const divisionId = approval.transaction.refund.allocations.map(
        (allocation: Allocation): string => allocation.scDivId
    );
    const billingAccountNumbers = approval.transaction.refund.allocations.map(
        (allocation: Allocation): string => allocation.ban
    );
    const transactionIds = getTransactionIds(approval.transaction.transaction.paymentTransaction);
    let timeString: string;
    if(approvalType == ApprovalType.REVERSAL){
        timeString = approval.approval.timestamp as unknown as string;
    }
    else {
        timeString = approval.transaction.refund.timestamp as unknown as string;
    }
    const timestamp: TimestampDetails = {
        originalTimestamp: timeString,
        dateEpoch: Date.parse(timeString.substring(0, 10)),
        timestampEpoch: Date.parse(timeString)
    };

    let assignedTo = "UNKNOWN";

    if (approvalType == ApprovalType.REVERSAL) {
        assignedTo = approval.approval.submittedBy?.name?.combined_name || "UNKNOWN";
    } else if (approvalType == ApprovalType.REFUND) {
        assignedTo = (approval.approval as Refund).assignedTo.name.combined_name || "UNKNOWN";
    }
    const transactionAmount = approval.transaction.transaction.paymentTransaction.amount.format_money();
    const refundAmount = "$" + approval.transaction.refund.amount.format_money();
    const reversalAmount = approval.approvalType == ApprovalType.REVERSAL ? "$" + approval.approval.amount.format_money() : "N/A";
    const approvedRejectedBy = approval.transaction.refund.approver ? approval.transaction.refund.approver.name.combined_name : "";
    const status = approval.approval.status;
    const refundTransaction = approval.transaction;

    const data: RefundApprovalTableData = {
        approvalType,
        divisionId,
        billingAccountNumbers,
        transactionIds,
        timestamp,
        assignedTo,
        transactionAmount,
        refundAmount,
        reversalAmount,
        approvedRejectedBy,
        status,
        refundTransaction,
        approval,
        requestedStatus
    };

    return data;

}