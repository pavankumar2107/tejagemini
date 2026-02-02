import { ReducerState, Dispatch, ReducerAction } from "react";
import React = require("react");
import { APIResponsePagination } from "research";

export interface OptimizedResults<T> {
    optimizedBody: T[];
}

export interface OptimizedResultsAction<T> {
    type: string;
    payload?: T | T[];
    index?: number;
    indices?: number[];
}

export function OptimizedReducer<T>(): [
    ReducerState<(state: OptimizedResults<T>, action: OptimizedResultsAction<T>) => OptimizedResults<T>>,
    Dispatch<ReducerAction<(state: OptimizedResults<T>, action: OptimizedResultsAction<T>) => OptimizedResults<T>>>
] {

    const initialState: OptimizedResults<T> = {
        optimizedBody: [],
    };

    const reducer = (state: OptimizedResults<T>, action: OptimizedResultsAction<T>): OptimizedResults<T> => {
        switch (action.type) {
            case "empty":
                state.optimizedBody = [];
                return state;
            case "add":
                return { ...state, optimizedBody: state.optimizedBody.concat(action.payload) };
            case "remove":
                return { ...state, optimizedBody: state.optimizedBody.slice(0, action.index).concat(state.optimizedBody.slice(action.index+1)) };
            case "removeAll":
                return {
                    ...state,
                    optimizedBody: state.optimizedBody.filter(s => !action.indices.includes(state.optimizedBody.indexOf(s))),
                };
            case "update":
                if (!Array.isArray(action.payload)) {
                    state.optimizedBody.splice(action.index, 1, action.payload);
                } else {
                    action.payload.forEach((optimizedResult, i) => state.optimizedBody.splice(action.index+i, 1, optimizedResult));
                }
                return state;
            case "updateNoIndex":
                const newTransactionArray = state.optimizedBody.filter(transaction => transaction !== action.payload);
                state.optimizedBody = newTransactionArray;
                return state;
            case "updateAll":
                if (Array.isArray(action.payload)) {
                    state = {
                        optimizedBody: action.payload
                    };
                }
                return state;
            default:
                throw new Error("Unknown despatch type");
        }
    };

    return React.useReducer(reducer, initialState);
}