import { ReducerState, Dispatch, ReducerAction } from "react";
import React = require("react");


export type ReturnsMassAdjustmentState = {
	showReturnsMassAdjustmentModal: boolean;
	spsTransIdsForMassAdjustment: string[];
};

type Action = Partial<ReturnsMassAdjustmentState>;

export function ReturnsMassAdjustmentReducer(): [
	ReducerState<(state: ReturnsMassAdjustmentState, action: Action) => ReturnsMassAdjustmentState>,
	Dispatch<ReducerAction<(state: ReturnsMassAdjustmentState, action: Action) => ReturnsMassAdjustmentState>>
] {

	const initialState: ReturnsMassAdjustmentState = {
		showReturnsMassAdjustmentModal: false,
		spsTransIdsForMassAdjustment: []
	};

	const reducer = (state: ReturnsMassAdjustmentState, action: Action): ReturnsMassAdjustmentState => {
		return {...state, ...action};
	};

	return React.useReducer(reducer, initialState);
}