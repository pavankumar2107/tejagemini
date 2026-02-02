import { ReducerState, Dispatch, ReducerAction } from "react";
import React = require("react");
import { APIResponsePagination } from "research";

export interface TransactionResults<T> {
	transactions: T[];
	pagination: APIResponsePagination;
}

export interface TransactionResultsAction<T> {
	type: string;
	payload?: T | T[];
	pagination?: APIResponsePagination;
	index?: number;
	indices?: number[];
}

export function getModifiableResults<T>(results: TransactionResults<T>): TransactionResults<T> {
	const newResultSet = { ... results };
	newResultSet.transactions = [ ... results.transactions ];
	return newResultSet;
}

export function TransactionReducer<T>(): [
			ReducerState<(state: TransactionResults<T>, action: TransactionResultsAction<T>) => TransactionResults<T>>,
			Dispatch<ReducerAction<(state: TransactionResults<T>, action: TransactionResultsAction<T>) => TransactionResults<T>>>
			] {

	const initialState: TransactionResults<T> = {
		transactions: [],
		pagination: null
	};

	const reducer = (state: TransactionResults<T>, action: TransactionResultsAction<T>): TransactionResults<T> => {
		switch (action.type) {
		case "empty":
			state.transactions = [];
			state.pagination = null;
			return state;
		case "add":
			return { ...state, transactions: state.transactions.concat(action.payload) };
		case "remove":
			return { ...state, transactions: state.transactions.slice(0, action.index).concat(state.transactions.slice(action.index+1)) };
		case "removeAll":
			return {
				...state,
				transactions: state.transactions.filter(s => !action.indices.includes(state.transactions.indexOf(s))),
				pagination: {
					...state.pagination,
					totalResults: state.pagination.totalResults - action.indices.length,
					pageSize:  state.pagination.pageSize - action.indices.length
				}
			};
		case "update":
			if (!Array.isArray(action.payload)) {
				state.transactions.splice(action.index, 1, action.payload);
			} else {
				action.payload.forEach((transaction, i) => state.transactions.splice(action.index+i, 1, transaction));
			}
			return state;
		case "updateNoIndex":
			const newTransactionArray = state.transactions.filter(transaction => transaction !== action.payload);
			state.transactions = newTransactionArray;
			return state;
		case "updateAll":
			if (Array.isArray(action.payload)) {
				state = {
					pagination: action.pagination,
					transactions: action.payload
				};
			}
			return state;
		default:
			throw new Error("Unknown despatch type");
		}
	};

	return React.useReducer(reducer, initialState);
}