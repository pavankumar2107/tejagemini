import {
	Allocation,
	ArchivedPaymentExceptions,
	CreditCard,
	ElectronicFundsTransfer,
	Transaction
} from "research";
import { resolveBillerInstanceId } from "../../Utilities/AllocationHelper";
import { getTransactionIds, TransactionIdSet } from "../Cells/SPSTransactionIDCell";
import { PaymentDetails, StatusDetails, TimestampDetails } from "../TableColumnHelper.types";
import { PaymentExceptionsStatus, PaymentMethod } from "../../../enums/research";
import { PaymentDepositTypeTexts } from "../../../enums/research-enum-helper";
import { getPaymentMethodInfoName } from "../../Utilities/PaymentMethodUtils";
import { TransactionActions } from "./TransactionActions";

export type TransactionTableData = {
	divisionId: string[];
	billingAccountNumbers: string[];
	billers: string[];
	transactionIds: TransactionIdSet;
	timestamp?: TimestampDetails;
	amount: number;
	status: StatusDetails;
	channel: string;
	paymentDetails: PaymentDetails;
	transaction: Transaction;
	actions?: JSX.Element;
	hasArchivedPaymentExceptions?: ArchivedPaymentExceptions;
	
};

export function mapTransactionToData(
	transaction: Transaction,
	readonly: boolean,
	misappliedEnabled: boolean,
	hasArchivedPaymentExceptions?: ArchivedPaymentExceptions

): TransactionTableData {
	const divisionId = transaction.paymentTransaction.allocations.map(
		(allocation: Allocation): string => allocation.scDivId
	);
	const billingAccountNumbers = transaction.paymentTransaction.allocations.map(
		(allocation: Allocation): string => allocation.ban
	);
	const billers = transaction.paymentTransaction.allocations.map(
		(allocation: Allocation): string =>
			resolveBillerInstanceId(allocation.billerInstanceId, allocation)
	);

	const transactionIds = getTransactionIds(transaction.paymentTransaction);

	const timeString = transaction.paymentTransaction.timestamp as unknown as string;
	const timestamp: TimestampDetails | null = timeString ? {
		originalTimestamp: timeString,
		dateEpoch: Date.parse(timeString.substring(0, 10)),
		timestampEpoch: Date.parse(timeString),
	} : null;

	const amount = transaction.paymentTransaction.amount;

	const status: StatusDetails = {
		status: Object.values(transaction.refunds).some(
			(s) => s.status == PaymentExceptionsStatus.EXCEPTION
		)
			? "UNHANDLED REFUND EXCEPTION"
			: transaction.paymentTransaction.status.remove_underscores(),
		transaction,
	};

	const channel = transaction.paymentTransaction.payment.channel;

	const paymentMethodInfo =
		transaction.paymentTransaction.payment.paymentMethodInfo;
	const paymentMethod =
		transaction.paymentTransaction.payment.paymentMethodIdentifier;

	const paymentDetails = {
		name: "",
		paymentType: "",
		last4: "",
		paymentFrequency: Object(PaymentDepositTypeTexts)[
			transaction.paymentTransaction.payment.paymentDepositType
			],
	};

	switch (PaymentMethod[paymentMethod as keyof typeof PaymentMethod]) {
	case "CC":
		paymentDetails.paymentType = (paymentMethodInfo as CreditCard).cardType;
		paymentDetails.last4 = (paymentMethodInfo as CreditCard).cardLastFour;
		paymentDetails.name = getPaymentMethodInfoName(
			PaymentMethod[paymentMethod as keyof typeof PaymentMethod],
			paymentMethodInfo
		);
		break;

	case "EFT":
		paymentDetails.paymentType = "EFT";
		paymentDetails.last4 = (
			paymentMethodInfo as ElectronicFundsTransfer
		).maskedAccountNumber;
		paymentDetails.name = getPaymentMethodInfoName(
			PaymentMethod[paymentMethod as keyof typeof PaymentMethod],
			paymentMethodInfo
		);
		break;

	case "CASH":
		paymentDetails.paymentType = "Cash";
		break;

	case "GENERIC":
		paymentDetails.paymentType = "N/A";
		break;
	}

	const data: TransactionTableData = {
		divisionId,
		billingAccountNumbers,
		billers,
		transactionIds,
		timestamp,
		amount,
		paymentDetails,
		status,
		channel,
		transaction,
		hasArchivedPaymentExceptions
	};

	if( !readonly ){
		data.actions = TransactionActions( transaction, misappliedEnabled );
	}

	return data;
}

