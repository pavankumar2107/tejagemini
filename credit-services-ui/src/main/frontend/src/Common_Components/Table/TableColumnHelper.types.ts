import {OptimizedTransaction, Transaction} from "research";

export type PaymentDetails = {
	name: string;
	paymentType: string;
	last4: string;
	paymentFrequency: string;
};

export type StatusDetails = {
	status: string;
	transaction: Transaction;
};

export type OptimizedStatusDetails =  {
	status: string;
	transaction: OptimizedTransaction;
};

export type TimestampDetails = {
	originalTimestamp: string;
	dateEpoch: number;
	timestampEpoch: number;
};