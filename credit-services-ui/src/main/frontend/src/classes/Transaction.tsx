import { AdjustmentType } from "../enums/research";
import { Transaction, Refunds, ElectronicFundsTransfer, Reversal } from "research";
import produce from "immer";

export class TransactionClass {
	public transaction: Transaction;

	constructor(transaction: Transaction, clone = false) {
		if (clone) {
			this.transaction = JSON.parse(JSON.stringify(transaction)) as Transaction;
		} else {
			this.transaction = transaction;
		}
	}

	public set_refundable(refundable: boolean): void {
		this.transaction.paymentTransaction.refundable = refundable;
	}

	public get_transaction(): Transaction {
		return this.transaction;
	}

	public add_refund(refund: Refunds): TransactionClass {
		this.transaction.refunds[ Object.keys(refund)[0] ] = Object.values(refund)[0];
		this.transaction.paymentExceptions.totalPaymentExceptions++;
		this.transaction.paymentExceptions.totalNonMisappliedPaymentExceptions++;
		return this;
	}

	public add_return_fee_reversal(reversal: Reversal): TransactionClass {
		// this is an immutable update of transaction
		const transaction = produce(this.transaction, draft => {
			const paymentInfo: ElectronicFundsTransfer = draft.paymentTransaction.payment.paymentMethodInfo as ElectronicFundsTransfer;
			const returnFeeAllocationIndex = paymentInfo.return.allocations.findIndex(s => s.adjustmentType == AdjustmentType.RETURN_FEE);

			if (returnFeeAllocationIndex == -1) {
				throw new Error("Return Fee Allocation not found");
			} else {
				paymentInfo.return.allocations[returnFeeAllocationIndex].reversals.push(reversal);
			}
		});

		// "commit" the immutable update, so that any listening components update now
		this.transaction = transaction;

		return this;
	}
}