import {AbortableResponse} from "../Common_Components/Components/Interceptor";

export enum APIResponseErrorCode {
	UNHANDLED_ERROR,
	UPLOAD_DUPLICATE_FILE_ERROR,
	BLACKLIST_FILE_INVALID
}

export enum ArchivedTransactionStatus {
	PENDING = "PENDING",
	AUTHORIZED = "AUTHORIZED",
	PENDING_CHILDREN = "PENDING_CHILDREN",
	SUBMITTING = "SUBMITTING",
	SUBMITTED = "SUBMITTED",
	PROVIDER = "PROVIDER",
	COMPLETE = "COMPLETE",
	COMPLETE_ERROR = "COMPLETE_ERROR",
	CANCELLED = "CANCELLED"
}

export enum IncompleteFailedStatus {
	PENDING = "PENDING",
	FAILED = "FAILED",
	CANCELLED = "CANCELLED"
}

export enum TransactionStatus {
	COMPLETE = "COMPLETE",
	FULLY_REFUNDED = "FULLY_REFUNDED",
	PARTIALLY_REFUNDED = "PARTIALLY_REFUNDED",
	REFUND_IN_PROGRESS = "REFUND_IN_PROGRESS",
	RETURNED = "RETURNED",
	AUTH_WITHDRAWN = "AUTH_WITHDRAWN",
	REFUND_REJECTED = "REFUND_REJECTED",
	COMPLETE_ERROR = "FAILED",
	INCOMPLETE = "PENDING",
	CANCELLED = "CANCELLED"
}

export enum RefundMethod {
	ORIGINAL = "ORIGINAL",
	// the below are NOT YET IMPLEMENTED
	//PREPAID = "PREPAID",
	//CHECK = "CHECK" // cheque
}

export enum PaymentExceptionsStatus {
	ABANDONED = "ABANDONED",
	PENDING = "PENDING",
	SUBMITTED = "SUBMITTED",
	PENDING_APPROVAL = "PENDING_APPROVAL",
	APPROVED = "APPROVED",
	REJECTED = "REJECTED",
	COMPLETE = "COMPLETE",
	EXCEPTION = "EXCEPTION",
	CANCELLED = "CANCELLED",
	COMPLETE_ERROR = "COMPLETE_ERROR"
}

export enum PaymentMethod {
	CC = "CC",
	EFT = "EFT",
	CASH = "CASH",
	GENERIC = "GENERIC"
}

export enum PaymentDepositType {
	DEPOSIT = "DEPOSIT",
	CONDITIONAL_DEPOSIT = "CONDITIONAL_DEPOSIT"
}

export enum RefundRequestType {
	CUSTOMER_SATISFACTION = "CUSTOMER_SATISFACTION",
	DUPLICATE_PAYMENT = "DUPLICATE_PAYMENT",
	OVERPAYMENT = "OVERPAYMENT",
	SERVICE_DISRUPTION = "SERVICE_DISRUPTION",
	UNKNOWN = "UNKNOWN"
}

export enum RefundReasonCode {
	DUPLICATE_PAYMENT = "DUPLICATE_PAYMENT",
	OVERPAYMENT = "OVERPAYMENT",
	SLA = "SLA",
	DISCRETIONARY = "DISCRETIONARY",
	CANCELED = "CANCELED",
	PAID_IN_ERROR = "PAID_IN_ERROR",
	OTHER = "OTHER"
}

export enum ReversalReasonCode {
	REJECTED_BY_PROCESSOR = "REJECTED_BY_PROCESSOR",
	SYSTEM_ERROR = "SYSTEM_ERROR",
	OTHER = "OTHER"
}

export enum RefundExceptionCode {
	"EFT_ACCOUNT_CLOSED",
	// what else????
}

export enum RefundRejectionCode {
	"DISCRETIONARY",
	// what else????
}

export enum CC_ResponseCode {
	PASS = "PASS",
	FAIL = "FAIL"
}

export enum CC_AVS_ResponseCode {
	PASS = "PASS",
	FAIL = "FAIL",
	NOT_PERFORMED = "NOT_PERFORMED"
}

export enum CC_CVV_ResponseCode {
	PASS = "PASS",
	FAIL = "FAIL",
	NOT_PERFORMED = "NOT_PERFORMED"
}

export enum EFT_ResponseCode {
	PASS = "PASS",
	FAIL = "FAIL"
}

export enum BillerNotificationType {
	REFUND_ADJ = "REFUND_ADJ",
    FAILED_REFUND_ADJ = "FAILED_REFUND_ADJ",

    CHARGEBACK_INITIAL_ADJ = "CHARGEBACK_INITIAL_ADJ",
    FAILED_CHARGEBACK_INITIAL_ADJ = "FAILED_CHARGEBACK_INITIAL_ADJ",
    CHARGEBACK_WIN_ADJ = "CHARGEBACK_WIN_ADJ",
    FAILED_CHARGEBACK_WON_ADJ = "FAILED_CHARGEBACK_WON_ADJ",
    CHARGEBACK_LOSS_ADJ = "CHARGEBACK_LOSS_ADJ",
    FAILED_CHARGEBACK_LOSS_ADJ = "FAILED_CHARGEBACK_LOSS_ADJ",

    RETURN_ADJ = "RETURN_ADJ",
    FAILED_RETURN_ADJ = "FAILED_RETURN_ADJ",
    RETURN_ADJ_FEE = "RETURN_ADJ_FEE"
}

export enum BillerNotificationStatus {
    FAILED = "FAILED",
    WAITING = "WAITING",
    NOTIFIED = "NOTIFIED",
	PENDING = "PENDING",
	SKIPPED = "SKIPPED",
	NONE_SENT = "NONE_SENT"
}

export enum ChargebackResult {
	WON = "WON",
	LOST = "LOST",
	COMPLIANCE = "COMPLIANCE"
}

export enum ChargebackEventType {
	RECEIVED = "RECEIVED",
    ACCEPTED = "ACCEPTED",
    CHALLENGED = "CHALLENGED",
    CHALLENGED_LOST = "CHALLENGED_LOST",
    CHALLENGED_WON = "CHALLENGED_WON",
    COMPLIANCE = "COMPLIANCE"
}

