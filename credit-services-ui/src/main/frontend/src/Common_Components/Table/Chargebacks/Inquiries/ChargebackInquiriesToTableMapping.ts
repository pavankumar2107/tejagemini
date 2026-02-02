import {ChargebackTransaction} from "../Research/BaseResearchChargebacksTable";
import {Allocation} from "research";


export type ChargebackInquiryTableData = {
    chargebackTransaction: ChargebackTransaction,
    sequenceNumber: string,
    chargebackInitiatedDate: Date,
    paymentTransactionTimestamp: Date,
    chargebackAmount: number,
    transactionAmount: number,
    divisionIds: string[],
    billingAccountNumbers: string[]
}

export function mapChargebackInquiryToData(transaction: ChargebackTransaction): ChargebackInquiryTableData {
    const chargebackTransaction = transaction;
    const sequenceNumber = transaction.chargeback.sequenceNumber;
    const chargebackInitiatedDate = transaction.chargeback.chargebackInitiatedDate;
    const paymentTransactionTimestamp = transaction.transaction.paymentTransaction.timestamp;
    const chargebackAmount = transaction.chargeback.chargebackAmount;
    const transactionAmount = transaction.transaction.paymentTransaction.amount;
    const divisionIds = transaction.transaction.paymentTransaction.allocations.map(
        (allocation: Allocation): string => allocation.scDivId
    );
    const billingAccountNumbers = transaction.transaction.paymentTransaction.allocations.map(
        (allocation: Allocation): string => allocation.ban
    );
    return {
        chargebackTransaction,
        sequenceNumber,
        chargebackInitiatedDate,
        paymentTransactionTimestamp,
        chargebackAmount,
        transactionAmount,
        divisionIds,
        billingAccountNumbers
    };
}