import { createSlice, PayloadAction } from "@reduxjs/toolkit";
import {OptimizedTransaction, Refund, Transaction} from "research";

import { RefundModalHandlers } from "../Refund_Portal/Research/Refund.types";

export type OptimizedResearchState = {
    transactions: OptimizedTransaction[];
    selectedTransaction?: OptimizedTransaction;
};

const initialState: OptimizedResearchState = Object.freeze({
    transactions: [],
    selectedTransaction: undefined
});

type DisplayModalActionBase =
    {display: false} |
    {display: true; transaction: Transaction};

export const OptimizedResearchSlice = createSlice({
    name: "OptimizedResearch",
    initialState,
    reducers: {
        setSearchResults: (state, action: PayloadAction<OptimizedTransaction[]>): void => {
            state.transactions = action.payload;
        },
        updateTransaction: (state, action: PayloadAction<OptimizedTransaction>): void => {
            const transactionIndex = state.transactions.findIndex(transaction => transaction.transId === action.payload.transId);
            state.transactions[transactionIndex] = action.payload;
        },
    }
});

export const {setSearchResults, updateTransaction} = OptimizedResearchSlice.actions;
export default OptimizedResearchSlice.reducer;