export enum ChargebackStatus {
	INITIATED = "INITIATED",
	RESPONSE_NEEDED = "RESPONSE_NEEDED",
	REPRESENTMENT = "REPRESENTMENT", // TODO: this needs to be deprecated
	FINALIZED = "FINALIZED"
}

export enum ChargebackReasonCode {
	FRAUD = "Fraud/Not authorized",
	SERVICE = "Service Disputes",
	PAY_DISPUTE = "Payment/Credit Disputes",
	CANCELLATION = "Cancelled recurring",
	OTHER = "Other",
	INQUIRY = "Inquiry/Ticket Retrievals"
}

export interface ChargebackVendorReasonCode {
	vendor: string;
	reasonCode: string;
	description: string;
	canonicalReasonCode: string;
}
export interface ChargebackVendorReasonCodes {
	[identifier: string]: ChargebackVendorReasonCode;
}
export const ChargebackVendorReasonCodes: ChargebackVendorReasonCodes = { // pseudo enum! TS compiles enums to objects anyway, since there's no native support for them in JS, so this isn't really cheating
	"V_27": { vendor: "VISA", reasonCode: "27", description: "IIAS Healthcare Retrieval Request", canonicalReasonCode: "OTHER" },
	"V_28": { vendor: "VISA", reasonCode: "28", description: "Cardholder request for copy with Signature", canonicalReasonCode: "OTHER" },
	"V_30": { vendor: "VISA", reasonCode: "30", description: "Services Not Rendered/Merchandise Not Received", canonicalReasonCode: "SERVICE" },
	"V_33": { vendor: "VISA", reasonCode: "33", description: "Fraud analysis request/fraud investigation", canonicalReasonCode: "OTHER" },
	"V_34": { vendor: "VISA", reasonCode: "34", description: "Legal Process Request", canonicalReasonCode: "OTHER" },
	"V_41": { vendor: "VISA", reasonCode: "41", description: "Canceled Recurring Transaction", canonicalReasonCode: "CANCELLATION" },
	"V_53": { vendor: "VISA", reasonCode: "53", description: "Not As Described Or Defective Merchandise", canonicalReasonCode: "SERVICE" },
	"V_57": { vendor: "VISA", reasonCode: "57", description: "Fraudulent Multiple Transactions", canonicalReasonCode: "FRAUD" },
	"V_60": { vendor: "VISA", reasonCode: "60", description: "Requested Copy Illegible Or Invalid", canonicalReasonCode: "OTHER" },
	"V_62": { vendor: "VISA", reasonCode: "62", description: "Counterfeit Transaction", canonicalReasonCode: "FRAUD" },
	"V_70": { vendor: "VISA", reasonCode: "70", description: "Account Number On Warning Bulletin", canonicalReasonCode: "OTHER" },
	"V_71": { vendor: "VISA", reasonCode: "71", description: "Declined Authorization", canonicalReasonCode: "PAY_DISPUTE" },
	"V_72": { vendor: "VISA", reasonCode: "72", description: "Requested/Required Authorization Not Obtained", canonicalReasonCode: "PAY_DISPUTE" },
	"V_73": { vendor: "VISA", reasonCode: "73", description: "Expired Card", canonicalReasonCode: "OTHER" },
	"V_74": { vendor: "VISA", reasonCode: "74", description: "Late Presentment", canonicalReasonCode: "OTHER" },
	"V_75": { vendor: "VISA", reasonCode: "75", description: "Cardholder Does Not Recognize Transaction", canonicalReasonCode: "FRAUD" },
	"V_76": { vendor: "VISA", reasonCode: "76", description: "Incorrect Transaction Code", canonicalReasonCode: "PAY_DISPUTE" },
	"V_77": { vendor: "VISA", reasonCode: "77", description: "Non-Matching Account Number", canonicalReasonCode: "OTHER" },
	"V_78": { vendor: "VISA", reasonCode: "78", description: "Service Code Violation (International Only)", canonicalReasonCode: "OTHER" },
	"V_80": { vendor: "VISA", reasonCode: "80", description: "Incorrect Transaction Amount Or Account Number", canonicalReasonCode: "PAY_DISPUTE" },
	"V_81": { vendor: "VISA", reasonCode: "81", description: "Fraudulent Transaction - Card Present Environment", canonicalReasonCode: "FRAUD" },
	"V_82": { vendor: "VISA", reasonCode: "82", description: "Duplicate Processing (Foreign)", canonicalReasonCode: "PAY_DISPUTE" },
	"V_83": { vendor: "VISA", reasonCode: "83", description: "Fraudulent Transaction - Card Not Present Environment", canonicalReasonCode: "FRAUD" },
	"V_85": { vendor: "VISA", reasonCode: "85", description: "Credit Not Processed", canonicalReasonCode: "PAY_DISPUTE" },
	"V_86": { vendor: "VISA", reasonCode: "86", description: "Paid By Other Means", canonicalReasonCode: "PAY_DISPUTE" },
	"V_90": { vendor: "VISA", reasonCode: "90", description: "Services Not Rendered - Atm Or Visa Travelmoney Program Transactions", canonicalReasonCode: "SERVICE" },
	"V_93": { vendor: "VISA", reasonCode: "93", description: "Merchant Fraud Performance Program (International Only)", canonicalReasonCode: "FRAUD" },
	"V_96": { vendor: "VISA", reasonCode: "96", description: "Transaction Exceeds Limited Amount", canonicalReasonCode: "OTHER" },
	"V_98": { vendor: "VISA", reasonCode: "98", description: "Compliance Chargeback", canonicalReasonCode: "OTHER" },
	"V_RJ": { vendor: "VISA", reasonCode: "RJ", description: "Rejected Item", canonicalReasonCode: "OTHER" },
	"V_RV": { vendor: "VISA", reasonCode: "RV", description: "Chargeback Reversal", canonicalReasonCode: "OTHER" },
	"V_10.1": { vendor: "VISA", reasonCode: "10.1", description: "Counterfeit Trans/Mag Stripe Pos Fraud", canonicalReasonCode: "FRAUD" },
	"V_10.2": { vendor: "VISA", reasonCode: "10.2", description: "Fraudulent Trans-Card Present", canonicalReasonCode: "FRAUD" },
	"V_10.3": { vendor: "VISA", reasonCode: "10.3", description: "Fraudulent Trans-Card Present", canonicalReasonCode: "FRAUD" },
	"V_10.4": { vendor: "VISA", reasonCode: "10.4", description: "Fraud Trans - Card Absent Environment", canonicalReasonCode: "FRAUD" },
	"V_10.5": { vendor: "VISA", reasonCode: "10.5", description: "Risk Identification Service", canonicalReasonCode: "FRAUD" },
	"V_11.1": { vendor: "VISA", reasonCode: "11.1", description: "Account Number On Warning Bulletin", canonicalReasonCode: "OTHER" },
	"V_11.2": { vendor: "VISA", reasonCode: "11.2", description: "Declined Authorization", canonicalReasonCode: "PAY_DISPUTE" },
	"V_11.3": { vendor: "VISA", reasonCode: "11.3", description: "Requested/Required Auth Not Obtained", canonicalReasonCode: "FRAUD" },
	"V_12.1": { vendor: "VISA", reasonCode: "12.1", description: "Late Presentment", canonicalReasonCode: "OTHER" },
	"V_12.2": { vendor: "VISA", reasonCode: "12.2", description: "Incorrect Trans/Or Currency Code", canonicalReasonCode: "PAY_DISPUTE" },
	"V_12.3": { vendor: "VISA", reasonCode: "12.3", description: "Incorrect Trans/Or Currency Code", canonicalReasonCode: "PAY_DISPUTE" },
	"V_12.4": { vendor: "VISA", reasonCode: "12.4", description: "Non-Matching Account Number", canonicalReasonCode: "OTHER" },
	"V_12.5": { vendor: "VISA", reasonCode: "12.5", description: "Incorrect Trans Amount Or Acct Number", canonicalReasonCode: "PAY_DISPUTE" },
	"V_12.6.1": { vendor: "VISA", reasonCode: "12.6.1", description: "Duplicate Processing", canonicalReasonCode: "PAY_DISPUTE" },
	"V_12.6.2": { vendor: "VISA", reasonCode: "12.6.2", description: "Paid By Other Means", canonicalReasonCode: "PAY_DISPUTE" },
	"V_12.7": { vendor: "VISA", reasonCode: "12.7", description: "Requested/Required Auth Not Obtained", canonicalReasonCode: "FRAUD" },
	"V_13.1": { vendor: "VISA", reasonCode: "13.1", description: "Services Not Rendered/Mdse Not Recvd", canonicalReasonCode: "SERVICE" },
	"V_13.2": { vendor: "VISA", reasonCode: "13.2", description: "Cancelled Recurring Transaction", canonicalReasonCode: "CANCELLATION" },
	"V_13.3": { vendor: "VISA", reasonCode: "13.3", description: "Not As Described Or Defective", canonicalReasonCode: "SERVICE" },
	"V_13.4": { vendor: "VISA", reasonCode: "13.4", description: "Not As Described Or Defective", canonicalReasonCode: "SERVICE" },
	"V_13.5": { vendor: "VISA", reasonCode: "13.5", description: "Not As Described Or Defective", canonicalReasonCode: "SERVICE" },
	"V_13.6": { vendor: "VISA", reasonCode: "13.6", description: "Credit Not Processed", canonicalReasonCode: "PAY_DISPUTE" },
	"V_13.7": { vendor: "VISA", reasonCode: "13.7", description: "Credit Not Processed", canonicalReasonCode: "PAY_DISPUTE" },
	"V_13.8": { vendor: "VISA", reasonCode: "13.8", description: "Credit Not Processed", canonicalReasonCode: "PAY_DISPUTE" },
	"V_13.9": { vendor: "VISA", reasonCode: "13.9", description: "Services Not Rendered/Mdse Not Recvd", canonicalReasonCode: "SERVICE" },

	"M_01": { vendor: "MC", reasonCode: "01", description: "Non-Receipt Of Requested Item", canonicalReasonCode: "OTHER" },
	"M_02": { vendor: "MC", reasonCode: "02", description: "Requested Item Illegible", canonicalReasonCode: "OTHER" },
	"M_05": { vendor: "MC", reasonCode: "05", description: "Cardholder does not agree with amount billed", canonicalReasonCode: "PAY_DISPUTE" },
	"M_07": { vendor: "MC", reasonCode: "07", description: "Account Number On Warning Bulletin", canonicalReasonCode: "OTHER" },
	"M_08": { vendor: "MC", reasonCode: "08", description: "Requested/Required Authorization Not Obtained", canonicalReasonCode: "FRAUD" },
	"M_12": { vendor: "MC", reasonCode: "12", description: "Non-Matching Account Number", canonicalReasonCode: "OTHER" },
	"M_21": { vendor: "MC", reasonCode: "21", description: "Cardholder does not recognize transaction", canonicalReasonCode: "FRAUD" },
	"M_22": { vendor: "MC", reasonCode: "22", description: "Chip Transaction Request", canonicalReasonCode: "OTHER" },
	"M_23": { vendor: "MC", reasonCode: "23", description: "Cardholder needs for personal records (tax record or business expense)", canonicalReasonCode: "OTHER" },
	"M_31": { vendor: "MC", reasonCode: "31", description: "Transaction Amount Differs", canonicalReasonCode: "PAY_DISPUTE" },
	"M_34": { vendor: "MC", reasonCode: "34", description: "Point Of Interaction Error", canonicalReasonCode: "PAY_DISPUTE" },
	"M_35": { vendor: "MC", reasonCode: "35", description: "Card Not Valid Or Expired", canonicalReasonCode: "OTHER" },
	"M_37": { vendor: "MC", reasonCode: "37", description: "Fraudulent Transaction - No Cardholder Authorization", canonicalReasonCode: "FRAUD" },
	"M_40": { vendor: "MC", reasonCode: "40", description: "Fraudulent Processing Of Transactions", canonicalReasonCode: "FRAUD" },
	"M_41": { vendor: "MC", reasonCode: "41", description: "Canceled Recurring Transaction", canonicalReasonCode: "CANCELLATION" },
	"M_42": { vendor: "MC", reasonCode: "42", description: "Late Presentment", canonicalReasonCode: "OTHER" },
	"M_43": { vendor: "MC", reasonCode: "43", description: "IIAS Healthcare Retrieval Request", canonicalReasonCode: "OTHER" },
	"M_46": { vendor: "MC", reasonCode: "46", description: "Original Transaction Currency Not Provided", canonicalReasonCode: "OTHER" },
	"M_47": { vendor: "MC", reasonCode: "47", description: "Unauthorized Transaction Exceeds Floor Limit", canonicalReasonCode: "PAY_DISPUTE" },
	"M_49": { vendor: "MC", reasonCode: "49", description: "Questionable Merchant Activity", canonicalReasonCode: "FRAUD" },
	"M_50": { vendor: "MC", reasonCode: "50", description: "Credit Posted As A Purchase", canonicalReasonCode: "OTHER" },
	"M_53": { vendor: "MC", reasonCode: "53", description: "Cardholder Dispute - Defective/Not As Described", canonicalReasonCode: "SERVICE" },
	"M_54": { vendor: "MC", reasonCode: "54", description: "Cardholder Dispute - Not Elsewhere Classified", canonicalReasonCode: "OTHER" },
	"M_55": { vendor: "MC", reasonCode: "55", description: "Non-Receipt Of Merchandise", canonicalReasonCode: "SERVICE" },
	"M_57": { vendor: "MC", reasonCode: "57", description: "Credit Card Activated Telphone Transaction", canonicalReasonCode: "OTHER" },
	"M_59": { vendor: "MC", reasonCode: "59", description: "Services Not Rendered", canonicalReasonCode: "SERVICE" },
	"M_60": { vendor: "MC", reasonCode: "60", description: "Credit Not Processed", canonicalReasonCode: "PAY_DISPUTE" },
	"M_62": { vendor: "MC", reasonCode: "62", description: "Counterfeit Transaction", canonicalReasonCode: "FRAUD" },
	"M_63": { vendor: "MC", reasonCode: "63", description: "Cardholder Does Not Recognize Transaction", canonicalReasonCode: "FRAUD" },
	"M_70": { vendor: "MC", reasonCode: "70", description: "Chip Liability Shift", canonicalReasonCode: "OTHER" },
	"M_71": { vendor: "MC", reasonCode: "71", description: "Chip/Pin Liability Shift", canonicalReasonCode: "OTHER" },
	"M_73": { vendor: "MC", reasonCode: "73", description: "Duplicate Transaction", canonicalReasonCode: "PAY_DISPUTE" },
	"M_74": { vendor: "MC", reasonCode: "74", description: "No Cardholder Authorization", canonicalReasonCode: "PAY_DISPUTE" },
	"M_75": { vendor: "MC", reasonCode: "75", description: "Credit Not Provided", canonicalReasonCode: "PAY_DISPUTE" },
	"M_79": { vendor: "MC", reasonCode: "79", description: "Goods or Services Not Provided", canonicalReasonCode: "SERVICE" },
	"M_98": { vendor: "MC", reasonCode: "98", description: "Compliance Chargeback", canonicalReasonCode: "OTHER" },
	"M_RJ": { vendor: "MC", reasonCode: "RJ", description: "Rejected Item", canonicalReasonCode: "OTHER" },
	"M_RV": { vendor: "MC", reasonCode: "RV", description: "Chargeback Reversal", canonicalReasonCode: "OTHER" },

	"D_AA": { vendor: "Discover", reasonCode: "AA", description: "Cardholder Does Not Recognize", canonicalReasonCode: "FRAUD" },
	"D_AL": { vendor: "Discover", reasonCode: "AL", description: "Cardholder Challenges The Validity Of An Airline Card Sale", canonicalReasonCode: "OTHER" },
	"D_AP": { vendor: "Discover", reasonCode: "AP", description: "Recurring Payments", canonicalReasonCode: "CANCELLATION" },
	"D_AT": { vendor: "Discover", reasonCode: "AT", description: "Authorization Non-Compliance", canonicalReasonCode: "FRAUD" },
	"D_AW": { vendor: "Discover", reasonCode: "AW", description: "Transaction Amount Differs", canonicalReasonCode: "PAY_DISPUTE" },
	"D_CA": { vendor: "Discover", reasonCode: "CA", description: "Cash Advance Dispute", canonicalReasonCode: "OTHER" },
	"D_CD": { vendor: "Discover", reasonCode: "CD", description: "Credit Posted As A Card Sale", canonicalReasonCode: "OTHER" },
	"D_CR": { vendor: "Discover", reasonCode: "CR", description: "Cancelled Reservation", canonicalReasonCode: "OTHER" },
	"D_DA": { vendor: "Discover", reasonCode: "DA", description: "Declined Authorization", canonicalReasonCode: "FRAUD" },
	"D_DP": { vendor: "Discover", reasonCode: "DP", description: "Duplicate Processing", canonicalReasonCode: "PAY_DISPUTE" },
	"D_EX": { vendor: "Discover", reasonCode: "EX", description: "Expired Card", canonicalReasonCode: "OTHER" },
	"D_IC": { vendor: "Discover", reasonCode: "IC", description: "Illegible Transaction Documentation", canonicalReasonCode: "OTHER" },
	"D_IN": { vendor: "Discover", reasonCode: "IN", description: "Invalid Card Number", canonicalReasonCode: "OTHER" },
	"D_IS": { vendor: "Discover", reasonCode: "IS", description: "Missing Signature", canonicalReasonCode: "OTHER" },
	"D_LP": { vendor: "Discover", reasonCode: "LP", description: "Late Presentation", canonicalReasonCode: "OTHER" },
	"D_NF": { vendor: "Discover", reasonCode: "NF", description: "Non-Receipt of Cash from ATM", canonicalReasonCode: "OTHER" },
	"D_PM": { vendor: "Discover", reasonCode: "PM", description: "Paid by Other Means", canonicalReasonCode: "PAY_DISPUTE" },
	"D_NA": { vendor: "Discover", reasonCode: "NA", description: "No Authorization", canonicalReasonCode: "FRAUD" },
	"D_NC": { vendor: "Discover", reasonCode: "NC", description: "Not Classified", canonicalReasonCode: "OTHER" },
	"D_NR": { vendor: "Discover", reasonCode: "NR", description: "Non-Response To Ticket Retrieval Request", canonicalReasonCode: "OTHER" },
	"D_RG": { vendor: "Discover", reasonCode: "RG", description: "Non-Receipt Of Goods Or Services", canonicalReasonCode: "SERVICE" },
	"D_RM": { vendor: "Discover", reasonCode: "RM", description: "Cardholder Disputes Quality Of Goods Or Services", canonicalReasonCode: "SERVICE" },
	"D_SV": { vendor: "Discover", reasonCode: "SV", description: "Stored Value Dispute", canonicalReasonCode: "OTHER" },
	"D_TF": { vendor: "Discover", reasonCode: "TF", description: "Violation Of Operating Regulations", canonicalReasonCode: "OTHER" },
	"D_DC": { vendor: "Discover", reasonCode: "DC", description: "Dispute Compliance", canonicalReasonCode: "OTHER" },
	"D_RN1": { vendor: "Discover", reasonCode: "RN1", description: "Amount Of Credit Was Not As Expected", canonicalReasonCode: "PAY_DISPUTE" },
	"D_RN2": { vendor: "Discover", reasonCode: "RN2", description: "Credit Not Processed", canonicalReasonCode: "PAY_DISPUTE" },
	"D_UA01": { vendor: "Discover", reasonCode: "UA01", description: "Fraud - Card Present Transaction", canonicalReasonCode: "FRAUD" },
	"D_UA02": { vendor: "Discover", reasonCode: "UA02", description: "Fraud - Card Not Present Transaction", canonicalReasonCode: "FRAUD" },
	"D_UA03": { vendor: "Discover", reasonCode: "UA03", description: "Sale Exceeded Authorization Amount", canonicalReasonCode: "OTHER" },
	"D_UA05": { vendor: "Discover", reasonCode: "UA05", description: "Fraud Chip Counterfeit Transaction", canonicalReasonCode: "FRAUD" },
	"D_UA06": { vendor: "Discover", reasonCode: "UA06", description: "Fraud  Chip and PIN Transaction", canonicalReasonCode: "FRAUD" },
	"D_U10": { vendor: "Discover", reasonCode: "U10", description: "Requested Trans Receipt For Swiped Card", canonicalReasonCode: "OTHER" },
	"D_U11": { vendor: "Discover", reasonCode: "U11", description: "Swiped Card Transaction - No Signature", canonicalReasonCode: "OTHER" },
	"D_U12": { vendor: "Discover", reasonCode: "U12", description: "Swiped Card Transaction - Invalid Signature", canonicalReasonCode: "OTHER" },
	"D_U18": { vendor: "Discover", reasonCode: "U18", description: "Swiped Card Transaction - Illegible Copy", canonicalReasonCode: "OTHER" },
	"D_U20": { vendor: "Discover", reasonCode: "U20", description: "Keyed Trans - Transaction Document Requested", canonicalReasonCode: "OTHER" },
	"D_U21": { vendor: "Discover", reasonCode: "U21", description: "Keyed Card Transaction - No Signature", canonicalReasonCode: "OTHER" },
	"D_U23": { vendor: "Discover", reasonCode: "U23", description: "Keyed Card Transaction - Invalid Imprint", canonicalReasonCode: "OTHER" },
	"D_U28": { vendor: "Discover", reasonCode: "U28", description: "Keyed Card Transaction - Illegible Copy", canonicalReasonCode: "OTHER" },
	"D_U30": { vendor: "Discover", reasonCode: "U30", description: "Trans Documents Requested For Card Not Present Transaction", canonicalReasonCode: "OTHER" },
	"D_U31": { vendor: "Discover", reasonCode: "U31", description: "Card Not Present Transaction - Invalid Proof Of Delivery", canonicalReasonCode: "OTHER" },
	"D_U32": { vendor: "Discover", reasonCode: "U32", description: "Avs Or Cid Failure In Card Not Present Transaction", canonicalReasonCode: "OTHER" },
	"D_U38": { vendor: "Discover", reasonCode: "U38", description: "Card Not Present Trans - Illegible Copy", canonicalReasonCode: "FRAUD" },
	"D_U99": { vendor: "Discover", reasonCode: "U99", description: "Non-Compliance With Operating Regulations", canonicalReasonCode: "OTHER" },
	"D_UNR": { vendor: "Discover", reasonCode: "UNR", description: "Fraud: Non-Response To Ticket Retrieval Request", canonicalReasonCode: "FRAUD" },
	"D_01": { vendor: "Discover", reasonCode: "01", description: "Transaction Documentation Request", canonicalReasonCode: "INQUIRY" },
	"D_03": { vendor: "Discover", reasonCode: "03", description: "Transaction Documentation Request Due to Cardholder Dispute", canonicalReasonCode: "INQUIRY" },
	"D_04": { vendor: "Discover", reasonCode: "04", description: "Transaction Documentation Request for Fraud Analysis", canonicalReasonCode: "INQUIRY" },
	"D_05": { vendor: "Discover", reasonCode: "05", description: "Good Faith Investigation", canonicalReasonCode: "INQUIRY" },
	
	"A_004": { vendor: "AMEX", reasonCode: "04", description: "Non-Receipt", canonicalReasonCode: "INQUIRY" },
	"A_021": { vendor: "AMEX", reasonCode: "21", description: "Cancelled", canonicalReasonCode: "INQUIRY" },
	"A_024": { vendor: "AMEX", reasonCode: "24", description: "Damaged/ defective", canonicalReasonCode: "INQUIRY" },
	"A_059": { vendor: "AMEX", reasonCode: "59", description: "Repair/Replace Request", canonicalReasonCode: "INQUIRY" },
	"A_061": { vendor: "AMEX", reasonCode: "61", description: "Credit Should be submitted as Charge, need more info", canonicalReasonCode: "INQUIRY" },
	"A_062": { vendor: "AMEX", reasonCode: "62", description: "Credit Process as Charge", canonicalReasonCode: "INQUIRY" },
	"A_063": { vendor: "AMEX", reasonCode: "63", description: "Dissatisfied", canonicalReasonCode: "INQUIRY" },
	"A_127": { vendor: "AMEX", reasonCode: "127", description: "No knowledge", canonicalReasonCode: "INQUIRY" },
	"A_154": { vendor: "AMEX", reasonCode: "154", description: "Cancelled", canonicalReasonCode: "INQUIRY" },
	"A_155": { vendor: "AMEX", reasonCode: "155", description: "Not received", canonicalReasonCode: "INQUIRY" },
	"A_158": { vendor: "AMEX", reasonCode: "158", description: "Return", canonicalReasonCode: "INQUIRY" },
	"A_169": { vendor: "AMEX", reasonCode: "169", description: "Card member requesting Credit", canonicalReasonCode: "INQUIRY" },
	"A_173": { vendor: "AMEX", reasonCode: "173", description: "Duplicate/ multiple billing", canonicalReasonCode: "INQUIRY" },
	"A_175": { vendor: "AMEX", reasonCode: "175", description: "Requests credit", canonicalReasonCode: "INQUIRY" },
	"A_176": { vendor: "AMEX", reasonCode: "176", description: "No knowledge", canonicalReasonCode: "INQUIRY" },
	"A_177": { vendor: "AMEX", reasonCode: "177", description: "Not Authorized", canonicalReasonCode: "INQUIRY" },
	"A_187": { vendor: "AMEX", reasonCode: "187", description: "Replacement for goods or services", canonicalReasonCode: "INQUIRY" },
	"A_193": { vendor: "AMEX", reasonCode: "193", description: "Fraud", canonicalReasonCode: "INQUIRY" },
	"A_680": { vendor: "AMEX", reasonCode: "680", description: "Overcharge", canonicalReasonCode: "INQUIRY" },
	"A_684": { vendor: "AMEX", reasonCode: "684", description: "Paid direct", canonicalReasonCode: "INQUIRY" },
	"A_691": { vendor: "AMEX", reasonCode: "691", description: "Request for Support/Itemization", canonicalReasonCode: "INQUIRY" },
	"A_693": { vendor: "AMEX", reasonCode: "693", description: "Damage/Theft/Loss", canonicalReasonCode: "INQUIRY" },
	"A_A01": { vendor: "AMEX", reasonCode: "A01", description: "Charge amount exceeds authorization amount", canonicalReasonCode: "PAY_DISPUTE" },
	"A_A02": { vendor: "AMEX", reasonCode: "A02", description: "Not valid authorization", canonicalReasonCode: "PAY_DISPUTE" },
	"A_A08": { vendor: "AMEX", reasonCode: "A08", description: "Authorization approval expired", canonicalReasonCode: "PAY_DISPUTE" },
	"A_C02": { vendor: "AMEX", reasonCode: "C02", description: "Credit not processed", canonicalReasonCode: "PAY_DISPUTE" },
	"A_C04": { vendor: "AMEX", reasonCode: "C04", description: "Goods/services returned or refused", canonicalReasonCode: "SERVICE" },
	"A_C05": { vendor: "AMEX", reasonCode: "C05", description: "Goods/services cancelled", canonicalReasonCode: "SERVICE" },
	"A_C08": { vendor: "AMEX", reasonCode: "C08", description: "Goods/services not received or only partially received", canonicalReasonCode: "SERVICE" },
	"A_C14": { vendor: "AMEX", reasonCode: "C14", description: "Paid by other means", canonicalReasonCode: "PAY_DISPUTE" },
	"A_C18": { vendor: "AMEX", reasonCode: "C18", description: "\"No show\" or CARDeposit canceled", canonicalReasonCode: "PAY_DISPUTE" },
	"A_C28": { vendor: "AMEX", reasonCode: "C28", description: "Cancelled recurring billing", canonicalReasonCode: "CANCELLATION" },
	"A_C31": { vendor: "AMEX", reasonCode: "C31", description: "Goods/services not as described", canonicalReasonCode: "SERVICE" },
	"A_C32": { vendor: "AMEX", reasonCode: "C32", description: "Goods/services damaged or defective", canonicalReasonCode: "SERVICE" },
	"A_F10": { vendor: "AMEX", reasonCode: "F10", description: "Missing imprint", canonicalReasonCode: "FRAUD" },
	"A_F14": { vendor: "AMEX", reasonCode: "F14", description: "Missing signature", canonicalReasonCode: "FRAUD" },
	"A_F24": { vendor: "AMEX", reasonCode: "F24", description: "No Card Member authorization", canonicalReasonCode: "FRAUD" },
	"A_F29": { vendor: "AMEX", reasonCode: "F29", description: "Card not present fraud", canonicalReasonCode: "FRAUD" },
	"A_F30": { vendor: "AMEX", reasonCode: "F30", description: "EMV Counterfeit", canonicalReasonCode: "FRAUD" },
	"A_F31": { vendor: "AMEX", reasonCode: "F31", description: "EMV lost/stolen/ non-received", canonicalReasonCode: "FRAUD" },
	"A_FR2": { vendor: "AMEX", reasonCode: "FR2", description: "Fraud Full Recourse Program", canonicalReasonCode: "FRAUD" },
	"A_FR4": { vendor: "AMEX", reasonCode: "FR4", description: "Immediate Chargeback Program", canonicalReasonCode: "OTHER" },
	"A_FR5": { vendor: "AMEX", reasonCode: "FR5", description: "Immediate CB Stands", canonicalReasonCode: "OTHER" },
	"A_FR6": { vendor: "AMEX", reasonCode: "FR6", description: "Partial Immediate Chargeback Program", canonicalReasonCode: "OTHER" },
	"A_M01": { vendor: "AMEX", reasonCode: "M01", description: "Chargeback authorization", canonicalReasonCode: "OTHER" },
	"A_M02": { vendor: "AMEX", reasonCode: "M02", description: "Dispute Cancelled by Card Member", canonicalReasonCode: "OTHER" },
	"A_M04": { vendor: "AMEX", reasonCode: "M04", description: "Cannot rebill Card Member", canonicalReasonCode: "OTHER" },
	"A_M10": { vendor: "AMEX", reasonCode: "M10", description: "Vehicle rentalcapital damages", canonicalReasonCode: "OTHER" },
	"A_M11": { vendor: "AMEX", reasonCode: "M11", description: "Chargeback Reversed / Credit In", canonicalReasonCode: "OTHER" },
	"A_M19": { vendor: "AMEX", reasonCode: "M19", description: "Correct for Credit Error", canonicalReasonCode: "OTHER" },
	"A_M21": { vendor: "AMEX", reasonCode: "M21", description: "Incorrect Payment Adjustment Correction", canonicalReasonCode: "OTHER" },
	"A_M22": { vendor: "AMEX", reasonCode: "M22", description: "Incorrect credit adjustment correction", canonicalReasonCode: "OTHER" },
    "A_M24": { vendor: "AMEX", reasonCode: "M24", description: "Debit Balance Transfer", canonicalReasonCode: "OTHER" },
	"A_M25": { vendor: "AMEX", reasonCode: "M25", description: "Outstanding Debit Balanace Adjustment", canonicalReasonCode: "OTHER" },
	"A_M33": { vendor: "AMEX", reasonCode: "M33", description: "Reverse Debit Per Merchant Requirement", canonicalReasonCode: "OTHER" },
	"A_M36": { vendor: "AMEX", reasonCode: "M36", description: "Freeform Dispute Reason", canonicalReasonCode: "OTHER" },
	"A_M38": { vendor: "AMEX", reasonCode: "M38", description: "Debit Adjustment Reversed", canonicalReasonCode: "OTHER" },
	"A_M39": { vendor: "AMEX", reasonCode: "M39", description: "Correction adjustment", canonicalReasonCode: "OTHER" },
	"A_M42": { vendor: "AMEX", reasonCode: "M42", description: "Time Elapsed Excessive", canonicalReasonCode: "OTHER" },
	"A_M46": { vendor: "AMEX", reasonCode: "M46", description: "Credit Adjustment", canonicalReasonCode: "OTHER" },
	"A_M49": { vendor: "AMEX", reasonCode: "M49", description: "Vehicle rentaltheft or loss of use", canonicalReasonCode: "OTHER" },
	"A_OP1": { vendor: "AMEX", reasonCode: "OP1", description: "Dispute Adjustment - one point account", canonicalReasonCode: "OTHER" },
	"A_P01": { vendor: "AMEX", reasonCode: "P01", description: "Unassigned Card number", canonicalReasonCode: "PAY_DISPUTE" },
    "A_P03": { vendor: "AMEX", reasonCode: "P03", description: "Credit processed as charge", canonicalReasonCode: "PAY_DISPUTE" },
	"A_P04": { vendor: "AMEX", reasonCode: "P04", description: "Charge processed as credit", canonicalReasonCode: "PAY_DISPUTE" },
	"A_P05": { vendor: "AMEX", reasonCode: "P05", description: "Incorrect charge amount", canonicalReasonCode: "PAY_DISPUTE" },
	"A_P07": { vendor: "AMEX", reasonCode: "P07", description: "Late submission", canonicalReasonCode: "PAY_DISPUTE" },
	"A_P08": { vendor: "AMEX", reasonCode: "P08", description: "Duplicate Charge", canonicalReasonCode: "PAY_DISPUTE" },
	"A_P22": { vendor: "AMEX", reasonCode: "P22", description: "Non-matching Card number", canonicalReasonCode: "PAY_DISPUTE" },
	"A_P23": { vendor: "AMEX", reasonCode: "P23", description: "Currency discrepancy", canonicalReasonCode: "PAY_DISPUTE" },
	"A_R03": { vendor: "AMEX", reasonCode: "R03", description: "Insufficient reply", canonicalReasonCode: "OTHER" },
	"A_R13": { vendor: "AMEX", reasonCode: "R13", description: "No reply", canonicalReasonCode: "OTHER" },
	"A_S01": { vendor: "AMEX", reasonCode: "S01", description: "Chargeback Stands", canonicalReasonCode: "OTHER" },
	"A_S02": { vendor: "AMEX", reasonCode: "S02", description: "Won - No Action", canonicalReasonCode: "OTHER" },
	"A_S03": { vendor: "AMEX", reasonCode: "S03", description: "Support Received", canonicalReasonCode: "OTHER" },
	"A_S04": { vendor: "AMEX", reasonCode: "S04", description: "Chargeback Dispute Under Review", canonicalReasonCode: "OTHER" },
	"A_S06": { vendor: "AMEX", reasonCode: "S06", description: "Designated as Closed", canonicalReasonCode: "OTHER" }
		
};

