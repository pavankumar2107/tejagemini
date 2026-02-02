import { createSlice, PayloadAction } from "@reduxjs/toolkit";
import { Refund, Transaction } from "research";

import { RefundModalHandlers } from "../Refund_Portal/Research/Refund.types";

type RefundDataDetails = {
	hasValidationErrors?: boolean;
	refund?: Refund;
	handlerRefundModal?: RefundModalHandlers;
};

export type MainResearchState = {
	transactions: Transaction[];
	selectedTransaction?: Transaction;
	misapplied: {
		display: boolean;
	};
	refund: {
		display: boolean;
	} & RefundDataDetails;
};

const initialState: MainResearchState = Object.freeze({
	transactions: [],
	selectedTransaction: undefined,
	misapplied: {
		display: false,
	},
	refund: {
		display: false,
		hasValidationErrors: false,
	},
});

type DisplayModalActionBase =
	{display: false} |
	{display: true; transaction: Transaction};

export const MainResearchSlice = createSlice({
	name: "MainResearch",
	initialState,
	reducers: {
		setSearchResults: (state, action: PayloadAction<Transaction[]>): void => {
			state.transactions = action.payload;
		},
		updateTransaction: (state, action: PayloadAction<Transaction>): void => {
			const transactionIndex = state.transactions.findIndex(transaction => transaction.paymentTransaction.cpsTransId === action.payload.paymentTransaction.cpsTransId);
			state.transactions[transactionIndex] = action.payload;
		},
		setDisplayMisappliedPaymentModal: (state, action: PayloadAction<DisplayModalActionBase>): void => {
			state.misapplied.display = action.payload.display;

			if( action.payload.display ){
				state.selectedTransaction = action.payload.transaction;
			}else{
				state.selectedTransaction = undefined;
			}
		},
	}
});

export const {setDisplayMisappliedPaymentModal, setSearchResults, updateTransaction} = MainResearchSlice.actions;
export default MainResearchSlice.reducer;
