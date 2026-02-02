import {TimestampDetails} from "../../TableColumnHelper.types";
import {RefundTransaction} from "../../../../Refund_Portal/Research/Refund.types";
import {Allocation, OptimizedRefundException} from "research";
import {resolveBillerInstanceId} from "../../../Utilities/AllocationHelper";
import {RefundExceptionsStatusBadge} from "../Exceptions/RefundExceptionsStatusBadge";
import {RefundExceptionsActions} from "../Exceptions/RefundExceptionsActions";
import {getTransactionIds, TransactionIdSet} from "../../Cells/SPSTransactionIDCell";
import {OptimizedRefundsExceptionsActions} from "./OptimizedRefundsExceptionsActions";


export type OptimizedRefundExceptionTableData = {
    divisionId: string[],
    billingAccountNumbers: string[],
    timestamp: TimestampDetails,
    assignedTo?: string,
    transactionAmount: string,
    refundAmount: string,
    status: string,
    actions: JSX.Element,
    transactionIds: TransactionIdSet,
    optimizedRefund: OptimizedRefundException
}

export function mapOptimizedRefundExceptionToData(
    refund: OptimizedRefundException,
    showAssignedTo: boolean
): OptimizedRefundExceptionTableData {
    const divisionId = refund.allocations.map(
        (allocation: Allocation): string => allocation.scDivId
    );
    const billingAccountNumbers = refund.allocations.map(
        (allocation: Allocation): string => allocation.ban
    );

    const timeString = refund.createdAt as unknown as string;
    const timestamp: TimestampDetails = {
        originalTimestamp: timeString,
        dateEpoch: Date.parse(timeString.substring(0, 10)),
        timestampEpoch: Date.parse(timeString)
    }
    const assignedTo = showAssignedTo ? refund.assignedTo : null;
    const transactionAmount = refund.depositAmount.format_money();
    const refundAmount = refund.amount.format_money();
    const status = refund.status;
    const actions: JSX.Element = OptimizedRefundsExceptionsActions( true, null, refund);
    const transactionIds = {
        spsTransactionId: refund.originalDepositTransId,
        providerRefId: refund.providerRefTxnId
    };
    const data: OptimizedRefundExceptionTableData = {
        divisionId,
        billingAccountNumbers,
        timestamp,
        assignedTo,
        transactionAmount,
        refundAmount,
        status,
        actions,
        transactionIds,
        optimizedRefund: refund
    }
    return data;

}