export interface EFTReturnSourceValues {
	[identifier: string]: string;
}
export class EFTReturnSource {
	private sources: EFTReturnSourceValues = {
		"PARSER": "Signifies this return came from the parser",
		"FORTE_FAILURE": "Signifies this return came from Forte failures",
		"FORTE_SUCCESS": "Signifies this return came from Forte successes",
		"EXCEPTION_APPROVAL": "Signifies this return exception record was approved"
	}

	private index: number;

	constructor(source_value: string) {
		this.index = Object.values(this.sources).indexOf(source_value);
	}

	public getName(): string {
		return Object.keys(this.sources)[this.index];
	}

	public getValue(): string {
		return Object.values(this.sources)[this.index];
	}
}

export interface EFTReturnReasonCodeValues {
	[identifier: string]: (string | boolean)[];
}

export class EFTReturnReasonCode {
	// this is populated during page load
	public static reason_codes: EFTReturnReasonCodeValues = {
		"UNKNOWN": [
			"Unknown",
			"Unknown",
			false
		],
	};

	public static getReasonCodes(): EFTReturnReasonCodeValues {
		return this.reason_codes;
	}

	private index: number;

	constructor(reason_code_value: string) {
		this.index = Object.keys(EFTReturnReasonCode.reason_codes).findIndex(s => {
			return s == reason_code_value;
		});

		if (this.index == -1) {
			this.index = 0;
		}
	}

