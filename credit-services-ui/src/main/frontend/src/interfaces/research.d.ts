import { 
	TransactionStatus,
	PaymentDepositType,
	PaymentMethod,
	
	PaymentExceptionsStatus,
	RefundReasonCode,
	RefundRequestType,
	RefundExceptionCode,
	RefundRejectionCode,
	
	CC_ResponseCode,
	CC_AVS_ResponseCode,
	CC_CVV_ResponseCode,
	EFT_ResponseCode,

	ChargebackResult,
	ChargebackStatus,
	ChargebackReasonCode,
	ChargebackVendorReasonCode,
	ChargebackRepresentmentStatus,

	CreditCardAuthReversalReasonCode,
	CreditCardChargebackSource,
	ChargebackEventType,
	CreditCardType,

	ChaseChargebackAttributesCategory,

	EFTReturnReasonCode,
	EFTReturnStatus,
	EFTReturnSource,
	EFTReturnType,
	APIResponseErrorCode,
	BillerNotificationType,
	BillerNotificationStatus,
	PaymentRestrictionAction,
	PaymentRestrictionReason,
	ReversalStatus,
	ReversalReasonCode,
	BlacklistReturnReasonCode,
	RefundAttemptStatus,
	RefundFailureSource,
	RefundMethod,
	AdjustmentType,
	ArchivedTransactionStatus
} from "../enums/research";
import { CreditCardExpiry } from "../classes/common";
import CreditServicesGlobals from "global";
import { ChaseChargebackAttributes, DiscoverChargebackAttributes, AmexChargebackAttributes } from "../classes/ProviderSpecificAttributes";
import { AttachmentType } from "../Refund_Portal/Shared_Components/Attachments/Attachments";
import { LogType } from "../Refund_Portal/Shared_Components/Logs/Logs";

type PaymentMethodInfo = CreditCard | ElectronicFundsTransfer | Cash;
type ProviderAttributes = ChaseChargebackAttributes | DiscoverChargebackAttributes | AmexChargebackAttributes;

interface APIResponsePagination {
	page: number;
	pageSize: number;
	totalResults: number;
	hasPrevPage: boolean;
	hasNextPage: boolean;
	maxPage: number;
}

interface APIResponseContainer<T> extends APIResponsePagination {
	body: T;
}

interface APIResponseBody<T> {
	records: T[];
	moreRecordsAreAvailable: boolean;
}

interface APIResponseStatus {
	success: boolean;
	errorCode: APIResponseErrorCode;
	errorMessage: string;
}

interface RefundType {
	name: string;
	weight: number;
}

interface PaymentInfo {
	paymentMethodIdentifier: string;
	paymentMethodInfo: PaymentMethodInfo;
	paymentDepositType: PaymentDepositType;
	channel: string;
	result: PaymentResult;
}

interface PaymentResult {
	transactionId: string;
	paymentResultType: string;
	responseCode: string;
	providerResponseCode: string;
	providerMessage: string;
	reasonText: string;
	timestamp: Date;
}

interface CreditCardAuth {
	authTransId: string;

	authToken: string;
	authCode: string;

	responseCode: CC_ResponseCode;
	AVSResponseCode: CC_AVS_ResponseCode;
	CVVResponseCode: CC_CVV_ResponseCode;

	providerIndicatedPrepaid: boolean;
	reloadableCard: boolean;
}

interface CreditCardAuthReversal {
	authReversalTimestamp: Date;
	authReversalAmount: number;
}

interface CreditCard {
	cardName: string;
	cardType: CreditCardType;
	cardLastFour: string;
	cardExpDate: CreditCardExpiry;

	cardAuth: CreditCardAuth;
	cardAuthReversal?: CreditCardAuthReversal;
	cardChargebacks: CreditCardChargeback[];
}

interface ElectronicFundsTransfer {
	accountName: string;
	routingNumber: string;
	maskedAccountNumber: string;
	responseCode: EFT_ResponseCode;

	return?: ElectronicFundsTransferReturn;
}

// eslint-disable-next-line @typescript-eslint/no-empty-interface
interface Cash {

}

