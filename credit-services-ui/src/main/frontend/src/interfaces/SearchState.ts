import {Transaction} from "research";

export interface ResearchState {
	search_form: FormState;
}

export interface ModalAndQueryState {
	display_validation_error_modal: boolean;
	display_refund_modal: boolean;
	display_reversal_modal: boolean;
	display_misapplied_payments_modal: boolean;
	display_results: boolean;

	refund_modal_readonly: boolean;
	reversal_modal_readonly: boolean;

	search_query: string;

	data_refund_modal: Transaction;
	data_refund_modal_refund_request_id: string;
	data_reversal_modal: Transaction;
	data_reversal_modal_refund_request_id: string;
	data_reversal_modal_reversal_request_id: string;
	data_misapplied_payments_modal: Transaction;

	sort_field: string;
	sort_order: string;
}

export interface RefundsResearchState
	extends ResearchState,
		ModalAndQueryState {}

export interface FormState {
	[key: string]: FormInputState;
}

export interface FormInputState {
	display_name: string;
	value?: string;
	classNameArr?: string[];
	errors?: string[];
	regex?: string;
	focus?: boolean;
}