	public getName(): string {
		return Object.keys(EFTReturnReasonCode.reason_codes)[this.index];
	}

	public getDetail(): string {
		return Object.values(EFTReturnReasonCode.reason_codes)[this.index][1] as string;
	}

	public getValue(): string {
		return Object.values(EFTReturnReasonCode.reason_codes)[this.index][0] as string;
	}

	public getShouldWaiveFee(): boolean {
		return Object.values(EFTReturnReasonCode.reason_codes)[this.index][2] as boolean;
	}
}

export enum EFTReturnStatus {
	COMPLETE = "COMPLETE",
    PROCESSING = "PROCESSING",
    RECOVERED = "RECOVERED",
    NOT_RECOVERED = "NOT_RECOVERED",
    EXCEPTION = "EXCEPTION"
}

export enum EFTReturnType {
	ADMIN = "ADMIN",
    ADMIN_FEE = "ADMIN_FEE",
    NSF = "NSF",
    NSF_FEE = "NSF_FEE"
}

export enum CreditCardType {
	MC = "MC",
    VISA = "VISA",
    DISCOVER = "DISCOVER",
    AMEX = "AMEX"
}

export enum CreditCardAuthReversalReasonCode {
	INSUFFICIENT_FUNDS = "INSUFFICIENT_FUNDS"
	// do we actually get a reason code for a CC Auth Reversal?
}