interface CreditCardChargebackEvent {
	chargebackEventType: ChargebackEventType;
	chargebackEventTimestamp: Date;
	amount: number;
	updatedBy?: CreditServicesGlobals.BasicUser;
}

interface CreditCardChargeback {

	/*
	the flow of a chargeback:
		• Created
		- Charter decides whether to: Accept or Challenge
		-- if accept, mooney is returned
		-- if challenge, await mediation by bank
		
		• Resolution
		- amount (positive amount is money away from Charter, negative amount is money moving to Charter)


		• Second Chargeback Created
		- Auto accept
	*/

	chargebackId: string;
	initialSequenceNumber: string;
	sequenceNumber: string;

	allocations?: Allocation[];

	source: CreditCardChargebackSource;

	chargebackStatus: ChargebackStatus;
	chargebackResult?: ChargebackResult;
	chargebackInitiatedDate: Date;
	chargebackDate: Date;
	chargebackAmount: number;
	chargebackRepresentment?: ChargebackRepresentmentStatus;

	responseDueDate: Date;
	reasonCode: ChargebackReasonCode;
	vendorReasonCode: string;//ChargebackVendorReasonCode;
	events: CreditCardChargebackEvent[];

	// new stuff
	providerSpecificAttributes: ProviderAttributes;

	manualAllocationRequired?: boolean;
}

interface ElectronicFundsTransferReturn {
	allocations: Allocation[];
	
	returnId: string;
	providerRefId: string;

	cpsTransId?: string;

	returnTimestamp: Date;
	forteReturnTimestamp: Date;
	returnReasonCode: EFTReturnReasonCode; // display reason text
	returnType: EFTReturnType;
	returnStatus: EFTReturnStatus;

	returnAmount: number;
	returnAmountCollected: number;

	returnFee: number;
	returnFeeCollected: number;

	sequenceNumber: string;

	events?: ElectronicFundsTransferReturnEvent[];

	exception?: ElectronicFundsTransferReturnException;

	originalTransactionDate?: Date;
}

interface ElectronicFundsTransferReturnEvent {
	returnEventTimestamp: Date;
	returnStatus: EFTReturnStatus;
	returnSource: EFTReturnSource;
	returnReason: EFTReturnReasonCode;
	feeAmountCollected: number;
	returnAmountCollected: number;
}

interface ElectronicFundsTransferReturnException {
	handled: boolean;
    handledBy: CreditServicesGlobals.BasicUser;
    handledNotes: string;
}

interface Allocation {
	scDivId: string;
	ban: string;
	amount: number;
	originalAmount?: number;
	subAccountNumber?: string;
	billerInstanceId: string;
	billerNotifications?: BillerNotification[];
	reversals?: Reversal[];
	adjustmentType?: AdjustmentType;

	reversalStatus?: ReversalStatus;
}

interface BillerNotification {
	notificationType: BillerNotificationType;
    billerNotificationStatus: BillerNotificationStatus;
    createdTimestamp: Date;
    sentTimestamp: Date;
    acknowledgedTimestamp: Date;
    correlationId: string;
}

interface Refunds {
	[key: string]: Refund;
}

interface RefundSubmission extends Refund {
	logs: LogType[];
	attachments: AttachmentType[];
	attachmentData: string[];
}

interface Refund {
	refundRequestId?: string;
	transactionId?: string;

	createdBy?: CreditServicesGlobals.BasicUser;
	submittedBy?: CreditServicesGlobals.BasicUser;

	timestamp?: Date;
	amount?: number;

	refundMethod?: string;
	refundPayment?: PaymentInfo;

	allocations?: Allocation[];

	requestType?: RefundRequestType;
	reasonCode?: string;
	status?: PaymentExceptionsStatus;

	notes?: string;
	approver?: CreditServicesGlobals.BasicUser;
	assignedTo?: CreditServicesGlobals.BasicUser;
	exceptions?: RefundException[];
	rejections?: RefundRejection[];
	refundAttempts?: RefundAttempt[];
}

