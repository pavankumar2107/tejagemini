import {
	Allocation,
	ElectronicFundsTransfer, ElectronicFundsTransferReturn,
	Transaction,
} from "research";
import {
	PaymentDetails,
	TimestampDetails,
} from "../TableColumnHelper.types";
import {
	BillerNotificationStatus, EFTReturnReasonCode,
	EFTReturnStatus,
	PaymentMethod,
} from "../../../enums/research";
import { PaymentDepositTypeTexts } from "../../../enums/research-enum-helper";
import { getPaymentMethodInfoName } from "../../Utilities/PaymentMethodUtils";
import { getNotificationStatus } from "../../Utilities/BillerNotificationStatusIcon";

type TxnFeeAmount = {
	transaction: number;
	fee: number;
	feeReversed: boolean;
};

type ReasonCodeDetails = {
	reasonCode: string;
	description: string;
};

function getFeeReversalAllocation(EFTReturn?: ElectronicFundsTransferReturn): Allocation | undefined {
	return EFTReturn.allocations.find(s =>
		s.amount == EFTReturn.returnFee &&
		s.reversals != null &&
		s.reversals.length > 0
	);
}

export type ReturnsTransactionTableData = {
	divisionId: string[];
	billingAccountNumbers: string[];
	notificationStatus: {
		status: BillerNotificationStatus;
		allocations: Allocation[];
	};
	sequenceNumber: string;
	transactionId: string;
	returnDate: TimestampDetails;
	forteReceivedDate: TimestampDetails;
	forteStatus: string;
	returnAmount: TxnFeeAmount;
	collectedAmount: TxnFeeAmount;
	paymentDetails: PaymentDetails;
	reason: ReasonCodeDetails;
	status: string;
	transaction: Transaction;
	return: ElectronicFundsTransferReturn;
	returnsAllocations: Allocation[];
};

export function mapReturnsTransactionToData(
	transaction: Transaction,
): ReturnsTransactionTableData {
	const eft = transaction.paymentTransaction.payment.paymentMethodInfo as ElectronicFundsTransfer;

	const divisionId = transaction.paymentTransaction.allocations.map(
		(allocation: Allocation): string => allocation.scDivId
	);
	const billingAccountNumbers = transaction.paymentTransaction.allocations.map(
		(allocation: Allocation): string => allocation.ban
	);

	const returnInfo = eft.return;

	const returnsAllocations = returnInfo.allocations;
	const notificationStatus = {
		status: getNotificationStatus(returnsAllocations),
		allocations: returnsAllocations
	};

	const sequenceNumber = returnInfo.sequenceNumber;

	const transactionId = transaction.paymentTransaction.cpsTransId;

	const returnDateString = returnInfo.returnTimestamp as unknown as string;
	const returnDate: TimestampDetails = {
		originalTimestamp: returnDateString,
		dateEpoch: Date.parse(returnDateString.substring(0, 10)),
		timestampEpoch: Date.parse(returnDateString),
	};

	const forteDateString = returnInfo.forteReturnTimestamp as unknown as string;
	const forteReceivedDate: TimestampDetails = {
		originalTimestamp: forteDateString,
		dateEpoch: forteDateString ? Date.parse(returnDateString.substring(0, 10)) : 0,
		timestampEpoch: forteDateString ? Date.parse(returnDateString) : 0,
	};

	let forteStatus: string;
	if( forteDateString ){
		forteStatus = `Forte processing for: ${Math.round(
			new Date(
				new Date().getTime()
				-
				new Date(forteReceivedDate.originalTimestamp).getTime()
			)
				.getTime()/1000/60/60/24
		)} days`;
	}else{
		forteStatus = returnInfo.returnStatus === EFTReturnStatus.PROCESSING ? "Forte processing" : "Not in Forte";
	}

	const returnAmount: TxnFeeAmount = {
		transaction: returnInfo.returnAmount,
		fee: returnInfo.returnFee,
		feeReversed: !!getFeeReversalAllocation( returnInfo )
	};

	const collectedAmount: TxnFeeAmount = {
		transaction: returnInfo.returnAmountCollected && returnInfo.returnAmountCollected || 0,
		fee: returnInfo.returnFeeCollected || 0,
		feeReversed: !!getFeeReversalAllocation( returnInfo )
	};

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

	paymentDetails.paymentType = "EFT";
	paymentDetails.last4 = (
		paymentMethodInfo as ElectronicFundsTransfer
	).maskedAccountNumber;
	paymentDetails.name = getPaymentMethodInfoName(
		PaymentMethod[paymentMethod as keyof typeof PaymentMethod],
		paymentMethodInfo
	);

	const reason: ReasonCodeDetails = {
		reasonCode: "",
		description: ""
	};
	if (transaction.paymentTransaction.payment.paymentMethodIdentifier == PaymentMethod.CC) {
		reason.reasonCode = "WITHDRAWN";
		reason.description = "WITHDRAWN";
	} else if (transaction.paymentTransaction.payment.paymentMethodIdentifier == PaymentMethod.EFT) {
		try {
			reason.reasonCode = returnInfo.returnReasonCode.toString();
		} catch (error) {
			console.error("Found return without reason code", transaction, eft);
		}

		const reasonCode = new EFTReturnReasonCode(reason.reasonCode);
		reason.description = `${eft.return.returnType} (${reasonCode.getName()}) - ${reasonCode.getValue().remove_underscores()}`;
	}

	const status: string = returnInfo.returnStatus;

	const data: ReturnsTransactionTableData = {
		divisionId,
		billingAccountNumbers,
		notificationStatus,
		sequenceNumber,
		transactionId,
		returnDate,
		forteReceivedDate,
		forteStatus,
		returnAmount,
		collectedAmount,
		paymentDetails,
		reason,
		status,
		transaction,
		return: returnInfo,
		returnsAllocations,
	};

	return data;
}