export const PAYMENT_TYPES: {
	[type: string]: {
		id: string;
		value: string;
		icon: string;
	};
} = {
	"EFT": {
		id: "eft",
		value: "EFT Deposits",
		icon: "ki-bank"
	},
	"CC": {
		id: "cc",
		value: "CC Deposits",
		icon: "ki-credit-card"
	}
};

export enum ChargebackRepresentmentStatus {
	UNALLOCATED = "UNALLOCATED",
	UNHANDLED = "UNHANDLED",
	CHALLENGED = "CHALLENGED",
	ACCEPTED = "ACCEPTED",
	AUTO_ACCEPTED = "AUTO_ACCEPTED",
	COMPLIANCE = "COMPLIANCE",
	DECIDED_BY_BANK = "DECIDED_BY_BANK"
}

export enum CreditCardChargebackSource {
	DISCOVER = "DISCOVER",
	AMEX = "AMEX",
	CHASE = "CHASE"
}

export enum ChaseChargebackAttributesCategory {
	ADJPDE = "Merchant Services Adjustments",
	ENDINV = "Ending Inventory",
	FEEREC = "Fee Received",
	FEEREP = "Fee Represent",
	OPAREQ = "Outgoing pre-arb request",
	OPADENY = "Outgoing pre-arb denied by issuer",
	OPAACCEPT = "Outgoing pre-arb accepted by issuer",
	PARREP = "Partial Representments",
	PARRTM = "Partial RTM",
	RECD = "CB/Returns Received",
	RECRS = "Accepted for Recourse",
	REPR = "Items Represented",
	RTM = "Returned to Merchant"
}