interface RefundAttempt {
    submittedTimestamp: Date;
    refundMethod: RefundMethod;
    initiatedBy: CreditServicesGlobals.BasicUser;
    refundTransactionId: string;
    preAuthTransactionId: string;
    refundRequestId: string;
    status: RefundAttemptStatus;
    failureReasonMessage: string;
    failureReasonCode: string;
    failureSource: RefundFailureSource;
    refundFailure: RefundFailure;
    completedTimestamp: Date;
}

interface RefundFailure {
	failureSource: RefundFailureSource;
	timestamp: Date;
	reasonCode: string;
	reasonMessage: string;
	sequenceNumber: string;
	fileId: string;
	failureDate: Date;
}

interface RefundRejection {
	refundRejectionId: number;
	refundRejectionCode: RefundRejectionCode;
	refundRejectionMessage: string;
	refundRejectionTimestamp: Date;
	refundRejectionHandled: boolean;
}

interface RefundException {
	refundExceptionId: number;
	refundExceptionCode: RefundExceptionCode;
	refundExceptionMessage: string;
	refundExceptionTimestamp: Date;
	refundExceptionHandled: boolean;
}

interface OptimizedRefundException {  //for My Tasks and Exceptions page in Refund portal
	originalDepositTransId: string;
	providerRefTxnId: string;
	refundRequestId: string;
	createdAt: Date;
	amount: number;
	status: PaymentExceptionsStatus;
	reversalStatus: ReversalStatus;
	allocations: Allocation[];
	assignedTo: string;
	depositAmount: number;
	reversalAmount: number;
	approver: string;
	reversalId?: string;
	approvedById: string;
	refundReason: string;
	notes: string;
	reversalNotes: string;
	userId: string;
	reversalType: string;
}

interface Payment {
	cpsTransId: string;
	timestamp: Date;
	amount: number;
	accountHolderName?: CreditServicesGlobals.NameParts;

	channel: string;

	payment: PaymentInfo;

	status: TransactionStatus;
	originalStatus?: ArchivedTransactionStatus;
	refundable: boolean;
	priorReturn: boolean;
	allocations: Allocation[];
	paymentOrigin: Record<string, string>;
}

interface ArchivedPaymentExceptions {
    hasChargebacks: boolean;
    hasRefunds: boolean;
    hasReturn: boolean;
	hasMisapplied: boolean;
}

interface ArchivedTransaction extends Transaction {
	hasArchivedPaymentExceptions: ArchivedPaymentExceptions;
	refundsByRefundRequestId: Record<string, Refund>;
}

interface Transaction{
	paymentTransaction: Payment;
	refunds: Refunds;
	misappliedPayments: MisappliedPaymentRequest[];
	paymentExceptions: PaymentExceptionsMap;
}

interface OptimizedTransaction{
	transId: string;
	date: Date;
	amount: number;
	holderName: string;
	pymtMethodType: string;
	paymentType: string;
	lastFour: string;
	frequency: string;
	status: TransactionStatus;
	channel: string;
	allocations: CustomerIdentity[];
	providerRefTxnId: string;
	misapplied: boolean;
	returns: boolean;
	refunds: boolean;
	chargebacks: boolean;
	purgeFlag: boolean;
	refundableFlag: boolean;
	priorReturnFlag: boolean;
	chargebackInProgress: boolean;
	hasActiveRefundException: boolean;
	hasRefundException: boolean;
	reloadableCard: boolean;
	prepaid: boolean;
	incompleteMisappliedPaymentsCount: number;
	nonMisappliedPaymentsCount: number;
}

interface PaymentExceptionsMap {
	refunds: Refund[];
	chargebacks: CreditCardChargeback[];
	returns: ElectronicFundsTransferReturn[];
	misappliedPayments: MisappliedPaymentRequest[];

	totalPaymentExceptions?: number;
	totalNonMisappliedPaymentExceptions?: number;
}

interface CustomerIdentity {
	billingAccountNumber: string;
	soloAccountNumber?: number;
	spectrumCoreDivisionId: string;
}

