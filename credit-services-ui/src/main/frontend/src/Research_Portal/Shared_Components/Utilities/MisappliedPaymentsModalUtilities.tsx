import React = require("react");
import { Alert } from "react-bootstrap";
import { Transaction } from "research";
import { safelyAdd, safelySumAllocations } from "../../../Common_Components/Utilities/AllocationHelper";
import { SiteConfig } from "../../../Common_Components/SiteConfig/SiteConfigHandler";
import { MisappliedPaymentsModalState, MisappliedPaymentsModalProps, MisappliedPaymentAllocation, BillingSystemsRequiringSubAccount } from "../MisappliedPaymentsModal/MisappliedPaymentsModal";

export interface MisappliedPaymentSubmissionValidationResult {
	validated: boolean;
	result?: {
		title?: string;
		body?: JSX.Element;
	};
}

export class MisappliedPaymentsModalUtilities {
	private readonly state: MisappliedPaymentsModalState;
	private readonly props: MisappliedPaymentsModalProps;
	private readonly transaction: Transaction;
	private readonly siteConfig: SiteConfig;

	// this is a stateful utility
	constructor (state: MisappliedPaymentsModalState, props: MisappliedPaymentsModalProps, transaction: Transaction, siteConfig: SiteConfig) {
		this.state = state;
		this.props = props;
		this.transaction = transaction;
		this.siteConfig = siteConfig;
	}

	public getTmsTicketNumber(): string {
		return this.state.values.tmsTicketNumber;
	}
	
	public getComment(): string {
		return this.state.values.comment;
	}

	public getState(): MisappliedPaymentsModalState {
		return this.state;
	}
	public getProps(): MisappliedPaymentsModalProps {
		return this.props;
	}
	public getTransaction(): Transaction {
		return this.transaction;
	}

	public getPaymentAmount(): number {
		return this.transaction.paymentTransaction.amount;
	}

	public approvalRequired(): boolean {
		return this.getPaymentAmount() > this.siteConfig.misapplied.approvalThreshold;
	}

	public validateSubmission(): MisappliedPaymentSubmissionValidationResult {
		/*
		VERIFY:
		1. amount entered is exactly equal to the payment amount
		2. none of the BANs are duplicated
		3. all ICOMS accounts have a defined sub account
		4. no allocations are missing the ban/div ID 
		*/

		const result: MisappliedPaymentSubmissionValidationResult = {
			validated: false,
			result: {}
		};

		const combinedAllocations = this.getCombinedAllocations();
		if (!this.isReallocationAmountEqualToPaymentAmount()) {
			result.result.title = "Validation Error";
			result.result.body = <Alert variant="danger">Amount re-allocated does not match the payment amount</Alert>;
		} else if (this.hasDuplicateAccounts(combinedAllocations)) {
			result.result.title = "Validation Error";
			result.result.body = <Alert variant="danger">One or more accounts are specified twice</Alert>;
		} else if (this.isMissingSubAccounts(combinedAllocations)) {
			result.result.title = "Validation Error";
			result.result.body = <Alert variant="danger">One or more accounts are missing the SubAccount/StatementCode</Alert>;
		} else if (this.isMissingAccountInformation(combinedAllocations)) {
			result.result.title = "Validation Error";
			result.result.body = <Alert variant="danger">One or more accounts are missing the division ID or billing account number</Alert>;
		} else if (!this.getTmsTicketNumber()) {
			result.result.title = "Validation Error";
			result.result.body = <Alert variant="danger">TMS Ticket Number must be provided</Alert>;
		} else {
			result.validated = true;
		}

		return result;
	}

	public getCombinedAllocations(): MisappliedPaymentAllocation[] {
		return MisappliedPaymentsModalUtilities.combineAllocations(this.state.originalAllocations, this.state.addedAllocations);	
	}

	public getOriginalAllocationsAmount(): number {
		return MisappliedPaymentsModalUtilities.getOriginalAllocationsAmount(this.state);
	}

	public getAddedAllocationsAmount(): number {
		return MisappliedPaymentsModalUtilities.getAddedAllocationsAmount(this.state);
	}

	public getReallocatedAmount(): number {
		return MisappliedPaymentsModalUtilities.getReallocatedAmount(this.state);
	}

	public isReallocationAmountEqualToPaymentAmount(): boolean {
		return this.getPaymentAmount() === this.getReallocatedAmount();
	}
	
	public hasDuplicateAccounts(allocations: MisappliedPaymentAllocation[]): boolean {

		interface Entry {
			count: number;
			identity: string;
		}

		const uniq = allocations.map(allocation => {
			return { count: 1, identity: allocation.scDivId + "_" + allocation.ban };
		})
			.reduce((accumulator: {[x: string]: number}, entry: Entry) => {
				accumulator[entry.identity] = (accumulator[entry.identity] || 0) + entry.count;
				return accumulator;
			}, {});

		const duplicates = Object.keys(allocations).filter(s => uniq[s] > 1);

		return duplicates.length > 0;
	}

	public isMissingSubAccounts(allocations: MisappliedPaymentAllocation[]): boolean {
		const allocationsMissingSubAccounts = allocations.reduce((accumulator, allocation) => {
			const missingSubAccount = Object.values(BillingSystemsRequiringSubAccount).includes(allocation.billingSystem as BillingSystemsRequiringSubAccount) && !allocation.subAccountNumber;
			return missingSubAccount && accumulator.concat(allocation) || accumulator;
		}, []);

		return allocationsMissingSubAccounts.length > 0;
	}

	public isMissingAccountInformation(allocations: MisappliedPaymentAllocation[]): boolean {
		const allocationsMissingAccountInformation = allocations.reduce((accumulator, allocation) => 
			!allocation.ban || !allocation.scDivId ? accumulator.concat(allocation) : accumulator
		, []);

		return allocationsMissingAccountInformation.length > 0;
	}


	// static utility methods
	public static getOriginalAllocationsAmount(state: MisappliedPaymentsModalState): number {
		return safelySumAllocations(state.originalAllocations);
	}
	public static getAddedAllocationsAmount(state: MisappliedPaymentsModalState): number {
		return safelySumAllocations(state.addedAllocations);
	}
	public static getReallocatedAmount(state: MisappliedPaymentsModalState): number {
		// multiply by 100, and then divide by 100 to avoid javascript floating point issues
		return safelyAdd(MisappliedPaymentsModalUtilities.getOriginalAllocationsAmount(state), MisappliedPaymentsModalUtilities.getAddedAllocationsAmount(state));
	}
	public static combineAllocations(...allocations: MisappliedPaymentAllocation[][]): MisappliedPaymentAllocation[] {
		return allocations.reduce((combined, allocation) => allocation.concat(combined), []);
	}
}