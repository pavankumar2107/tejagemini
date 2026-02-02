import {TimestampDetails} from "../../TableColumnHelper.types";
import {RefundTransaction} from "../../../../Refund_Portal/Research/Refund.types";
import {Allocation} from "research";
import {resolveBillerInstanceId} from "../../../Utilities/AllocationHelper";
import {RefundExceptionsStatusBadge} from "./RefundExceptionsStatusBadge";
import {RefundExceptionsActions} from "./RefundExceptionsActions";
import {getTransactionIds, TransactionIdSet} from "../../Cells/SPSTransactionIDCell";


export type RefundExceptionTableData = {
    divisionId: string[],
    billingAccountNumbers: string[],
    billerIds: string[],
    timestamp: TimestampDetails,
    assignedTo?: string,
    transactionAmount: string,
    refundAmount: string,
    status: string,
    actions: JSX.Element,
    transactionIds: TransactionIdSet,
    refundTransaction: RefundTransaction
}

export function mapRefundExceptionToData(
    transaction: RefundTransaction,
    showAssignedTo: boolean
): RefundExceptionTableData {
    const divisionId = transaction.refund.allocations.map(
        (allocation: Allocation): string => allocation.scDivId
    );
    const billingAccountNumbers = transaction.refund.allocations.map(
        (allocation: Allocation): string => allocation.ban
    );
    const billerIds = transaction.refund.allocations.map(
        (allocation: Allocation): string => resolveBillerInstanceId(allocation.billerInstanceId, allocation)
    );

    const timeString = transaction.refund.timestamp as unknown as string;
    const timestamp: TimestampDetails = {
        originalTimestamp: timeString,
        dateEpoch: Date.parse(timeString.substring(0, 10)),
        timestampEpoch: Date.parse(timeString)
    }
    const assignedTo = showAssignedTo ? transaction.refund.assignedTo.name.combined_name : null;
    const transactionAmount = transaction.transaction.paymentTransaction.amount.format_money();
    const refundAmount = transaction.refund.amount.format_money();
    const status = transaction.refund.status;
    const actions: JSX.Element = RefundExceptionsActions(transaction);
    const transactionIds = getTransactionIds(transaction.transaction.paymentTransaction);
    const refundTransaction = transaction;
    const data: RefundExceptionTableData = {
        divisionId,
        billingAccountNumbers,
        billerIds,
        timestamp,
        assignedTo,
        transactionAmount,
        refundAmount,
        status,
        actions,
        transactionIds,
        refundTransaction
    }
    return data;

}