interface PaymentRestrictionRequest {
	paymentRestriction?: PaymentRestriction;
	note?: string;	
}
interface PaymentRestriction {
	restrictionId?: number;
	events?: PaymentRestrictionEvent[];
	customerIdentity?: CustomerIdentity;
    soloAccountId?: number;
    icomsSite?: string;
    icomsCompany?: string;
    icomsDivision?: string;
    icomsFranchise?: string;
    icomsDbName?: string;
    startDate?: Date;
    endDate: Date;
    spsTransId?: string;
    type?: PaymentMethod;
    reason?: PaymentRestrictionReason;
}

interface PaymentRestrictionEvent {
	//paymentRestriction: PaymentRestriction;
    timestamp: Date;
    action: PaymentRestrictionAction;
    note: string;
    user?: CreditServicesGlobals.BasicUser;
}

interface BlacklistedPaymentMethod {
	billingAccountNumber?: string;
    spectrumCoreDivisionId?: string;
    soloAccountNumber?: string;
	spsTransId?: string;
	id?: number;
	creationEventType?: string;
	note?: string;
	createdBy?: string;
	disabledBy?: string;
	createdTimestamp?: Date;
	disabledTimestamp?: Date;
	blacklistStatus?: string;
}

interface BlacklistedCreditCard extends BlacklistedPaymentMethod {
	token?: string;
}

interface BlacklistedEFT extends BlacklistedPaymentMethod {
	accountNumber?: string;
	routingNumber?: string;
	returnReasonCode?: BlacklistReturnReasonCode;
}

interface BlacklistedGeneric extends BlacklistedPaymentMethod {
	returnReasonCode?: BlacklistReturnReasonCode;
}

interface CustomPageable {
	pageNumber?: number;
    pageSize?: number;
    totalPages?: number;
}

interface CustomPage {
	content: BlacklistedPaymentMethod[];
	moreResultsAreAvailable: boolean;
	pageable: CustomPageable;
}

interface BulkBlacklistResponse {
	successful?: BlacklistedPaymentMethod[];
	failed?: BlacklistedPaymentMethod[];
}

interface Account {
    accountNumber: string;
    divisionID: string;
    soloAccountNumber: number;
    billingSystem: string;
	customerName?: string;
}

interface Reversal {
    needsApproval?: boolean;
    submittedBy?: CreditServicesGlobals.BasicUser;
	approvedBy?: CreditServicesGlobals.BasicUser;
	paymentAllocations?: Allocation[];
    timestamp?: Date;
    status?: ReversalStatus;
	reason?: ReversalReasonCode;
    notes: string;
	amount?: number;
	reversalId?: string;
}

interface AllocationModalState {
	total_refund_selected_amount: AllocationSelectedAmounts;
	refund_request_id: string;

	form_values_has_uncommmitted_changes: boolean; // optional

	form_values: {
		allocations: Allocation[];
		refund_reason_code: RefundReasonCode;
		notes: string;
	};
}


interface AllocationSelectedAmounts {
	[key: string]: number;
}


interface AllocationModalProps {
	transaction: Transaction;
	refund?: Refund;
	readOnly?: boolean;
	handle_refund_id?: string;
}

interface NewMisappliedPaymentRequest {
    originalDepositId: string;
    paymentAllocations: Allocation[];
    needsApproval: boolean;
    tmsTicketNumber?: string;
    comment?: string;
}

interface PaymentException {
    exceptionId: string;
    originalTransId: string;
    allocations: Allocation[];
	amount: number;
}

interface MisappliedPaymentRequest extends PaymentException {
    createdAt: Date;
    createdBy: CreditServicesGlobals.BasicUser;
    approvedBy: CreditServicesGlobals.BasicUser;
    approvedAt: Date;
    notes: string;
    originalDepositTransactionId: string;
	status: PaymentExceptionsStatus;
	tmsTicketNumber: string;
}

interface MisappliedPaymentRequestOptimized{
    originalDepositTransId: string;
	exceptionId: string;
	createdAt: Date;
	ticketNumber: string;
	amount: number;
	approvedBy: string | null;
	status: PaymentExceptionsStatus;
	userId: string;
	purgeFlag: boolean;
	totalAmount: number;
}

interface MisappliedPaymentWithOriginalTransaction {
	misappliedPayment: MisappliedPaymentRequest;
	transaction: Transaction;
}

interface MisappliedPaymentUpdate {
	approved: boolean;
}