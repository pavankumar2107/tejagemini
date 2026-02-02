import {TimestampDetails} from "../../TableColumnHelper.types";
import {
    ApprovalType, ApprovalTypeColour,
    ApprovalWrapper
} from "../../../../Refund_Portal/Shared_Components/RefundTable/PendingApprovalRefundTable";
import {RefundTransaction} from "../../../../Refund_Portal/Research/Refund.types";
import {Allocation, OptimizedRefundException, Refund} from "research";
import {PendingApprovalsStatus} from "../../../../Refund_Portal/Refunds_Pending_Approvals";
import {getTransactionIds, TransactionIdSet} from "../../Cells/SPSTransactionIDCell";

export type OptimizedRefundApprovalTableData = {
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
    requestedStatus: PendingApprovalsStatus;
    refund: OptimizedRefundException;
}

export function mapOptimizedRefundApprovalToData(
    refund: OptimizedRefundException,
    requestedStatus: PendingApprovalsStatus
): OptimizedRefundApprovalTableData {
    console.debug("REFUND IN MAPPING", refund);
    const approvalType = refund.reversalId ? ApprovalType.REVERSAL : ApprovalType.REFUND;
    if(approvalType === ApprovalType.REVERSAL) {
        console.debug("REVERSAL", refund)
    }
    const divisionId = refund.allocations.map(
        (allocation: Allocation): string => allocation.scDivId
    );
    const billingAccountNumbers = refund.allocations.map(
        (allocation: Allocation): string => allocation.ban
    );
    const transactionIds = {
        spsTransactionId: refund.originalDepositTransId,
        providerRefId: refund.providerRefTxnId
    };
    let timeString: string = refund.createdAt as unknown as string;
    const timestamp: TimestampDetails = {
        originalTimestamp: timeString,
        dateEpoch: Date.parse(timeString.substring(0, 10)),
        timestampEpoch: Date.parse(timeString)
    };

    let assignedTo = refund.assignedTo;
    const transactionAmount = refund.depositAmount.format_money();
    const refundAmount = "$" + refund.amount.format_money();
    const reversalAmount = approvalType === ApprovalType.REVERSAL ? "$" + refund.reversalAmount.format_money() : "N/A";
    const approvedRejectedBy = refund.approver ? refund.approver : "N/A";
    const status = approvalType === ApprovalType.REFUND ? refund.status : refund.reversalStatus;

    const data: OptimizedRefundApprovalTableData = {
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
        requestedStatus,
        refund
    };

    return data;

}