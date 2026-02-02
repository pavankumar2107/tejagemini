import { Refund, Transaction } from "research";

export type RefundAllocationState = {
	billingId: string;
	amountRefundable: number;
	amountToRefund: number | null;
	isValid: boolean;
};

export type ResearchResponse<T> = {
	records: T[];
	moreRecordsAreAvailable: boolean;
};

/**
 * @param customerIdentity Identity is defined as scDivId-ban-billerInstanceId
 * @param amount The amount to be refunded to the customer
 * @param isValid indicates an error with the refund allocation amounts as a whole
 */
export type RefundAllocationOnChangeFn = (billingId: string, amount: number, areAllocationsValid: boolean, approvalRequired: boolean) => void;

export const approvalRequiredMessageClassTrigger = "approval-required";

export enum RefundModalHandlers {
	EXCEPTION = "EXCEPTION",
	REJECTED_REFUND = "REJECTED_REFUND",
	PENDING_APPROVAL = "PENDING_APPROVAL",
}

export interface RefundTransaction {
	refund: Refund;
	transaction: Transaction;
}