export enum ReportGenerationStatus {
	NOT_STARTED = "NOT_STARTED",
	IN_PROGRESS = "IN_PROGRESS",
	COMPLETED = "COMPLETED"
}

export enum PaymentRestrictionAction {
	CREATED = "CREATED",
	UPDATED = "UPDATED",
	EXPIRED = "EXPIRED"
}

export enum PaymentRestrictionReason {
	RETURN_REJECT_FIRST = "RETURN_REJECT_FIRST",
	RETURN_REJECT_SECOND_IN_6_MONTHS = "RETURN_REJECT_SECOND_IN_6_MONTHS",
	RETURN_REJECT_THIRD_IN_6_MONTHS = "RETURN_REJECT_THIRD_IN_6_MONTHS",
	RETURN_REJECT_3X_MRR = "RETURN_REJECT_3X_MRR",
	CHARGEBACK_THIRD_IN_6_MONTHS = "CHARGEBACK_THIRD_IN_6_MONTHS",
	SUSPECTED_FRAUD = "SUSPECTED_FRAUD",
	AUTOMATED_SUSPECTED_FRAUD = "AUTOMATED_SUSPECTED_FRAUD"
}

export enum ReversalStatus {
    PENDING = "PENDING", // Persisted, not yet sent
    PENDING_APPROVAL = "PENDING_APPROVAL", // Awaiting supervisor approval
    APPROVED = "APPROVED", // Approved by supervisor
    REJECTED = "REJECTED", // Rejected by supervisor
    SUBMITTED = "SUBMITTED", // Submitted to Biller
    COMPLETE = "COMPLETE" // Acknowledged by Biller
}
export const CompleteReversalStatuses = [
	ReversalStatus.COMPLETE,
	ReversalStatus.REJECTED
];

