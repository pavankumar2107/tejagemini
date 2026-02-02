import { Dispatch, ReducerAction, ReducerState } from "react";
import React = require("react");
import {
	amountValidator,
	FormInputState,
	FormInternalState,
} from "../../Refund_Portal/Shared_Components/Search/ResearchSearchReducer";

export const MAX_SEARCH_DURATION_WITHOUT_QUICK_FIELDS = 31;
export const MAX_SEARCH_DURATION_WITHOUT_PARAMETERS = 7;

export interface ReturnsSearchFormState {
	data: {
		spsTransId: FormInputState;
		fromDate: FormInputState;
		toDate: FormInputState;
		amount: FormInputState;
		amount_to: FormInputState;
		div_id: FormInputState;
		ban: FormInputState;
		last4: FormInputState;
		search_query_payment_amount_comparator: FormInputState;
	};
	internal: {
		selectedDurationDays: FormInternalState<number>;
		allowed: FormInternalState<boolean>;
		isSelectedDateRangeTooLong: FormInternalState<boolean>;
		search_query_statuses: FormInternalState<string>;
		search_query_reasons: FormInternalState<string>;
		quickSearchFields: FormInternalState<
			Array<keyof ReturnsSearchFormState["data"]>
		>;
	};
}

const searchFormDataCheckExclusions: Array<
	keyof ReturnsSearchFormState["data"]
> = ["fromDate", "toDate", "search_query_payment_amount_comparator"];

export const defaultQuickSearchFields: Array<
	keyof ReturnsSearchFormState["data"]
> = ["spsTransId", "ban"];

const searchFormInitialState: ReturnsSearchFormState = {
	internal: {
		quickSearchFields: {
			value: defaultQuickSearchFields,
		},
		selectedDurationDays: {
			value: 7,
		},
		allowed: {
			value: false,
		},
		isSelectedDateRangeTooLong: {
			value: false,
		},
		search_query_statuses: {
			value: "",
		},
		search_query_reasons: {
			value: "",
		},
	},
	data: {
		search_query_payment_amount_comparator: {
			classNameArr: [],
			value: "equals",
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
			focus: false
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
	},
};

type SearchAction =
	| {
			type: "focus";
			payload: {
				fieldName: keyof ReturnsSearchFormState["data"];
				focus: boolean;
			};
	  }
	| {
			type: "form-update";
			payload: {
				fieldName: keyof ReturnsSearchFormState["data"];
				value: string;
			};
	  }
	| {
			type: "internal-update";
			payload: {
				fieldName: keyof ReturnsSearchFormState["internal"];
				value: ReturnsSearchFormState["internal"][keyof ReturnsSearchFormState["internal"]]["value"];
			};
	  }
	| {
			type: "reset";
	  };

function validateForm(state: ReturnsSearchFormState): void {
	let foundError = false;

	state.internal.isSelectedDateRangeTooLong.value = false;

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
		([fieldName]: [keyof ReturnsSearchFormState["data"], never]) =>
			!searchFormDataCheckExclusions.includes(fieldName)
	);
	const nonEmptyFields = searchFormValues.filter((field) => field[1].value);
	const hasNonEmptyStartDateField = !!state.data.fromDate.value;
	const nonEmptyQuickFields = nonEmptyFields.filter((field) =>
		state.internal.quickSearchFields.value.includes(
			field[0] as keyof ReturnsSearchFormState["data"]
		)
	);

	if (nonEmptyQuickFields.length === 0) {
		if (hasNonEmptyStartDateField) {
			if (
				state.internal.selectedDurationDays.value <=
				MAX_SEARCH_DURATION_WITHOUT_QUICK_FIELDS
			) {
				if (
					state.internal.selectedDurationDays.value >
					MAX_SEARCH_DURATION_WITHOUT_PARAMETERS
				) {
					if (
						nonEmptyFields.length === 0 &&
						!state.internal.search_query_statuses.value &&
						!state.internal.search_query_reasons.value
					) {
						state.internal.isSelectedDateRangeTooLong.value = true;
						foundError = true;
					}
				}
			} else {
				state.internal.isSelectedDateRangeTooLong.value = true;
				foundError = true;
			}
		} else {
			state.internal.isSelectedDateRangeTooLong.value = true;
			foundError = true;
		}
	}

	state.internal.allowed.value = !foundError;
}

function cloneState(state: ReturnsSearchFormState) {
	const newState: ReturnsSearchFormState = {
		data: {
			...(Object.entries(state.data)
				.map(
					([name, data]: [
						keyof ReturnsSearchFormState["data"],
						FormInputState,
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
				) as ReturnsSearchFormState["data"]),
		},
		internal: {
			...(Object.entries(state.internal)
				.map(
					([name, data]: [
						keyof ReturnsSearchFormState["internal"],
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
				) as ReturnsSearchFormState["internal"]),
		},
	};

	return newState;
}

export function ReturnsSearchReducer(): [
	ReducerState<
		(
			state: ReturnsSearchFormState,
			action: SearchAction
		) => ReturnsSearchFormState
	>,
	Dispatch<
		ReducerAction<
			(
				state: ReturnsSearchFormState,
				action: SearchAction
			) => ReturnsSearchFormState
		>
	>,
] {
	const reducer = (
		state: ReturnsSearchFormState,
		action: SearchAction
	): ReturnsSearchFormState => {
		let newState: ReturnsSearchFormState = cloneState(state);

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
				const quickSearchFields = state.internal.quickSearchFields;

				newState = cloneState(searchFormInitialState);
				newState.internal.quickSearchFields = quickSearchFields;

				break;
		}

		return newState;
	};

	return React.useReducer(reducer, searchFormInitialState);
}
