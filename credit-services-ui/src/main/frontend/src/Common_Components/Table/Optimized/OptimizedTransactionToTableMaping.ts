import {
    Allocation,
    ArchivedPaymentExceptions,
    CreditCard, CustomerIdentity,
    ElectronicFundsTransfer, OptimizedTransaction,
    Transaction
} from "research";
import { resolveBillerInstanceId } from "../../Utilities/AllocationHelper";
import { getTransactionIds, TransactionIdSet } from "../Cells/SPSTransactionIDCell";
import { PaymentDetails, StatusDetails, OptimizedStatusDetails, TimestampDetails } from "../TableColumnHelper.types";
import { PaymentExceptionsStatus, PaymentMethod } from "../../../enums/research";
import { PaymentDepositTypeTexts } from "../../../enums/research-enum-helper";
import { getPaymentMethodInfoName } from "../../Utilities/PaymentMethodUtils";
import { TransactionActions } from "../PrimaryResearchTables/TransactionActions";
import {OptimizedTransactionStatusCell} from "../Cells/OptimizedTransactionStatusCell";
import {OptimizedTransactionActions} from "./OptimizedTransactionActions";
import {Button} from "react-bootstrap";

export type OptimizedTransactionTableData = {
    divisionId: string[];
    billingAccountNumbers: string[];
    transactionIds: TransactionIdSet;
    timestamp?: TimestampDetails;
    amount: number;
    status: JSX.Element;
    channel: string;
    paymentDetails: PaymentDetails;
    transaction: OptimizedTransaction;
    actions?: JSX.Element;
};

export function mapOptimizedTransactionToData(
    transaction: OptimizedTransaction,
    misappliedEnabled: boolean,

): OptimizedTransactionTableData {
    const divisionId = transaction.allocations.map(
        (allocation: CustomerIdentity): string => allocation.spectrumCoreDivisionId
    );
    const billingAccountNumbers = transaction.allocations.map(
        (allocation: CustomerIdentity): string => allocation.billingAccountNumber
    );

    const transactionIds: TransactionIdSet = {
        spsTransactionId: transaction.transId,
        providerRefId: transaction.providerRefTxnId
    };

    const timeString = transaction.date as unknown as string;
    const timestamp: TimestampDetails | null = timeString ? {
        originalTimestamp: timeString,
        dateEpoch: Date.parse(timeString.substring(0, 10)),
        timestampEpoch: Date.parse(timeString),
    } : null;

    const amount = transaction.amount;

    const status: JSX.Element = OptimizedTransactionStatusCell({transaction});

    const channel = transaction.channel;

    const paymentDetails = {
        name: "",
        paymentType: "",
        last4: "",
        paymentFrequency: "one-time"
    };

    switch (transaction.pymtMethodType) {
        default:
            paymentDetails.paymentType = transaction.pymtMethodType;
            paymentDetails.last4 = transaction.lastFour;
            paymentDetails.name = transaction.holderName;
            break;
        case "CASH":
            paymentDetails.paymentType = "Cash"
            break;
        case "GENERIC":
            paymentDetails.paymentType = "N/A"
            break;
        case "RECURRING":
            paymentDetails.paymentFrequency = "recurring"

    }


    const data: OptimizedTransactionTableData = {
        divisionId,
        billingAccountNumbers,
        transactionIds,
        timestamp,
        amount,
        paymentDetails,
        status,
        channel,
        transaction,
    };


    data.actions = OptimizedTransactionActions( transaction, misappliedEnabled );

    return data;
}

