import { MisappliedPaymentWithOriginalTransaction } from "research";
import {TimestampDetails} from "../../TableColumnHelper.types";
import { MisappliedPaymentApprovalActions } from "./MisappliedPaymentApprovalActions";
import CreditServicesGlobals from "global";

export type MisappliedApprovalTableData = {
    transactionId: string,
    timestamp: TimestampDetails,
    tmsTicket: string,
    totalAmount: number,
    approvedBy?: CreditServicesGlobals.BasicUser,
    actions: JSX.Element,
    misappliedTransaction: MisappliedPaymentWithOriginalTransaction
}

export function mapMisappliedApprovalToData(
    misappliedTransaction: MisappliedPaymentWithOriginalTransaction
): MisappliedApprovalTableData {
    const transactionId = misappliedTransaction.misappliedPayment.originalTransId;
    const timeString = misappliedTransaction.misappliedPayment.createdAt as unknown as string;
    const timestamp: TimestampDetails = {
        originalTimestamp: timeString,
        dateEpoch: timeString ? Date.parse(timeString.substring(0, 10)) : 0,
        timestampEpoch: timeString ? Date.parse(timeString) : 0
    }
    const tmsTicket = misappliedTransaction.misappliedPayment.tmsTicketNumber;
    const totalAmount = misappliedTransaction.misappliedPayment.amount;
    const approvedBy = misappliedTransaction.misappliedPayment.approvedBy;
    const actions: JSX.Element = MisappliedPaymentApprovalActions(misappliedTransaction);

    const data: MisappliedApprovalTableData = {
        transactionId,
        timestamp,
        tmsTicket,
        totalAmount,
        approvedBy,
        actions,
        misappliedTransaction
    }
    return data;
}