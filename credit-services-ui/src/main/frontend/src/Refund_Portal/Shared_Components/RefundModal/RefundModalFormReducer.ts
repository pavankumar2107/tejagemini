import { Dispatch, ReducerAction, ReducerState } from "react";
import React = require("react");
import { RefundReasonCode, ReversalReasonCode } from "../../../enums/research";
import { Allocation, AllocationSelectedAmounts, Refund } from "research";
import { LogsAttachments } from "../LogsAttachmentsProvider";
import { resolveBillerInstanceId } from "../../../Common_Components/Utilities/AllocationHelper";

export interface RefundModalFormState {
	total_refund_selected_amount: AllocationSelectedAmounts;
	allocations_have_error: boolean;
	form_has_error: boolean;
	approvalRequired: boolean;
	refund_request_initial: Refund;
	refund_request_draft: Refund;
	refund_request_resolver?(value?: Refund | PromiseLike<Refund | Error>): void;

	form_values_has_uncommmitted_changes: boolean; // optional
	form_values_commit_timer: number;
	form_values_commit_override_timer: number;

	form_values: {
		allocations: Allocation[];
		refund_reason_code?: RefundReasonCode | ReversalReasonCode;
		notes: string;
	};

	logsAttachments: LogsAttachments;
}

const refundModalFormInitialState: RefundModalFormState = {
	total_refund_selected_amount: {} as AllocationSelectedAmounts,
	allocations_have_error: false,
	form_has_error: false,
	approvalRequired: false,

	refund_request_initial: null as Refund,
	refund_request_draft: null as Refund,
	refund_request_resolver: undefined,

	form_values_has_uncommmitted_changes: false,
	form_values_commit_override_timer: undefined,
	form_values_commit_timer: undefined,

	form_values: {
		allocations: [],
		notes: ""
	},

	logsAttachments: null
};

type RefundModalFormAction =
	| {
	type: "setForm";
	payload: RefundModalFormState;
}
	// this is used to add an array of allocations zeroed out
	| {
	type: "initializeForm";
	payload: {
		allocations: Allocation[];
		readOnly: boolean;
	}
}
	| {
	type: "updateAllocation";
	payload: {
		billingId: string;
		amount: number;
		areAllocationsValid: boolean;
		approvalRequired: boolean;
	};
}
	| {
	type: "updateReasonCode";
	payload: RefundReasonCode | ReversalReasonCode;
}
	| {
	type: "updateNotes";
	payload: string;
}
	| {
	type: "updateLogsAttachments";
	payload: LogsAttachments;
}
	| {
	type: "reset";
};

function cloneState(state: RefundModalFormState): RefundModalFormState {
	return JSON.parse(JSON.stringify(state)) as RefundModalFormState;
}

export function RefundModalFormReducer(): [
	ReducerState<(state: RefundModalFormState, action: RefundModalFormAction) => RefundModalFormState>,
	Dispatch<
		ReducerAction<(state: RefundModalFormState, action: RefundModalFormAction) => RefundModalFormState>
	>,
] {
	const reducer = (state: RefundModalFormState, action: RefundModalFormAction): RefundModalFormState => {
		let newState: RefundModalFormState = cloneState(state);

		switch (action.type) {
			case "setForm":
				newState = cloneState(action.payload);
				break;
			case "initializeForm":
				newState = cloneState(state);

				for( let allocation of action.payload.allocations ){
					newState.form_values.allocations.push({...allocation});
					newState.form_values.allocations[newState.form_values.allocations.length - 1].amount = 0;
					newState.total_refund_selected_amount[`${allocation.scDivId}-${allocation.ban}-${resolveBillerInstanceId(allocation.billerInstanceId, allocation)}`]
						= action.payload.readOnly ? allocation.amount : 0
				}

				break;
			case "updateAllocation":
				newState.total_refund_selected_amount[action.payload.billingId] = action.payload.amount;
				newState.allocations_have_error = !action.payload.areAllocationsValid;

				const allocationIdx = state.form_values.allocations.findIndex(
					allocation => `${allocation.scDivId}-${allocation.ban}-${allocation.billerInstanceId}` === action.payload.billingId
				);

				if( allocationIdx >= 0 ){
					newState.form_values.allocations[allocationIdx].amount = action.payload.amount;
				}

				newState.approvalRequired = action.payload.approvalRequired;

				break;
			case "updateReasonCode":
				newState.form_values.refund_reason_code = action.payload;

				break;
			case "updateNotes":
				newState.form_values.notes = action.payload;

				break;
			case "updateLogsAttachments":
				newState.logsAttachments = action.payload;

				break;
			case "reset":
				newState = cloneState(refundModalFormInitialState);

				break;
		}

		return newState;
	};

	return React.useReducer(reducer, refundModalFormInitialState);
}
