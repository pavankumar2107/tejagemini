import { MisappliedPaymentRequestOptimized, MisappliedPaymentWithOriginalTransaction } from "research";
import {TimestampDetails} from "../../TableColumnHelper.types";
import { MisappliedPaymentMyTaskActions } from "./MisappliedPaymentMyTaskActions";
import CreditServicesGlobals from "global";
// Update the import path to the correct location of PaymentExceptionsStatus
import { PaymentExceptionsStatus } from "../../../../enums/research";

export type MisappliedTableData = {
    transactionId: string,
    timestamp: TimestampDetails,
    tmsTicket: string,
    totalAmount: number,
    approvedBy?: CreditServicesGlobals.BasicUser,
    actions: JSX.Element,
    misappliedTransaction: MisappliedPaymentWithOriginalTransaction
}

export type MisappliedOptimizedTableData = {
    transactionId: string,
    exceptionId: string,
    timestamp: TimestampDetails,
    tmsTicket: string,
    totalAmount: number,
    approvedBy?: string,
    actions: string,
    purged: boolean,
    status: PaymentExceptionsStatus

}

export function mapMisappliedToData(
    misappliedTransaction: MisappliedPaymentWithOriginalTransaction
): MisappliedTableData {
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
    const actions: JSX.Element = MisappliedPaymentMyTaskActions(misappliedTransaction);

    const data: MisappliedTableData = {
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

export function mapMisappliedOptimizedToData(
    misappliedTransaction: MisappliedPaymentRequestOptimized
): MisappliedOptimizedTableData {
    const transactionId = misappliedTransaction.originalDepositTransId;
    const timeString = misappliedTransaction.createdAt as unknown as string;
    const timestamp: TimestampDetails = {
        originalTimestamp: timeString,
        dateEpoch: timeString ? Date.parse(timeString.substring(0, 10)) : 0,
        timestampEpoch: timeString ? Date.parse(timeString) : 0
    }
    const tmsTicket = misappliedTransaction.ticketNumber;
    const totalAmount = misappliedTransaction.totalAmount;
    const approvedBy = misappliedTransaction.approvedBy;
    const actions = "view info";
    const exceptionId = misappliedTransaction.exceptionId;
    const status = misappliedTransaction.status;

    const data: MisappliedOptimizedTableData = {
        transactionId,
        exceptionId,
        timestamp,
        tmsTicket,
        totalAmount,
        approvedBy,
        actions,
        purged: false,
        status
    }
    return data;
}