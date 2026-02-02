import {ChargebackTransaction} from "../Research/BaseResearchChargebacksTable";
import {ChargebackStatus, CreditCardChargebackSource} from "../../../../enums/research";
import {Allocation, Payment} from "research";
import {getTransactionIds, TransactionIdSet} from "../../Cells/SPSTransactionIDCell";

export type ResearchChargebackTableData = {
    source: CreditCardChargebackSource,
    allocations: Allocation[] | null,
    paymentTransaction: Payment,
    sequenceNumber: string,
    chargebackAmount: number,
    transactionAmount: number,
    chargebackStatus: ChargebackStatus,
    chargebackTransaction: ChargebackTransaction,
    transactionIds: TransactionIdSet,
    billingAccountNumbers: string[],
    divisionIds: string[]
};

export function mapResearchChargebackToData(
    transaction: ChargebackTransaction
): ResearchChargebackTableData {
    const source = transaction.chargeback.source;
    const allocations = transaction.chargeback.allocations;
    const paymentTransaction = transaction.transaction.paymentTransaction;
    const sequenceNumber = transaction.chargeback.sequenceNumber;
    const transactionAmount = transaction.transaction.paymentTransaction.amount;
    const chargebackStatus = transaction.chargeback.chargebackStatus;
    const chargebackTransaction = transaction;
    const chargebackAmount = transaction.chargeback.chargebackAmount;
    const transactionIds = getTransactionIds(transaction.transaction.paymentTransaction);
    const billingAccountNumbers = allocations.map(
        (allocation: Allocation): string => allocation.ban
    );
    const divisionIds = transaction.transaction.paymentTransaction.allocations.map(
        (allocation: Allocation): string => allocation.scDivId
    );

    return {
        source,
        allocations,
        paymentTransaction,
        sequenceNumber,
        chargebackAmount,
        transactionAmount,
        chargebackStatus,
        chargebackTransaction,
        transactionIds,
        billingAccountNumbers,
        divisionIds
    };
}