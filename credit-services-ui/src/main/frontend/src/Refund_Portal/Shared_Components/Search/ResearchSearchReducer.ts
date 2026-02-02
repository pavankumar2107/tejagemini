import { Dispatch, ReducerAction, ReducerState } from "react";
import { SearchPageType } from "./SearchSwapButtons";
import React = require("react");

export interface FormInputState {
	value: string;
	classNameArr: string[];
	errors?: string[];
	focus?: boolean;
	validator?: (value: string) => string[];
}

export interface FormInternalState<T> {
	value: T;
}

export interface FormState {
	data: {
		providerRefTransId: FormInputState;
		refundTransactionId: FormInputState;
		spsTransId: FormInputState;
		fromDate: FormInputState;
		toDate: FormInputState;
		amount: FormInputState;
		amount_to: FormInputState;
		div_id: FormInputState;
		ban: FormInputState;
		cc_first6: FormInputState;
		last4: FormInputState;
		search_query_payment_amount_comparator: FormInputState;
		search_query_payment_type: FormInputState;
		search_query_transaction_type: FormInputState;
	};
	internal: {
		selectedDurationDays: FormInternalState<number>;
		allowed: FormInternalState<boolean>;
		formType: FormInternalState<SearchPageType>;
		isSelectedDateRangeTooLong: FormInternalState<boolean>;
		search_query_statuses: FormInternalState<string>;
		quickSearchFields: FormInternalState<Array<keyof FormState["data"]>>;
		optimized: FormInternalState<boolean>;
	};
}

export function amountValidator(value: string, regex: RegExp) {
	const errors: string[] = [];

	if (value && RegExp("[^0-9.]").test(value)) {
		errors.push("The amount must only contain numbers.");
	} else if (value && RegExp("[.].*[.]").test(value)) {
		errors.push("The amount may only contain one (1) decimal point.");
	} else if (value && !regex.test(value)) {
		errors.push(
			"The amount after the decimal point must be two exactly (2) decimal places."
		);
	}

	return errors;
}

const searchFormDataCheckExclusions: Array<keyof FormState["data"]> = [
	"fromDate",
	"toDate",
	"search_query_payment_amount_comparator",
	"search_query_payment_type",
	"search_query_transaction_type",
];

export const defaultQuickSearchFields: Array<keyof FormState["data"]> = [
	"refundTransactionId",
	"providerRefTransId",
	"spsTransId",
];

const searchFormInitialState: FormState = {
	internal: {
		quickSearchFields: {
			value: defaultQuickSearchFields,
		},
		selectedDurationDays: {
			value: 0,
		},
		allowed: {
			value: false,
		},
		formType: {
			value: SearchPageType.RECENT,
		},
		isSelectedDateRangeTooLong: {
			value: false,
		},
		search_query_statuses: {
			value: "",
		},
		optimized: {
			value: false,
		},
	},
	data: {
		search_query_transaction_type: {
			classNameArr: [],
			value: "all",
		},
		search_query_payment_type: {
			classNameArr: [],
			value: "all",
		},
		search_query_payment_amount_comparator: {
			classNameArr: [],
			value: "equals",
		},
		providerRefTransId: {
			classNameArr: [],
			value: "",
		},
		refundTransactionId: {
			classNameArr: [],
			value: "",
		},
		spsTransId: {
			classNameArr: [],
			value: "",
		},
		fromDate: {
			classNameArr: [],
			value: "",
		},
		toDate: {
			classNameArr: [],
			value: "",
		},
		amount: {
			value: "",
			classNameArr: [],
			errors: [],
			focus: false,
			validator: (value: string) => {
				return amountValidator(value, /^[0-9]*([.][0-9]{2})?$/);
			},
		},
		amount_to: {
			value: "",
			classNameArr: [],
			errors: [],
			focus: false,
			validator: (value: string) => {
				return amountValidator(value, /^[0-9]+([.][0-9]{2})?$/);
			},
		},
		div_id: {
			value: "",
			classNameArr: [],
			errors: [],
			focus: false,
			validator: (value: string) => {
				const errors: string[] = [];

				if (value && RegExp("[a-z]+").test(value)) {
					errors.push("The letters in the Div ID must be uppercase.");
				}

				if (value && !RegExp("[.]").test(value)) {
					errors.push("The Div ID must contain exactly one (1) period.");
				}

				if (value && RegExp("[.].*[.]").test(value)) {
					errors.push("The Div ID must contain only one (1) period.");
				}

				if (value && !/^[A-Z]{1,}[.][0-9]{1,}$/.test(value)) {
					errors.push(
						"The Div ID must contain only letters, followed by a period, followed by numbers."
					);
				}

				return errors;
			},
		},
		ban: {
			value: "",
			classNameArr: [],
			errors: [],
			focus: false,
		},
		cc_first6: {
			value: "",
			classNameArr: [],
			errors: [],
			focus: false,
			validator: (value: string) => {
				const errors: string[] = [];

				if (value && !/^[0-9]{6}$/.test(value)) {
					errors.push("The field must contain exactly six (6) numbers");
				}

				return errors;
			},
		},
		last4: {
			value: "",
			classNameArr: [],
			errors: [],
			focus: false,
			validator: (value: string) => {
				const errors: string[] = [];

				if (value && !/^[0-9]{4}$/.test(value)) {
					errors.push("The field must contain exactly four (4) numbers");
				}

				return errors;
			},
		},
	},
};

