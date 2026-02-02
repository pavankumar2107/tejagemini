import {createSlice, PayloadAction} from "@reduxjs/toolkit";
import {Refund, Reversal, Transaction} from "research";
import {PaymentExceptionsStatus} from "../enums/research";

import {RefundModalHandlers} from "../Refund_Portal/Research/Refund.types";
import CreditServicesGlobals from "global";

type RefundDataDetails = {
	display: boolean;
	isArchive: boolean;
	transaction?: Transaction;
	refund?: Refund;
	handlerRefundModal?: RefundModalHandlers;
	readOnly: boolean;
	reversal?: boolean;
	reversalId?: string;
	reversalObj?: Reversal;
	user?: CreditServicesGlobals.User
};

const initialState: RefundDataDetails = Object.freeze({
	display: false,
	hasValidationErrors: false,
	readOnly: false,
	isArchive: false
});

type DisplayModalActionBase =
	{display: false} |
	{display: true; transaction: Transaction; refund?: Refund};

export const RefundModalSlice = createSlice({
	name: "RefundModal",
	initialState,
	reducers: {
		setDisplayRefundModal: (state, action: PayloadAction<DisplayModalActionBase & Partial<RefundDataDetails>>): void => {
			state.display = action.payload.display;
			if( action.payload.display ){
				state.transaction = action.payload.transaction;
				state.readOnly = action.payload.readOnly;
				state.isArchive = action.payload.isArchive;
				state.reversalObj = action.payload.reversalObj;
				state.user = action.payload.user;

				if( action.payload.refund ){
					const refund = action.payload.refund;

					state.reversal = !!action.payload.reversal;
					state.reversalId = action.payload.reversalId;

					state.refund = refund;

					if( action.payload.handlerRefundModal === undefined ){
						state.handlerRefundModal =
							refund.status === PaymentExceptionsStatus.EXCEPTION ? RefundModalHandlers.EXCEPTION
								: refund.status === PaymentExceptionsStatus.REJECTED ? RefundModalHandlers.REJECTED_REFUND
									: refund.status === PaymentExceptionsStatus.PENDING_APPROVAL ? RefundModalHandlers.PENDING_APPROVAL
										: undefined;
					}else{
						state.handlerRefundModal = action.payload.handlerRefundModal === null ? undefined : action.payload.handlerRefundModal;
					}
				}
			}else{
				state.isArchive = false;
				state.transaction = undefined;
				state.refund = undefined;
				state.handlerRefundModal = undefined;
				state.reversal = false;
				state.reversalId = undefined;
				state.reversalObj = undefined;
				state.user = undefined;
			}

		}
	}
});

export const {setDisplayRefundModal} = RefundModalSlice.actions;
export default RefundModalSlice.reducer;
