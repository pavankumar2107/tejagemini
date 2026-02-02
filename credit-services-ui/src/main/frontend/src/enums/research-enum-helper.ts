export enum TransactionStatusColours {
	COMPLETE = "secondary",
	FULLY_REFUNDED = "success",
	PARTIALLY_REFUNDED = "adark",
	REFUND_IN_PROGRESS = "info",
	RETURNED = "warning",
	AUTH_WITHDRAWN = "warning",
	COMPLETE_ERROR = "dark-danger",
	CANCELLED = "warning",
	INCOMPLETE = "danger"
}

export enum TransactionStatusIcons {
	COMPLETE = "checkmark-circle",
	FULLY_REFUNDED = "restart",
	PARTIALLY_REFUNDED = "start-over",
	REFUND_IN_PROGRESS = "asterisk",
	RETURNED = "cancel",
	AUTH_WITHDRAWN = "cancel",
	INCOMPLETE = "caution-alert",
	CANCELLED = "cancel",
	COMPLETE_ERROR = "x",
}

export enum ReturnStatusColours {
	COMPLETE = "secondary",
	PROCESSING = "info",
	RECOVERED = "success",
	NOT_RECOVERED = "dark-danger",
	EXCEPTION = "warning"
}

export enum ReturnStatusIcons {
	COMPLETE = "record-f",
	PROCESSING = "more-horz",
	RECOVERED = "checkmark-circle",
	NOT_RECOVERED = "x",
	EXCEPTION = "caution-alert"
}

export enum RefundStatusColours {
	PENDING_APPROVAL = "info",
	APPROVED = "primary",
	REJECTED = "dark-danger",
	COMPLETE = "success",
	EXCEPTION = "light-danger",

	COMPLETE_ERROR = "secondary",
	ABANDONED = "secondary",
	PENDING = "dark",
	SUBMITTED = "primary",
	CANCELLED = "secondary"
}

export enum RefundStatusIcons {
	PENDING_APPROVAL = "asterisk",
	APPROVED = "restart",
	REJECTED = "x",
	COMPLETE = "checkmark-circle",
	EXCEPTION = "cancel",

	ABANDONED = "cancel",
	PENDING = "more-horz",
	SUBMITTED = "play",
	CANCELLED = "cancel"

	// Unused icons from TransactionStatusIcons
	// PARTIALLY_REFUNDED = "start-over",
	// COMPLETE_ERROR = "caution-alert"
}

export enum ReversalStatusColours {
	PENDING = "dark", // Persisted, not yet sent
    PENDING_APPROVAL = "info", // Awaiting supervisor approval
    APPROVED = "primary", // Approved by supervisor
    REJECTED = "dark-danger", // Rejected by supervisor
    SUBMITTED = "primary", // Submitted to Biller
    COMPLETE = "success" // Acknowledged by Biller
}

export enum ReversalStatusIcons {
	PENDING = "more-horz", // Persisted, not yet sent
    PENDING_APPROVAL = "asterisk", // Awaiting supervisor approval
    APPROVED = "restart", // Approved by supervisor
    REJECTED = "x", // Rejected by supervisor
    SUBMITTED = "play", // Submitted to Biller
    COMPLETE = "checkmark-circle" // Acknowledged by Biller
}

export enum ChargebackStatusColours {
	INITIATED = "info",
	RESPONSE_NEEDED = "warning",
	REPRESENTMENT = "primary",
	IN_REVIEW = "dark",
	FINALIZED = "secondary"
}

export enum ChargebackStatusIcons {
	INITIATED = "radio",
	RESPONSE_NEEDED = "start-over",
	REPRESENTMENT = "billing",
	IN_REVIEW = "restart",
	FINALIZED = "checkmark-circle"
}

export enum PaymentDepositTypeTexts {
	CONDITIONAL_DEPOSIT = "recurring",
	DEPOSIT = "one-time"
}

export enum ChargebackRepresentmentStatusTexts {
	UNHANDLED = "Respond",
	CHALLENGED = "Challenged",
	ACCEPTED = "Accepted",
	COMPLIANCE = "Compliance"
}

export enum PaymentRestrictionReasonTexts {
	RETURN_REJECT_FIRST = "Return/Reject - First",
	RETURN_REJECT_SECOND_IN_6_MONTHS = "",
	RETURN_REJECT_THIRD_IN_6_MONTHS = "Return/Reject - 3 in 6 months",
	RETURN_REJECT_3X_MRR = "Return/Reject - 3x MRR",
	CHARGEBACK_THIRD_IN_6_MONTHS = "Chargeback - 3 in 6 months",
	SUSPECTED_FRAUD = "Suspected Fraud",
	AUTOMATED_SUSPECTED_FRAUD = "Automated Suspected Fraud"
}