type SearchAction =
	| {
			type: "focus";
			payload: {
				fieldName: keyof FormState["data"];
				focus: boolean;
			};
	  }
	| {
			type: "form-update";
			payload: {
				fieldName: keyof FormState["data"];
				value: string;
			};
	  }
	| {
			type: "internal-update";
			payload: {
				fieldName: keyof FormState["internal"];
				value: FormState["internal"][keyof FormState["internal"]]["value"];
			};
	  }
	| {
			type: "reset";
	  };

function validateForm(state: FormState): void {
	let foundError = false;

	for (const [formEntry, data] of Object.entries(state.data)) {
		if (data.value) {
			if (!data.classNameArr.includes("not-empty")) {
				data.classNameArr.push("not-empty");
			}

			if (data.validator) {
				data.errors = data.validator(data.value);

				if (data.errors.length) {
					foundError = true;

					if (!data.classNameArr.includes("invalid")) {
						data.classNameArr.push("invalid");
					}

					data.classNameArr = data.classNameArr.filter(
						(classNames) => classNames !== "valid"
					);
				} else {
					if (!data.classNameArr.includes("valid")) {
						data.classNameArr.push("valid");
					}

					data.classNameArr = data.classNameArr.filter(
						(classNames) => classNames !== "invalid"
					);
				}
			}
		} else {
			data.errors = [];
			data.classNameArr = data.classNameArr.filter(
				(classNames) => classNames !== "invalid"
			);
			data.classNameArr = data.classNameArr.filter(
				(classNames) => classNames !== "valid"
			);
			data.classNameArr = data.classNameArr.filter(
				(classNames) => classNames !== "not-empty"
			);
		}
	}

	const searchFormValues = Object.entries(state.data).filter(
		([fieldName]: [keyof FormState["data"], never]) =>
			!searchFormDataCheckExclusions.includes(fieldName)
	);
	const nonEmptyFields = searchFormValues.filter((field) => field[1].value);
	const hasNonEmptyStartDateField = !!state.data.fromDate.value;
	const nonEmptyQuickFields = nonEmptyFields.filter((field) =>
		state.internal.quickSearchFields.value.includes(
			field[0] as keyof FormState["data"]
		)
	);

	const maxDuration =
		nonEmptyQuickFields.length === 0 && nonEmptyFields.length > 0 ? 31 : null;

	if (
		state.internal.formType.value === SearchPageType.RECENT &&
		!state.internal.optimized.value &&
		nonEmptyQuickFields.length === 0 &&
		maxDuration &&
		(state.internal.selectedDurationDays.value ?? 0) > maxDuration
	) {
		state.internal.isSelectedDateRangeTooLong.value = true;
		foundError = true;
	} else {
		state.internal.isSelectedDateRangeTooLong.value = false;
	}

	if (!foundError) {
		if (
			nonEmptyFields.length === 0 ||
			(nonEmptyQuickFields.length === 0 && !hasNonEmptyStartDateField)
		) {
			foundError = true;
		}
	}

	state.internal.allowed.value = !foundError;
}

function cloneState(state: FormState) {
	const newState: FormState = {
		data: {
			...(Object.entries(state.data)
				.map(([name, data]: [keyof FormState["data"], FormInputState]) => {
					return {
						[name]: {
							...data,
						},
					};
				})
				.reduce(
					(obj, item) => Object.assign(obj, item),
					{}
				) as FormState["data"]),
		},
		internal: {
			...(Object.entries(state.internal)
				.map(
					([name, data]: [
						keyof FormState["internal"],
						FormInternalState<any>,
					]) => {
						return {
							[name]: {
								...data,
							},
						};
					}
				)
				.reduce(
					(obj, item) => Object.assign(obj, item),
					{}
				) as FormState["internal"]),
		},
	};

	return newState;
}

export function ResearchSearchReducer(): [
	ReducerState<(state: FormState, action: SearchAction) => FormState>,
	Dispatch<
		ReducerAction<(state: FormState, action: SearchAction) => FormState>
	>,
] {
	const reducer = (state: FormState, action: SearchAction): FormState => {
		let newState: FormState = cloneState(state);

		switch (action.type) {
			case "focus":
				newState.data[action.payload.fieldName].focus = action.payload.focus;
				break;
			case "form-update":
				newState.data[action.payload.fieldName].value = action.payload.value;

				validateForm(newState);
				break;
			case "internal-update":
				newState.internal[action.payload.fieldName].value =
					action.payload.value;

				action.payload.fieldName !== "allowed" && validateForm(newState);
				break;
			case "reset":
				const formType = state.internal.formType;
				const quickSearchFields = state.internal.quickSearchFields;

				newState = cloneState(searchFormInitialState);
				newState.internal.formType = formType;
				newState.internal.quickSearchFields = quickSearchFields;

				break;
		}

		return newState;
	};

	return React.useReducer(reducer, searchFormInitialState);
}