export enum BlacklistedPaymentMethodType {
	CC = "CC",
	EFT = "EFT"
}

export enum BlacklistReturnReasonCode {
	R02_ACCOUNT_CLOSED = "R02_ACCOUNT_CLOSED",
    R03_NO_ACCOUNT = "R03_NO_ACCOUNT",
    R04_INVALID_ACCOUNT_NUMBER = "R04_INVALID_ACCOUNT_NUMBER",
    R14_ACCOUNT_HOLDER_DECEASED = "R14_ACCOUNT_HOLDER_DECEASED",
    R15_BENEFICIARY_DECEASED = "R15_BENEFICIARY_DECEASED",
    R16_ACCOUNT_FROZEN = "R16_ACCOUNT_FROZEN",
    R17_FILE_RECORD_EDIT_CRITERIA = "R17_FILE_RECORD_EDIT_CRITERIA",
	MULTI_USE_EFT_SUSPECTED_FRAUD = "MULTI_USE_EFT_SUSPECTED_FRAUD"
}

export enum BlacklistStatus {
	ACTIVE = "ACTIVE",
	DISABLED = "DISABLED",
	BOTH = "BOTH"
}

export enum RefundAttemptStatus {
    PENDING = "PENDING",
    SUBMITTED = "SUBMITTED",
    COMPLETE = "COMPLETE",
    COMPLETE_ERROR = "COMPLETE_ERROR"
}

export enum RefundFailureSource {
    PRE_AUTH = "PRE_AUTH",
    PAYMENT = "PAYMENT",
    FILE = "FILE"
}

export enum AdjustmentType {
    REFUND = "REFUND",
    CHARGEBACK = "CHARGEBACK",
    RETURN = "RETURN",
    RETURN_FEE = "RETURN_FEE",
    MISAPPLIED_PAYMENT = "MISAPPLIED_PAYMENT"
}